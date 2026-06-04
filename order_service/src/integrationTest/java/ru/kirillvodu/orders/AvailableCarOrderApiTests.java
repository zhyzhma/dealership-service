package ru.kirillvodu.orders;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.kirillvodu.orders.application.contracts.DTO.order_action.OrderClientActionDTO;
import ru.kirillvodu.orders.application.contracts.DTO.order_action.OrderManagerActionDTO;
import ru.kirillvodu.orders.application.contracts.DTO.place.AvailableCarOrderPlaceDTO;
import ru.kirillvodu.orders.domain.orders.available_car.AvailableCarOrderStateValue;
import ru.kirillvodu.orders.infrastructure.persistence.entities.AvailableCarOrderEntity;
import ru.kirillvodu.orders.infrastructure.persistence.entities.ClientEntity;
import ru.kirillvodu.orders.infrastructure.persistence.entities.DealershipManagerEntity;
import ru.kirillvodu.orders.infrastructure.storage.DTO.StorageCarDTO;

import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AvailableCarOrderApiTests extends IntegrationTestBase {

    private static final UUID CLIENT_KEYCLOAK_ID = UUID.randomUUID();
    private static final UUID MANAGER_KEYCLOAK_ID = UUID.randomUUID();
    private static final UUID CAR_ID = UUID.randomUUID();

    private ClientEntity client;
    private DealershipManagerEntity manager;
    private StorageCarDTO carDto;

    @BeforeEach
    void setUpData() {
        client = createClient(CLIENT_KEYCLOAK_ID);
        manager = createManager(MANAGER_KEYCLOAK_ID);
        carDto = createEquipmentAndBuildCarDto(CAR_ID);

        when(storageServiceClient.getCarById(CAR_ID)).thenReturn(Optional.of(carDto));
        when(storageServiceClient.getCarsByIds(any())).thenReturn(java.util.List.of(carDto));

        when(orderAuthenticator.availableCarOrderBelongsToClient(any())).thenReturn(true);
    }

    @Test
    void fullWorkflow_placedToCompleted() throws Exception {
        when(currentUserProvider.getCurrentUserAuthentificationId()).thenReturn(CLIENT_KEYCLOAK_ID);
        String body = objectMapper.writeValueAsString(new AvailableCarOrderPlaceDTO(CAR_ID));

        String placeResponse = mockMvc.perform(post("/api/client/available-car-orders/place")
                        .contentType(APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.state").value("PLACED"))
                .andReturn().getResponse().getContentAsString();

        UUID orderId = UUID.fromString(objectMapper.readTree(placeResponse).get("id").asText());

        when(currentUserProvider.getCurrentUserAuthentificationId()).thenReturn(MANAGER_KEYCLOAK_ID);
        String managerAction = objectMapper.writeValueAsString(new OrderManagerActionDTO(orderId));

        mockMvc.perform(post("/api/manager/available-car-orders/approve")
                        .contentType(APPLICATION_JSON)
                        .content(managerAction))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.state").value("APPROVED"));

        mockMvc.perform(post("/api/manager/available-car-orders/request-payment")
                        .contentType(APPLICATION_JSON)
                        .content(managerAction))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.state").value("WAITING_FOR_PAYMENT"));

        when(currentUserProvider.getCurrentUserAuthentificationId()).thenReturn(CLIENT_KEYCLOAK_ID);
        String clientAction = objectMapper.writeValueAsString(new OrderClientActionDTO(orderId));

        mockMvc.perform(post("/api/client/available-car-orders/pay")
                        .contentType(APPLICATION_JSON)
                        .content(clientAction))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.state").value("PAID"));

        AvailableCarOrderEntity order = availableCarOrderRepository.findById(orderId).orElseThrow();
        order.setState(AvailableCarOrderStateValue.READY_FOR_ISSUING);
        availableCarOrderRepository.save(order);

        mockMvc.perform(get("/api/manager/available-car-orders/{id}", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.state").value("READY_FOR_ISSUING"));

        when(currentUserProvider.getCurrentUserAuthentificationId()).thenReturn(MANAGER_KEYCLOAK_ID);
        mockMvc.perform(post("/api/manager/available-car-orders/complete")
                        .contentType(APPLICATION_JSON)
                        .content(managerAction))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.state").value("COMPLETED"));

        mockMvc.perform(get("/api/manager/available-car-orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(orderId.toString()))
                .andExpect(jsonPath("$[0].state").value("COMPLETED"));
    }

    @Test
    void placeAvailableCarOrder_returns200_andOrderIsInPlacedState() throws Exception {
        when(currentUserProvider.getCurrentUserAuthentificationId()).thenReturn(CLIENT_KEYCLOAK_ID);
        String body = objectMapper.writeValueAsString(new AvailableCarOrderPlaceDTO(CAR_ID));

        mockMvc.perform(post("/api/client/available-car-orders/place")
                        .contentType(APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.state").value("PLACED"));
    }

    @Test
    void placeAvailableCarOrder_returns404_whenCarNotFound() throws Exception {
        when(currentUserProvider.getCurrentUserAuthentificationId()).thenReturn(CLIENT_KEYCLOAK_ID);
        UUID unknownCarId = UUID.randomUUID();
        when(storageServiceClient.getCarById(unknownCarId)).thenReturn(Optional.empty());

        String body = objectMapper.writeValueAsString(new AvailableCarOrderPlaceDTO(unknownCarId));

        mockMvc.perform(post("/api/client/available-car-orders/place")
                        .contentType(APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNotFound());
    }

    @Test
    void approveAvailableCarOrder_returns200_andOrderIsApproved() throws Exception {
        when(currentUserProvider.getCurrentUserAuthentificationId()).thenReturn(MANAGER_KEYCLOAK_ID);
        AvailableCarOrderEntity order = createAvailableCarOrder(
                client, manager, CAR_ID, AvailableCarOrderStateValue.PLACED);

        String body = objectMapper.writeValueAsString(new OrderManagerActionDTO(order.getId()));

        mockMvc.perform(post("/api/manager/available-car-orders/approve")
                        .contentType(APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.state").value("APPROVED"));
    }

    @Test
    void approveAvailableCarOrder_returns404_whenOrderNotFound() throws Exception {
        when(currentUserProvider.getCurrentUserAuthentificationId()).thenReturn(MANAGER_KEYCLOAK_ID);
        String body = objectMapper.writeValueAsString(new OrderManagerActionDTO(UUID.randomUUID()));

        mockMvc.perform(post("/api/manager/available-car-orders/approve")
                        .contentType(APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNotFound());
    }

    @Test
    void requestPaymentAvailableCarOrder_returns200_andOrderIsWaitingForPayment() throws Exception {
        when(currentUserProvider.getCurrentUserAuthentificationId()).thenReturn(MANAGER_KEYCLOAK_ID);
        AvailableCarOrderEntity order = createAvailableCarOrder(
                client, manager, CAR_ID, AvailableCarOrderStateValue.APPROVED);

        String body = objectMapper.writeValueAsString(new OrderManagerActionDTO(order.getId()));

        mockMvc.perform(post("/api/manager/available-car-orders/request-payment")
                        .contentType(APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.state").value("WAITING_FOR_PAYMENT"));
    }
}
