package org.example.steps;

import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;

import org.example.model.Order;

import static io.restassured.RestAssured.given;

public class OrderSteps {
    @Step("Создается заказ")
    public ValidatableResponse createOrder(Order order) {
        return given()
                .body(order)
                .when()
                .post("/api/v1/orders")
                .then();

    }
    @Step("Отменяется заказ")
    public ValidatableResponse cancelOrder(Order order) {
        return given()
                .body(order)
                .when()
                .put("/api/v1/orders/cancel")
                .then();
    }

    @Step("Получение заказа по его track")
    public ValidatableResponse getOrderByTrack(Order order) {
        return given()
                .pathParams("track", order.getTrack())
                .get("/api/v1/orders/track?t={track}")
                .then();
    }

    @Step("Курьеру добавляется заказ")
    public void addOrderToCourier(Integer orderId, Integer idCourier){
         given()
                .pathParams("idOrd", orderId,"idCour", idCourier)
                .put("/api/v1/orders/accept/{idOrd}?courierId={idCour}");
    }

    @Step("Получение списка заказов курьера")
    public ValidatableResponse getCourierOrders(Integer idCourier){
        return given()
                .pathParams("courierId", idCourier)
                .get("/api/v1/orders?courierId={courierId}")
                .then();
    }
}
