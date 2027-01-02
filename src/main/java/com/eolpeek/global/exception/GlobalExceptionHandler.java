package com.eolpeek.global.exception;

import com.eolpeek.global.response.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

  private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

  @ExceptionHandler(BusinessException.class)
  public ResponseEntity<ApiResponse<Void>> handleBusiness(BusinessException exception) {
    return failure(exception.getErrorCode());
  }

  @ExceptionHandler(DataIntegrityViolationException.class)
  public ResponseEntity<ApiResponse<Void>> handleDataIntegrity(
      DataIntegrityViolationException exception) {
    return failure(CommonErrorCode.DATA_INTEGRITY_VIOLATION);
  }

  @Override
  protected ResponseEntity<Object> handleMethodArgumentNotValid(
      MethodArgumentNotValidException exception,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {
    CommonErrorCode error = CommonErrorCode.VALIDATION_FAILED;
    String message =
        exception.getBindingResult().getAllErrors().stream()
            .map(objectError -> objectError.getDefaultMessage())
            .filter(value -> value != null && !value.isBlank())
            .findFirst()
            .orElse(error.message());

    return super.handleExceptionInternal(
        exception, ApiResponse.failure(error.code(), message), headers, status, request);
  }

  @Override
  protected ResponseEntity<Object> handleExceptionInternal(
      Exception exception,
      Object body,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {
    String message;
    if (status.is5xxServerError()) {
      log.error("MVC 요청 처리 중 오류 발생", exception);
      message = CommonErrorCode.INTERNAL_SERVER_ERROR.message();
    } else if (exception instanceof ResponseStatusException statusException
        && statusException.getReason() != null) {
      message = statusException.getReason();
    } else {
      HttpStatus httpStatus = HttpStatus.resolve(status.value());
      message = httpStatus == null ? "요청을 처리할 수 없습니다." : httpStatus.getReasonPhrase();
    }

    return super.handleExceptionInternal(
        exception,
        ApiResponse.failure("COMMON" + status.value(), message),
        headers,
        status,
        request);
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ApiResponse<Void>> handleUnexpected(Exception exception) {
    log.error("처리되지 않은 예외 발생", exception);
    return failure(CommonErrorCode.INTERNAL_SERVER_ERROR);
  }

  private ResponseEntity<ApiResponse<Void>> failure(ErrorCode error) {
    return ResponseEntity.status(error.status())
        .body(ApiResponse.failure(error.code(), error.message()));
  }
}
