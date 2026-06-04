package ru.kirillvodu.orders.application.filters;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public record CarFilter(Optional<BigDecimal> minPrice,
                        Optional<BigDecimal> maxPrice,
                        List<UUID> models,
                        List<String> bodyworkList,
                        List<String> fuelTypeList,
                        Optional<Integer> minEnginePower,
                        Optional<Integer> maxEnginePower,
                        Optional<Double> minEngineVolume,
                        Optional<Double> maxEngineVolume,
                        List<String> transmissionBoxTypeList,
                        List<String> driveTypeList,
                        List<String> colorList) { }
