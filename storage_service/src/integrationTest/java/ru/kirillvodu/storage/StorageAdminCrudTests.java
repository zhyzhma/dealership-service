package ru.kirillvodu.storage;

import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class StorageAdminCrudTests extends IntegrationTestBase {

    @Test
    void storageAdminCrud_createGetUpdateDelete() throws Exception {
        String createBody = objectMapper.writeValueAsString(Map.of(
                "authId", UUID.randomUUID()
        ));

        String createResponse = mockMvc.perform(post("/api/system_admin/storage-admins")
                        .contentType(APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andReturn().getResponse().getContentAsString();

        String adminId = objectMapper.readTree(createResponse).get("id").asText();

        mockMvc.perform(get("/api/system_admin/storage-admins/{id}", adminId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(adminId));

        mockMvc.perform(get("/api/system_admin/storage-admins"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(adminId));

        String updateBody = objectMapper.writeValueAsString(Map.of(
                "id", adminId
        ));

        mockMvc.perform(put("/api/system_admin/storage-admins")
                        .contentType(APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(adminId));

        mockMvc.perform(delete("/api/system_admin/storage-admins/{id}", adminId))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/system_admin/storage-admins/{id}", adminId))
                .andExpect(status().isNotFound());
    }

    @Test
    void getStorageAdminById_returns404_whenNotFound() throws Exception {
        mockMvc.perform(get("/api/system_admin/storage-admins/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }
}
