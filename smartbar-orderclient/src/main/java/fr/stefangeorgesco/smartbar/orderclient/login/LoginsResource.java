package fr.stefangeorgesco.smartbar.orderclient.login;

import fr.stefangeorgesco.smartbar.orderclient.api.LoginsApi;
import io.smallrye.mutiny.Uni;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.rest.client.inject.RestClient;

public class LoginsResource implements LoginsApi {

    private final LoginService loginService;
    private final MenuApiClient menuApiClient;
    private final MenuMapper menuMapper;

    @Inject
    public LoginsResource(@RestClient MenuApiClient menuApiClient, MenuMapper menuMapper, LoginService loginService) {
        this.loginService = loginService;
        this.menuApiClient = menuApiClient;
        this.menuMapper = menuMapper;
    }

    @Override
    public Uni<Response> login(Long tableId) {
        final var loginResponseBodyUni = menuApiClient.getMenu().map(menuMapper::mapToLoginResponse)
                .flatMap(loginResponse -> loginService.createNewLogin(tableId)
                        .onItem()
                        .invoke(loginResponse::setLoginToken)
                        .replaceWith(Response.ok(loginResponse).build()));
        return loginService.hasLoginByTableId(tableId)
                .flatMap(hasLogin ->
                        Boolean.TRUE.equals(hasLogin) ? getTableAlreadyLoggedIn() : loginResponseBodyUni);
    }

    private Uni<? extends Response> getTableAlreadyLoggedIn() {
        return Uni.createFrom().item(Response.status(Response.Status.CONFLICT).build());
    }
}
