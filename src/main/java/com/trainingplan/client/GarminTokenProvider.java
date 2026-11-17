package com.trainingplan.client;

import tools.jackson.databind.json.JsonMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;

import java.time.Duration;
import java.time.Instant;

@Component
public class GarminTokenProvider {

    private final RestClient tokenClient;
    private final String apiKey;
    private final JsonMapper mapper = JsonMapper.builder().build();

    private String token;
    private Instant fetchedAt = Instant.EPOCH;

    public GarminTokenProvider(@Value("${garmin.base-url}") String baseUrl,
                               @Value("${garmin.api-key}") String apiKey) {
        this.tokenClient = RestClient.create(baseUrl);
        this.apiKey = apiKey;
    }

    public synchronized String getToken() {
        if (token == null || fetchedAt.plus(Duration.ofHours(23)).isBefore(Instant.now())) {
            String body = tokenClient.post()
                    .uri("/personalapitoken-service/personal-api/personal-api-key/token")
                    .header("Authorization", "ApiKey " + apiKey)
                    .retrieve()
                    .body(String.class);

            token = extractToken(body);
            fetchedAt = Instant.now();
        }
        return token;
    }

    private String extractToken(String body) {
        if (body == null || body.isBlank()) {
            throw new IllegalStateException("Garmin returned an empty token response");
        }

        String trimmed = body.trim();

        if (trimmed.startsWith("{")) {
            try {
                JsonNode node = mapper.readTree(trimmed);
                JsonNode accessToken = node.get("access_token");

                if (accessToken == null || accessToken.isNull()) {
                    throw new IllegalStateException("Garmin response does not contain access_token");
                }

                return accessToken.asString();
            } catch (Exception ex) {
                throw new IllegalStateException("Could not parse Garmin token response", ex);
            }
        }

        return trimmed;
    }
}