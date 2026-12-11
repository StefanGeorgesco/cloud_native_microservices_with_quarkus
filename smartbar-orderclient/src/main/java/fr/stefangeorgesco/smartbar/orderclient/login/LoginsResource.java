package fr.stefangeorgesco.smartbar.orderclient.login;

import fr.stefangeorgesco.smartbar.orderclient.api.LoginsApi;
import fr.stefangeorgesco.smartbar.orderclient.api.model.LoginResponseBody;
import io.quarkus.cache.Cache;
import io.quarkus.cache.CacheInvalidate;
//import io.quarkus.cache.CacheResult;
import io.quarkus.cache.CacheName;
import io.smallrye.mutiny.Uni;
import jakarta.inject.Inject;
import jakarta.ws.rs.DELETE;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.resteasy.reactive.ResponseStatus;

public class LoginsResource implements LoginsApi {

    private final MenuApiClient menuApiClient;
    private final MenuMapper menuMapper;
    private final Cache menuCache;

    @Inject
    public LoginsResource(@RestClient MenuApiClient menuApiClient, MenuMapper menuMapper,
                          @CacheName("menu-cache") Cache menuCache) {
        this.menuApiClient = menuApiClient;
        this.menuMapper = menuMapper;
        this.menuCache = menuCache;
    }

    @Override
    // Demo purpose only. Not a good idea to cache a whole API response.
//    @CacheResult(cacheName = "menu-cache")
    public Uni<LoginResponseBody> login(Long tableId) {
        return menuCache.getAsync(tableId, _ -> menuApiClient.getMenu()
                .map(menuMapper::mapToLoginResponse));
    }

    // Demo purpose only.
    @DELETE
    @ResponseStatus(200)
    @CacheInvalidate(cacheName = "menu-cache")
    public void invalidateCacheByKey(@SuppressWarnings("unused") Long tableId) {
        // This method is intentionally left empty.
        // The @CacheInvalidate annotation will handle the cache invalidation based on the provided tableId.
    }
}
