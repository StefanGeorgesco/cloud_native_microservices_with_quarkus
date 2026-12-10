package fr.stefangeorgesco.smartbar.orderclient.login;

import fr.stefangeorgesco.smartbar.backoffice.api.model.ApiMenu;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@Path("/menu")
@RegisterRestClient
public interface MenuApiClient {

    @GET
    ApiMenu getMenu();
}
