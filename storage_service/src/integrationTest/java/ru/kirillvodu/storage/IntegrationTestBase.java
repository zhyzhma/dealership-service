package ru.kirillvodu.storage;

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
import ru.kirillvodu.storage.infrastructure.persistence.entities.AssemblyOrderEntity;
import ru.kirillvodu.storage.infrastructure.persistence.repositories.AssemblyOrderEntityRepository;
import ru.kirillvodu.storage.infrastructure.persistence.repositories.AvailableCarEntityRepository;
import ru.kirillvodu.storage.infrastructure.persistence.repositories.AvailableEquipmentNodeEntityRepository;
import ru.kirillvodu.storage.application.abstactions.security.IdentityProvider;
import ru.kirillvodu.storage.infrastructure.persistence.repositories.OutboxEventEntityRepository;
import ru.kirillvodu.storage.infrastructure.persistence.repositories.StorageAdminEntityRepository;

import java.time.Instant;

@SpringBootTest(classes = App.class)
@AutoConfigureMockMvc
@WithMockUser(roles = {"STORAGE_ADMIN", "SYSTEM_ADMIN"})
public abstract class IntegrationTestBase {

    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("storage_test")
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
        registry.add("keycloak.admin.server-url", () -> "http://localhost:9999");
        registry.add("spring.autoconfigure.exclude",
                () -> "org.springframework.boot.autoconfigure.kafka.KafkaAutoConfiguration");
        registry.add("grpc.server.port", () -> "0");
    }

    @Autowired protected MockMvc mockMvc;
    @Autowired protected ObjectMapper objectMapper;

    @MockBean protected JwtDecoder jwtDecoder;
    @MockBean protected KafkaTemplate<String, String> kafkaTemplate;
    @MockBean protected IdentityProvider identityProvider;

    @Autowired protected AssemblyOrderEntityRepository assemblyOrderRepository;
    @Autowired protected AvailableCarEntityRepository carRepository;
    @Autowired protected AvailableEquipmentNodeEntityRepository nodeRepository;
    @Autowired protected OutboxEventEntityRepository outboxRepository;
    @Autowired protected StorageAdminEntityRepository storageAdminRepository;

    @BeforeEach
    void cleanDatabase() {
        outboxRepository.deleteAll();
        assemblyOrderRepository.deleteAll();
        carRepository.deleteAll();
        nodeRepository.deleteAll();
        storageAdminRepository.deleteAll();
    }

    protected AssemblyOrderEntity createAssemblyOrder(java.util.UUID orderId, String orderType,
                                                       ru.kirillvodu.storage.domain.enums.AssemblyOrderStatus status) {
        AssemblyOrderEntity entity = AssemblyOrderEntity.builder()
                .orderId(orderId)
                .orderType(orderType)
                .status(status)
                .build();
        stamp(entity);
        return assemblyOrderRepository.save(entity);
    }

    private static void stamp(ru.kirillvodu.storage.infrastructure.persistence.entities.BaseEntity entity) {
        Instant now = Instant.now();
        entity.setCreated(now);
        entity.setUpdated(now);
        entity.setRemoved(false);
    }
}
