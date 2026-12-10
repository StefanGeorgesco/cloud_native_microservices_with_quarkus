package fr.stefangeorgesco.smartbar.orderclient.login;

import fr.stefangeorgesco.smartbar.orderclient.api.LoginsApi;
import fr.stefangeorgesco.smartbar.orderclient.api.model.LoginResponseBody;
import io.smallrye.mutiny.Uni;
import jakarta.inject.Inject;
import org.eclipse.microprofile.rest.client.inject.RestClient;

public class LoginsResource implements LoginsApi {

    private final MenuApiClient menuApiClient;
    private final MenuMapper menuMapper;

    @Inject
    public LoginsResource(@RestClient MenuApiClient menuApiClient, MenuMapper menuMapper) {
        this.menuApiClient = menuApiClient;
        this.menuMapper = menuMapper;
    }

    @Override
    public Uni<LoginResponseBody> login(Long tableId) {
        return menuApiClient.getMenu()
                .map(menuMapper::mapToLoginResponse);
    }
}
