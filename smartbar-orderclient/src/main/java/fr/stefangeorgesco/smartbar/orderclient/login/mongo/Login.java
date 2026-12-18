package fr.stefangeorgesco.smartbar.orderclient.login.mongo;

import io.quarkus.mongodb.panache.common.MongoEntity;
import io.quarkus.mongodb.panache.reactive.ReactivePanacheMongoEntity;

import java.time.Instant;

@MongoEntity(database = "logins", collection = "logins-timed")
public class Login extends ReactivePanacheMongoEntity {

    public Long tableId;
    public String token;
    public Instant expiresAt;

    public Login() {
    }

    public Login(Long tableId, String token, Instant expiresAt) {
        this.tableId = tableId;
        this.token = token;
        this.expiresAt = expiresAt;
    }
}
