package fr.stefangeorgesco.smartbar.orderclient.login.mongo;

import fr.stefangeorgesco.smartbar.orderclient.login.LoginService;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import java.util.UUID;

@ApplicationScoped
public class MongoLoginService implements LoginService {

    private final LoginRepository loginRepository;

    @Inject
    public MongoLoginService(LoginRepository loginRepository) {
        this.loginRepository = loginRepository;
    }

    @Override
    public Uni<String> createNewLogin(Long tableId) {
        final var token = UUID.randomUUID().toString();
        final var expiresAt = Instant.now().plus(60, ChronoUnit.SECONDS);
        final var login = new Login(tableId, token, expiresAt);
        return loginRepository.persist(login).map(ignored -> token);
    }

    @Override
    public Uni<Boolean> hasLoginByTableId(Long tableId) {
        return loginRepository.findByTableId(tableId)
                .collect()
                .asList()
                .map(list -> list.stream().anyMatch(this::isValid));
    }

    @Override
    public Uni<Long> getTableIdByToken(String loginToken) {
        return loginRepository.findByLoginToken(loginToken).map(this::getTableIdIfValidOrElseNull);
    }

    private Long getTableIdIfValidOrElseNull(Login login) {
        return isValid(login) ? login.getTableId() : null;
    }

    private boolean isValid(Login login) {
        return Objects.nonNull(login) && login.getExpiresAt().isAfter(Instant.now());
    }
}
