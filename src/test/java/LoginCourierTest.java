import io.restassured.RestAssured;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import org.apache.commons.lang3.RandomStringUtils;
import org.example.model.Courier;
import org.example.steps.CourierSteps;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.notNullValue;

public class LoginCourierTest extends BaseTest {
    private CourierSteps courierSteps = new CourierSteps();
    private Courier courier;
    private String passwordOne;

    @Before
    public void setUp() {
        RestAssured.filters(new RequestLoggingFilter(), new ResponseLoggingFilter());
        courier = new Courier();
        courier.setLogin(RandomStringUtils.randomAlphabetic(8));
        courier.setPassword(RandomStringUtils.randomAlphabetic(8));
        courier.setFirstName(RandomStringUtils.randomAlphabetic(8));

        courierSteps.createCourier(courier);
        passwordOne = courier.getPassword();
    }


    @Test
    public void shouldLoginCourierTest() {
        courierSteps
                .login(courier)
                .statusCode(200)
                .body("id", notNullValue());
    }
    @Test
    public void shouldNotLoginWithoutLoginTest() {
        courier.setLogin(null);
        courierSteps
                .login(courier)
                .statusCode(400)
                .body("message", is("Недостаточно данных для входа"));
    }
    @Test
    public void shouldNotLoginWithoutPasswordTest() {
        courier.setPassword("");
        courierSteps
                .login(courier)
                .statusCode(400)
                .body("message", is("Недостаточно данных для входа"));
    }
    @Test
    public void shouldNotLoginWithIncorrectLoginTest() {
        courier.setLogin(RandomStringUtils.randomAlphabetic(12));
        courierSteps
                .login(courier)
                .statusCode(404)
                .body("message", is("Учетная запись не найдена"));
    }
    @Test
    public void shouldNotLoginWithIncorrectPasswordTest() {
        courier.setPassword(RandomStringUtils.randomAlphabetic(12));
        courierSteps
                .login(courier)
                .statusCode(404)
                .body("message", is("Учетная запись не найдена"));
    }


    @After
    public void tearDown() {
        courier.setPassword(passwordOne);
        Integer id = courierSteps
                .login(courier)
                .extract().body().path("id");
        courier.setId(id);
        if (id != null) {
            courierSteps.deleteCourier(courier);
        }
    }

}
