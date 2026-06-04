package ru.kirillvodu.orders.presentation.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import ru.kirillvodu.orders.application.exceptions.ApplicationException;
import ru.kirillvodu.orders.application.exceptions.EventPersistenceException;
import ru.kirillvodu.orders.application.exceptions.NoDealershipManagerException;
import ru.kirillvodu.orders.application.exceptions.ObjectNotFoundException;
import ru.kirillvodu.orders.application.exceptions.ResourceUnavailableException;
import ru.kirillvodu.orders.domain.exceptions.DomainException;
import ru.kirillvodu.orders.domain.exceptions.PermissionException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ObjectNotFoundException.class)
    public ResponseEntity<String> handleNotFound(ObjectNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }

    @ExceptionHandler(NoDealershipManagerException.class)
    public ResponseEntity<String> handleNoManager(NoDealershipManagerException ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(ex.getMessage());
    }

    @ExceptionHandler(ResourceUnavailableException.class)
    public ResponseEntity<String> handleResourceUnavailable(ResourceUnavailableException ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(ex.getMessage());
    }

    @ExceptionHandler(EventPersistenceException.class)
    public ResponseEntity<String> handleEventPersistence(EventPersistenceException ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ex.getMessage());
    }

    @ExceptionHandler(PermissionException.class)
    public ResponseEntity<String> handlePermission(PermissionException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ex.getMessage());
    }

    @ExceptionHandler(DomainException.class)
    public ResponseEntity<String> handleDomain(DomainException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }

    @ExceptionHandler(ApplicationException.class)
    public ResponseEntity<String> handleApplication(ApplicationException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }
}
