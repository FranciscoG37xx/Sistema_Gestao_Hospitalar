package com.gestaohospitalar.sistemahospitalar.exceptions.resources;

import com.gestaohospitalar.sistemahospitalar.exceptions.services.AcessoNegadoException;
import com.gestaohospitalar.sistemahospitalar.exceptions.services.ConsultaNaoAlteravelException;
import com.gestaohospitalar.sistemahospitalar.exceptions.services.ResourceNotFoundException;
import com.gestaohospitalar.sistemahospitalar.exceptions.services.VagaIndisponivelException;
import jakarta.persistence.OptimisticLockException;
import jakarta.servlet.http.HttpServletRequest;
import org.hibernate.dialect.lock.OptimisticEntityLockException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.Instant;

@ControllerAdvice
public class ResourceExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<StandardError> resourceNotFound(ResourceNotFoundException e, HttpServletRequest request) {
        String error = "Resource not found";
        HttpStatus status = HttpStatus.NOT_FOUND;
        StandardError err = new StandardError(Instant.now(), status.value(), error, e.getMessage(), request.getRequestURI());

        return ResponseEntity.status(status).body(err);
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<StandardError> illegalState(IllegalStateException e, HttpServletRequest request) {
        String error = "Illegal state";
        HttpStatus status = HttpStatus.CONFLICT;
        StandardError err = new StandardError(Instant.now(), status.value(), error, e.getMessage(), request.getRequestURI());

        return ResponseEntity.status(status).body(err);
    }

    @ExceptionHandler(VagaIndisponivelException.class)
    public ResponseEntity<StandardError> slotUnavailable(VagaIndisponivelException e, HttpServletRequest request) {
        String error = "Slot unavailable";
        HttpStatus status = HttpStatus.CONFLICT;
        StandardError err = new StandardError(Instant.now(), status.value(), error, e.getMessage(), request.getRequestURI());

        return ResponseEntity.status(status).body(err);
    }

    @ExceptionHandler(ConsultaNaoAlteravelException.class)
    public ResponseEntity<StandardError> appointmentNotChangeable(ConsultaNaoAlteravelException e, HttpServletRequest request) {
        String error = "Appointment cannot be changed";
        HttpStatus status = HttpStatus.CONFLICT;
        StandardError err = new StandardError(Instant.now(), status.value(), error, e.getMessage(), request.getRequestURI());

        return ResponseEntity.status(status).body(err);
    }

    @ExceptionHandler(AcessoNegadoException.class)
    public ResponseEntity<StandardError> accessDenied(AcessoNegadoException e, HttpServletRequest request) {
        String error = "Access denied";
        HttpStatus status = HttpStatus.FORBIDDEN;
        StandardError err = new StandardError(Instant.now(), status.value(), error, e.getMessage(), request.getRequestURI());

        return ResponseEntity.status(status).body(err);
    }

    // Safety net: a version conflict that only shows up at commit time gets the same 409 answer.
    @ExceptionHandler({ObjectOptimisticLockingFailureException.class, OptimisticLockException.class})
    public ResponseEntity<StandardError> optimisticLocking(RuntimeException e, HttpServletRequest request) {
        String error = "Optimistic Locking";
        String message = "This slot is no longer available";
        HttpStatus status = HttpStatus.CONFLICT;
        StandardError err = new StandardError(Instant.now(), status.value(), error, message, request.getRequestURI());

        return ResponseEntity.status(status).body(err);
    }
}
