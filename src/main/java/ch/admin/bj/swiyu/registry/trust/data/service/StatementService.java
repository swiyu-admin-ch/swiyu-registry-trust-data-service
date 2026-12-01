/*
 * SPDX-FileCopyrightText: 2025 Swiss Confederation
 *
 * SPDX-License-Identifier: MIT
 */

package ch.admin.bj.swiyu.registry.trust.data.service;

import ch.admin.bj.swiyu.registry.trust.data.common.exception.ResourceNotFoundException;
import ch.admin.bj.swiyu.registry.trust.data.domain.StatementRepository;
import ch.admin.bj.swiyu.registry.trust.data.domain.StatementType;
import ch.admin.bj.swiyu.registry.trust.data.domain.TrustStatementV2Filter;
import java.util.List;
import java.util.UUID;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class StatementService {

    private final StatementRepository statementRepository;

    @Transactional(readOnly = true, propagation = Propagation.SUPPORTS)
    public String getIdentityV2TrustStatementForIdentifier(String sub) {
        var filter = TrustStatementV2Filter.builderWithDefaults(true)
            .sub(sub)
            .typ(StatementType.IDENTITY_TRUST_STATEMENT_V2.getJwtTyp());

        return statementRepository
            .findByFilter(filter.build())
            .orElseThrow(() -> new ResourceNotFoundException(sub, "idTS"));
    }

    @Transactional(readOnly = true)
    public Page<String> getIdentityV2TrustStatements(String sub, Boolean filterActive, Pageable pageable) {
        var filter = TrustStatementV2Filter.builderWithDefaults(filterActive)
            .sub(sub)
            .typ(StatementType.IDENTITY_TRUST_STATEMENT_V2.getJwtTyp());

        return statementRepository.findAllByFilter(filter.build(), pageable);
    }

    @Transactional(readOnly = true, propagation = Propagation.SUPPORTS)
    public String getVerificationQueryV2PublicStatementForJti(UUID jti) {
        var filter = TrustStatementV2Filter.builderWithDefaults(true)
            .jti(jti)
            .typ(StatementType.VERIFICATION_QUERY_PUBLIC_STATEMENT_V2.getJwtTyp());

        return statementRepository
            .findByFilter(filter.build())
            .orElseThrow(() -> new ResourceNotFoundException(jti.toString(), "vqPS"));
    }

    @Transactional(readOnly = true)
    public Page<String> getVerificationQueryV2PublicStatements(String sub, Boolean filterActive, Pageable pageable) {
        var filter = TrustStatementV2Filter.builderWithDefaults(filterActive)
            .sub(sub)
            .typ(StatementType.VERIFICATION_QUERY_PUBLIC_STATEMENT_V2.getJwtTyp());

        return statementRepository.findAllByFilter(filter.build(), pageable);
    }

    @Transactional(readOnly = true, propagation = Propagation.SUPPORTS)
    public String getProtectedVerificationAuthorizationTrustStatementForJti(UUID jti) {
        var filter = TrustStatementV2Filter.builderWithDefaults(true)
            .jti(jti)
            .typ(StatementType.PROTECTED_VERIFICATION_AUTHORIZATION_TRUST_STATEMENT_V2.getJwtTyp());

        return statementRepository
            .findByFilter(filter.build())
            .orElseThrow(() -> new ResourceNotFoundException(jti.toString(), "pvaTS"));
    }

    @Transactional(readOnly = true)
    public Page<String> getProtectedVerificationAuthorizationTrustStatements(
        String sub,
        Boolean filterActive,
        Pageable pageable
    ) {
        var filter = TrustStatementV2Filter.builderWithDefaults(filterActive)
            .sub(sub)
            .typ(StatementType.PROTECTED_VERIFICATION_AUTHORIZATION_TRUST_STATEMENT_V2.getJwtTyp());

        return statementRepository.findAllByFilter(filter.build(), pageable);
    }

    /**
     * Returns the newest active pvaTS of a subject, limited to the given number per authorized
     * field and ordered by field and descending iat. A statement authorizing several fields is
     * returned once.
     *
     * @param sub the subject the statements were issued to
     * @param maxStatementsPerGroup how many of the newest statements to return per authorized field
     * @return the serialized statements, ordered by the authorized field
     */
    @Transactional(readOnly = true)
    public List<String> getNewestProtectedVerificationAuthorizationTrustStatements(
        String sub,
        Integer maxStatementsPerGroup
    ) {
        return statementRepository.findNewestStatementsGroupedByAuthorizedField(
            sub,
            StatementType.PROTECTED_VERIFICATION_AUTHORIZATION_TRUST_STATEMENT_V2.getJwtTyp(),
            maxStatementsPerGroup
        );
    }

    @Transactional(readOnly = true, propagation = Propagation.SUPPORTS)
    public String getProtectedIssuanceAuthorizationTrustStatementForJti(UUID jti) {
        var filter = TrustStatementV2Filter.builderWithDefaults(true)
            .jti(jti)
            .typ(StatementType.PROTECTED_ISSUANCE_AUTHORIZATION_TRUST_STATEMENT_V2.getJwtTyp());

        return statementRepository
            .findByFilter(filter.build())
            .orElseThrow(() -> new ResourceNotFoundException(jti.toString(), "piaTS"));
    }

    @Transactional(readOnly = true)
    public Page<String> getProtectedIssuanceAuthorizationTrustStatements(
        String sub,
        Boolean filterActive,
        Pageable pageable
    ) {
        var filter = TrustStatementV2Filter.builderWithDefaults(filterActive)
            .sub(sub)
            .typ(StatementType.PROTECTED_ISSUANCE_AUTHORIZATION_TRUST_STATEMENT_V2.getJwtTyp());

        return statementRepository.findAllByFilter(filter.build(), pageable);
    }

    /**
     * Returns the newest active piaTS of a subject, limited to the given number per vct and
     * ordered by vct and descending iat.
     *
     * @param sub the subject the statements were issued to
     * @param maxStatementsPerGroup how many of the newest statements to return per vct
     * @return the serialized statements, ordered by the vct they authorize issuance for
     */
    @Transactional(readOnly = true)
    public List<String> getNewestProtectedIssuanceAuthorizationTrustStatements(
        String sub,
        Integer maxStatementsPerGroup
    ) {
        return statementRepository.findNewestStatementsGroupedByCanIssueVct(
            sub,
            StatementType.PROTECTED_ISSUANCE_AUTHORIZATION_TRUST_STATEMENT_V2.getJwtTyp(),
            maxStatementsPerGroup
        );
    }

    @Transactional(readOnly = true, propagation = Propagation.SUPPORTS)
    public String getProtectedIssuanceTrustListStatementForJti(UUID jti) {
        var filter = TrustStatementV2Filter.builderWithDefaults(true)
            .jti(jti)
            .typ(StatementType.PROTECTED_ISSUANCE_TRUST_LIST_STATEMENT_V2.getJwtTyp());
        return statementRepository
            .findByFilter(filter.build())
            .orElseThrow(() -> new ResourceNotFoundException(jti.toString(), "piTLS"));
    }

    @Transactional(readOnly = true)
    public Page<String> getProtectedIssuanceTrustListStatements(String sub, Boolean filterActive, Pageable pageable) {
        var filter = TrustStatementV2Filter.builderWithDefaults(filterActive)
            .sub(sub)
            .typ(StatementType.PROTECTED_ISSUANCE_TRUST_LIST_STATEMENT_V2.getJwtTyp());

        return statementRepository.findAllByFilter(filter.build(), pageable);
    }

    @Transactional(readOnly = true, propagation = Propagation.SUPPORTS)
    public String getActiveProtectedIssuanceTrustListStatement() {
        var filter = TrustStatementV2Filter.builderWithDefaults(true).typ(
            StatementType.PROTECTED_ISSUANCE_TRUST_LIST_STATEMENT_V2.getJwtTyp()
        );

        return statementRepository
            .findByFilter(filter.build())
            .orElseThrow(() -> new ResourceNotFoundException("piTLS"));
    }

    @Transactional(readOnly = true, propagation = Propagation.SUPPORTS)
    public String getActiveNonComplianceTrustListStatement() {
        var filter = TrustStatementV2Filter.builderWithDefaults(true).typ(
            StatementType.NON_COMPLIANCE_TRUST_LIST_STATEMENT_V2.getJwtTyp()
        );

        return statementRepository
            .findByFilter(filter.build())
            .orElseThrow(() -> new ResourceNotFoundException("ncTLS"));
    }
}
