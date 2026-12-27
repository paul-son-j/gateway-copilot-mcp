package dev.paulson.gateway_copilot_mcp;

import dev.paulson.gateway_copilot_mcp.model.ApiDefinition;
import dev.paulson.gateway_copilot_mcp.model.ApiPolicyView;
import dev.paulson.gateway_copilot_mcp.repository.ApiRepository;
import dev.paulson.gateway_copilot_mcp.repository.PolicyRepository;
import dev.paulson.gateway_copilot_mcp.services.ApiPolicyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

@ExtendWith(MockitoExtension.class)
public class PolicyServiceTest {

    private ApiRepository apiRepo;
    private PolicyRepository policyRepo;
    private ApiPolicyService apiPolicyService;


    @BeforeEach
    void setUp() {
        apiRepo = new ApiRepository(JsonMapper.builder().build());
        policyRepo = new PolicyRepository(JsonMapper.builder().build());
        apiRepo.init();
        policyRepo.init();
        apiPolicyService = new ApiPolicyService(apiRepo, policyRepo);

    }

    @Test
    void getApiByIdSuccess() {

        assertThat(apiPolicyService.getApiById("api-001"))
                .extracting(ApiPolicyView::name)
                .isNotNull();

    }

    @Test
    void getApiByIdFail() {

        // Act & Assert
        assertThatThrownBy(() -> apiPolicyService.getApiById("api-991"))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("No API found with id 'api-991'. Use list_apis to find valid ids.");

    }
}