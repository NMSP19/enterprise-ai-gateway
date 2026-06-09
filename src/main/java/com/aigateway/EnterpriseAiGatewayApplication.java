package com.aigateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

/**
 * Enterprise AI Gateway - Spring Boot Application
 * 
 * A secure, production-grade intermediary between internal systems and external LLMs.
 * 
 * Key Features:
 * - AI Orchestration with multi-model support (OpenAI, Claude, Gemini)
 * - Virtual Threads for handling 10,000+ concurrent requests
 * - Rate limiting and cost control
 * - OAuth2/JWT security
 * - PII redaction and data sanitization
 * - Comprehensive audit logging
 * 
 * @author Sai Praneetha Nissankararao
 * @version 1.0.0
 */
@SpringBootApplication
@EnableCaching
@EnableAsync
@EnableMethodSecurity(
    prePostEnabled = true,
    securedEnabled = true,
    jsr250Enabled = true
)
public class EnterpriseAiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(EnterpriseAiGatewayApplication.class, args);
    }
}
