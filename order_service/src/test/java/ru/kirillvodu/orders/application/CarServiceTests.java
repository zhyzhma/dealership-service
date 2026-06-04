package ru.kirillvodu.orders.application;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.kirillvodu.orders.application.abstactions.repositories.AvailableCarRepository;
import ru.kirillvodu.orders.application.contracts.DTO.read.CarReadDTO;
import ru.kirillvodu.orders.application.exceptions.ObjectNotFoundException;
import ru.kirillvodu.orders.application.filters.CarFilter;
import ru.kirillvodu.orders.application.mappers.CarMapper;
import ru.kirillvodu.orders.application.servicies.CarService;
import ru.kirillvodu.orders.domain.car.Car;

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
    void getAll_returnsMappedList() {
        // Arrange
        List<Car> cars = List.of(mock(Car.class), mock(Car.class));
        List<CarReadDTO> dtos = List.of(mock(CarReadDTO.class), mock(CarReadDTO.class));

        when(carRepository.getAll()).thenReturn(cars);
        when(carMapper.toDtoList(cars)).thenReturn(dtos);

        // Act
        var result = service.getAll();

        // Assert
        assertThat(result).isSameAs(dtos);
        verify(carRepository).getAll();
    }

    @Test
    void getByFilter_returnsMappedCars_whenFilterIsProvided() {
        // Arrange
        CarFilter filter = new CarFilter(
                Optional.of(new BigDecimal("10")),
                Optional.of(new BigDecimal("1000000")),
                List.of(),
                List.of(),
                List.of(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                List.of(),
                List.of(),
                List.of()
        );
        List<Car> cars = List.of(mock(Car.class));
        List<CarReadDTO> dtoList = List.of(mock(CarReadDTO.class));

        when(carRepository.getByFilter(filter)).thenReturn(cars);
        when(carMapper.toDtoList(cars)).thenReturn(dtoList);

        // Act
        var result = service.getByFilter(filter);

        // Assert
        assertThat(result).isSameAs(dtoList);
    }

    @Test
    void getById_returnsDto_whenCarExists() {
        // Arrange
        UUID id = UUID.randomUUID();
        Car car = mock(Car.class);
        CarReadDTO dto = mock(CarReadDTO.class);

        when(carRepository.getById(id)).thenReturn(Optional.of(car));
        when(carMapper.toDto(car)).thenReturn(dto);

        // Act
        var result = service.getById(id);

        // Assert
        assertThat(result).isSameAs(dto);
    }

    @Test
    void getById_throwsObjectNotFoundException_whenCarNotFound() {
        // Arrange
        UUID id = UUID.randomUUID();
        when(carRepository.getById(id)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ObjectNotFoundException.class, () -> service.getById(id));
    }
}
