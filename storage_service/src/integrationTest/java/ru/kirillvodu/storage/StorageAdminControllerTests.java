package ru.kirillvodu.storage;

import org.junit.jupiter.api.Test;
import ru.kirillvodu.storage.domain.enums.AssemblyOrderStatus;
import ru.kirillvodu.storage.infrastructure.persistence.entities.AssemblyOrderEntity;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class StorageAdminControllerTests extends IntegrationTestBase {

    @Test
    void assembleOrder_returnsAssembled_whenOrderIsInCreatedState() throws Exception {
        // Arrange
        UUID orderId = UUID.randomUUID();
        AssemblyOrderEntity entity = createAssemblyOrder(orderId, "AVAILABLE", AssemblyOrderStatus.CREATED);

        // Act + Assert
        mockMvc.perform(put("/api/storage-admin/assembly-orders/{id}/assemble", entity.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ASSEMBLED"))
                .andExpect(jsonPath("$.orderId").value(orderId.toString()));

        verify(kafkaTemplate).send(any(), any());
    }

    @Test
    void assembleOrder_returns404_whenOrderNotFound() throws Exception {
        mockMvc.perform(put("/api/storage-admin/assembly-orders/{id}/assemble", UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }

    @Test
    void assembleOrder_returns400_whenOrderAlreadyAssembled() throws Exception {
        // Arrange
        UUID orderId = UUID.randomUUID();
        AssemblyOrderEntity entity = createAssemblyOrder(orderId, "AVAILABLE", AssemblyOrderStatus.ASSEMBLED);

        // Act + Assert
        mockMvc.perform(put("/api/storage-admin/assembly-orders/{id}/assemble", entity.getId()))
                .andExpect(status().isBadRequest());
    }
}
