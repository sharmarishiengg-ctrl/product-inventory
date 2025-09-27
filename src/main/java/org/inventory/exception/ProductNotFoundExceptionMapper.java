package org.inventory.exception;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class ProductNotFoundExceptionMapper implements ExceptionMapper<ProductNotFoundException> {
    @Override
    public Response toResponse(ProductNotFoundException ex) {
        return Response.status(Response.Status.NOT_FOUND)
                       .entity(new ErrorPayload("NOT_FOUND", ex.getMessage()))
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
