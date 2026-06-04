package ru.kirillvodu.storage.application;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.kirillvodu.storage.application.abstactions.repositories.AvailableCarRepository;
import ru.kirillvodu.storage.application.contracts.DTO.create.CarCreateDTO;
import ru.kirillvodu.storage.application.contracts.DTO.read.CarReadDTO;
import ru.kirillvodu.storage.application.mappers.CarMapper;
import ru.kirillvodu.storage.application.servicies.CarService;
import ru.kirillvodu.storage.domain.Car;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class CarServiceTests {

    @Mock
    private AvailableCarRepository carRepository;
    @Mock
    private CarMapper carMapper;

    @InjectMocks
    private CarService service;

    @Test
    void createAvailableCar_success_whenMapperAndRepositoryWork() {
        // Arrange
        CarCreateDTO request = new CarCreateDTO(
                new BigDecimal("1200000"),
                UUID.randomUUID(),
                "BLACK",
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID()
        );
        Car car = mock(Car.class);
        CarReadDTO dto = mock(CarReadDTO.class);

        when(carMapper.toCar(request)).thenReturn(car);
        when(carRepository.save(car)).thenReturn(car);
        when(carMapper.toDto(car)).thenReturn(dto);

        // Act
        var result = service.create(request);

        // Assert
        assertThat(result).isSameAs(dto);
        verify(carRepository).save(car);
    }

    @Test
    void createAvailableCar_returnsFailure_whenMapperThrowsException() {
        // Arrange
        CarCreateDTO request = new CarCreateDTO(
                new BigDecimal("100"),
                UUID.randomUUID(),
                "RED",
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID()
        );
        when(carMapper.toCar(request)).thenThrow(new RuntimeException("mapping failed"));

        // Act
        var exception = assertThrows(RuntimeException.class, () -> service.create(request));

        // Assert
        assertThat(exception.getMessage()).contains("mapping failed");
    }
}
