package com.kristina.ats.client;

import java.net.URI;
import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import com.kristina.ats.model.CallRequest;

@Component
public class TelephonyClient {
    private final RestTemplate restTemplate;
    private final String baseUrl;

    public TelephonyClient(RestTemplateBuilder builder, @Value("${telephony.base-url}") String baseUrl) {
        this.restTemplate = builder
                .setConnectTimeout(Duration.ofSeconds(2))
                .setReadTimeout(Duration.ofSeconds(5))
                .build();
        this.baseUrl = baseUrl;
    }

    public int startCall(CallRequest callRequest) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<CallRequest> request = new HttpEntity<>(callRequest, headers);

        try {
            return restTemplate
                    .postForEntity(baseUrl + "/api/calls", request, Void.class)
                    .getStatusCodeValue();
        } catch (HttpStatusCodeException e) {
            return e.getRawStatusCode();
        }
    }

    public int cancelCall(String phoneNumber) {
        URI uri = UriComponentsBuilder.fromHttpUrl(baseUrl)
                .pathSegment("api", "calls", "{phoneNumber}")
                .encode()
                .buildAndExpand(phoneNumber)
                .toUri();
        try {
            return restTemplate
                    .exchange(uri, HttpMethod.DELETE, HttpEntity.EMPTY, Void.class)
                    .getStatusCodeValue();
        } catch (HttpStatusCodeException e) {
            return e.getRawStatusCode();
        }
    }
}
