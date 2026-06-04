package ru.kirillvodu.orders;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@EntityScan(basePackages = "ru.kirillvodu.orders.infrastructure.persistence.entities")
public class App {
    public static void main(String[] args) { SpringApplication.run(App.class, args); }
}
