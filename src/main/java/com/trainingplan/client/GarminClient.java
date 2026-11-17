package com.trainingplan.client;

import com.trainingplan.client.dto.GarminActivityResponse;
import com.trainingplan.client.dto.GarminHrvResponse;
import com.trainingplan.client.dto.GarminWellnessResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.util.List;

@Component
public class GarminClient {

    private static final String ACTIVITIES_URI = "/activitylist-service/activities/search/activities";
    private static final String WELLNESS_URI = "/usersummary-service/usersummary/daily";
    private static final String HRV_URI = "/hrv-service/hrv/{calendarDate}";

    private final RestClient restClient;
    private final GarminTokenProvider tokens;

    public GarminClient(@Value("${garmin.base-url}") String baseUrl, GarminTokenProvider tokens) {
        this.tokens = tokens;
        this.restClient =
                RestClient.builder().baseUrl(baseUrl).defaultHeader("Accept", "application/json").build();
    }

    public List<GarminActivityResponse> getActivities(LocalDate startDate, LocalDate endDate) {
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new IllegalArgumentException(
                    "Start date must not be after end date"
            );
        }

        return restClient
                .get()
                .uri(uriBuilder -> {
                    uriBuilder.path(ACTIVITIES_URI);

                    if (startDate != null) {
                        uriBuilder.queryParam("startDate", startDate);
                    }

                    if (endDate != null) {
                        uriBuilder.queryParam("endDate", endDate);
                    }

                    return uriBuilder.build();
                })
                .header("Authorization", "Bearer " + tokens.getToken())
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    public GarminWellnessResponse getWellnessData(LocalDate date) {
        return restClient
                .get()
                .uri(uriBuilder -> uriBuilder.path(WELLNESS_URI)
                        .queryParam("calendarDate", date).build())
                .header("Authorization", "Bearer " + tokens.getToken())
                .retrieve()
                .body(GarminWellnessResponse.class);
    }

    public GarminHrvResponse getHrvData(LocalDate date) {
        return restClient
                .get()
                .uri(HRV_URI, date)
                .header("Authorization", "Bearer " + tokens.getToken())
                .retrieve()
                .body(GarminHrvResponse.class);
    }
}

