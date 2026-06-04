package ru.kirillvodu.storage.application;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.kirillvodu.storage.application.abstactions.repositories.AvailableEquipmentNodeRepository;
import ru.kirillvodu.storage.application.contracts.DTO.create.EquipmentNodeQuantityCreateDTO;
import ru.kirillvodu.storage.application.contracts.DTO.read.EquipmentNodeQuantityReadDTO;
import ru.kirillvodu.storage.application.mappers.AvailableEquipmentNodeMapper;
import ru.kirillvodu.storage.application.servicies.AvailableEquipmentNodeService;
import ru.kirillvodu.storage.domain.EquipmentNodeQuantity;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AvailableEquipmentNodeServiceTests {

    @Mock
    private AvailableEquipmentNodeRepository repository;
    @Mock
    private AvailableEquipmentNodeMapper mapper;

    @InjectMocks
    private AvailableEquipmentNodeService service;

    @Test
    void getAvailableEquipmentNodes_returnsAll_whenGetAll() {
        // Arrange
        List<EquipmentNodeQuantity> list = List.of(
                mock(EquipmentNodeQuantity.class),
                mock(EquipmentNodeQuantity.class)
        );
        var dtoList = List.of(
                new EquipmentNodeQuantityReadDTO(UUID.randomUUID(), UUID.randomUUID(), "engine", 2, 0),
                new EquipmentNodeQuantityReadDTO(UUID.randomUUID(), UUID.randomUUID(),"wheels", 3, 0)
        );
        when(repository.getAll()).thenReturn(list);
        when(mapper.toDtoList(list)).thenReturn(dtoList);

        // Act
        var result = service.getAll();

        // Assert
        assertThat(result).hasSize(2).isSameAs(dtoList);
    }

    @Test
    void createAvailableEquipmentNode_callsRepository_whenCreateNode() {
        // Arrange
        var create = new EquipmentNodeQuantityCreateDTO(UUID.randomUUID(),"engine", 5, 0);
        EquipmentNodeQuantity domain = mock(EquipmentNodeQuantity.class);
        EquipmentNodeQuantityReadDTO savedDto = new EquipmentNodeQuantityReadDTO(UUID.randomUUID(), UUID.randomUUID(),"engine", 5, 0);
        when(mapper.toDomain(create)).thenReturn(domain);
        when(repository.save(domain)).thenReturn(domain);
        when(mapper.toDto(domain)).thenReturn(savedDto);

        // Act
        var result = service.create(create);

        // Assert
        verify(repository).save(domain);
        assertThat(result).isEqualTo(savedDto);
    }
}
