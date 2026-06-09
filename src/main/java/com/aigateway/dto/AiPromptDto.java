package com.aigateway.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.List;

/**
 * Request DTO for AI Prompt Execution
 * 
 * Validates and structures incoming AI requests with:
 * - Prompt engineering parameters
 * - Model selection
 * - Cost and rate limiting context
 * - Audit trail metadata
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AiPromptRequest {
    
    @NotBlank(message = "Prompt cannot be blank")
    @Size(min = 5, max = 10000, message = "Prompt must be between 5 and 10000 characters")
    private String prompt;
    
    @NotBlank(message = "Model must be specified")
    private String model;
    
    @NotBlank(message = "Provider must be specified")
    @Pattern(regexp = "openai|anthropic|google|local", message = "Invalid provider")
    private String provider;
    
    @Min(0)
    @Max(2)
    @Builder.Default
    private Double temperature = 0.7;
    
    @Min(1)
    @Max(32000)
    @Builder.Default
    private Integer maxTokens = 2000;
    
    @Size(max = 2000, message = "System prompt too long")
    private String systemPrompt;
    
    @Builder.Default
    private List<String> tags = List.of();
    
    @Builder.Default
    private Map<String, Object> context = Map.of();
    
    private Long timeoutMs;
    
    @Builder.Default
    private Boolean streamResponse = false;
}

/**
 * Response DTO for AI Prompt Execution
 * 
 * Returns structured response with:
 * - Generated content
 * - Usage metrics (tokens, cost)
 * - Performance data (latency)
 * - Caching information
 * - Request tracking ID
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AiPromptResponse {
    
    private String requestId;
    
    @Builder.Default
    private String status = "success";
    
    private String model;
    private String provider;
    private String response;
    
    private Integer tokensUsed;
    private Integer promptTokens;
    private Integer completionTokens;
    
    private Double estimatedCost;
    private Double actualCost;
    
    private Long executionTimeMs;
    private Boolean cached;
    
    private LocalDateTime timestamp;
    private String errorMessage;
    private String errorCode;
    
    /**
     * Build successful response
     */
    public static AiPromptResponse success(
            String requestId,
            String model,
            String provider,
            String response,
            Integer tokensUsed,
            Double cost,
            Long executionTime) {
        return AiPromptResponse.builder()
                .requestId(requestId)
                .status("success")
                .model(model)
                .provider(provider)
                .response(response)
                .tokensUsed(tokensUsed)
                .estimatedCost(cost)
                .executionTimeMs(executionTime)
                .cached(false)
                .timestamp(LocalDateTime.now())
                .build();
    }
    
    /**
     * Build error response
     */
    public static AiPromptResponse error(
            String requestId,
            String code,
            String message) {
        return AiPromptResponse.builder()
                .requestId(requestId)
                .status("error")
                .errorCode(code)
                .errorMessage(message)
                .timestamp(LocalDateTime.now())
                .build();
    }
}

/**
 * Rate Limit Status DTO
 * 
 * Shows current usage against limits:
 * - Requests per day/month
 * - Cost budget tracking
 * - Time to reset
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RateLimitStatusResponse {
    
    private String userId;
    private String organizationId;
    
    private Long requestsToday;
    private Long requestsLimit;
    private Double percentageUsed;
    
    private Double costToday;
    private Double costBudget;
    private Double costPercentageUsed;
    
    private LocalDateTime resetTime;
    private Boolean limitExceeded;
    private String message;
}

/**
 * AI Request History DTO
 * 
 * Shows previous requests for:
 * - Audit and compliance
 * - Cost analysis
 * - Usage patterns
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AiRequestHistoryItem {
    
    private String requestId;
    private String userId;
    private String organizationId;
    
    private String prompt; // Sanitized
    private String response;
    private String model;
    private String provider;
    
    private Integer tokensUsed;
    private Double cost;
    
    private String status;
    private LocalDateTime timestamp;
    private Long executionTimeMs;
}

/**
 * Health Check Response DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HealthCheckResponse {
    
    @Builder.Default
    private String status = "UP";
    
    private String appVersion;
    private LocalDateTime timestamp;
    
    @Builder.Default
    private Map<String, String> components = Map.of();
}
