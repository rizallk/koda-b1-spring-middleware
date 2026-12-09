package com.koda.kodaticket.exception;

import java.io.UncheckedIOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

import com.koda.kodaticket.storage.exception.AttachmentException;
import com.koda.kodaticket.ticket.exception.InvalidTicketRequestException;
import com.koda.kodaticket.ticket.exception.TicketNotFoundException;
import com.koda.kodaticket.ticket.exception.TicketRuleViolationException;

@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice
public class GlobalExceptionHandler {
  private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

  // Attachment Validation
  @ExceptionHandler(AttachmentException.class)
  public ResponseEntity<ProblemDetail> handleAttachment(AttachmentException e) {
    return problem(
        e.getStatus(),
        e.getMessage());
  }

  // Ticket not found
  @ExceptionHandler(TicketNotFoundException.class)
  public ResponseEntity<ProblemDetail> handleNotFound(
      TicketNotFoundException e) {
    return problem(HttpStatus.NOT_FOUND, e.getMessage());
  }

  // Invalid ticket request
  @ExceptionHandler(InvalidTicketRequestException.class)
  public ResponseEntity<ProblemDetail> handleInvalidRequest(
      InvalidTicketRequestException e) {

    return problem(
        HttpStatus.BAD_REQUEST,
        e.getMessage());
  }

  // Business rule validation
  @ExceptionHandler(TicketRuleViolationException.class)
  public ResponseEntity<ProblemDetail> handleBusinessRule(
      TicketRuleViolationException e) {
    return problem(HttpStatus.valueOf(422), e.getMessage());
  }

  // Maximum upload size
  @ExceptionHandler(MaxUploadSizeExceededException.class)
  public ResponseEntity<ProblemDetail> handleUploadSize(MaxUploadSizeExceededException e) {
    return problem(HttpStatus.CONTENT_TOO_LARGE, "Upload exceeds the allowed size");
  }

  // MISSING MULTIPART FILE

  @ExceptionHandler(MissingServletRequestPartException.class)
  public ResponseEntity<ProblemDetail> handleMissingPart(
      MissingServletRequestPartException e) {

    return problem(
        HttpStatus.BAD_REQUEST,
        "Required multipart part is missing");
  }

  // FILE SYSTEM ERROR

  @ExceptionHandler(UncheckedIOException.class)
  public ResponseEntity<ProblemDetail> handleStorageError(
      UncheckedIOException e) {

    // Detail error hanya pada internal server log.
    log.error(
        "File processing I/O failure",
        e);

    // Response yang aman untuk client.
    return problem(
        HttpStatus.INTERNAL_SERVER_ERROR,
        "Unable to process file");
  }

  // =================================

  // Reusable problem details
  private ResponseEntity<ProblemDetail> problem(
      HttpStatus status,
      String message) {
    ProblemDetail detail = ProblemDetail.forStatusAndDetail(status, message);

    return ResponseEntity
        .status(status)
        .contentType(MediaType.APPLICATION_PROBLEM_JSON)
        .body(detail);
  }
}
