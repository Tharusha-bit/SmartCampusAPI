package exceptions;

import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

public class SensorUnavailableException extends RuntimeException {
    public SensorUnavailableException(String message) { super(message); }
}

@Provider
class SensorUnavailableExceptionMapper implements ExceptionMapper<SensorUnavailableException> {
    @Override
    public Response toResponse(SensorUnavailableException exception) {
        return Response.status(Response.Status.FORBIDDEN)
                .entity("{\"error\":\"" + exception.getMessage() + "\"}")
                .type("application/json").build();
    }
}