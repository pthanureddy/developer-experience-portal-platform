package com.pthanureddy.portal.catalog.api;

import com.pthanureddy.portal.catalog.service.CatalogService.ApplicationNotFoundException;
import com.pthanureddy.portal.catalog.service.CatalogService.DuplicateSlugException;
import com.pthanureddy.portal.catalog.service.CatalogService.StaleApplicationVersionException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.util.List;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail validation(MethodArgumentNotValidException exception) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "Request validation failed");
        detail.setType(URI.create("urn:problem:validation"));
        List<String> errors = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .toList();
        detail.setProperty("errors", errors);
        return detail;
    }

    @ExceptionHandler(DuplicateSlugException.class)
    ProblemDetail duplicate(DuplicateSlugException exception) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
        detail.setType(URI.create("urn:problem:duplicate-slug"));
        return detail;
    }

    @ExceptionHandler(ApplicationNotFoundException.class)
    ProblemDetail notFound(ApplicationNotFoundException exception) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
        detail.setType(URI.create("urn:problem:application-not-found"));
        return detail;
    }

    @ExceptionHandler(StaleApplicationVersionException.class)
    ProblemDetail staleVersion(StaleApplicationVersionException exception) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
        detail.setType(URI.create("urn:problem:stale-application-version"));
        detail.setProperty("expectedVersion", exception.getExpectedVersion());
        detail.setProperty("currentVersion", exception.getCurrentVersion());
        return detail;
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    ProblemDetail concurrentUpdate(OptimisticLockingFailureException exception) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "The application changed while this update was being processed; reload it and retry.");
        detail.setType(URI.create("urn:problem:concurrent-application-update"));
        return detail;
    }
}
