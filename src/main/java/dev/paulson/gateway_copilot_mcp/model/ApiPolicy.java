package dev.paulson.gateway_copilot_mcp.model;

import java.util.List;

public record ApiPolicy(
        String apiId,
        List<String> requiredScopes,
        boolean subscriptionRequired
) {}