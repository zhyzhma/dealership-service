package ru.kirillvodu.orders;

import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ClientApiCrudTests extends IntegrationTestBase {

    @Test
    void clientCrud_createGetUpdateDelete() throws Exception {
        String createBody = objectMapper.writeValueAsString(Map.of(
                "authId", UUID.randomUUID(),
                "balance", "150000.00"
        ));

        String createResponse = mockMvc.perform(post("/api/system_admin/clients")
                        .contentType(APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.balance").value(150000.00))
                .andReturn().getResponse().getContentAsString();

        String clientId = objectMapper.readTree(createResponse).get("id").asText();

        mockMvc.perform(get("/api/system_admin/clients/{id}", clientId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(clientId));

        mockMvc.perform(get("/api/system_admin/clients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(clientId));

        String updateBody = objectMapper.writeValueAsString(Map.of(
                "id", clientId,
                "balance", "210000.00"
        ));

        mockMvc.perform(put("/api/system_admin/clients")
                        .contentType(APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(clientId))
                .andExpect(jsonPath("$.balance").value(210000.00));

        mockMvc.perform(delete("/api/system_admin/clients/{id}", clientId))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/system_admin/clients/{id}", clientId))
                .andExpect(status().isNotFound());
    }

    @Test
    void getClientById_returns404_whenNotFound() throws Exception {
        mockMvc.perform(get("/api/system_admin/clients/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }
}
