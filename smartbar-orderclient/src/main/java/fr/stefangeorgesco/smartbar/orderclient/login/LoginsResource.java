package fr.stefangeorgesco.smartbar.orderclient.login;

import fr.stefangeorgesco.smartbar.orderclient.api.LoginsApi;
import fr.stefangeorgesco.smartbar.orderclient.api.model.LoginResponseBody;
import io.smallrye.common.annotation.NonBlocking;
import jakarta.inject.Inject;

@NonBlocking
public class LoginsResource implements LoginsApi {

    private final MenuApiClient menuApiClient;
    private final MenuMapper menuMapper;

    @Inject
    public LoginsResource(MenuApiClient menuApiClient, MenuMapper menuMapper) {
        this.menuApiClient = menuApiClient;
        this.menuMapper = menuMapper;
    }

    @Override
    public LoginResponseBody login(Long tableId) {
        return menuMapper.mapToLoginResponse(menuApiClient.getMenu());
    }
}
