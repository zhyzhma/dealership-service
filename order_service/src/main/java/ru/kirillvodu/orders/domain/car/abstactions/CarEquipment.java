package ru.kirillvodu.orders.domain.car.abstactions;

import ru.kirillvodu.orders.domain.car.equipment_nodes.*;

import java.util.Iterator;
import java.util.stream.Stream;

public record CarEquipment(Engine engine,
                           Bodywork bodywork,
                           Interior interior,
                           SteeringWheel steeringWheel,
                           Transmission transmission,
                           Wheels wheels
) implements Iterable<EquipmentNode> {
    public Stream<EquipmentNode> toStream() {
        return Stream.of(engine,
                        bodywork,
                        interior,
                        steeringWheel,
                        transmission,
                        wheels);
    }

    @Override
    public Iterator<EquipmentNode> iterator() {
        return toStream().iterator();
    }
}
