package ru.kirillvodu.orders.infrastructure.exceptions;

import io.grpc.Status;

public class MicroserviceUnavailableException extends InfrastructureException {
    private MicroserviceUnavailableException(String message) {
        super(message);
    }

    public static MicroserviceUnavailableException storageServiceUnavailable(Status status) {
      return new MicroserviceUnavailableException("StorageService unavailable: " + status);
    }
}
