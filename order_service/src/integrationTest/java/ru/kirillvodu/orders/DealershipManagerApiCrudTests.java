package ru.kirillvodu.orders;

import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class DealershipManagerApiCrudTests extends IntegrationTestBase {

    @Test
    void dealershipManagerCrud_createGetUpdateDelete() throws Exception {
        String createBody = objectMapper.writeValueAsString(Map.of(
                "authId", UUID.randomUUID()
        ));

        String createResponse = mockMvc.perform(post("/api/system_admin/dealership-managers")
                        .contentType(APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andReturn().getResponse().getContentAsString();

        String managerId = objectMapper.readTree(createResponse).get("id").asText();

        mockMvc.perform(get("/api/system_admin/dealership-managers/{id}", managerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(managerId));

        mockMvc.perform(get("/api/system_admin/dealership-managers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(managerId));

        String updateBody = objectMapper.writeValueAsString(Map.of(
                "id", managerId
        ));

        mockMvc.perform(put("/api/system_admin/dealership-managers")
                        .contentType(APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(managerId));

        mockMvc.perform(delete("/api/system_admin/dealership-managers/{id}", managerId))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/system_admin/dealership-managers/{id}", managerId))
                .andExpect(status().isNotFound());
    }

    @Test
    void getDealershipManagerById_returns404_whenNotFound() throws Exception {
        mockMvc.perform(get("/api/system_admin/dealership-managers/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }
}
