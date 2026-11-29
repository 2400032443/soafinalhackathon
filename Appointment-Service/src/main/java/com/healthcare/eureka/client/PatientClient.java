
package com.healthcare.eureka.client;

import java.util.Map;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class PatientClient {

    private final RestClient restClient;

    public PatientClient(@LoadBalanced RestClient.Builder builder) {
        this.restClient = builder
                .baseUrl("http://PATIENT-SERVICE")
                .build();
    }

    public Map getPatientById(Long patientId) {
        return restClient.get()
                .uri("/patients/{id}", patientId)
                .retrieve()
                .body(Map.class);
    }
}
