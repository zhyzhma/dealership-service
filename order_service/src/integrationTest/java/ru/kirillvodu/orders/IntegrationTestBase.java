package ru.kirillvodu.orders;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import ru.kirillvodu.orders.application.abstactions.security.CurrentUserProvider;
import ru.kirillvodu.orders.application.abstactions.security.IdentityProvider;
import ru.kirillvodu.orders.application.abstactions.security.UserSynchronizer;
import ru.kirillvodu.orders.infrastructure.storage.grpc.StorageServiceGrpcClient;
import ru.kirillvodu.orders.domain.car.enums.*;
import ru.kirillvodu.orders.infrastructure.kafka.KafkaOrderEventListener;
import ru.kirillvodu.orders.infrastructure.persistence.entities.*;
import ru.kirillvodu.orders.infrastructure.persistence.repositories.*;
import ru.kirillvodu.orders.infrastructure.storage.DTO.StorageCarDTO;
import ru.kirillvodu.orders.infrastructure.storage.clients.StorageServiceClient;
import ru.kirillvodu.orders.presentation.security.OrderAuthenticator;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@SpringBootTest(classes = App.class)
@AutoConfigureMockMvc
@WithMockUser(roles = {"CLIENT", "DEALERSHIP_MANAGER", "SYSTEM_ADMIN"})
public abstract class IntegrationTestBase {

    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("order_test")
            .withUsername("postgres")
            .withPassword("password");

    static {
        postgres.start();
    }

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.liquibase.enabled", () -> true);
        registry.add("spring.liquibase.change-log", () -> "classpath:changelog/db.changelog-master.xml");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "validate");
        registry.add("spring.kafka.bootstrap-servers", () -> "localhost:9999");
        registry.add("spring.autoconfigure.exclude",
                () -> "org.springframework.boot.autoconfigure.kafka.KafkaAutoConfiguration");
        registry.add("storage.client.base-url", () -> "http://localhost:9999");
        registry.add("keycloak.admin.server-url", () -> "http://localhost:9999");
        registry.add("grpc.server.port", () -> "-1");
        registry.add("grpc.client.storage-service.address", () -> "static://localhost:9999");
        registry.add("spring.liquibase.contexts", () -> "!seed");
    }

    @Autowired protected MockMvc mockMvc;
    @Autowired protected ObjectMapper objectMapper;

    @MockBean protected JwtDecoder jwtDecoder;
    @MockBean protected KafkaTemplate<String, String> kafkaTemplate;
    @MockBean protected StorageServiceClient storageServiceClient;
    @MockBean protected StorageServiceGrpcClient storageServiceGrpcClient;
    @MockBean protected CurrentUserProvider currentUserProvider;
    @MockBean protected UserSynchronizer userSynchronizer;
    @MockBean protected OrderAuthenticator orderAuthenticator;
    @MockBean protected IdentityProvider identityProvider;

    @Autowired protected KafkaOrderEventListener kafkaOrderEventListener;

    @Autowired protected AvailableCarOrderEntityRepository availableCarOrderRepository;
    @Autowired protected CustomCarOrderEntityRepository customCarOrderRepository;
    @Autowired protected TestDriveOrderEntityRepository testDriveOrderRepository;
    @Autowired protected ClientEntityRepository clientRepository;
    @Autowired protected DealershipManagerEntityRepository managerRepository;
    @Autowired protected SystemAdminEntityRepository systemAdminRepository;
    @Autowired protected CarModelEntityRepository carModelRepository;
    @Autowired protected BasicConfigurationEntityRepository basicConfigurationRepository;
    @Autowired protected EngineEntityRepository engineRepository;
    @Autowired protected BodyworkEntityRepository bodyworkRepository;
    @Autowired protected InteriorEntityRepository interiorRepository;
    @Autowired protected SteeringWheelEntityRepository steeringWheelRepository;
    @Autowired protected TransmissionEntityRepository transmissionRepository;
    @Autowired protected WheelsEntityRepository wheelsRepository;

    @BeforeEach
    void cleanDatabase() {
        testDriveOrderRepository.deleteAll();
        customCarOrderRepository.deleteAll();
        availableCarOrderRepository.deleteAll();
        basicConfigurationRepository.deleteAll();
        clientRepository.deleteAll();
        managerRepository.deleteAll();
        systemAdminRepository.deleteAll();
        engineRepository.deleteAll();
        bodyworkRepository.deleteAll();
        interiorRepository.deleteAll();
        steeringWheelRepository.deleteAll();
        transmissionRepository.deleteAll();
        wheelsRepository.deleteAll();
        carModelRepository.deleteAll();
    }

    protected ClientEntity createClient(UUID keycloakId) {
        ClientEntity entity = ClientEntity.builder()
                .keycloakId(keycloakId)
                .balance(BigDecimal.valueOf(1_000_000))
                .build();
        stamp(entity);
        return clientRepository.save(entity);
    }

    protected DealershipManagerEntity createManager(UUID keycloakId) {
        DealershipManagerEntity entity = DealershipManagerEntity.builder()
                .keycloakId(keycloakId)
                .build();
        stamp(entity);
        return managerRepository.save(entity);
    }

    protected record EquipmentBundle(
            UUID carModelId, UUID engineId, UUID bodyworkId,
            UUID interiorId, UUID steeringWheelId, UUID transmissionId, UUID wheelsId
    ) {}

    protected EquipmentBundle createEquipment() {
        CarModelEntity carModel = carModelRepository.save(
                stamped(CarModelEntity.builder().brand("TestBrand").model("TestModel").build()));

        EngineEntity engine = engineRepository.save(stamped(
                EngineEntity.builder()
                        .name("Test Engine").price(BigDecimal.valueOf(5000))
                        .fuelType(FuelType.PETROL).volume(2.0).power(150)
                        .compatibleModels(List.of(carModel)).build()));

        BodyworkEntity bodywork = bodyworkRepository.save(stamped(
                BodyworkEntity.builder()
                        .name("Test Bodywork").price(BigDecimal.valueOf(3000))
                        .bodyworkType(BodyworkType.SEDAN)
                        .compatibleModels(List.of(carModel)).build()));

        InteriorEntity interior = interiorRepository.save(stamped(
                InteriorEntity.builder()
                        .name("Test Interior").price(BigDecimal.valueOf(2000))
                        .compatibleModels(List.of(carModel)).build()));

        SteeringWheelEntity steeringWheel = steeringWheelRepository.save(stamped(
                SteeringWheelEntity.builder()
                        .name("Test Steering Wheel").price(BigDecimal.valueOf(500))
                        .compatibleModels(List.of(carModel)).build()));

        TransmissionEntity transmission = transmissionRepository.save(stamped(
                TransmissionEntity.builder()
                        .name("Test Transmission").price(BigDecimal.valueOf(4000))
                        .transmissionBoxType(TransmissionBoxType.AUTOMATIC)
                        .driveType(DriveType.FRONT)
                        .compatibleModels(List.of(carModel)).build()));

        WheelsEntity wheels = wheelsRepository.save(stamped(
                WheelsEntity.builder()
                        .name("Test Wheels").price(BigDecimal.valueOf(1000))
                        .compatibleModels(List.of(carModel)).build()));

        return new EquipmentBundle(
                carModel.getId(), engine.getId(), bodywork.getId(),
                interior.getId(), steeringWheel.getId(), transmission.getId(), wheels.getId()
        );
    }

    protected BasicConfigurationEntity createBasicConfiguration(EquipmentBundle eq) {
        CarModelEntity carModel = carModelRepository.findById(eq.carModelId()).orElseThrow();
        EngineEntity engine = engineRepository.findById(eq.engineId()).orElseThrow();
        BodyworkEntity bodywork = bodyworkRepository.findById(eq.bodyworkId()).orElseThrow();
        InteriorEntity interior = interiorRepository.findById(eq.interiorId()).orElseThrow();
        SteeringWheelEntity steeringWheel = steeringWheelRepository.findById(eq.steeringWheelId()).orElseThrow();
        TransmissionEntity transmission = transmissionRepository.findById(eq.transmissionId()).orElseThrow();
        WheelsEntity wheels = wheelsRepository.findById(eq.wheelsId()).orElseThrow();

        BasicConfigurationEntity config = BasicConfigurationEntity.builder()
                .carModel(carModel)
                .basePrice(BigDecimal.valueOf(20_000))
                .color(ru.kirillvodu.orders.domain.car.enums.Color.WHITE)
                .engine(engine)
                .bodywork(bodywork)
                .interior(interior)
                .steeringWheel(steeringWheel)
                .transmission(transmission)
                .wheels(wheels)
                .build();
        stamp(config);
        return basicConfigurationRepository.save(config);
    }

    protected StorageCarDTO createEquipmentAndBuildCarDto(UUID carId) {
        CarModelEntity carModel = carModelRepository.save(
                stamped(CarModelEntity.builder().brand("TestBrand").model("TestModel").build()));

        EngineEntity engine = engineRepository.save(stamped(
                EngineEntity.builder()
                        .name("Test Engine")
                        .price(BigDecimal.valueOf(5000))
                        .fuelType(FuelType.PETROL)
                        .volume(2.0)
                        .power(150)
                        .compatibleModels(List.of(carModel))
                        .build()));

        BodyworkEntity bodywork = bodyworkRepository.save(stamped(
                BodyworkEntity.builder()
                        .name("Test Bodywork")
                        .price(BigDecimal.valueOf(3000))
                        .bodyworkType(BodyworkType.SEDAN)
                        .compatibleModels(List.of(carModel))
                        .build()));

        InteriorEntity interior = interiorRepository.save(stamped(
                InteriorEntity.builder()
                        .name("Test Interior")
                        .price(BigDecimal.valueOf(2000))
                        .compatibleModels(List.of(carModel))
                        .build()));

        SteeringWheelEntity steeringWheel = steeringWheelRepository.save(stamped(
                SteeringWheelEntity.builder()
                        .name("Test Steering Wheel")
                        .price(BigDecimal.valueOf(500))
                        .compatibleModels(List.of(carModel))
                        .build()));

        TransmissionEntity transmission = transmissionRepository.save(stamped(
                TransmissionEntity.builder()
                        .name("Test Transmission")
                        .price(BigDecimal.valueOf(4000))
                        .transmissionBoxType(TransmissionBoxType.AUTOMATIC)
                        .driveType(DriveType.FRONT)
                        .compatibleModels(List.of(carModel))
                        .build()));

        WheelsEntity wheels = wheelsRepository.save(stamped(
                WheelsEntity.builder()
                        .name("Test Wheels")
                        .price(BigDecimal.valueOf(1000))
                        .compatibleModels(List.of(carModel))
                        .build()));

        return new StorageCarDTO(
                carId,
                BigDecimal.valueOf(20_000),
                carModel.getId(),
                "WHITE",
                engine.getId(),
                bodywork.getId(),
                interior.getId(),
                steeringWheel.getId(),
                transmission.getId(),
                wheels.getId()
        );
    }

    protected AvailableCarOrderEntity createAvailableCarOrder(
            ClientEntity client, DealershipManagerEntity manager, UUID carId,
            ru.kirillvodu.orders.domain.orders.available_car.AvailableCarOrderStateValue state) {
        AvailableCarOrderEntity entity = AvailableCarOrderEntity.builder()
                .client(client)
                .car(carId)
                .manager(manager)
                .state(state)
                .build();
        stamp(entity);
        return availableCarOrderRepository.save(entity);
    }

    private static void stamp(BaseEntity entity) {
        entity.setCreated(Instant.now());
        entity.setUpdated(Instant.now());
        entity.setRemoved(false);
    }

    private static <T extends BaseEntity> T stamped(T entity) {
        stamp(entity);
        return entity;
    }
}
