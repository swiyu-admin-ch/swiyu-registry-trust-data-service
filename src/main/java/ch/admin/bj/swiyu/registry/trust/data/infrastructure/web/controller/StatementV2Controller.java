/*
 * SPDX-FileCopyrightText: 2025 Swiss Confederation
 *
 * SPDX-License-Identifier: MIT
 */

package ch.admin.bj.swiyu.registry.trust.data.infrastructure.web.controller;

import ch.admin.bj.swiyu.registry.trust.data.service.StatementService;
import io.micrometer.core.annotation.Timed;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import java.util.List;
import java.util.UUID;
import lombok.AllArgsConstructor;
import org.springdoc.core.converters.models.PageableAsQueryParam;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PagedModel;
import org.springframework.data.web.SortDefault;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v2/")
@AllArgsConstructor
@Tag(name = "Statements 2.0", description = "Returns statements of the Trust Protocol 2.0 from the datastore.")
public class StatementV2Controller {

    private final StatementService statementService;

    @Timed
    @GetMapping(value = "identity-trust-statement/{identifier}")
    @Operation(
        summary = "IF-007.007 - Get the Identity Trust Statement (idTS) for a given identifier.",
        description = "Get the Identity Trust Statement (idTS) for a given identifier."
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "Returns an encoded trust statement.",
                useReturnTypeSchema = true
            ),
        }
    )
    public String getIdTS(
        @PathVariable(name = "identifier") @Pattern(
            // Regex based on https://www.w3.org/TR/did-1.0/#did-syntax
            regexp = "^[A-Za-z0-9:._%-]+$",
            message = "identifier contains unsupported characters"
        ) String identifier // swagger is handling the path encoding
    ) {
        return this.statementService.getIdentityV2TrustStatementForIdentifier(identifier);
    }

    @Timed
    @GetMapping(value = "identity-trust-statement/")
    @Operation(
        summary = "IF-007.008 - List the Identity Trust Statement (idTS).",
        description = "List the Identity Trust Statement (idTS)."
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "Returns a list of encoded trust statements",
                useReturnTypeSchema = true
            ),
        }
    )
    @PageableAsQueryParam
    public PagedModel<String> listIdTS(
        @RequestParam(name = "sub", required = false) String sub,
        @RequestParam(name = "filterActive", required = false, defaultValue = "true") Boolean filterActive,
        @SortDefault(sort = "iat", direction = Sort.Direction.DESC) @Parameter(hidden = true) final Pageable pageable
    ) {
        return new PagedModel<>(this.statementService.getIdentityV2TrustStatements(sub, filterActive, pageable));
    }

    @Timed
    @GetMapping(value = "verification-query-public-statement/{jti}")
    @Operation(
        summary = "IF-007.009 - Get the Verification Query Public Statement (vqPS) for a given identifier.",
        description = "Get the Verification Query Public Statement (vqPS) for a given identifier."
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "Returns an encoded trust statement.",
                useReturnTypeSchema = true
            ),
        }
    )
    public String getVqPS(
        @PathVariable(name = "jti") UUID jti // swagger is handling the path encoding
    ) {
        return this.statementService.getVerificationQueryV2PublicStatementForJti(jti);
    }

    @Timed
    @GetMapping(value = "verification-query-public-statement/")
    @Operation(
        summary = "IF-007.010 - List the Verification Query Public Statement (vqPS).",
        description = "List the Verification Query Public Statement (vqPS)."
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "Returns a list of encoded trust statements",
                useReturnTypeSchema = true
            ),
        }
    )
    @PageableAsQueryParam
    public PagedModel<String> listVqPS(
        @RequestParam(name = "sub", required = false) String sub,
        @RequestParam(name = "filterActive", required = false, defaultValue = "true") Boolean filterActive,
        @SortDefault(sort = "iat", direction = Sort.Direction.DESC) @Parameter(hidden = true) final Pageable pageable
    ) {
        return new PagedModel<>(
            this.statementService.getVerificationQueryV2PublicStatements(sub, filterActive, pageable)
        );
    }

    @Timed
    @GetMapping(value = "protected-verification-authorization-trust-statement/{jti}")
    @Operation(
        summary = "IF-007.011 - Get the Protected Verification Authorization Trust Statement (pvaTS) for a given identifier.",
        description = "Get the Protected Verification Authorization Trust Statement (pvaTS) for a given identifier."
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "Returns an encoded trust statement.",
                useReturnTypeSchema = true
            ),
        }
    )
    public String getPvaTS(
        @PathVariable(name = "jti") UUID jti // swagger is handling the path encoding
    ) {
        return this.statementService.getProtectedVerificationAuthorizationTrustStatementForJti(jti);
    }

    @Timed
    @GetMapping(value = "protected-verification-authorization-trust-statement/")
    @Operation(
        summary = "IF-007.012 - List the Protected Verification Authorization Trust Statement (pvaTS).",
        description = "List the Protected Verification Authorization Trust Statement (pvaTS)."
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "Returns a list of encoded trust statements",
                useReturnTypeSchema = true
            ),
        }
    )
    @PageableAsQueryParam
    public PagedModel<String> listPvaTS(
        @RequestParam(name = "sub", required = false) String sub,
        @RequestParam(name = "filterActive", required = false, defaultValue = "true") Boolean filterActive,
        @SortDefault(sort = "iat", direction = Sort.Direction.DESC) @Parameter(hidden = true) final Pageable pageable
    ) {
        return new PagedModel<>(
            this.statementService.getProtectedVerificationAuthorizationTrustStatements(sub, filterActive, pageable)
        );
    }

    @Timed
    @GetMapping(
        value = "protected-verification-authorization-trust-statement/latest",
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    @Operation(
        summary = "Get the newest active Protected Verification Authorization Trust Statements (pvaTS) for a given subject.",
        description = "Get the newest active Protected Verification Authorization Trust Statements (pvaTS) for a given subject, limited to maxStatementsPerGroup per entry of the authorized_fields claim and ordered by authorized field and descending iat. A statement authorizing several fields is returned once."
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "Returns a list of encoded trust statements.",
                content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    examples = @ExampleObject(
                        name = "newestPvaTS",
                        summary = "The newest active pvaTS per authorized field for one subject, with the default maxStatementsPerGroup=1. The statement authorizes two fields and is therefore returned once",
                        value = """
                        [
                          "eyJ0eXAiOiJzd2l5dS1wcm90ZWN0ZWQtdmVyaWZpY2F0aW9uLWF1dGhvcml6YXRpb24tdHJ1c3Qtc3RhdGVtZW50K2p3dCIsImFsZyI6IkVTMjU2Iiwia2lkIjoiZGlkOmV4YW1wbGU6aXNzdWVyI2tleS0xIn0.eyJpc3MiOiJkaWQ6ZXhhbXBsZTppc3N1ZXIiLCJzdWIiOiJkaWQ6ZXhhbXBsZTpzdWJqZWN0IiwiaWF0IjoxNzMxMDAzNjAwLCJuYmYiOjE3MzEwMDM2MDAsImV4cCI6MTc2MjUzOTYwMCwianRpIjoiNWIxZDljM2EtMmU0Zi00YTZiLThjMGQtN2UxZjJhM2I0YzVkIiwic3RhdHVzX2xpc3QiOnsiaWR4Ijo0NCwidXJpIjoiaHR0cHM6Ly9zdGF0dXMuZXhhbXBsZS5zd2l5dS5hZG1pbi5jaC9hcGkvdjEvc3RhdHVzbGlzdC8xIn0sImF1dGhvcml6ZWRfZmllbGRzIjpbInBlcnNvbmFsX2FkbWluaXN0cmF0aXZlX251bWJlciIsImdpdmVuX25hbWUiXX0.MEQCIB9x8y7Z6w5V4u3T2s1R0q9P8o7N6m5L4k3J2i1H0g9F8e7D6c5B4a3Z2y1X0w9V8u7T6s5R4q3P2o1N0m9L8k7J6i5H"
                        ]
                        """
                    )
                ),
                useReturnTypeSchema = true
            ),
        }
    )
    public List<String> getNewestPvaTS(
        @RequestParam(name = "sub") String sub,
        @RequestParam(name = "maxStatementsPerGroup", defaultValue = "1") @Min(1) @Max(5) Integer maxStatementsPerGroup
    ) {
        return this.statementService.getNewestProtectedVerificationAuthorizationTrustStatements(
                sub,
                maxStatementsPerGroup
            );
    }

    @Timed
    @GetMapping(value = "protected-issuance-authorization-trust-statement/{jti}")
    @Operation(
        summary = "IF-007.013 - Get the Protected Issuance Authorization Trust Statement (piaTS) for a given identifier.",
        description = "Get the Protected Issuance Authorization Trust Statement (piaTS) for a given identifier."
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "Returns an encoded trust statement.",
                useReturnTypeSchema = true
            ),
        }
    )
    public String getPiaTS(
        @PathVariable(name = "jti") UUID jti // swagger is handling the path encoding
    ) {
        return this.statementService.getProtectedIssuanceAuthorizationTrustStatementForJti(jti);
    }

    @Timed
    @GetMapping(value = "protected-issuance-authorization-trust-statement/")
    @Operation(
        summary = "IF-007.014 - List the Protected Issuance Authorization Trust Statement (piaTS).",
        description = "List the Protected Issuance Authorization Trust Statement (piaTS)."
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "Returns a list of encoded trust statements",
                useReturnTypeSchema = true
            ),
        }
    )
    @PageableAsQueryParam
    public PagedModel<String> listPiaTS(
        @RequestParam(name = "sub", required = false) String sub,
        @RequestParam(name = "filterActive", required = false, defaultValue = "true") Boolean filterActive,
        @SortDefault(sort = "iat", direction = Sort.Direction.DESC) @Parameter(hidden = true) final Pageable pageable
    ) {
        return new PagedModel<>(
            this.statementService.getProtectedIssuanceAuthorizationTrustStatements(sub, filterActive, pageable)
        );
    }

    @Timed
    @GetMapping(
        value = "protected-issuance-authorization-trust-statement/latest",
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    @Operation(
        summary = "Get the newest active Protected Issuance Authorization Trust Statements (piaTS) for a given subject.",
        description = "Get the newest active Protected Issuance Authorization Trust Statements (piaTS) for a given subject, limited to maxStatementsPerGroup per vct and ordered by vct and descending iat."
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "Returns a list of encoded trust statements.",
                content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    examples = @ExampleObject(
                        name = "newestPiaTS",
                        summary = "The newest active piaTS per vct for one subject, with the default maxStatementsPerGroup=1",
                        value = """
                        [
                          "eyJ0eXAiOiJzd2l5dS1wcm90ZWN0ZWQtaXNzdWFuY2UtYXV0aG9yaXphdGlvbi10cnVzdC1zdGF0ZW1lbnQrand0IiwiYWxnIjoiRVMyNTYiLCJraWQiOiJkaWQ6ZXhhbXBsZTppc3N1ZXIja2V5LTEifQ.eyJpc3MiOiJkaWQ6ZXhhbXBsZTppc3N1ZXIiLCJzdWIiOiJkaWQ6ZXhhbXBsZTpzdWJqZWN0IiwiaWF0IjoxNzMxMDAwMDAwLCJuYmYiOjE3MzEwMDAwMDAsImV4cCI6MTc2MjUzNjAwMCwianRpIjoiMWYyYjZjMWUtNmYwYS00YjhlLTlmMGUtMWEyYjNjNGQ1ZTZmIiwic3RhdHVzX2xpc3QiOnsiaWR4Ijo0MiwidXJpIjoiaHR0cHM6Ly9zdGF0dXMuZXhhbXBsZS5zd2l5dS5hZG1pbi5jaC9hcGkvdjEvc3RhdHVzbGlzdC8xIn0sImNhbl9pc3N1ZSI6eyJ2Y3QiOiJ1cm46dmN0OmV4YW1wbGUiLCJyZWFzb24jZW4iOiJBdXRob3JpemVkIHRvIGlzc3VlIHRoaXMgY3JlZGVudGlhbCIsInZjdF9uYW1lI2VuIjoiRXhhbXBsZSBjcmVkZW50aWFsIn19.MEUCIQDx1y2z3A4b5C6d7E8f9G0h1I2j3K4l5M6n7O8p9Q0r1S2t3U4v5W6x7Y8z9A0b1C2d3E4f5G6h7I8j9K",
                          "eyJ0eXAiOiJzd2l5dS1wcm90ZWN0ZWQtaXNzdWFuY2UtYXV0aG9yaXphdGlvbi10cnVzdC1zdGF0ZW1lbnQrand0IiwiYWxnIjoiRVMyNTYiLCJraWQiOiJkaWQ6ZXhhbXBsZTppc3N1ZXIja2V5LTEifQ.eyJpc3MiOiJkaWQ6ZXhhbXBsZTppc3N1ZXIiLCJzdWIiOiJkaWQ6ZXhhbXBsZTpzdWJqZWN0IiwiaWF0IjoxNzMxMDAzNjAwLCJuYmYiOjE3MzEwMDM2MDAsImV4cCI6MTc2MjUzOTYwMCwianRpIjoiOWM4ZDdlNmYtNWE0Yi0zYzJkLTFlMGYtOWE4YjdjNmQ1ZTRmIiwic3RhdHVzX2xpc3QiOnsiaWR4Ijo0MywidXJpIjoiaHR0cHM6Ly9zdGF0dXMuZXhhbXBsZS5zd2l5dS5hZG1pbi5jaC9hcGkvdjEvc3RhdHVzbGlzdC8xIn0sImNhbl9pc3N1ZSI6eyJ2Y3QiOiJodHRwOi8vZXhhbXBsZS52Y3QubG9jYWwiLCJyZWFzb24jZW4iOiJBdXRob3JpemVkIHRvIGlzc3VlIHRoaXMgbG9jYWwgY3JlZGVudGlhbCIsInZjdF9uYW1lI2VuIjoiTG9jYWwgZXhhbXBsZSBjcmVkZW50aWFsIn19.MEUCIQDx1y2z3A4b5C6d7E8f9G0h1I2j3K4l5M6n7O8p9Q0r1S2t3U4v5W6x7Y8z9A0b1C2d3E4f5G6h7I8j9K"
                        ]
                        """
                    )
                ),
                useReturnTypeSchema = true
            ),
        }
    )
    public List<String> getNewestPiaTS(
        @RequestParam(name = "sub") String sub,
        @RequestParam(name = "maxStatementsPerGroup", defaultValue = "1") @Min(1) @Max(5) Integer maxStatementsPerGroup
    ) {
        return this.statementService.getNewestProtectedIssuanceAuthorizationTrustStatements(sub, maxStatementsPerGroup);
    }

    @Timed
    @GetMapping(value = "protected-issuance-trust-list-statement/{jti}")
    @Operation(
        summary = "IF-007.015 - Get the Protected Issuance Trust List Statement (piTLS) for a given identifier.",
        description = "Get the Protected Issuance Trust List Statement (piTLS) for a given identifier."
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "Returns an encoded trust statement.",
                useReturnTypeSchema = true
            ),
        }
    )
    public String getPiTLS(
        @PathVariable(name = "jti") UUID jti // swagger is handling the path encoding
    ) {
        return this.statementService.getProtectedIssuanceTrustListStatementForJti(jti);
    }

    @Timed
    @GetMapping(value = "protected-issuance-trust-list-statement/")
    @Operation(
        summary = "IF-007.016 - List the Protected Issuance Trust List Statement (piTLS).",
        description = "List the Protected Issuance Trust List Statement (piTLS)."
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "Returns a list of encoded trust statements",
                useReturnTypeSchema = true
            ),
        }
    )
    @PageableAsQueryParam
    public PagedModel<String> listPiTLS(
        @RequestParam(name = "sub", required = false) String sub,
        @RequestParam(name = "filterActive", required = false, defaultValue = "true") Boolean filterActive,
        @SortDefault(sort = "iat", direction = Sort.Direction.DESC) @Parameter(hidden = true) final Pageable pageable
    ) {
        return new PagedModel<>(
            this.statementService.getProtectedIssuanceTrustListStatements(sub, filterActive, pageable)
        );
    }

    @Timed
    @GetMapping(value = "protected-issuance-trust-list")
    @Operation(
        summary = "IF-007.018 - Get the currently active Protected Issuance Trust List Statement (piTLS) for the ecosystem.",
        description = "Get the currently active Protected Issuance Trust List Statement (piTLS) for the ecosystem."
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "Returns an encoded trust statement.",
                useReturnTypeSchema = true
            ),
        }
    )
    public String getActivePiTLS() {
        return this.statementService.getActiveProtectedIssuanceTrustListStatement();
    }

    @Timed
    @GetMapping(value = "non-compliance-trust-list")
    @Operation(
        summary = "IF-007.017 - Get the currently active Non-Compliance Trust List Statement (ncTLS) for the ecosystem.",
        description = "Get the currently active Non-Compliance Trust List Statement (ncTLS) for the ecosystem."
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "Returns an encoded trust statement.",
                useReturnTypeSchema = true
            ),
        }
    )
    public String getActiveNcTLS() {
        return this.statementService.getActiveNonComplianceTrustListStatement();
    }
}
