package org.com.recipes.core.exception.mapper;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.com.recipes.core.exception.impl.InvalidArgumentException;

@Provider
public class InvalidArgumentExceptionMapper implements ExceptionMapper<InvalidArgumentException> {

    @Override
    public Response toResponse(InvalidArgumentException ex) {
        return Response.status(Response.Status.BAD_REQUEST)
                .entity(new ErrorMessage(Response.Status.BAD_REQUEST.getStatusCode(), ex.getMessage()))
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}
