package com.gestaohospitalar.sistemahospitalar.exceptions.resources;

import com.gestaohospitalar.sistemahospitalar.exceptions.services.ClinicalAlertException;
import com.gestaohospitalar.sistemahospitalar.exceptions.services.ResourceNotFoundException;
import com.gestaohospitalar.sistemahospitalar.exceptions.services.AccessDeniedException;
import com.gestaohospitalar.sistemahospitalar.validacao.entities.AlertaClinico;
import com.gestaohospitalar.sistemahospitalar.validacao.entities.dto.AlertaClinicoDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.coyote.Response;
import org.hibernate.dialect.lock.OptimisticEntityLockException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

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

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<StandardError> optimisticLocking(ObjectOptimisticLockingFailureException e, HttpServletRequest request) {
        String error = "Optimistic Locking";
        String message = "This slot is no longer available";
        HttpStatus status = HttpStatus.CONFLICT;
        StandardError err = new StandardError(Instant.now(), status.value(), error, message, request.getRequestURI());

        return ResponseEntity.status(status).body(err);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<StandardError> accessDenied(AccessDeniedException e, HttpServletRequest request) {
        String error = "Access Denied";
        String message = "You're not allowed to access this";
        HttpStatus status = HttpStatus.FORBIDDEN;
        StandardError err = new StandardError(Instant.now(), status.value(), error, message, request.getRequestURI());

        return ResponseEntity.status(status).body(err);
    }

    @ExceptionHandler(ClinicalAlertException.class)
    public ResponseEntity<List<AlertaClinicoDTO>> clinicalAlert(ClinicalAlertException e, HttpServletRequest request) {
        String error = "Clinical Alerts";
        String message = "All alerts for this patient";
        HttpStatus status = HttpStatus.CONFLICT;
        StandardError err = new StandardError(Instant.now(), status.value(), error, message, request.getRequestURI());

        List<AlertaClinico> list = e.getAlertasClinico();
        List<AlertaClinicoDTO> listDTO = list.stream().map(x -> new AlertaClinicoDTO(x)).collect(Collectors.toList());

        return ResponseEntity.status(status).body(listDTO);
    }
}
