package ru.kirillvodu.orders.domain.car.abstactions;

import java.util.UUID;

public record CarModel(UUID id, String brand, String modelName) {
    public static CarModel create(String brand, String modelName) {
        return new CarModel(null, brand, modelName);
    }

    public CarModel withId(UUID id) {
        return new CarModel(id, brand, modelName);
    }
}
