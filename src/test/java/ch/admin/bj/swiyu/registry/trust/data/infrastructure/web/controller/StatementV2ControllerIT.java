/*
 * SPDX-FileCopyrightText: 2025 Swiss Confederation
 *
 * SPDX-License-Identifier: MIT
 */

package ch.admin.bj.swiyu.registry.trust.data.infrastructure.web.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import ch.admin.bj.swiyu.registry.trust.data.domain.Statement;
import ch.admin.bj.swiyu.registry.trust.data.domain.StatementRepository;
import ch.admin.bj.swiyu.registry.trust.data.domain.StatementType;
import ch.admin.bj.swiyu.registry.trust.data.test.PostgreSQLContainerInitializer;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.testcontainers.junit.jupiter.Testcontainers;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Testcontainers
@ContextConfiguration(initializers = PostgreSQLContainerInitializer.class)
class StatementV2ControllerIT {

    @LocalServerPort
    private int port;

    @Autowired
    private StatementRepository publishedStatementRepository;

    private RestClient restClient;

    @Autowired
    private ObjectMapper mapper;

    private Statement createTestData(StatementType type) {
        return createTestData(type, 0, "did:test:" + UUID.randomUUID());
    }

    private Statement createTestData(StatementType type, int timeModifier) {
        return createTestData(type, timeModifier, "did:test:" + UUID.randomUUID());
    }

    private Statement createTestData(StatementType type, int timeModifier, String sub) {
        var id = UUID.randomUUID();
        var node = mapper.createObjectNode();
        node.put("typ", type.getJwtTyp());
        // 10s per modifier: a 1s difference can collapse into the same epoch second of iat
        node.put("iat", Instant.now().minusSeconds(50 + 10L * timeModifier).getEpochSecond());
        node.put("exp", Instant.now().plusSeconds(50 + 10L * timeModifier).getEpochSecond());
        node.put("nbf", Instant.now().minusSeconds(0).getEpochSecond());
        node.put("jti", id.toString());
        node.put("sub", sub);

        return new Statement(id, false, true, type.toString() + id, node, type);
    }

    private Statement createTrustStatement(
        StatementType type,
        String sub,
        int iatAgeInSeconds,
        boolean activeInStatuslist,
        boolean expired
    ) {
        var id = UUID.randomUUID();
        var node = mapper.createObjectNode();
        node.put("typ", type.getJwtTyp());
        node.put("iat", Instant.now().minusSeconds(iatAgeInSeconds).getEpochSecond());
        node.put("exp", Instant.now().plusSeconds(expired ? -60 : 3600).getEpochSecond());
        node.put("nbf", Instant.now().minusSeconds(60).getEpochSecond());
        node.put("jti", id.toString());
        node.put("sub", sub);

        return new Statement(id, false, activeInStatuslist, type.toString() + id, node, type);
    }

    private Statement createPiaTS(
        String sub,
        String vct,
        int iatAgeInSeconds,
        boolean activeInStatuslist,
        boolean expired
    ) {
        var statement = createTrustStatement(
            StatementType.PROTECTED_ISSUANCE_AUTHORIZATION_TRUST_STATEMENT_V2,
            sub,
            iatAgeInSeconds,
            activeInStatuslist,
            expired
        );
        ((ObjectNode) statement.getData()).putObject("can_issue").put("vct", vct);
        return statement;
    }

    private Statement createPvaTS(
        String sub,
        List<String> authorizedFields,
        int iatAgeInSeconds,
        boolean activeInStatuslist,
        boolean expired
    ) {
        var statement = createTrustStatement(
            StatementType.PROTECTED_VERIFICATION_AUTHORIZATION_TRUST_STATEMENT_V2,
            sub,
            iatAgeInSeconds,
            activeInStatuslist,
            expired
        );
        var fields = ((ObjectNode) statement.getData()).putArray("authorized_fields");
        authorizedFields.forEach(fields::add);
        return statement;
    }

    private Statement softDelete(Statement statement) {
        return new Statement(
            statement.getId(),
            true,
            statement.isActiveInStatuslist(),
            statement.getSerialized(),
            statement.getData(),
            statement.getType()
        );
    }

    @BeforeEach
    void setUp() {
        publishedStatementRepository.deleteAllInBatch();
        restClient = RestClient.create("http://localhost:" + port);
    }

    @Test
    void getIdentityTrustStatementByIdentifier() {
        var idTs = publishedStatementRepository.save(createTestData(StatementType.IDENTITY_TRUST_STATEMENT_V2));

        var sub = idTs.getData().get("sub").asString();
        var uri = URI.create("/api/v2/identity-trust-statement/" + sub);

        var result = restClient.get().uri(uri).retrieve().toEntity(String.class);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody()).isEqualTo(idTs.getSerialized());
    }

    @Test
    void getIdentityTrustStatementByIdentifier_returnsNewestStatementForSub() {
        // Same sub, different iat: the older statement is saved first, so insertion
        // order differs from result order. Pins the iat DESC single-row lookup.
        var sub = "did:test:newest-iat";
        publishedStatementRepository.save(createTestData(StatementType.IDENTITY_TRUST_STATEMENT_V2, 1, sub));
        var newer = publishedStatementRepository.save(
            createTestData(StatementType.IDENTITY_TRUST_STATEMENT_V2, 0, sub)
        );

        var uri = URI.create("/api/v2/identity-trust-statement/" + sub);

        var result = restClient.get().uri(uri).retrieve().toEntity(String.class);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody()).isEqualTo(newer.getSerialized());
    }

    @Test
    void getIdentityTrustStatementByIdentifier_rejectsUnsafeCharacters() {
        var encodedIdentifier = URLEncoder.encode("<script>alert(1)</script>", StandardCharsets.UTF_8);
        var uri = URI.create("/api/v2/identity-trust-statement/" + encodedIdentifier);

        var exception = org.assertj.core.api.Assertions.catchThrowableOfType(
            HttpClientErrorException.BadRequest.class,
            () -> restClient.get().uri(uri).retrieve().toEntity(String.class)
        );

        assertThat(exception).isNotNull();
    }

    @Test
    void listIdentityTrustStatements() {
        var statement = publishedStatementRepository.save(createTestData(StatementType.IDENTITY_TRUST_STATEMENT_V2));
        publishedStatementRepository.save(createTestData(StatementType.IDENTITY_TRUST_STATEMENT_V2, 1));

        var uri = URI.create("/api/v2/identity-trust-statement/");

        var result = restClient.get().uri(uri).retrieve().toEntity(JsonNode.class);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        var json = result.getBody();
        assertThat(json).isNotNull();
        assertThat(json.get("content")).hasSize(2);
        assertThat(json.get("content").get(0).asString()).isEqualTo(statement.getSerialized());
    }

    @Test
    void getVerificationQueryPublicStatementByJti() {
        var statement = publishedStatementRepository.save(
            createTestData(StatementType.VERIFICATION_QUERY_PUBLIC_STATEMENT_V2)
        );
        var jti = UUID.fromString(statement.getData().get("jti").asString());
        var uri = URI.create("/api/v2/verification-query-public-statement/" + jti);

        var result = restClient.get().uri(uri).retrieve().toEntity(String.class);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody()).isEqualTo(statement.getSerialized());
    }

    @Test
    void listVerificationQueryPublicStatementByJti() {
        var statement = publishedStatementRepository.save(
            createTestData(StatementType.VERIFICATION_QUERY_PUBLIC_STATEMENT_V2)
        );
        publishedStatementRepository.save(createTestData(StatementType.VERIFICATION_QUERY_PUBLIC_STATEMENT_V2, 1));

        var uri = URI.create("/api/v2/verification-query-public-statement/");

        var result = restClient.get().uri(uri).retrieve().toEntity(JsonNode.class);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        var json = result.getBody();
        assertThat(json).isNotNull();
        assertThat(json.get("content")).hasSize(2);
        assertThat(json.get("content").get(0).asString()).isEqualTo(statement.getSerialized());
    }

    @Test
    void getProtectedIssuanceAuthorizationTrustStatementByJti() {
        var statement = publishedStatementRepository.save(
            createTestData(StatementType.PROTECTED_ISSUANCE_AUTHORIZATION_TRUST_STATEMENT_V2)
        );
        var jti = UUID.fromString(statement.getData().get("jti").asString());
        var uri = URI.create("/api/v2/protected-issuance-authorization-trust-statement/" + jti);

        var result = restClient.get().uri(uri).retrieve().toEntity(String.class);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody()).isEqualTo(statement.getSerialized());
    }

    @Test
    void listProtectedIssuanceAuthorizationTrustStatements() {
        var statement = publishedStatementRepository.save(
            createTestData(StatementType.PROTECTED_ISSUANCE_AUTHORIZATION_TRUST_STATEMENT_V2)
        );
        publishedStatementRepository.save(
            createTestData(StatementType.PROTECTED_ISSUANCE_AUTHORIZATION_TRUST_STATEMENT_V2, 1)
        );

        var uri = URI.create("/api/v2/protected-issuance-authorization-trust-statement/");

        var result = restClient.get().uri(uri).retrieve().toEntity(JsonNode.class);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        var json = result.getBody();
        assertThat(json).isNotNull();
        assertThat(json.get("content")).hasSize(2);
        assertThat(json.get("content").get(0).asString()).isEqualTo(statement.getSerialized());
    }

    @Test
    void getNewestPiaTS_returnsNewestStatementPerVctByDefault() {
        var sub = "did:test:" + UUID.randomUUID();
        var otherSub = "did:test:" + UUID.randomUUID();
        var vctA = "https://vct.example/pid";
        var vctB = "https://vct.example/eid";

        var olderA = publishedStatementRepository.save(createPiaTS(sub, vctA, 20, true, false));
        var newestA = publishedStatementRepository.save(createPiaTS(sub, vctA, 1, true, false));
        var newestB = publishedStatementRepository.save(createPiaTS(sub, vctB, 5, true, false));
        // same vct but another subject must not leak into the result
        publishedStatementRepository.save(createPiaTS(otherSub, vctA, 0, true, false));

        var uri = URI.create("/api/v2/protected-issuance-authorization-trust-statement/latest?sub=" + sub);

        var result = restClient.get().uri(uri).retrieve().toEntity(JsonNode.class);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        var statements = result.getBody();
        assertThat(statements).isNotNull();
        // one statement per vct, ordered by vct: .../eid before .../pid
        assertThat(statements.size()).isEqualTo(2);
        assertThat(statements.get(0).asString()).isEqualTo(newestB.getSerialized());
        assertThat(statements.get(1).asString()).isEqualTo(newestA.getSerialized());
        assertThat(statements.get(1).asString()).isNotEqualTo(olderA.getSerialized());
    }

    @Test
    void getNewestPiaTS_returnsAtMostMaxStatementsPerGroupOrderedByIat() {
        var sub = "did:test:" + UUID.randomUUID();
        var vctA = "https://vct.example/pid";

        // saved oldest first, so insertion order differs from the expected result order
        var saved = new ArrayList<Statement>();
        for (var iatAge = 5; iatAge >= 0; iatAge--) {
            saved.add(publishedStatementRepository.save(createPiaTS(sub, vctA, iatAge, true, false)));
        }

        var uri = URI.create(
            "/api/v2/protected-issuance-authorization-trust-statement/latest?sub=" + sub + "&maxStatementsPerGroup=5"
        );

        var result = restClient.get().uri(uri).retrieve().toEntity(JsonNode.class);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        var statements = result.getBody();
        assertThat(statements).isNotNull();
        assertThat(statements.size()).isEqualTo(5);
        for (var i = 0; i < 5; i++) {
            assertThat(statements.get(i).asString()).isEqualTo(saved.get(saved.size() - 1 - i).getSerialized());
        }
    }

    @Test
    void getNewestPiaTS_excludesInactiveExpiredDeletedAndUngroupableStatements() {
        var sub = "did:test:" + UUID.randomUUID();
        var vctA = "https://vct.example/pid";

        var active = publishedStatementRepository.save(createPiaTS(sub, vctA, 10, true, false));
        publishedStatementRepository.save(createPiaTS(sub, vctA, 0, false, false));
        publishedStatementRepository.save(createPiaTS(sub, vctA, 0, true, true));
        publishedStatementRepository.save(
            softDelete(publishedStatementRepository.save(createPiaTS(sub, vctA, 0, true, false)))
        );
        // piaTS without a can_issue.vct claim cannot be grouped
        publishedStatementRepository.save(
            createTestData(StatementType.PROTECTED_ISSUANCE_AUTHORIZATION_TRUST_STATEMENT_V2, 0, sub)
        );

        var uri = URI.create(
            "/api/v2/protected-issuance-authorization-trust-statement/latest?sub=" + sub + "&maxStatementsPerGroup=5"
        );

        var result = restClient.get().uri(uri).retrieve().toEntity(JsonNode.class);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        var statements = result.getBody();
        assertThat(statements.size()).isEqualTo(1);
        assertThat(statements.get(0).asString()).isEqualTo(active.getSerialized());
    }

    @Test
    void getNewestPiaTS_returnsEmptyResultForUnknownSubject() {
        var uri = URI.create(
            "/api/v2/protected-issuance-authorization-trust-statement/latest?sub=did:test:" + UUID.randomUUID()
        );

        var result = restClient.get().uri(uri).retrieve().toEntity(JsonNode.class);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody()).isEmpty();
    }

    @Test
    void getNewestPiaTS_withoutSub_returnsBadRequest() {
        var uri = URI.create("/api/v2/protected-issuance-authorization-trust-statement/latest");

        assertThatExceptionOfType(HttpClientErrorException.BadRequest.class).isThrownBy(() ->
            restClient.get().uri(uri).retrieve().toBodilessEntity()
        );
    }

    @ParameterizedTest
    @ValueSource(ints = { 0, 6 })
    void getNewestPiaTS_withMaxStatementsPerGroupOutOfRange_returnsBadRequest(int maxStatementsPerGroup) {
        var uri = URI.create(
            "/api/v2/protected-issuance-authorization-trust-statement/latest?sub=did:test:x&maxStatementsPerGroup=" +
            maxStatementsPerGroup
        );

        assertThatExceptionOfType(HttpClientErrorException.BadRequest.class).isThrownBy(() ->
            restClient.get().uri(uri).retrieve().toBodilessEntity()
        );
    }

    @Test
    void getNewestPvaTS_returnsNewestStatementPerAuthorizedFieldByDefault() {
        var sub = "did:test:" + UUID.randomUUID();
        var otherSub = "did:test:" + UUID.randomUUID();
        var field = "personal_administrative_number";

        var older = publishedStatementRepository.save(createPvaTS(sub, List.of(field), 20, true, false));
        // authorizes two fields, so it is ranked once per field but must be returned once
        var newest = publishedStatementRepository.save(createPvaTS(sub, List.of(field, "given_name"), 1, true, false));
        var address = publishedStatementRepository.save(createPvaTS(sub, List.of("address"), 3, true, false));
        // same fields but another subject must not leak into the result
        publishedStatementRepository.save(createPvaTS(otherSub, List.of(field), 0, true, false));

        var uri = URI.create("/api/v2/protected-verification-authorization-trust-statement/latest?sub=" + sub);

        var result = restClient.get().uri(uri).retrieve().toEntity(JsonNode.class);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        var statements = result.getBody();
        assertThat(statements).isNotNull();
        // Assert that statements are ordered by authorized field (address, given_name, personal_administrative_number)
        assertThat(statements.size()).isEqualTo(2);
        assertThat(statements.get(0).asString()).isEqualTo(address.getSerialized());
        assertThat(statements.get(1).asString()).isEqualTo(newest.getSerialized());
        assertThat(statements.get(1).asString()).isNotEqualTo(older.getSerialized());
    }

    @Test
    void getNewestPvaTS_returnsAtMostMaxStatementsPerAuthorizedFieldOrderedByIat() {
        var sub = "did:test:" + UUID.randomUUID();
        var field = "personal_administrative_number";

        // saved oldest first, so insertion order differs from the expected result order
        var saved = new ArrayList<Statement>();
        for (var iatAge = 5; iatAge >= 0; iatAge--) {
            saved.add(publishedStatementRepository.save(createPvaTS(sub, List.of(field), iatAge, true, false)));
        }

        var uri = URI.create(
            "/api/v2/protected-verification-authorization-trust-statement/latest?sub=" +
            sub +
            "&maxStatementsPerGroup=5"
        );

        var result = restClient.get().uri(uri).retrieve().toEntity(JsonNode.class);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        var statements = result.getBody();
        assertThat(statements).isNotNull();
        assertThat(statements.size()).isEqualTo(5);
        for (var i = 0; i < 5; i++) {
            assertThat(statements.get(i).asString()).isEqualTo(saved.get(saved.size() - 1 - i).getSerialized());
        }
    }

    @Test
    void getNewestPvaTS_excludesInactiveExpiredDeletedAndUngroupableStatements() {
        var sub = "did:test:" + UUID.randomUUID();
        var field = "personal_administrative_number";

        var active = publishedStatementRepository.save(createPvaTS(sub, List.of(field), 10, true, false));
        publishedStatementRepository.save(createPvaTS(sub, List.of(field), 0, false, false));
        publishedStatementRepository.save(createPvaTS(sub, List.of(field), 0, true, true));
        publishedStatementRepository.save(
            softDelete(publishedStatementRepository.save(createPvaTS(sub, List.of(field), 0, true, false)))
        );
        // authorized_fields must be an array to be groupable
        var notAnArray = publishedStatementRepository.save(
            createTrustStatement(
                StatementType.PROTECTED_VERIFICATION_AUTHORIZATION_TRUST_STATEMENT_V2,
                sub,
                0,
                true,
                false
            )
        );
        ((ObjectNode) notAnArray.getData()).put("authorized_fields", field);
        publishedStatementRepository.save(notAnArray);
        publishedStatementRepository.save(
            createPvaTS(sub, List.of(), 0, true, false) // empty array
        );
        // pvaTS without an authorized_fields claim cannot be grouped
        publishedStatementRepository.save(
            createTestData(StatementType.PROTECTED_VERIFICATION_AUTHORIZATION_TRUST_STATEMENT_V2, 0, sub)
        );

        var uri = URI.create(
            "/api/v2/protected-verification-authorization-trust-statement/latest?sub=" +
            sub +
            "&maxStatementsPerGroup=5"
        );

        var result = restClient.get().uri(uri).retrieve().toEntity(JsonNode.class);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        var statements = result.getBody();
        assertThat(statements.size()).isEqualTo(1);
        assertThat(statements.get(0).asString()).isEqualTo(active.getSerialized());
    }

    @Test
    void getNewestPvaTS_doesNotRepeatStatementForDuplicateFieldEntries() {
        var sub = "did:test:" + UUID.randomUUID();
        var field = "personal_administrative_number";

        var statement = publishedStatementRepository.save(createPvaTS(sub, List.of(field, field), 0, true, false));

        var uri = URI.create(
            "/api/v2/protected-verification-authorization-trust-statement/latest?sub=" +
            sub +
            "&maxStatementsPerGroup=2"
        );

        var result = restClient.get().uri(uri).retrieve().toEntity(JsonNode.class);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        var statements = result.getBody();
        assertThat(statements).isNotNull();
        assertThat(statements.size()).isEqualTo(1);
        assertThat(statements.get(0).asString()).isEqualTo(statement.getSerialized());
    }

    @Test
    void getNewestPvaTS_returnsEmptyResultForUnknownSubject() {
        var uri = URI.create(
            "/api/v2/protected-verification-authorization-trust-statement/latest?sub=did:test:" + UUID.randomUUID()
        );

        var result = restClient.get().uri(uri).retrieve().toEntity(JsonNode.class);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody()).isEmpty();
    }

    @Test
    void getNewestPvaTS_withoutSub_returnsBadRequest() {
        var uri = URI.create("/api/v2/protected-verification-authorization-trust-statement/latest");

        assertThatExceptionOfType(HttpClientErrorException.BadRequest.class).isThrownBy(() ->
            restClient.get().uri(uri).retrieve().toBodilessEntity()
        );
    }

    @ParameterizedTest
    @ValueSource(ints = { 0, 6 })
    void getNewestPvaTS_withMaxStatementsPerGroupOutOfRange_returnsBadRequest(int maxStatementsPerGroup) {
        var uri = URI.create(
            "/api/v2/protected-verification-authorization-trust-statement/latest?sub=did:test:x&maxStatementsPerGroup=" +
            maxStatementsPerGroup
        );

        assertThatExceptionOfType(HttpClientErrorException.BadRequest.class).isThrownBy(() ->
            restClient.get().uri(uri).retrieve().toBodilessEntity()
        );
    }

    @Test
    void getNewestPvaTS_swaggerDocumentsResponseExample() {
        var result = restClient.get().uri("/api-docs/API").retrieve().toEntity(JsonNode.class);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        var mediaType = result
            .getBody()
            .get("paths")
            .get("/api/v2/protected-verification-authorization-trust-statement/latest")
            .get("get")
            .get("responses")
            .get("200")
            .get("content")
            .get("application/json");

        assertThat(mediaType).isNotNull();
        assertThat(mediaType.get("schema")).isNotNull();
        var example = mediaType.get("examples").get("newestPvaTS");
        assertThat(example).isNotNull();
        assertThat(example.get("value").size()).isEqualTo(1);
    }

    @Test
    void getProtectedIssuanceTrustListStatementByJti() {
        var statement = publishedStatementRepository.save(
            createTestData(StatementType.PROTECTED_ISSUANCE_TRUST_LIST_STATEMENT_V2)
        );
        var jti = UUID.fromString(statement.getData().get("jti").asString());
        var uri = URI.create("/api/v2/protected-issuance-trust-list-statement/" + jti);

        var result = restClient.get().uri(uri).retrieve().toEntity(String.class);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody()).isEqualTo(statement.getSerialized());
    }

    @Test
    void listProtectedIssuanceTrustListStatements() {
        var statement = publishedStatementRepository.save(
            createTestData(StatementType.PROTECTED_ISSUANCE_TRUST_LIST_STATEMENT_V2)
        );
        publishedStatementRepository.save(createTestData(StatementType.PROTECTED_ISSUANCE_TRUST_LIST_STATEMENT_V2, 1));

        var uri = URI.create("/api/v2/protected-issuance-trust-list-statement/");

        var result = restClient.get().uri(uri).retrieve().toEntity(JsonNode.class);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        var json = result.getBody();
        assertThat(json).isNotNull();
        assertThat(json.get("content")).hasSize(2);
        assertThat(json.get("content").get(0).asString()).isEqualTo(statement.getSerialized());
    }

    @Test
    void getProtectedVerificationAuthorizationTrustStatementByJti() {
        var statement = publishedStatementRepository.save(
            createTestData(StatementType.PROTECTED_VERIFICATION_AUTHORIZATION_TRUST_STATEMENT_V2)
        );
        var jti = UUID.fromString(statement.getData().get("jti").asString());
        var uri = URI.create("/api/v2/protected-verification-authorization-trust-statement/" + jti);

        var result = restClient.get().uri(uri).retrieve().toEntity(String.class);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody()).isEqualTo(statement.getSerialized());
    }

    @Test
    void listProtectedVerificationAuthorizationTrustStatements() {
        var statement = publishedStatementRepository.save(
            createTestData(StatementType.PROTECTED_VERIFICATION_AUTHORIZATION_TRUST_STATEMENT_V2)
        );
        publishedStatementRepository.save(
            createTestData(StatementType.PROTECTED_VERIFICATION_AUTHORIZATION_TRUST_STATEMENT_V2, 1)
        );

        var uri = URI.create("/api/v2/protected-verification-authorization-trust-statement/");

        var result = restClient.get().uri(uri).retrieve().toEntity(JsonNode.class);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        var json = result.getBody();
        assertThat(json).isNotNull();
        assertThat(json.get("content")).hasSize(2);
        assertThat(json.get("content").get(0).asString()).isEqualTo(statement.getSerialized());
    }

    @ParameterizedTest
    @ValueSource(
        strings = {
            "/api/v2/identity-trust-statement/",
            "/api/v2/verification-query-public-statement/",
            "/api/v2/protected-verification-authorization-trust-statement/",
            "/api/v2/protected-issuance-trust-list-statement/",
            "/api/v2/protected-issuance-authorization-trust-statement/",
        }
    )
    void getListEndpoint_whenPageNumberCausesOffsetOverflow_returnsBadRequest() {
        var uri = URI.create("/api/v2/identity-trust-statement/" + "?page=" + Integer.MAX_VALUE + "&size=50"); // anything other than 1

        assertThatExceptionOfType(HttpClientErrorException.BadRequest.class).isThrownBy(() ->
            restClient.get().uri(uri).retrieve().toBodilessEntity()
        );
    }

    @Test
    void getActiveNonComplianceTrustListStatement() {
        var statement = publishedStatementRepository.save(
            createTestData(StatementType.NON_COMPLIANCE_TRUST_LIST_STATEMENT_V2)
        );
        var uri = URI.create("/api/v2/non-compliance-trust-list");

        var result = restClient.get().uri(uri).retrieve().toEntity(String.class);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody()).isEqualTo(statement.getSerialized());
    }
}
