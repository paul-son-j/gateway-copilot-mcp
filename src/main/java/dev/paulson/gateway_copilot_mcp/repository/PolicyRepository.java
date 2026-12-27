package dev.paulson.gateway_copilot_mcp.repository;

import dev.paulson.gateway_copilot_mcp.model.ApiPolicy;
import jakarta.annotation.PostConstruct;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Repository;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Repository
public class PolicyRepository {

    private Map<String, ApiPolicy> policies;

    private final ObjectMapper objectMapper;


    public PolicyRepository(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @PostConstruct
    public void init() {
        try (InputStream inputStream = new ClassPathResource("data/policies.json").getInputStream()) {
            List<ApiPolicy> rows = objectMapper.readValue(inputStream, new TypeReference<List<ApiPolicy>>() {});
            this.policies = rows.stream()
                    .collect(Collectors.toUnmodifiableMap(ApiPolicy::apiId, Function.identity()));
        } catch (IOException | JacksonException e) {
            throw new IllegalStateException("Failed to load data/policies.json", e);
        }
    }

    public Optional<ApiPolicy> findByApiId(String apiId) {
        return Optional.ofNullable(policies.get(apiId));
    }
}
