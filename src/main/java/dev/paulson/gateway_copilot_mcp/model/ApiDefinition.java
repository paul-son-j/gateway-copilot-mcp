package dev.paulson.gateway_copilot_mcp.model;

import dev.paulson.gateway_copilot_mcp.enums.AuthType;
import dev.paulson.gateway_copilot_mcp.enums.Status;


public record ApiDefinition(String id, String name, String team, String basePath,
                            String version, AuthType authType, int rateLimitPerMinute,
                            Status status) {
}
