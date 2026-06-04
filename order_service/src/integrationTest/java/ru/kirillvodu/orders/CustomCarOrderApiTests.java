package ru.kirillvodu.orders;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.kirillvodu.orders.application.contracts.DTO.order_action.OrderClientActionDTO;
import ru.kirillvodu.orders.application.contracts.DTO.order_action.OrderManagerActionDTO;
import ru.kirillvodu.orders.domain.orders.custom_car.CustomCarOrderStateValue;
import ru.kirillvodu.orders.infrastructure.persistence.entities.BasicConfigurationEntity;
import ru.kirillvodu.orders.infrastructure.persistence.entities.ClientEntity;
import ru.kirillvodu.orders.infrastructure.persistence.entities.CustomCarOrderEntity;
import ru.kirillvodu.orders.infrastructure.persistence.entities.DealershipManagerEntity;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CustomCarOrderApiTests extends IntegrationTestBase {

    private static final UUID CLIENT_KEYCLOAK_ID = UUID.randomUUID();
    private static final UUID MANAGER_KEYCLOAK_ID = UUID.randomUUID();

    private ClientEntity client;
    private DealershipManagerEntity manager;
    private BasicConfigurationEntity basicConfig;
    private EquipmentBundle equipment;

    @BeforeEach
    void setUpData() {
        client = createClient(CLIENT_KEYCLOAK_ID);
        manager = createManager(MANAGER_KEYCLOAK_ID);
        equipment = createEquipment();
        basicConfig = createBasicConfiguration(equipment);

        when(orderAuthenticator.customCarOrderBelongsToClient(any())).thenReturn(true);
    }

    @Test
    void fullWorkflow_placedToCompleted() throws Exception {
        when(currentUserProvider.getCurrentUserAuthentificationId()).thenReturn(CLIENT_KEYCLOAK_ID);

        mockMvc.perform(post("/api/client/custom-car-orders/with-configuration")
                        .param("basicConfigurationId", basicConfig.getId().toString()))
                .andExpect(status().isOk());

        String placeResponse = mockMvc.perform(post("/api/client/custom-car-orders/place")
                        .contentType(APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.state").value("PLACED"))
                .andReturn().getResponse().getContentAsString();

        UUID orderId = UUID.fromString(objectMapper.readTree(placeResponse).get("id").asText());

        CustomCarOrderEntity customOrder = customCarOrderRepository.findById(orderId).orElseThrow();
        customOrder.setState(CustomCarOrderStateValue.APPROVED);
        customCarOrderRepository.save(customOrder);

        mockMvc.perform(get("/api/manager/custom-car-orders/{id}", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.state").value("APPROVED"));

        when(currentUserProvider.getCurrentUserAuthentificationId()).thenReturn(MANAGER_KEYCLOAK_ID);
        String managerAction = objectMapper.writeValueAsString(new OrderManagerActionDTO(orderId));

        mockMvc.perform(post("/api/manager/custom-car-orders/request-payment")
                        .contentType(APPLICATION_JSON)
                        .content(managerAction))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.state").value("WAITING_FOR_PAYMENT"));

        when(currentUserProvider.getCurrentUserAuthentificationId()).thenReturn(CLIENT_KEYCLOAK_ID);
        String clientAction = objectMapper.writeValueAsString(new OrderClientActionDTO(orderId));

        mockMvc.perform(post("/api/client/custom-car-orders/pay")
                        .contentType(APPLICATION_JSON)
                        .content(clientAction))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.state").value("PAID"));

        customOrder = customCarOrderRepository.findById(orderId).orElseThrow();
        customOrder.setState(CustomCarOrderStateValue.READY_FOR_ISSUING);
        customCarOrderRepository.save(customOrder);

        mockMvc.perform(get("/api/manager/custom-car-orders/{id}", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.state").value("READY_FOR_ISSUING"));

        when(currentUserProvider.getCurrentUserAuthentificationId()).thenReturn(MANAGER_KEYCLOAK_ID);
        mockMvc.perform(post("/api/manager/custom-car-orders/complete")
                        .contentType(APPLICATION_JSON)
                        .content(managerAction))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.state").value("COMPLETED"));

        mockMvc.perform(get("/api/manager/custom-car-orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(orderId.toString()))
                .andExpect(jsonPath("$[0].state").value("COMPLETED"));
    }

    @Test
    void placeCustomCarOrder_returns200_andOrderIsInPlacedState() throws Exception {
        when(currentUserProvider.getCurrentUserAuthentificationId()).thenReturn(CLIENT_KEYCLOAK_ID);

        mockMvc.perform(post("/api/client/custom-car-orders/with-configuration")
                        .param("basicConfigurationId", basicConfig.getId().toString()))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/client/custom-car-orders/place")
                        .contentType(APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.state").value("PLACED"));
    }

    @Test
    void cancelCustomCarOrderByManager_returns200_whenOrderIsInPlacedState() throws Exception {
        when(currentUserProvider.getCurrentUserAuthentificationId()).thenReturn(CLIENT_KEYCLOAK_ID);

        mockMvc.perform(post("/api/client/custom-car-orders/with-configuration")
                        .param("basicConfigurationId", basicConfig.getId().toString()))
                .andExpect(status().isOk());

        String placeResponse = mockMvc.perform(post("/api/client/custom-car-orders/place")
                        .contentType(APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        UUID orderId = UUID.fromString(objectMapper.readTree(placeResponse).get("id").asText());

        when(currentUserProvider.getCurrentUserAuthentificationId()).thenReturn(MANAGER_KEYCLOAK_ID);
        String managerAction = objectMapper.writeValueAsString(new OrderManagerActionDTO(orderId));

        mockMvc.perform(post("/api/manager/custom-car-orders/cancel")
                        .contentType(APPLICATION_JSON)
                        .content(managerAction))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.state").value("CANCELLED"));
    }
}
