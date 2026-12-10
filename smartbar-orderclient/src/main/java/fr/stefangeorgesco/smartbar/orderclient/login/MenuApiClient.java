package fr.stefangeorgesco.smartbar.orderclient.login;

import fr.stefangeorgesco.smartbar.backoffice.api.model.ApiMenu;
import io.smallrye.mutiny.Uni;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import org.eclipse.microprofile.faulttolerance.Retry;
import org.eclipse.microprofile.faulttolerance.Timeout;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@Path("/menu")
@RegisterRestClient
public interface MenuApiClient {

    @GET
    @Retry(maxRetries = 10)
    @Timeout(30)
    Uni<ApiMenu> getMenu();
}
