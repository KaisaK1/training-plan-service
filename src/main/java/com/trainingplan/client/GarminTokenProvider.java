package com.trainingplan.client;

import java.time.Duration;
import java.time.Instant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class GarminTokenProvider {

  private final RestClient tokenClient;
  private final String apiKey;

  private String token;
  private Instant fetchedAt = Instant.EPOCH;

  public GarminTokenProvider(
      @Value("${garmin.base-url}") String baseUrl, @Value("${garmin.api-key}") String apiKey) {
    this.tokenClient = RestClient.create(baseUrl);
    this.apiKey = apiKey;
  }

  public synchronized String getToken() {
    if (token == null || fetchedAt.plus(Duration.ofHours(23)).isBefore(Instant.now())) {
      token =
          tokenClient
              .post()
              .uri("/personalapitoken-service/personal-api/personal-api-key/token")
              .header("Authorization", "ApiKey " + apiKey)
              .retrieve()
              .body(String.class);

      fetchedAt = Instant.now();
    }
    return token;
  }
}
