import io.restassured.RestAssured;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.RandomUtils;
import org.example.model.Courier;
import org.example.model.Order;
import org.example.steps.CourierSteps;
import org.example.steps.OrderSteps;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.time.LocalDate;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.*;

public class GetListOfOrdersTest extends BaseTest {

    private OrderSteps orderSteps = new OrderSteps();
    private CourierSteps courierSteps = new CourierSteps();
    private Courier courier;
    private Integer idCourier;
    private Order order;

    @Before
    public void setUp() {
        RestAssured.filters(new RequestLoggingFilter(), new ResponseLoggingFilter());

        courier = new Courier();
        courier.setLogin(RandomStringUtils.randomAlphabetic(8));
        courier.setPassword(RandomStringUtils.randomAlphabetic(8));
        courier.setFirstName(RandomStringUtils.randomAlphabetic(8));

        order = new Order();
        order.setFirstName(RandomStringUtils.randomAlphabetic(8));
        order.setLastName(RandomStringUtils.randomAlphabetic(8));
        order.setAddress(RandomStringUtils.randomAlphabetic(8));
        order.setMetroStation(RandomStringUtils.randomAlphabetic(8));
        order.setPhone(RandomStringUtils.randomAlphabetic(8));
        order.setRentTime(RandomUtils.nextInt(1, 100));
        order.setDeliveryDate(LocalDate.now().toString());
        order.setComment(RandomStringUtils.randomAlphabetic(8));
        order.setColor(new String[]{""});

    }

    @Test
    public void shouldReturnListOfOrders() {
        courierSteps
                .createCourier(courier);
        //Сохраняем id курьера
        idCourier =   courierSteps
                .login(courier)
                .extract().body().path("id");

        //Сохраняем track заказа
        Integer track = orderSteps
                .createOrder(order).extract().path("track");
        order.setTrack(track);

        //Сохраняем id заказа чтобы добавить его курьеру
        Integer orderId = orderSteps
                .getOrderByTrack(order)
                        .extract().body().path("order.id");

        //Добавляем созданный заказ с полученным id нужному курьеру по его id
        orderSteps.addOrderToCourier(orderId,idCourier);

        // Проверяем список заказов у курьера по его id
        orderSteps.getCourierOrders(idCourier)
                .assertThat()
                .statusCode(200)
                .body("orders.track", hasItem(track));
    }

    @After
    public void tearDown() {

        courier.setId(idCourier);
        courierSteps.deleteCourier(courier);
        orderSteps.cancelOrder(order);

    }
}

