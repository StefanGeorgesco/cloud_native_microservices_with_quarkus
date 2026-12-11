package fr.stefangeorgesco.smartbar.orderclient.login;

import fr.stefangeorgesco.smartbar.backoffice.api.model.ApiMenu;
import io.quarkus.cache.CacheResult;
import io.smallrye.mutiny.Uni;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import org.eclipse.microprofile.faulttolerance.CircuitBreaker;
import org.eclipse.microprofile.faulttolerance.Fallback;
import org.eclipse.microprofile.faulttolerance.Retry;
import org.eclipse.microprofile.faulttolerance.Timeout;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import java.time.temporal.ChronoUnit;
import java.util.List;

@Path("/menu")
@RegisterRestClient
public interface MenuApiClient {

    @GET
    @Retry(delay = 500)
    @Timeout(1000)
    @Fallback(fallbackMethod = "getFallbackMenu")
    @CircuitBreaker(requestVolumeThreshold = 10, failureRatio = 0.4, delay = 1, delayUnit = ChronoUnit.MINUTES)
    @CacheResult(cacheName = "menu-cache")
    Uni<ApiMenu> getMenu();

    @SuppressWarnings("unused")
    default Uni<ApiMenu> getFallbackMenu() {
        ApiMenu menu = new ApiMenu();
        menu.setCategories(List.of());
        return Uni.createFrom().item(menu);
    }
}
