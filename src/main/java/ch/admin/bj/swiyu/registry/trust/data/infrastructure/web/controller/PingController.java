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
@Tag(name = "Ping Controller", description = "Check the availability of the service")
public class PingController {

    @GetMapping("/ping")
    @Operation(summary = "IF-007.019 - Check the availability of the service")
    @ApiResponse(responseCode = "200", description = "Service is available")
    public ResponseEntity<Void> ping() {
        return ResponseEntity.ok().build();
    }
}
