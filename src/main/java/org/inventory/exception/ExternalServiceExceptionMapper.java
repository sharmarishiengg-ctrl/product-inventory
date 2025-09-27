package org.inventory.exception;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class ExternalServiceExceptionMapper implements ExceptionMapper<ExternalServiceException> {
    @Override
    public Response toResponse(ExternalServiceException ex) {
        return Response.status(Response.Status.BAD_GATEWAY)
                       .entity(new ErrorPayload("EXTERNAL_SERVICE_ERROR", ex.getMessage()))
                       .build();
    }

    public static class ErrorPayload {
        public String code;
        public String message;
        public ErrorPayload() {}
        public ErrorPayload(String code, String message) {
            this.code = code;
            this.message = message;
        }
    }
}
