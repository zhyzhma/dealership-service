package ru.kirillvodu.orders;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.kirillvodu.orders.application.contracts.DTO.place.TestDriveOrderPlaceDTO;
import ru.kirillvodu.orders.application.contracts.DTO.update.TestDriveOrderUpdateDTO;
import ru.kirillvodu.orders.infrastructure.persistence.entities.ClientEntity;
import ru.kirillvodu.orders.infrastructure.storage.DTO.StorageCarDTO;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class TestDriveOrderApiTests extends IntegrationTestBase {

    private static final UUID CLIENT_KEYCLOAK_ID = UUID.randomUUID();
    private static final UUID CAR_ID = UUID.randomUUID();

    private ClientEntity client;
    private StorageCarDTO carDto;

    @BeforeEach
    void setUpData() {
        client = createClient(CLIENT_KEYCLOAK_ID);
        carDto = createEquipmentAndBuildCarDto(CAR_ID);
        when(storageServiceClient.getCarById(CAR_ID)).thenReturn(Optional.of(carDto));
        when(storageServiceClient.getCarsByIds(any())).thenReturn(java.util.List.of(carDto));
    }

    @Test
    void fullWorkflow_placeGetUpdateDelete() throws Exception {
        when(currentUserProvider.getCurrentUserAuthentificationId()).thenReturn(CLIENT_KEYCLOAK_ID);

        Timestamp startTime = Timestamp.from(Instant.parse("2026-06-01T10:00:00Z"));
        String placeBody = objectMapper.writeValueAsString(new TestDriveOrderPlaceDTO(CAR_ID, startTime));

        String placeResponse = mockMvc.perform(post("/api/client/test-drive-orders/place")
                        .contentType(APPLICATION_JSON)
                        .content(placeBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.car").exists())
                .andReturn().getResponse().getContentAsString();

        UUID orderId = UUID.fromString(objectMapper.readTree(placeResponse).get("id").asText());

        mockMvc.perform(get("/api/system_admin/test-drive-orders/{id}", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(orderId.toString()));

        Timestamp updatedStartTime = Timestamp.from(Instant.parse("2026-06-02T14:00:00Z"));
        String updateBody = objectMapper.writeValueAsString(
                new TestDriveOrderUpdateDTO(orderId, client.getId(), CAR_ID, updatedStartTime));

        mockMvc.perform(put("/api/system_admin/test-drive-orders")
                        .contentType(APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(orderId.toString()));

        mockMvc.perform(get("/api/system_admin/test-drive-orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(orderId.toString()));

        mockMvc.perform(delete("/api/system_admin/test-drive-orders/{id}", orderId))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/system_admin/test-drive-orders/{id}", orderId))
                .andExpect(status().isNotFound());
    }

    @Test
    void placeTestDriveOrder_returns404_whenCarNotFound() throws Exception {
        when(currentUserProvider.getCurrentUserAuthentificationId()).thenReturn(CLIENT_KEYCLOAK_ID);
        UUID unknownCarId = UUID.randomUUID();
        when(storageServiceClient.getCarById(unknownCarId)).thenReturn(Optional.empty());

        Timestamp startTime = Timestamp.from(Instant.parse("2026-06-01T10:00:00Z"));
        String placeBody = objectMapper.writeValueAsString(new TestDriveOrderPlaceDTO(unknownCarId, startTime));

        mockMvc.perform(post("/api/client/test-drive-orders/place")
                        .contentType(APPLICATION_JSON)
                        .content(placeBody))
                .andExpect(status().isNotFound());
    }
}
