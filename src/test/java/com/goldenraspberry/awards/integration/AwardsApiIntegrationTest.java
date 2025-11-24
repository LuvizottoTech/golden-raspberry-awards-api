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

/**
 * Testes de integração da API Golden Raspberry Awards
 * 
 * IMPORTANTE: Estes testes validam a integridade dos dados do arquivo movielist.csv.
 * Se o CSV for modificado de forma que altere os resultados (adicionar/remover vencedores,
 * alterar anos, mudar produtores), os testes FALHARÃO indicando que os dados foram alterados.
 * 
 * Valores esperados baseados no arquivo CSV padrão:
 * - Menor intervalo: 1 ano (Joel Silver: 1990 -> 1991)
 * - Maior intervalo: 13 anos (Matthew Vaughn: 2002 -> 2015)
 */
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
        assertNotNull(response.getMin(), "Min intervals should not be null");
        assertNotNull(response.getMax(), "Max intervals should not be null");
        assertFalse(response.getMin().isEmpty(), "Min intervals should not be empty");
        assertFalse(response.getMax().isEmpty(), "Max intervals should not be empty");
        
        // TESTE DE INTEGRIDADE: Validação baseada no arquivo movielist.csv
        // Se qualquer dado do CSV for alterado de forma que mude o resultado, este teste FALHARÁ
        
        // Validação do menor intervalo: Deve ser exatamente 1 ano
        int minIntervalValue = response.getMin().get(0).getInterval();
        assertEquals(1, minIntervalValue, 
            "FALHA DE INTEGRIDADE: O menor intervalo mudou! Esperado: 1 ano. " +
            "Verifique se o arquivo CSV foi modificado.");
        
        // Menor intervalo: Joel Silver (1990 -> 1991 = 1 ano)
        ProducerInterval joelSilver = response.getMin().stream()
            .filter(interval -> "Joel Silver".equals(interval.getProducer()))
            .findFirst()
            .orElse(null);
        
        assertNotNull(joelSilver, 
            "FALHA DE INTEGRIDADE: Joel Silver não encontrado nos intervalos mínimos! " +
            "Verifique se os filmes de 1990 e 1991 foram alterados no CSV.");
        assertEquals(1, joelSilver.getInterval(), 
            "FALHA DE INTEGRIDADE: Intervalo de Joel Silver mudou!");
        assertEquals(1990, joelSilver.getPreviousWin(), 
            "FALHA DE INTEGRIDADE: Ano da vitória anterior de Joel Silver mudou! Esperado: 1990");
        assertEquals(1991, joelSilver.getFollowingWin(), 
            "FALHA DE INTEGRIDADE: Ano da vitória seguinte de Joel Silver mudou! Esperado: 1991");
        
        // Validação do maior intervalo: Deve ser exatamente 13 anos
        int maxIntervalValue = response.getMax().get(0).getInterval();
        assertEquals(13, maxIntervalValue, 
            "FALHA DE INTEGRIDADE: O maior intervalo mudou! Esperado: 13 anos. " +
            "Verifique se o arquivo CSV foi modificado.");
        
        // Maior intervalo: Matthew Vaughn (2002 -> 2015 = 13 anos)
        ProducerInterval matthewVaughn = response.getMax().stream()
            .filter(interval -> "Matthew Vaughn".equals(interval.getProducer()))
            .findFirst()
            .orElse(null);
        
        assertNotNull(matthewVaughn, 
            "FALHA DE INTEGRIDADE: Matthew Vaughn não encontrado nos intervalos máximos! " +
            "Verifique se os filmes de 2002 e 2015 foram alterados no CSV.");
        assertEquals(13, matthewVaughn.getInterval(), 
            "FALHA DE INTEGRIDADE: Intervalo de Matthew Vaughn mudou!");
        assertEquals(2002, matthewVaughn.getPreviousWin(), 
            "FALHA DE INTEGRIDADE: Ano da vitória anterior de Matthew Vaughn mudou! Esperado: 2002");
        assertEquals(2015, matthewVaughn.getFollowingWin(), 
            "FALHA DE INTEGRIDADE: Ano da vitória seguinte de Matthew Vaughn mudou! Esperado: 2015");
        
        // Validação adicional: Verificar que todos os intervalos mínimos têm o mesmo valor
        response.getMin().forEach(interval -> 
            assertEquals(minIntervalValue, interval.getInterval(),
                "FALHA DE INTEGRIDADE: Todos os intervalos mínimos devem ter o mesmo valor!")
        );
        
        // Validação adicional: Verificar que todos os intervalos máximos têm o mesmo valor
        response.getMax().forEach(interval -> 
            assertEquals(maxIntervalValue, interval.getInterval(),
                "FALHA DE INTEGRIDADE: Todos os intervalos máximos devem ter o mesmo valor!")
        );
        
        // Validação de sanidade: min <= max
        assertTrue(minIntervalValue <= maxIntervalValue,
            "FALHA DE INTEGRIDADE: O intervalo mínimo não pode ser maior que o máximo!");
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
            .body("min", notNullValue())
            .body("max", notNullValue())
            .body("min", not(empty()))
            .body("max", not(empty()))
            .body("min[0].producer", notNullValue())
            .body("min[0].interval", notNullValue())
            .body("min[0].previousWin", notNullValue())
            .body("min[0].followingWin", notNullValue())
            .body("max[0].producer", notNullValue())
            .body("max[0].interval", notNullValue())
            .body("max[0].previousWin", notNullValue())
            .body("max[0].followingWin", notNullValue());
    }
    
    @Test
    @DisplayName("Should detect CSV file changes that affect results")
    void shouldDetectCsvFileChanges() {
        AwardIntervalResponse response = given()
            .contentType(ContentType.JSON)
        .when()
            .get("/producers/awards/intervals")
        .then()
            .statusCode(200)
        .extract()
            .as(AwardIntervalResponse.class);
        
        // Este teste garante que qualquer modificação no CSV que altere os resultados será detectada
        
        // Validação 1: Estrutura dos dados deve estar presente
        assertNotNull(response.getMin(), "CSV alterado: Dados mínimos ausentes");
        assertNotNull(response.getMax(), "CSV alterado: Dados máximos ausentes");
        assertFalse(response.getMin().isEmpty(), "CSV alterado: Nenhum intervalo mínimo encontrado");
        assertFalse(response.getMax().isEmpty(), "CSV alterado: Nenhum intervalo máximo encontrado");
        
        // Validação 2: Valores exatos esperados do CSV original
        // Se QUALQUER produtor vencedor for adicionado, removido ou alterado, este teste falhará
        assertEquals(1, response.getMin().get(0).getInterval(),
            "CSV MODIFICADO: O intervalo mínimo mudou de 1 ano! " +
            "Isso indica que produtores vencedores foram adicionados/removidos/alterados.");
        
        assertEquals(13, response.getMax().get(0).getInterval(),
            "CSV MODIFICADO: O intervalo máximo mudou de 13 anos! " +
            "Isso indica que produtores vencedores foram adicionados/removidos/alterados.");
        
        // Validação 3: Produtores específicos que devem existir
        // Se esses produtores forem removidos ou seus anos alterados, o teste falhará
        boolean hasJoelSilver = response.getMin().stream()
            .anyMatch(i -> "Joel Silver".equals(i.getProducer()) && 
                          i.getPreviousWin() == 1990 && 
                          i.getFollowingWin() == 1991);
        assertTrue(hasJoelSilver, 
            "CSV MODIFICADO: Joel Silver (1990-1991) não encontrado ou anos alterados!");
        
        boolean hasMatthewVaughn = response.getMax().stream()
            .anyMatch(i -> "Matthew Vaughn".equals(i.getProducer()) && 
                          i.getPreviousWin() == 2002 && 
                          i.getFollowingWin() == 2015);
        assertTrue(hasMatthewVaughn, 
            "CSV MODIFICADO: Matthew Vaughn (2002-2015) não encontrado ou anos alterados!");
        
        // Validação 4: Consistência matemática
        response.getMin().forEach(interval -> {
            int calculatedInterval = interval.getFollowingWin() - interval.getPreviousWin();
            assertEquals(interval.getInterval(), calculatedInterval,
                String.format("CSV MODIFICADO: Inconsistência nos dados de %s. " +
                    "Intervalo registrado (%d) não corresponde ao calculado (%d)",
                    interval.getProducer(), interval.getInterval(), calculatedInterval));
        });
        
        response.getMax().forEach(interval -> {
            int calculatedInterval = interval.getFollowingWin() - interval.getPreviousWin();
            assertEquals(interval.getInterval(), calculatedInterval,
                String.format("CSV MODIFICADO: Inconsistência nos dados de %s. " +
                    "Intervalo registrado (%d) não corresponde ao calculado (%d)",
                    interval.getProducer(), interval.getInterval(), calculatedInterval));
        });
    }
}
