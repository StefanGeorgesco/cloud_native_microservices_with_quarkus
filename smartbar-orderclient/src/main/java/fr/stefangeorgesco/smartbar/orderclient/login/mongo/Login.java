package fr.stefangeorgesco.smartbar.orderclient.login.mongo;

import io.quarkus.mongodb.panache.common.MongoEntity;

import java.time.Instant;

@SuppressWarnings("unused")
@MongoEntity(database = "smartbar-oc", collection = "logins-timed")
public class Login {

    private Long tableId;
    private String token;
    private Instant expiresAt;

    public Login() {
    }

    public Login(Long tableId, String token, Instant expiresAt) {
        this.tableId = tableId;
        this.token = token;
        this.expiresAt = expiresAt;
    }

    public Long getTableId() {
        return tableId;
    }

    public void setTableId(Long tableId) {
        this.tableId = tableId;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }
}