package dev.paulson.gateway_copilot_mcp.model;

import dev.paulson.gateway_copilot_mcp.enums.TokenState;

import java.util.List;

public record Request (

     String requestId,
     String apiId,
     String clientId,
     int status,
     TokenState tokenState,
     List<String> tokenScopes,
     boolean subscriptionKeyPresent,
     int requestsInLastMinute

){}
