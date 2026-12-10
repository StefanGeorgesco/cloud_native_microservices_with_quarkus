package fr.stefangeorgesco.smartbar.orderclient.login;

import fr.stefangeorgesco.smartbar.backoffice.api.model.ApiMenu;
import io.smallrye.mutiny.Uni;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import org.eclipse.microprofile.faulttolerance.Fallback;
import org.eclipse.microprofile.faulttolerance.Retry;
import org.eclipse.microprofile.faulttolerance.Timeout;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import java.util.List;

@Path("/menu")
@RegisterRestClient
public interface MenuApiClient {

    @GET
    @Retry(maxRetries = 10)
    // 1ms, on localhost, for demo purposes
    @Timeout(1)
    @Fallback(fallbackMethod = "getFallbackMenu")
    Uni<ApiMenu> getMenu();

    @SuppressWarnings("unused")
    default Uni<ApiMenu> getFallbackMenu() {
        ApiMenu menu = new ApiMenu();
        menu.setCategories(List.of());
        return Uni.createFrom().item(menu);
    }
}
