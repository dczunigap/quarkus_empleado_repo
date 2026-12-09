package com.mx.exceptions;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.jboss.logging.Logger;

import java.util.List;

@Provider
public class GlobalExceptionMapper implements ExceptionMapper<Throwable> {

  private static final Logger LOG = Logger.getLogger(GlobalExceptionMapper.class);

  @Context
  UriInfo uriInfo;

  @Override
  public Response toResponse(Throwable exception) {
    String path = uriInfo != null ? uriInfo.getPath() : "";

    // 1. Empleado no encontrado -> 404 Not Found
    if (exception instanceof EmployeeNotFoundException notFoundEx) {
      LOG.warnf("Resource not found at [%s]: %s", path, notFoundEx.getMessage());
      return buildResponse(Response.Status.NOT_FOUND, "Not Found", notFoundEx.getMessage(), path, List.of());
    }

    // 2. Errores de validación (@NotBlank, @Min, @Past) -> 400 Bad Request
    if (exception instanceof ConstraintViolationException validationEx) {
      List<String> details = validationEx.getConstraintViolations().stream()
          .map(v -> v.getPropertyPath() + ": " + v.getMessage())
          .toList();
      LOG.warnf("Validation failed at [%s]: %s", path, details);
      return buildResponse(Response.Status.BAD_REQUEST, "Validation Error", "Invalid request payload", path, details);
    }

    // 3. Error de formato de fecha (dd-MM-yyyy) o JSON mal formado -> 400 Bad Request
    if (hasCause(exception, InvalidFormatException.class) || hasCause(exception, JsonProcessingException.class)) {
      LOG.warnf("JSON deserialization error at [%s]: %s", path, exception.getMessage());
      return buildResponse(
          Response.Status.BAD_REQUEST,
          "Bad Request",
          "Invalid JSON or date format. Expected birthDate format: dd-MM-yyyy",
          path,
          List.of()
      );
    }

    // 4. BadRequestException explícita -> 400 Bad Request
    if (exception instanceof BadRequestException badReqEx) {
      LOG.warnf("Bad request at [%s]: %s", path, badReqEx.getMessage());
      return buildResponse(Response.Status.BAD_REQUEST, "Bad Request", badReqEx.getMessage(), path, List.of());
    }

    // 5. Error interno no controlado -> 500 Internal Server Error
    LOG.errorf(exception, "Unhandled error at [%s]", path);
    return buildResponse(Response.Status.INTERNAL_SERVER_ERROR, "Internal Server Error", "An unexpected error occurred", path, List.of());
  }

  private boolean hasCause(Throwable throwable, Class<? extends Throwable> targetType) {
    Throwable current = throwable;
    while (current != null) {
      if (targetType.isInstance(current)) {
        return true;
      }
      current = current.getCause();
    }
    return false;
  }

  private Response buildResponse(Response.Status status, String error, String message, String path, List<String> details) {
    ErrorResponse body = new ErrorResponse(status.getStatusCode(), error, message, path, details);
    return Response.status(status)
        .type(MediaType.APPLICATION_JSON)
        .entity(body)
        .build();
  }
}
