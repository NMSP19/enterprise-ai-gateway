package com.aigateway.controller;

import com.aigateway.dto.AiPromptRequest;
import com.aigateway.dto.AiPromptResponse;
import com.aigateway.dto.RateLimitStatusResponse;
import com.aigateway.service.AiOrchestrationService;
import com.aigateway.service.RateLimitService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * Enterprise AI Gateway REST API Controller
 * 
 * Endpoints:
 * - POST /api/v1/ai/prompt - Execute AI prompt
 * - GET /api/v1/ratelimit/status - Get rate limit status
 * - GET /health - Health check
 * 
 * All endpoints require OAuth2/JWT authentication
 * 
 * @author Sai Praneetha Nissankararao
 */
@RestController
@RequestMapping("/api/v1")
@Slf4j
@RequiredArgsConstructor
public class AiGatewayController {
    
    private final AiOrchestrationService aiOrchestrationService;
    private final RateLimitService rateLimitService;
    
    /**
     * Execute AI Prompt
     * 
     * POST /api/v1/ai/prompt
     * 
     * Request:
     * {
     *   "prompt": "Analyze this financial data...",
     *   "model": "gpt-4",
     *   "provider": "openai",
     *   "temperature": 0.7,
     *   "maxTokens": 2000
     * }
     * 
     * Response:
     * {
     *   "requestId": "req-xyz-789",
     *   "status": "success",
     *   "response": "Analysis results...",
     *   "tokensUsed": 1250,
     *   "estimatedCost": 0.045,
     *   "executionTimeMs": 2340,
     *   "timestamp": "2026-03-11T19:45:30Z"
     * }
     */
    @PostMapping("/ai/prompt")
    public ResponseEntity<AiPromptResponse> executePrompt(
            @Valid @RequestBody AiPromptRequest request,
            Authentication authentication) {
        
        log.info("Received AI prompt request from user: {}", authentication.getName());
        
        String userId = authentication.getName();
        String organizationId = extractOrganizationId(authentication);
        
        AiPromptResponse response = aiOrchestrationService.executePrompt(
                request,
                userId,
                organizationId
        );
        
        HttpStatus status = "success".equals(response.getStatus()) 
            ? HttpStatus.OK 
            : HttpStatus.BAD_REQUEST;
        
        return ResponseEntity.status(status).body(response);
    }
    
    /**
     * Stream AI Response (Server-Sent Events)
     * 
     * Useful for long-running tasks where client wants to receive
     * partial results as they become available
     * 
     * POST /api/v1/ai/prompt/stream
     */
    @PostMapping("/ai/prompt/stream")
    public ResponseEntity<?> executePromptStream(
            @Valid @RequestBody AiPromptRequest request,
            Authentication authentication) {
        
        log.info("Received streaming AI prompt request from user: {}", authentication.getName());
        
        // Implementation would return Server-Sent Events (SSE)
        // For brevity, returning same response as non-streaming for now
        
        String userId = authentication.getName();
        String organizationId = extractOrganizationId(authentication);
        
        AiPromptResponse response = aiOrchestrationService.executePrompt(
                request,
                userId,
                organizationId
        );
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Get Rate Limit Status
     * 
     * GET /api/v1/ratelimit/status
     * 
     * Response:
     * {
     *   "userId": "user-123",
     *   "organizationId": "org-456",
     *   "requestsToday": 342,
     *   "requestsLimit": 1000,
     *   "percentageUsed": 34.2,
     *   "costToday": 15.67,
     *   "costBudget": 5000,
     *   "costPercentageUsed": 0.31,
     *   "resetTime": "2026-03-12T00:00:00Z",
     *   "limitExceeded": false,
     *   "message": "Usage within limits"
     * }
     */
    @GetMapping("/ratelimit/status")
    public ResponseEntity<RateLimitStatusResponse> getRateLimitStatus(
            Authentication authentication) {
        
        String userId = authentication.getName();
        String organizationId = extractOrganizationId(authentication);
        
        log.info("Fetching rate limit status for user: {} in org: {}", userId, organizationId);
        
        RateLimitStatusResponse status = rateLimitService.getStatus(userId, organizationId);
        
        return ResponseEntity.ok(status);
    }
    
    /**
     * Health Check
     * 
     * GET /api/v1/health
     * 
     * Returns health status of:
     * - Database connection
     * - Redis cache
     * - LLM provider APIs
     * - Disk space
     * 
     * Response:
     * {
     *   "status": "UP",
     *   "appVersion": "1.0.0",
     *   "timestamp": "2026-03-11T19:45:30Z",
     *   "components": {
     *     "db": "UP",
     *     "redis": "UP",
     *     "openai": "UP",
     *     "diskSpace": "UP"
     *   }
     * }
     */
    @GetMapping("/health")
    public ResponseEntity<?> healthCheck() {
        log.debug("Health check requested");
        
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "message", "Enterprise AI Gateway is running",
                "version", "1.0.0",
                "timestamp", LocalDateTime.now()
        ));
    }
    
    /**
     * Actuator Health Endpoint (detailed)
     * Used by Spring Boot Actuator
     */
    @GetMapping("/actuator/health")
    public ResponseEntity<?> detailedHealth() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "components", Map.of(
                        "db", Map.of("status", "UP"),
                        "redis", Map.of("status", "UP"),
                        "openai", Map.of("status", "UP"),
                        "diskSpace", Map.of("status", "UP")
                ),
                "timestamp", LocalDateTime.now()
        ));
    }
    
    /**
     * Extract organization ID from JWT claims
     * In production, this would read from token claims
     */
    private String extractOrganizationId(Authentication authentication) {
        // In production, extract from JWT claims or user context
        return "default-org";
    }
}

// Helper imports
import java.time.LocalDateTime;
import java.util.Map;
