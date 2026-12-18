package fr.stefangeorgesco.smartbar.orderclient.login.mongo;

import fr.stefangeorgesco.smartbar.orderclient.login.LoginService;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.Instant;
import java.util.UUID;

@ApplicationScoped
public class MongoPanacheLoginsService implements LoginService {

    @Override
    public Uni<String> createNewLogin(Long tableId) {
        final var token = UUID.randomUUID().toString();
        final var expiresAt = Instant.now().plusSeconds(20);
        final var login = new Login(tableId, token, expiresAt);
        return login.persist().replaceWith(token);
    }

    @Override
    public Uni<Boolean> hasLogin(Long tableId) {
        return Login.<Login>stream("tableId", tableId)
                .collect()
                .asList()
                .map(logins ->
                        logins.stream().anyMatch(login -> login.expiresAt.isAfter(Instant.now())));
    }
}
