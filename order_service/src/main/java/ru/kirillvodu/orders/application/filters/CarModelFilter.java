package ru.kirillvodu.orders.application.filters;

import java.util.List;

public record CarModelFilter(String brand,
                             List<String> models) { }
