package dev.paulson.gateway_copilot_mcp.services;

import dev.paulson.gateway_copilot_mcp.enums.AuthType;
import dev.paulson.gateway_copilot_mcp.enums.PolicyType;
import dev.paulson.gateway_copilot_mcp.enums.TokenState;
import dev.paulson.gateway_copilot_mcp.model.ApiPolicyView;
import dev.paulson.gateway_copilot_mcp.model.RejectionExplanation;
import dev.paulson.gateway_copilot_mcp.model.Request;
import dev.paulson.gateway_copilot_mcp.repository.PolicyRepository;
import dev.paulson.gateway_copilot_mcp.repository.RequestLogRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class RejectionService {

    private final RequestLogRepository requestLogRepository;
    private final ApiPolicyService policyService;

    public RejectionService(RequestLogRepository requestLogRepository, ApiPolicyService policyService) {
        this.requestLogRepository = requestLogRepository;
        this.policyService = policyService;
    }

    public RejectionExplanation explainRejection(String requestId) {
        Request request = requestLogRepository.findRequestById(requestId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No request found with id '" + requestId + "'. Check the id and try again."));
        ApiPolicyView policy = policyService.getApiById(request.apiId());
        return explain(request, policy);
    }

    private RejectionExplanation explain(Request request, ApiPolicyView policy){

        return switch (request.status()) {
            case 200 -> result(request, policy, PolicyType.NONE,
                    "The request succeeded, so nothing was rejected.", "Nothing to fix.");
            case 401 -> explain401(request, policy);
            case 403 -> explain403(request, policy);
            case 429 -> explain429(request, policy);
            default -> unknown(request, policy);
        };

    }
    private RejectionExplanation result(Request request, ApiPolicyView policy,
                                        PolicyType type, String reason, String howToFix) {
        return new RejectionExplanation(request.requestId(), policy.name(),
                request.status(), type, reason, howToFix);
    }

    private RejectionExplanation unknown(Request request, ApiPolicyView policy) {
        if (request.status() >= 500) {
            return result(request, policy, PolicyType.UNKNOWN,
                    "This is a server error, not a policy rejection.",
                    "Check the backend logs.");
        }
        return result(request, policy, PolicyType.UNKNOWN,
                "The log doesn't show which policy caused this " + request.status() + ".",
                "Check the gateway trace for this request.");
    }

    private RejectionExplanation explain401(Request request, ApiPolicyView policy) {
        if( policy.subscriptionRequired() && !request.subscriptionKeyPresent())
        { return result(request, policy, PolicyType.SUBSCRIPTION,
                "The subscription is missing. ",
                "Provide the required subscription to the new request.");}
        else if (policy.authType().equals(AuthType.OAUTH) && !request.tokenState().equals(TokenState.VALID)) {
            return result(request, policy, PolicyType.AUTHENTICATION,
                    "The token is " + request.tokenState().name().toLowerCase(Locale.ROOT) + ".",
                    "Invoke new request that has a valid token.");
        }
        else{
            return unknown(request, policy);
        }
    }

    private RejectionExplanation explain429(Request request, ApiPolicyView policy) {
        if( policy.rateLimitPerMinute() < request.requestsInLastMinute()){
            return result(request, policy, PolicyType.RATE_LIMIT,
                    "Rate limit exceeded: " + request.requestsInLastMinute()
                            + " requests in the last minute, limit is "
                            + policy.rateLimitPerMinute() + ".",
                    "Wait a minute, then retry with backoff.");
        }

        else{
            return unknown(request, policy);
        }
    }


    private RejectionExplanation explain403(Request request, ApiPolicyView policy) {
        List<String> missing = policy.requiredScopes().stream()
                .filter(scope -> !request.tokenScopes().contains(scope))
                .toList();

        if (missing.isEmpty()) {
            return unknown(request, policy);
        }
        return result(request, policy, PolicyType.SCOPE,
                "The token is missing: " + String.join(", ", missing),
                "Request a new token that includes the missing scopes.");
    }

}
