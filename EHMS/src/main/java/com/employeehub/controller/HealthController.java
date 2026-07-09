package com.employeehub.controller;

import com.employeehub.dto.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/health")
public class HealthController {

    @GetMapping
    public ResponseEntity<ApiResponse<String>> checkHealth() {
        ApiResponse<String> response = ApiResponse.success("Application Running", "UP");
        return ResponseEntity.ok(response);
    }
}
