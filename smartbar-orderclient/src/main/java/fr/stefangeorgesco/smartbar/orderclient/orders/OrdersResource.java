package fr.stefangeorgesco.smartbar.orderclient.orders;

import fr.stefangeorgesco.smartbar.orderclient.api.OrdersApi;
import fr.stefangeorgesco.smartbar.orderclient.api.model.PlaceOrderRequest;
import fr.stefangeorgesco.smartbar.orderclient.login.LoginService;
import io.smallrye.mutiny.Uni;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;

import java.util.Objects;

public class OrdersResource implements OrdersApi {

    private final LoginService loginService;

    @Inject
    public OrdersResource(LoginService loginService) {
        this.loginService = loginService;
    }

    @Override
    public Uni<Response> getOrderDetails(String loginToken, String orderId) {
        // TODO: Implement this method to retrieve order details based on the login token and order ID.
        return null;
    }

    @Override
    public Uni<Response> listOrders(String loginToken) {
        // TODO: Implement this method to list orders based on the login token.
        return null;
    }

    @Override
    public Uni<Response> placeOrder(String loginToken, PlaceOrderRequest placeOrderRequest) {
        return this.loginService.getTableIdByToken(loginToken).chain(tableId -> {
            if (Objects.nonNull(tableId)) {
                return this.mapAndStore(placeOrderRequest, tableId);
            } else {
                return this.notAllowed();
            }
        });
    }

    private Uni<Response> mapAndStore(PlaceOrderRequest placeOrderRequest, Long tableId) {
        final var order = new Order();
        order.orderPositions = placeOrderRequest.getItems().stream().map(item ->
                new OrderPosition(item.getArticleId(), item.getQuantity(), item.getPrice())).toList();
        order.tableId = tableId;
        return order.persist().map(_ -> Response.ok().build());
    }

    private Uni<Response> notAllowed() {
        return Uni.createFrom().item(Response.status(Response.Status.UNAUTHORIZED).build());
    }
}
