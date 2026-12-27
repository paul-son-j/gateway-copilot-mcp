package dev.paulson.gateway_copilot_mcp.repository;

import dev.paulson.gateway_copilot_mcp.model.ApiDefinition;
import jakarta.annotation.PostConstruct;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Stream;

@Component
public class ApiRepository {

    private final ObjectMapper objectMapper;
    List<ApiDefinition> apis = Collections.emptyList();

    public ApiRepository(ObjectMapper objectMapper){
        this.objectMapper = objectMapper;
    }

    @PostConstruct
    public void init(){

        try (InputStream inputStream = new ClassPathResource("data/apis.json").getInputStream()) {
            this.apis = objectMapper.readValue(inputStream, new TypeReference<List<ApiDefinition>>() {});
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load apis.json", e);
        }

    }

    public List<ApiDefinition> find(String team, String nameContains) {
        return apis.stream()
                .filter(a -> isBlank(team) || a.team().equalsIgnoreCase(team.trim()))
                .filter(a -> isBlank(nameContains)
                        || a.name().toLowerCase(Locale.ROOT)
                        .contains(nameContains.trim().toLowerCase(Locale.ROOT)))
                .toList();
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    public Optional<ApiDefinition> findByApiId(String apiId) {
        return apis.stream().filter(a -> a.id().equalsIgnoreCase(apiId)).findFirst();
    }
}
