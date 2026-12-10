package com.ovchiyan.raritytrivia.acceptance;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;

import com.ovchiyan.raritytrivia.support.TestSeed;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * A small HTTP client for the game API. Acceptance tests talk to the app only
 * through this class, the same way the page does.
 */
class GameApi {

    /** The status code and the JSON body of one response. */
    record ApiResponse(int status, JsonNode body) {
    }

    private final HttpClient http = HttpClient.newHttpClient();
    private final JsonMapper json = JsonMapper.builder().build();
    private final String baseUrl;

    GameApi(int port) {
        this.baseUrl = "http://localhost:" + port;
    }

    ApiResponse get(String path) {
        return send(HttpRequest.newBuilder(URI.create(baseUrl + path)).GET());
    }

    ApiResponse post(String path, Object body) {
        HttpRequest.BodyPublisher publisher = body == null
                ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(json.writeValueAsString(body));
        return send(HttpRequest.newBuilder(URI.create(baseUrl + path))
                .header("Content-Type", "application/json")
                .POST(publisher));
    }

    ApiResponse createGame(String category, String mode) {
        return post("/api/games", Map.of("category", category, "mode", mode));
    }

    ApiResponse startGame(String gameId) {
        return post("/api/games/" + gameId + "/start", null);
    }

    ApiResponse answer(String gameId, String answer) {
        return post("/api/games/" + gameId + "/answers", Map.of("answer", answer));
    }

    ApiResponse getGame(String gameId) {
        return get("/api/games/" + gameId);
    }

    /** Creates and starts a game in the Test category, and checks both calls worked. */
    PlayedGame startTestGame(String mode) {
        ApiResponse created = createGame(TestSeed.CATEGORY, mode);
        assertThat(created.status()).isEqualTo(201);
        String gameId = created.body().get("gameId").asString();

        ApiResponse started = startGame(gameId);
        assertThat(started.status()).isEqualTo(200);
        return new PlayedGame(this, gameId, started.body().get("question"));
    }

    private ApiResponse send(HttpRequest.Builder request) {
        try {
            HttpResponse<String> response = http.send(request.build(), HttpResponse.BodyHandlers.ofString());
            JsonNode body = response.body().isEmpty() ? null : json.readTree(response.body());
            return new ApiResponse(response.statusCode(), body);
        } catch (IOException e) {
            throw new IllegalStateException("HTTP call failed", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("HTTP call interrupted", e);
        }
    }
}
