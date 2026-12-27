package dev.paulson.gateway_copilot_mcp.tools;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.stereotype.Component;

@Component
public class HealthTools {
    private static final Logger log = LoggerFactory.getLogger(HealthTools.class);

    @McpTool(description = "Check that the gateway copilot server is running")
    public String ping() {
        log.info("ping called");
        return "gateway-copilot is up";
    }
}