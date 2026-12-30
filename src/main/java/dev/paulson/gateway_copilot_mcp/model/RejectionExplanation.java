package dev.paulson.gateway_copilot_mcp.model;

import dev.paulson.gateway_copilot_mcp.enums.PolicyType;

public record RejectionExplanation(
        String requestId, String apiName, int status,
        PolicyType policy, String reason, String howToFix) {}
