package dev.paulson.gateway_copilot_mcp.model;

import dev.paulson.gateway_copilot_mcp.enums.AuthType;
import dev.paulson.gateway_copilot_mcp.enums.Status;

import java.util.List;

public record ApiPolicyView(
        String apiId,
        String name,
        Status status,
        AuthType authType,
        List<String> requiredScopes,
        boolean subscriptionRequired,
        int rateLimitPerMinute
) {}