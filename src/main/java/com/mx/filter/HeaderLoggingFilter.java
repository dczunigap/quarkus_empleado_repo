package com.mx.filter;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.ext.Provider;
import org.jboss.logging.Logger;
import org.jboss.logging.MDC;

import java.util.UUID;
import java.util.stream.Collectors;

@Provider
public class HeaderLoggingFilter implements ContainerRequestFilter, ContainerResponseFilter {

  private static final Logger LOG = Logger.getLogger(HeaderLoggingFilter.class);
  private static final String CORRELATION_ID_HEADER = "X-Correlation-ID";
  private static final String MDC_KEY = "correlationId";

  @Override
  public void filter(ContainerRequestContext requestContext) {
    String correlationId = requestContext.getHeaderString(CORRELATION_ID_HEADER);
    if (correlationId == null || correlationId.isBlank()) {
      correlationId = UUID.randomUUID().toString();
    }
    MDC.put(MDC_KEY, correlationId);

    String headers = requestContext.getHeaders().entrySet().stream()
        .map(entry -> entry.getKey() + "=" + entry.getValue())
        .collect(Collectors.joining(", "));

    LOG.infof("Incoming Request: [%s %s] | Headers: {%s}",
        requestContext.getMethod(),
        requestContext.getUriInfo().getRequestUri().getPath(),
        headers);
  }

  @Override
  public void filter(ContainerRequestContext requestContext, ContainerResponseContext responseContext) {
    Object correlationId = MDC.get(MDC_KEY);
    if (correlationId != null) {
      responseContext.getHeaders().add(CORRELATION_ID_HEADER, correlationId.toString());
    }
    MDC.remove(MDC_KEY);
  }
}
