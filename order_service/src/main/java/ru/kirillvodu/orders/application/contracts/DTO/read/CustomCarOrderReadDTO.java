package ru.kirillvodu.orders.application.contracts.DTO.read;

import ru.kirillvodu.orders.application.contracts.DTO.read.CarReadDTO;
import ru.kirillvodu.orders.application.contracts.DTO.read.ClientReadDTO;
import ru.kirillvodu.orders.application.contracts.DTO.read.DealershipManagerReadDTO;

import java.util.UUID;

public record CustomCarOrderReadDTO(
        UUID id,
        ClientReadDTO client,
        CarReadDTO car,
        DealershipManagerReadDTO manager,
        String state) {
}
