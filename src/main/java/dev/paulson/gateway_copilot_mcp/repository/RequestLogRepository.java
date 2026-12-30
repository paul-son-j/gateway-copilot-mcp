package dev.paulson.gateway_copilot_mcp.repository;

import dev.paulson.gateway_copilot_mcp.model.Request;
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
public class RequestLogRepository {

    private Map<String, Request> requests;

    private final ObjectMapper objectMapper;

    public RequestLogRepository(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @PostConstruct
    public void init() {
        try (InputStream inputStream = new ClassPathResource("data/requests.json").getInputStream()) {
            List<Request> rows = objectMapper.readValue(inputStream, new TypeReference<List<Request>>() {});
            this.requests = rows.stream()
                    .collect(Collectors.toUnmodifiableMap(Request::requestId, Function.identity()));
        } catch (IOException | JacksonException e) {
            throw new IllegalStateException("Failed to load data/requests.json", e);
        }
    }

    public Optional<Request> findRequestById(String reqId){
        return Optional.ofNullable(requests.get(reqId));
    }
}
