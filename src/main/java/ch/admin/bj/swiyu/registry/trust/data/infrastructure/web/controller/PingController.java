/*
 * SPDX-FileCopyrightText: 2026 Swiss Confederation
 *
 * SPDX-License-Identifier: MIT
 */

package ch.admin.bj.swiyu.registry.trust.data.infrastructure.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
@Tag(name = "Ping Controller", description = "Answers with HTTP 200")
public class PingController {

    @GetMapping("/ping")
    @Operation(summary = "IF-007.019 - Answers with HTTP 200")
    @ApiResponse(responseCode = "200", description = "Success")
    public ResponseEntity<Void> ping() {
        return ResponseEntity.ok().build();
    }
}
