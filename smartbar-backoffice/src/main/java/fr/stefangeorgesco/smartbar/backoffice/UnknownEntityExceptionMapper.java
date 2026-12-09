package fr.stefangeorgesco.smartbar.backoffice;

import io.quarkus.hibernate.orm.rest.data.panache.runtime.RestDataPanacheExceptionMapper;
import io.quarkus.rest.data.panache.RestDataPanacheException;
import jakarta.ws.rs.core.Response;
import org.hibernate.StaleObjectStateException;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

/**
 * Maps a PUT on an unknown id to 404. With Hibernate ORM, the generated update merges
 * an entity whose id does not exist, which fails with a {@link StaleObjectStateException}.
 * Any other {@link RestDataPanacheException} is delegated to the default Quarkus mapper
 * (409 on unique constraint violation, 400 on validation error, 500 otherwise).
 */
@SuppressWarnings("unused")
public class UnknownEntityExceptionMapper {

    private final RestDataPanacheExceptionMapper defaultMapper = new RestDataPanacheExceptionMapper();

    @ServerExceptionMapper
    public Response mapUnknownEntity(RestDataPanacheException exception) {
        for (Throwable cause = exception.getCause(); cause != null; cause = cause.getCause()) {
            if (cause instanceof StaleObjectStateException) {
                return Response.status(Response.Status.NOT_FOUND).build();
            }
        }
        return defaultMapper.toResponse(exception);
    }
}
