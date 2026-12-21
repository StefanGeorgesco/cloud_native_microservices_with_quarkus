package fr.stefangeorgesco.smartbar.orderclient.login.mongo;

import io.quarkus.mongodb.panache.reactive.ReactivePanacheMongoRepository;
import io.smallrye.mutiny.Multi;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class LoginRepository implements ReactivePanacheMongoRepository<Login> {

    public Multi<Login> findByTableId(final Long tableId) {
        return find("tableId", tableId).stream();
    }

    public Uni<Login> findByLoginToken(final String loginToken) {
        return find("token", loginToken).firstResult();
    }
}
