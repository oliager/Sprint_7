import io.restassured.RestAssured;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.RandomUtils;
import org.example.model.Order;
import org.example.steps.OrderSteps;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.time.LocalDate;

import static org.hamcrest.CoreMatchers.notNullValue;

@RunWith(Parameterized.class)
public class CreateOrderParameterizedTest extends BaseTest {
    private OrderSteps orderSteps = new OrderSteps();
    private Order order;
    private final String[] color;

    private Integer trackId;

    public CreateOrderParameterizedTest(String[] color) {
        this.color= color;
    }

    @Before
    public void setUp() {
        RestAssured.filters(new RequestLoggingFilter(), new ResponseLoggingFilter());
        order = new Order();

        order.setFirstName(RandomStringUtils.randomAlphabetic(8));
        order.setLastName(RandomStringUtils.randomAlphabetic(8));
        order.setAddress(RandomStringUtils.randomAlphabetic(8));
        order.setMetroStation(RandomStringUtils.randomAlphabetic(8));
        order.setPhone(RandomStringUtils.randomAlphabetic(8));
        order.setRentTime(RandomUtils.nextInt(1, 100));
        order.setDeliveryDate(LocalDate.now().toString());
        order.setComment(RandomStringUtils.randomAlphabetic(8));
        order.setColor(color);

    }
    @Parameterized.Parameters(name = "color: {0}")
    public static Object[][] getOrderData(){
        return new Object[][]{
                {new String[]{"BLACK"}},
                {new String[]{"GREY"}},
                {new String[]{"BLACK","GREY"}},
                {new String[]{""}}
        };
    }
    @Test
    public void shouldCreateOrder() {
        trackId = orderSteps
                .createOrder(order)
                .statusCode(201)
                .body("track", notNullValue())
                .extract().path("track");
        order.setTrack(trackId);
    }
    @After
    public void tearDown(){
        orderSteps.cancelOrder(order);
    }

}
