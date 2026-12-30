package dev.paulson.gateway_copilot_mcp.tools;

import dev.paulson.gateway_copilot_mcp.model.ApiDefinition;
import dev.paulson.gateway_copilot_mcp.model.ApiPolicyView;
import dev.paulson.gateway_copilot_mcp.model.RejectionExplanation;
import dev.paulson.gateway_copilot_mcp.repository.ApiRepository;
import dev.paulson.gateway_copilot_mcp.services.ApiPolicyService;
import dev.paulson.gateway_copilot_mcp.services.RejectionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.util.List;


@Component
public class ApiTools {
    private static final Logger log = LoggerFactory.getLogger(ApiTools.class);

    private final ApiRepository apiRepository;
    private final RejectionService rejectionService;
    private final ApiPolicyService apiPolicyService;

    public ApiTools(ApiRepository apiRepository, RejectionService rejectionService, ApiPolicyService apiPolicyService){
        this.apiRepository = apiRepository;
        this.rejectionService = rejectionService;
        this.apiPolicyService = apiPolicyService;
    }

    @McpTool(description = "Find apis by team and name contains, no param to list all apis")
    public List<ApiDefinition> list_apis(
            @McpToolParam(description = "Team name, e.g. commerce. Omit for all teams.", required = false) String team,
            @McpToolParam(description = "Part of the API name, e.g. order. Omit for all names.", required = false) String nameContains
    ){
        log.info("List apis by team");
        return apiRepository.find(team, nameContains);
    }

    @McpTool(description = "Get the access rules for one API: auth type, required scopes, subscription and rate limit. \"\n" +
            "        + \"Use when the user asks how to call an API or what it requires. \"\n" +
            "        + \"Needs an API id; use list_apis first if you only have a name.")
    public ApiPolicyView get_api_policies(String apiId){

        return apiPolicyService.getApiById(apiId);

    }

    @McpTool(description = "Explain why a gateway request failed: which policy blocked it, " +
            "the reason and how to fix it. Use when the user gives a request id or asks why a call got a" +
            " 401, 403 or 429.")
    public RejectionExplanation explain_rejection(String requestId){
        return rejectionService.explainRejection(requestId);
    }
}