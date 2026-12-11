package fr.stefangeorgesco.smartbar.orderclient.login;

import io.smallrye.mutiny.Uni;

public interface LoginService {

    Uni<String> createNewLogin(final Long tableId);

    Uni<Boolean> hasLogin(final Long tableId);
}
