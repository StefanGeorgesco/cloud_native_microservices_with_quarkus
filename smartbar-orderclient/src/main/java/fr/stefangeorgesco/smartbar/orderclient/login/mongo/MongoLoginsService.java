package fr.stefangeorgesco.smartbar.orderclient.login.mongo;

import fr.stefangeorgesco.smartbar.orderclient.login.LoginService;
import io.quarkus.mongodb.reactive.ReactiveMongoClient;
import io.quarkus.mongodb.reactive.ReactiveMongoCollection;
import io.smallrye.mutiny.Uni;
//import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.bson.Document;

import java.time.Instant;
import java.util.UUID;

//@ApplicationScoped
public class MongoLoginsService implements LoginService {

    private final ReactiveMongoClient mongoClient;

    @Inject
    @SuppressWarnings("CdiInjectionPointsInspection")
    public MongoLoginsService(ReactiveMongoClient mongoClient) {
        this.mongoClient = mongoClient;
    }

    @Override
    public Uni<String> createNewLogin(Long tableId) {
        final var token = UUID.randomUUID().toString();
        final var expiresAt = Instant.now().plusSeconds(20);
        Document loginDocument = new Document()
                .append("tableId", tableId)
                .append("token", token)
                .append("expiresAt", expiresAt);
        return getLoginsCollection().insertOne(loginDocument).map(_ -> token);
    }

    @Override
    public Uni<Boolean> hasLogin(Long tableId) {
        return getLoginsCollection().find(new Document("tableId", tableId))
                .collect()
                .asList()
                .map(documents ->
                        documents
                                .stream()
                                .anyMatch(document ->
                                        document.getDate("expiresAt").toInstant().isAfter(Instant.now())));
    }

    private ReactiveMongoCollection<Document> getLoginsCollection() {
        return mongoClient.getDatabase("logins").getCollection("logins-timed");
    }
}
