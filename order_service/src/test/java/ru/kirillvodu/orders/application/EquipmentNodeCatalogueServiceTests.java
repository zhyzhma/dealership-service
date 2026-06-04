package ru.kirillvodu.orders.application;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.kirillvodu.orders.application.contracts.DTO.read.*;
import ru.kirillvodu.orders.application.mappers.EquipmentNodeMapper;
import ru.kirillvodu.orders.application.abstactions.repositories.equimpent_nodes.*;
import ru.kirillvodu.orders.application.servicies.equipment_nodes.*;
import ru.kirillvodu.orders.domain.car.equipment_nodes.*;


import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EquipmentNodeCatalogueServiceTests {

    @Mock private BodyworkRepository bodyworkRepository;
    @Mock private EngineRepository engineRepository;
    @Mock private InteriorRepository interiorRepository;
    @Mock private SteeringWheelRepository steeringWheelRepository;
    @Mock private TransmissionRepository transmissionRepository;
    @Mock private WheelsRepository wheelsRepository;
    @Mock private EquipmentNodeMapper mapper;

    @InjectMocks private BodyworkService bodyworkService;
    @InjectMocks private EngineService engineService;
    @InjectMocks private InteriorService interiorService;
    @InjectMocks private SteeringWheelService steeringWheelService;
    @InjectMocks private TransmissionService transmissionService;
    @InjectMocks private WheelsService wheelsService;

    @Test
    void getAvailableEquipmentNode_found_whenExists() {
        // Arrange
        UUID bodyworkId = UUID.randomUUID();
        UUID engineId = UUID.randomUUID();
        UUID interiorId = UUID.randomUUID();
        UUID steeringWheelId = UUID.randomUUID();
        UUID transmissionId = UUID.randomUUID();
        UUID wheelsId = UUID.randomUUID();

        Bodywork bodywork = mock(Bodywork.class);
        Engine engine = mock(Engine.class);
        Interior interior = mock(Interior.class);
        SteeringWheel steeringWheel = mock(SteeringWheel.class);
        Transmission transmission = mock(Transmission.class);
        Wheels wheels = mock(Wheels.class);
        BodyworkReadDTO bodyworkDto = new BodyworkReadDTO(bodyworkId, "b", BigDecimal.ONE, List.of(), "SEDAN");
        EngineReadDTO engineDto = new EngineReadDTO(engineId, "e", BigDecimal.ONE, List.of(), "PETROL", 2.0, 200);
        InteriorReadDTO interiorDto = new InteriorReadDTO(interiorId, "i", BigDecimal.ONE, List.of());
        SteeringWheelReadDTO steeringWheelDto = new SteeringWheelReadDTO(steeringWheelId, "s", BigDecimal.ONE, List.of());
        TransmissionReadDTO transmissionDto = new TransmissionReadDTO(transmissionId, "t", BigDecimal.ONE, List.of(), "AUTO", "AWD");
        WheelsReadDTO wheelsDto = new WheelsReadDTO(wheelsId, "w", BigDecimal.ONE, List.of());

        when(bodyworkRepository.getById(bodyworkId)).thenReturn(Optional.of(bodywork));
        when(engineRepository.getById(engineId)).thenReturn(Optional.of(engine));
        when(interiorRepository.getById(interiorId)).thenReturn(Optional.of(interior));
        when(steeringWheelRepository.getById(steeringWheelId)).thenReturn(Optional.of(steeringWheel));
        when(transmissionRepository.getById(transmissionId)).thenReturn(Optional.of(transmission));
        when(wheelsRepository.getById(wheelsId)).thenReturn(Optional.of(wheels));

        when(mapper.bodyworkToDto(bodywork)).thenReturn(bodyworkDto);
        when(mapper.engineToDto(engine)).thenReturn(engineDto);
        when(mapper.interiorToDto(interior)).thenReturn(interiorDto);
        when(mapper.steeringWheelToDto(steeringWheel)).thenReturn(steeringWheelDto);
        when(mapper.transmissionToDto(transmission)).thenReturn(transmissionDto);
        when(mapper.wheelsToDto(wheels)).thenReturn(wheelsDto);

        // Act
        var result1 = bodyworkService.getById(bodyworkId);
        var result2 = engineService.getById(engineId);
        var result3 = interiorService.getById(interiorId);
        var result4 = steeringWheelService.getById(steeringWheelId);
        var result5 = transmissionService.getById(transmissionId);
        var result6 = wheelsService.getById(wheelsId);


        // Assert
        assertThat(result1).isEqualTo(bodyworkDto);
        assertThat(result2).isEqualTo(engineDto);
        assertThat(result3).isEqualTo(interiorDto);
        assertThat(result4).isEqualTo(steeringWheelDto);
        assertThat(result5).isEqualTo(transmissionDto);
        assertThat(result6).isEqualTo(wheelsDto);
    }

    @Test
    void deleteAvailableEquipmentNode_callsRepository_whenDelete() {
        // Act
        UUID id = UUID.randomUUID();
        bodyworkService.deleteById(id);
        engineService.deleteById(id);
        interiorService.deleteById(id);
        steeringWheelService.deleteById(id);
        transmissionService.deleteById(id);
        wheelsService.deleteById(id);

        // Assert
        verify(bodyworkRepository).deleteById(id);
        verify(engineRepository).deleteById(id);
        verify(interiorRepository).deleteById(id);
        verify(steeringWheelRepository).deleteById(id);
        verify(transmissionRepository).deleteById(id);
        verify(wheelsRepository).deleteById(id);
    }
}
