package ru.kirillvodu.orders.application.filters;

import java.util.List;
import java.util.UUID;

public record BasicConfigurationFilter(List<UUID> models, List<UUID> equipmentNodeIds) { }
