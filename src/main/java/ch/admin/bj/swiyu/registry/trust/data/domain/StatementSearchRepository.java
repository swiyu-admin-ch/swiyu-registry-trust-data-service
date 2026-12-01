/*
 * SPDX-FileCopyrightText: 2025 Swiss Confederation
 *
 * SPDX-License-Identifier: MIT
 */

package ch.admin.bj.swiyu.registry.trust.data.domain;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface StatementSearchRepository {
    Optional<String> findByFilter(TrustStatementV2Filter filter);

    Page<String> findAllByFilter(TrustStatementV2Filter filter, Pageable pageable);

    /**
     * Finds the newest active statements of the given type for a subject, limited to the
     * given number of statements per vct they authorize issuance for.
     *
     * @param sub the subject of the statements
     * @param typ the jwt typ of the statements
     * @param maxStatementsPerGroup how many of the newest statements to return per vct
     * @return the serialized statements, ordered by vct and descending iat
     */
    List<String> findNewestStatementsGroupedByCanIssueVct(String sub, String typ, int maxStatementsPerGroup);

    /**
     * Finds the newest active statements of the given type for a subject, limited to the
     * given number of statements per entry of the authorized_fields claim. A statement
     * authorizing several fields is only returned once.
     *
     * @param sub the subject of the statements
     * @param typ the jwt typ of the statements
     * @param maxStatementsPerGroup how many of the newest statements to return per authorized field
     * @return the serialized statements, ordered by authorized field and descending iat
     */
    List<String> findNewestStatementsGroupedByAuthorizedField(String sub, String typ, int maxStatementsPerGroup);
}
