package fr.stefangeorgesco.smartbar.orderclient.login.redis;

import fr.stefangeorgesco.smartbar.orderclient.login.LoginService;
import io.quarkus.redis.client.RedisClientName;
import io.quarkus.redis.datasource.ReactiveRedisDataSource;
import io.quarkus.redis.datasource.keys.ReactiveKeyCommands;
import io.quarkus.redis.datasource.value.ReactiveValueCommands;
import io.smallrye.mutiny.Uni;
//import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.UUID;

//    Also see the low-level API implementation with io.vertx.redis.client.RedisAPI at
//    https://github.com/Ansics24/quarkus-by-example/blob/main/smartbar-orderclient/src/main/java/de/schulte/smartbar/orderclient/login/redis/RedisLoginService.java
//    The low-level API is more flexible, but the Quarkus Redis extension provides a higher-level API that is easier to use and more type-safe.

//@ApplicationScoped
public class RedisLoginsService implements LoginService {

    private final ReactiveKeyCommands<Long> keys;
    private final ReactiveValueCommands<Long, String> tokens;

    @Inject
    @SuppressWarnings("CdiInjectionPointsInspection")
    public RedisLoginsService(@RedisClientName("logins") ReactiveRedisDataSource reactiveRedisDataSource) {
        this.keys = reactiveRedisDataSource.key(Long.class);
        this.tokens = reactiveRedisDataSource.value(Long.class, String.class);
    }


    @Override
    public Uni<String> createNewLogin(Long tableId) {
        String token = UUID.randomUUID().toString();
        return tokens.set(tableId, token)
                .chain(_ -> keys.expire(tableId, 20))
                .replaceWith(token);
    }

    @Override
    public Uni<Boolean> hasLogin(Long tableId) {
        return keys.exists(tableId);
    }
}
