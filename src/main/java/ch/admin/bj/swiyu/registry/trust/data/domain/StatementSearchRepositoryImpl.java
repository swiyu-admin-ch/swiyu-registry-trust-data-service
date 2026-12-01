/*
 * SPDX-FileCopyrightText: 2025 Swiss Confederation
 *
 * SPDX-License-Identifier: MIT
 */

package ch.admin.bj.swiyu.registry.trust.data.domain;

import ch.admin.bj.swiyu.registry.trust.data.common.exception.InvalidPageException;
import ch.admin.bj.swiyu.registry.trust.data.common.exception.InvalidSortException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.*;
import org.springframework.util.StringUtils;

public class StatementSearchRepositoryImpl implements StatementSearchRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Optional<String> findByFilter(TrustStatementV2Filter filter) {
        // Single-result lookup: own one-row query, no count query.
        var pageable = PageRequest.of(0, 1, Sort.by("iat").descending());

        var sql = new StringBuilder("SELECT serialized FROM {h-schema}statement WHERE 1=1");

        addWhere(filter, sql);
        addOrderBy(pageable, sql);

        var query = entityManager.createNativeQuery(sql.toString(), String.class);
        query.setMaxResults(1);
        addParameters(filter, query);

        // Fetch results
        @SuppressWarnings("unchecked")
        List<String> resultList = query.getResultList();
        return resultList.stream().findFirst();
    }

    public Page<String> findAllByFilter(TrustStatementV2Filter filter, Pageable pageable) {
        if (pageable == null) {
            pageable = PageRequest.of(0, 1, Sort.by("iat").descending());
        }

        var sql = new StringBuilder("SELECT serialized FROM {h-schema}statement WHERE 1=1");
        var countSql = new StringBuilder("SELECT COUNT(id) FROM {h-schema}statement WHERE 1=1");

        addWhere(filter, sql);
        addWhere(filter, countSql);
        addOrderBy(pageable, sql);

        var countQuery = entityManager.createNativeQuery(countSql.toString());
        var query = entityManager.createNativeQuery(sql.toString(), String.class);

        setPage(pageable, query);
        addParameters(filter, query);
        addParameters(filter, countQuery);

        // Fetch results
        @SuppressWarnings("unchecked")
        List<String> resultList = query.getResultList();
        var total = ((Number) countQuery.getSingleResult()).longValue();
        // Return a Page
        return new PageImpl<>(resultList, pageable, total);
    }

    @Override
    public List<String> findNewestStatementsGroupedByCanIssueVct(String sub, String typ, int maxStatementsPerGroup) {
        var sql = new StringBuilder(
            """
            SELECT serialized FROM (
                SELECT serialized,
                       (data->'can_issue'->>'vct') AS vct,
                       ROW_NUMBER() OVER (
                           PARTITION BY (data->'can_issue'->>'vct')
                           ORDER BY (data->>'iat')::bigint DESC, id DESC
                       ) AS rn
                FROM {h-schema}statement
                WHERE is_soft_deleted = false
                  AND is_active_in_statuslist = true
                  AND (data->>'nbf')::bigint <= :now
                  AND (data->>'exp')::bigint >= :now
                  AND (data->>'typ') = :typ
                  AND (data->>'sub') = :sub
                  AND jsonb_typeof(data->'can_issue') = 'object'
                  AND (data->'can_issue'->>'vct') IS NOT NULL
            ) newest
            WHERE newest.rn <= :maxStatementsPerGroup
            ORDER BY newest.vct, newest.rn
            """
        );

        var query = entityManager.createNativeQuery(sql.toString(), String.class);
        query.setParameter("now", Instant.now().getEpochSecond());
        query.setParameter("typ", typ);
        query.setParameter("sub", sub);
        query.setParameter("maxStatementsPerGroup", maxStatementsPerGroup);

        @SuppressWarnings("unchecked")
        List<String> resultList = query.getResultList();
        return resultList;
    }

    @Override
    public List<String> findNewestStatementsGroupedByAuthorizedField(
        String sub,
        String typ,
        int maxStatementsPerGroup
    ) {
        var sql = new StringBuilder(
            """
            SELECT serialized FROM (
                -- A statement authorizing several fields is ranked once per field and can
                -- pass the cap more than once. DISTINCT ON keeps it in its first field only.
                SELECT DISTINCT ON (newest.id)
                       newest.id, newest.serialized, newest.authorized_field, newest.rn
                FROM (
                    SELECT s.id,
                           s.serialized,
                           af.authorized_field,
                           ROW_NUMBER() OVER (
                               PARTITION BY af.authorized_field
                               ORDER BY (s.data->>'iat')::bigint DESC, s.id DESC
                           ) AS rn
                    FROM {h-schema}statement s
                    CROSS JOIN LATERAL (
                        SELECT DISTINCT jsonb_array_elements_text(
                            CASE WHEN jsonb_typeof(s.data->'authorized_fields') = 'array'
                                 THEN s.data->'authorized_fields'
                            END
                        ) AS authorized_field
                    ) af
                    WHERE s.is_soft_deleted = false
                      AND s.is_active_in_statuslist = true
                      AND (s.data->>'nbf')::bigint <= :now
                      AND (s.data->>'exp')::bigint >= :now
                      AND (s.data->>'typ') = :typ
                      AND (s.data->>'sub') = :sub
                ) newest
                WHERE newest.rn <= :maxStatementsPerGroup
                ORDER BY newest.id, newest.authorized_field, newest.rn
            ) deduped
            ORDER BY deduped.authorized_field, deduped.rn
            """
        );

        var query = entityManager.createNativeQuery(sql.toString(), String.class);
        query.setParameter("now", Instant.now().getEpochSecond());
        query.setParameter("typ", typ);
        query.setParameter("sub", sub);
        query.setParameter("maxStatementsPerGroup", maxStatementsPerGroup);

        @SuppressWarnings("unchecked")
        List<String> resultList = query.getResultList();
        return resultList;
    }

    private static void setPage(Pageable pageable, Query query) {
        var pageSize = Math.min(pageable.getPageSize(), 50);
        query.setMaxResults(pageSize);
        try {
            query.setFirstResult(Math.multiplyExact(pageable.getPageNumber(), pageSize));
        } catch (ArithmeticException e) {
            throw new InvalidPageException(e);
        }
    }

    private static void addParameters(TrustStatementV2Filter filter, Query query) {
        query.setParameter("is_soft_deleted", false);

        if (filter.getMaxNotBefore() != null) {
            query.setParameter("maxNotBefore", filter.getMaxNotBefore().getEpochSecond());
        }
        if (filter.getMinExpiration() != null) {
            query.setParameter("minExpiration", filter.getMinExpiration().getEpochSecond());
        }
        if (filter.getActiveInStatuslist() != null) {
            query.setParameter("is_active_in_statuslist", filter.getActiveInStatuslist());
        }
        if (StringUtils.hasText(filter.getSub())) {
            query.setParameter("sub", filter.getSub());
        }
        if (filter.getJti() != null) {
            query.setParameter("jti", filter.getJti());
        }
        if (StringUtils.hasText(filter.getTyp())) {
            query.setParameter("typ", filter.getTyp());
        }
    }

    private static void addWhere(TrustStatementV2Filter filter, StringBuilder sql) {
        sql.append(" AND is_soft_deleted = :is_soft_deleted");

        if (filter.getMaxNotBefore() != null) {
            sql.append(" AND (data->>'nbf')::bigint <= :maxNotBefore");
        }
        if (filter.getMinExpiration() != null) {
            sql.append(" AND (data->>'exp')::bigint >= :minExpiration");
        }
        if (StringUtils.hasText(filter.getSub())) {
            sql.append(" AND (data->>'sub') = :sub");
        }
        if (filter.getJti() != null) {
            sql.append(" AND (data->>'jti')::uuid = :jti");
        }
        if (StringUtils.hasText(filter.getTyp())) {
            sql.append(" AND (data->>'typ') = :typ");
        }
        if (filter.getActiveInStatuslist() != null) {
            sql.append(" AND is_active_in_statuslist = :is_active_in_statuslist");
        }
    }

    private static String sanitizeOrderProperty(String property) {
        return switch (property) {
            case "typ", "alg", "kid", "profile_version" -> "(data->>'" + property + "')";
            case "iat", "exp", "nbf" -> "(data->>'" + property + "')::bigint";
            default -> throw new InvalidSortException(
                property,
                List.of("typ", "alg", "kid", "profile_version", "iat", "exp", "nbf")
            );
        };
    }

    private void addOrderBy(Pageable pageable, StringBuilder sql) {
        if (pageable.getSort().isSorted()) {
            String orderBy = pageable
                .getSort()
                .stream()
                .map(order -> {
                    // Prevent SQL injection – sanitize allowed columns
                    String sanitizedProperty = sanitizeOrderProperty(order.getProperty());
                    return sanitizedProperty + " " + order.getDirection().name();
                })
                .reduce((a, b) -> a + " , " + b)
                .orElse("");

            if (!orderBy.isBlank()) {
                sql.append(" ORDER BY ").append(orderBy);
            }
        }
    }
}
