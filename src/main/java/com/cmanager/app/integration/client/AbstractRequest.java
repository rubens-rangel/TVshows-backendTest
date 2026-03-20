package com.cmanager.app.integration.client;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpMethod;

@Service
public class AbstractRequest<T> {

    private final RestTemplate restTemplate;

    public AbstractRequest(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public T getShow(String url, ParameterizedTypeReference<T> typeReference) {
        try {
            return restTemplate
                    .exchange(url, HttpMethod.GET, null, typeReference)
                    .getBody();
        } catch (HttpClientErrorException.NotFound ex) {
            // TVMaze returns 404 when a show can't be found by query
            throw new EntityNotFoundException("Show not found");
        }
    }
}
