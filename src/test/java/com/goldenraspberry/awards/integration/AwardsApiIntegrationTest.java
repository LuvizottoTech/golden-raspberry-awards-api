package com.goldenraspberry.awards.integration;

import com.goldenraspberry.awards.domain.model.AwardIntervalResponse;
import com.goldenraspberry.awards.domain.model.ProducerInterval;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@DisplayName("Golden Raspberry Awards API Integration Tests")
class AwardsApiIntegrationTest {
    
    @LocalServerPort
    private int port;
    
    @BeforeEach
    void setUp() {
        RestAssured.port = port;
        RestAssured.basePath = "/api/v1";
    }
    
    @Test
    @DisplayName("Should return HTTP 200 when requesting producer award intervals")
    void shouldReturnOkWhenRequestingProducerIntervals() {
        given()
            .contentType(ContentType.JSON)
        .when()
            .get("/producers/awards/intervals")
        .then()
            .statusCode(200)
            .contentType(ContentType.JSON);
    }
    
    @Test
    @DisplayName("Should return response with min and max fields")
    void shouldReturnResponseWithMinAndMaxFields() {
        given()
            .contentType(ContentType.JSON)
        .when()
            .get("/producers/awards/intervals")
        .then()
            .statusCode(200)
            .body("min", notNullValue())
            .body("max", notNullValue())
            .body("min", isA(java.util.List.class))
            .body("max", isA(java.util.List.class));
    }
    
    @Test
    @DisplayName("Should return producer with minimum interval between awards")
    void shouldReturnProducerWithMinimumInterval() {
        AwardIntervalResponse response = given()
            .contentType(ContentType.JSON)
        .when()
            .get("/producers/awards/intervals")
        .then()
            .statusCode(200)
        .extract()
            .as(AwardIntervalResponse.class);
        
        assertNotNull(response);
        assertNotNull(response.getMin());
        assertFalse(response.getMin().isEmpty(), "Min intervals should not be empty");
        
        if (response.getMin().size() > 1) {
            int firstInterval = response.getMin().get(0).getInterval();
            response.getMin().forEach(interval -> 
                assertEquals(firstInterval, interval.getInterval(), 
                    "All min intervals should have the same value")
            );
        }
        
        ProducerInterval minInterval = response.getMin().get(0);
        assertNotNull(minInterval.getProducer());
        assertNotNull(minInterval.getInterval());
        assertNotNull(minInterval.getPreviousWin());
        assertNotNull(minInterval.getFollowingWin());
        assertTrue(minInterval.getInterval() > 0, "Interval should be positive");
        assertEquals(minInterval.getFollowingWin() - minInterval.getPreviousWin(), 
            minInterval.getInterval(), "Interval should match year difference");
    }
    
    @Test
    @DisplayName("Should return producer with maximum interval between awards")
    void shouldReturnProducerWithMaximumInterval() {
        AwardIntervalResponse response = given()
            .contentType(ContentType.JSON)
        .when()
            .get("/producers/awards/intervals")
        .then()
            .statusCode(200)
        .extract()
            .as(AwardIntervalResponse.class);
        
        assertNotNull(response);
        assertNotNull(response.getMax());
        assertFalse(response.getMax().isEmpty(), "Max intervals should not be empty");
        
        if (response.getMax().size() > 1) {
            int firstInterval = response.getMax().get(0).getInterval();
            response.getMax().forEach(interval -> 
                assertEquals(firstInterval, interval.getInterval(), 
                    "All max intervals should have the same value")
            );
        }
        
        ProducerInterval maxInterval = response.getMax().get(0);
        assertNotNull(maxInterval.getProducer());
        assertNotNull(maxInterval.getInterval());
        assertNotNull(maxInterval.getPreviousWin());
        assertNotNull(maxInterval.getFollowingWin());
        assertTrue(maxInterval.getInterval() > 0, "Interval should be positive");
        assertEquals(maxInterval.getFollowingWin() - maxInterval.getPreviousWin(), 
            maxInterval.getInterval(), "Interval should match year difference");
    }
    
    @Test
    @DisplayName("Should ensure min interval is less than or equal to max interval")
    void shouldEnsureMinIntervalIsLessThanOrEqualToMaxInterval() {
        AwardIntervalResponse response = given()
            .contentType(ContentType.JSON)
        .when()
            .get("/producers/awards/intervals")
        .then()
            .statusCode(200)
        .extract()
            .as(AwardIntervalResponse.class);
        
        assertNotNull(response);
        
        if (!response.getMin().isEmpty() && !response.getMax().isEmpty()) {
            int minInterval = response.getMin().get(0).getInterval();
            int maxInterval = response.getMax().get(0).getInterval();
            
            assertTrue(minInterval <= maxInterval, 
                "Minimum interval should be less than or equal to maximum interval");
        }
    }
    
    @Test
    @DisplayName("Should verify data integrity with known test data")
    void shouldVerifyDataIntegrityWithTestData() {
        AwardIntervalResponse response = given()
            .contentType(ContentType.JSON)
        .when()
            .get("/producers/awards/intervals")
        .then()
            .statusCode(200)
        .extract()
            .as(AwardIntervalResponse.class);
        
        assertNotNull(response);
        
        boolean foundAllanCarr = response.getMin().stream()
            .anyMatch(interval -> "Allan Carr".equals(interval.getProducer()) && 
                                 interval.getInterval() == 4) ||
            response.getMax().stream()
            .anyMatch(interval -> "Allan Carr".equals(interval.getProducer()) && 
                                 interval.getInterval() == 4);
        
        assertTrue(foundAllanCarr, "Should find Allan Carr with 4 year interval");
    }
    
    @Test
    @DisplayName("Should return valid JSON structure matching specification")
    void shouldReturnValidJsonStructure() {
        given()
            .contentType(ContentType.JSON)
        .when()
            .get("/producers/awards/intervals")
        .then()
            .statusCode(200)
            .body("min[0].producer", notNullValue())
            .body("min[0].interval", notNullValue())
            .body("min[0].previousWin", notNullValue())
            .body("min[0].followingWin", notNullValue())
            .body("max[0].producer", notNullValue())
            .body("max[0].interval", notNullValue())
            .body("max[0].previousWin", notNullValue())
            .body("max[0].followingWin", notNullValue());
    }
}
