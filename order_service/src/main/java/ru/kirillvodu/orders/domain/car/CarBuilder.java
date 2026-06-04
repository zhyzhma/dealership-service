package ru.kirillvodu.orders.domain.car;

import ru.kirillvodu.orders.domain.car.abstactions.CarConfiguration;
import ru.kirillvodu.orders.domain.car.abstactions.CarEquipment;
import ru.kirillvodu.orders.domain.car.abstactions.CarModel;
import ru.kirillvodu.orders.domain.car.enums.Color;
import ru.kirillvodu.orders.domain.car.equipment_nodes.*;
import ru.kirillvodu.orders.domain.exceptions.CarBuildException;
import ru.kirillvodu.orders.domain.value_objects.Money;

public class CarBuilder {
    private Money basePrice;
    private CarModel model;
    private Color color;
    private Engine engine;
    private Bodywork bodywork;
    private Interior interior;
    private SteeringWheel steeringWheel;
    private Transmission transmission;
    private Wheels wheels;

    public CarBuilder withColor(Color color) {
        this.color = color;
        return this;
    }

    public CarBuilder withEngine(Engine engine) {
        this.engine = engine;
        return this;
    }

    public CarBuilder withBodywork(Bodywork bodywork) {
        this.bodywork = bodywork;
        return this;
    }

    public CarBuilder withInterior(Interior interior) {
        this.interior = interior;
        return this;
    }
    
    public CarBuilder withSteeringWheel(SteeringWheel steeringWheel) {
        this.steeringWheel = steeringWheel;
        return this;
    }

    public CarBuilder withTransmission(Transmission transmission) {
        this.transmission = transmission;
        return this;
    }

    public CarBuilder withWheels(Wheels wheels) {
        this.wheels = wheels;
        return this;
    }
    
    public CarBuilder withConfiguration(CarConfiguration configuration) {
        this.model = configuration.carModel();
        this.basePrice = configuration.basePrice();
        this.color = configuration.color();
        this.engine = configuration.carEquipment().engine();
        this.bodywork = configuration.carEquipment().bodywork();
        this.interior = configuration.carEquipment().interior();
        this.steeringWheel = configuration.carEquipment().steeringWheel();
        this.transmission = configuration.carEquipment().transmission();
        this.wheels = configuration.carEquipment().wheels();
        return this;
    }

    public Car build() {
        if (basePrice == null) {
            throw CarBuildException.requiredParameterIsAbsent("base price");
        }
        if (color == null) {
            throw CarBuildException.requiredParameterIsAbsent("color");
        }
        if (engine == null) {
            throw CarBuildException.requiredParameterIsAbsent("engine");
        }
        if (bodywork == null) {
            throw CarBuildException.requiredParameterIsAbsent("bodywork");
        }
        if (interior == null) {
            throw CarBuildException.requiredParameterIsAbsent("interior");
        }
        if (steeringWheel == null) {
            throw CarBuildException.requiredParameterIsAbsent("steering wheel");
        }
        if (transmission == null) {
            throw CarBuildException.requiredParameterIsAbsent("transmission");
        }
        if (wheels == null) {
            throw CarBuildException.requiredParameterIsAbsent("wheels");
        }

        return Car.create(basePrice,
                          model,
                          color,
                          new CarEquipment(engine,
                                bodywork,
                                interior,
                                steeringWheel,
                                transmission,
                                wheels)
                          );
    }
}
