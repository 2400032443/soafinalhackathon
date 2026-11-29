
package com.healthcare.eureka.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class PatientControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void testGetAllPatients() throws Exception {
        mockMvc.perform(get("/patients"))
                .andExpect(status().isOk());
    }

    @Test
    void testCreatePatient() throws Exception {
        String patientJson = """
                {
                    "name": "IntegrationTest",
                    "age": 25,
                    "gender": "Male",
                    "phone": "9876501111",
                    "email": "integration@gmail.com"
                }
                """;

        mockMvc.perform(post("/patients")
                .contentType(MediaType.APPLICATION_JSON)
                .content(patientJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("IntegrationTest"))
                .andExpect(jsonPath("$.age").value(25));
    }

    @Test
    void testGetPatientById() throws Exception {
        String patientJson = """
                {
                    "name": "TestPatient",
                    "age": 26,
                    "gender": "Female",
                    "phone": "9876502222",
                    "email": "testpatient@gmail.com"
                }
                """;

        String response = mockMvc.perform(post("/patients")
                .contentType(MediaType.APPLICATION_JSON)
                .content(patientJson))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long id = com.fasterxml.jackson.databind.json.JsonMapper
                .builder().build()
                .readTree(response).get("id").asLong();

        mockMvc.perform(get("/patients/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("TestPatient"));
    }

    @Test
    void testUpdatePatient() throws Exception {
        String patientJson = """
                {
                    "name": "UpdatedPatient",
                    "age": 30,
                    "gender": "Male",
                    "phone": "9876503333",
                    "email": "updated@gmail.com"
                }
                """;

        mockMvc.perform(put("/patients/3")
                .contentType(MediaType.APPLICATION_JSON)
                .content(patientJson))
                .andExpect(status().isOk());
    }

    @Test
    void testDeletePatient() throws Exception {
        mockMvc.perform(delete("/patients/999999"))
                .andExpect(status().isOk())
                .andExpect(content().string("Patient deleted successfully"));
    }
}
