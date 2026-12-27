package dev.paulson.gateway_copilot_mcp;

import dev.paulson.gateway_copilot_mcp.model.ApiDefinition;
import dev.paulson.gateway_copilot_mcp.repository.ApiRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;


import static org.assertj.core.api.Assertions.assertThat;

class ApiRepositoryTest {
    private ApiRepository repo;

    @BeforeEach
    void setUp() {
        repo = new ApiRepository(JsonMapper.builder().build());
        repo.init();
    }

    @Test
    void findIgnoresCaseInName() {
        // Act & Assert
        assertThat(repo.find(null, "menu"))
                .extracting(ApiDefinition::name)
                .containsExactly("Menus API");
    }

    @Test
    void findByNameAuth(){
        assertThat(repo.find(null, "auth"))
                .extracting(ApiDefinition::team)
                .contains("commerce", "cloud");
    }

    @Test
    void findAll(){
        assertThat(repo.find(null, null))
                .hasSize(10);
    }

    @Test
    void findByTeam(){
        assertThat(repo.find("commerce", null))
                .hasSize(5);
    }

    @Test
    void findByTeamAndContainsName(){
        assertThat(repo.find("commerce", "Order"))
                .extracting(ApiDefinition::id)
                .containsExactly("api-001");
    }

    @Test
    void findById(){
        assertThat(repo.findByApiId("api-001"))
                .isNotEmpty();
    }

    @Test
    void findByUnknownTeam(){
        assertThat(repo.find("unknown", null))
                .isEmpty();
    }


}