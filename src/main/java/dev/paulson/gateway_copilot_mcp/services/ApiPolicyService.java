package dev.paulson.gateway_copilot_mcp.services;

import dev.paulson.gateway_copilot_mcp.model.ApiDefinition;
import dev.paulson.gateway_copilot_mcp.model.ApiPolicy;
import dev.paulson.gateway_copilot_mcp.model.ApiPolicyView;
import dev.paulson.gateway_copilot_mcp.repository.ApiRepository;
import dev.paulson.gateway_copilot_mcp.repository.PolicyRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class ApiPolicyService {

    private final ApiRepository apiRepository;

    private final PolicyRepository policyRepository;

    public ApiPolicyService(ApiRepository apiRepository, PolicyRepository policyRepository) {
        this.apiRepository = apiRepository;
        this.policyRepository = policyRepository;
    }


    public ApiPolicyView getApiById(String apiId) {

        Optional<ApiDefinition> api = apiRepository.findByApiId(apiId);


        Optional<ApiPolicy> policies = policyRepository.findByApiId(apiId);

        if(api.isEmpty() || policies.isEmpty()){
            throw new RuntimeException(String.format("No API found with id '%s'. Use list_apis to find valid ids.",  apiId));
        }

        return new ApiPolicyView(apiId, api.get().name(),api.get().status(),api.get().authType(),
                policies.get().requiredScopes(),policies.get().subscriptionRequired(),api.get().rateLimitPerMinute());
    }

}
