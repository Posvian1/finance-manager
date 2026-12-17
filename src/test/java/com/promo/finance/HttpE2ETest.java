package com.promo.finance;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;

public class HttpE2ETest {

    private static final int PORT = 18080;
    private static final HttpClient CLIENT = HttpClient.newHttpClient();

    @BeforeAll
    static void startServer() throws Exception {
        HttpApiServer.start(PORT);
    }

    @AfterAll
    static void stopServer() {
        HttpApiServer.stop();
    }

    @Test
    void e2eUserScenario() throws Exception {
        HttpResponse<String> health = CLIENT.send(
                HttpRequest.newBuilder(URI.create("http://localhost:" + PORT + "/health")).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(200, health.statusCode());
        assertEquals("OK", health.body());

        CLIENT.send(HttpRequest.newBuilder(URI.create("http://localhost:" + PORT + "/reset")).GET().build(),
                HttpResponse.BodyHandlers.ofString());

        CLIENT.send(HttpRequest.newBuilder(URI.create("http://localhost:" + PORT + "/income?category=salary&amount=100000")).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        CLIENT.send(HttpRequest.newBuilder(URI.create("http://localhost:" + PORT + "/expense?category=food&amount=25000")).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        CLIENT.send(HttpRequest.newBuilder(URI.create("http://localhost:" + PORT + "/expense?category=transport&amount=5000")).GET().build(),
                HttpResponse.BodyHandlers.ofString());

        HttpResponse<String> report = CLIENT.send(
                HttpRequest.newBuilder(URI.create("http://localhost:" + PORT + "/report")).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(200, report.statusCode());
        assertTrue(report.body().contains("\"totalIncome\": 100000.0"));
        assertTrue(report.body().contains("\"totalExpense\": 30000.0"));
        assertTrue(report.body().contains("\"balance\": 70000.0"));
    }
}