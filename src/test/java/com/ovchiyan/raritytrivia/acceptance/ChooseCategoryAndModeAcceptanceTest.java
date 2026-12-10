package com.ovchiyan.raritytrivia.acceptance;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import tools.jackson.databind.JsonNode;

/** UC1 Choose category and mode. */
class ChooseCategoryAndModeAcceptanceTest extends AcceptanceTestBase {

    @Test
    void optionsListTheSeedCategoriesPlusMixedAndAllFourModes() {
        GameApi.ApiResponse response = api.get("/api/options");

        assertThat(response.status()).isEqualTo(200);
        assertThat(texts(response.body().get("categories"))).containsExactly("Test", "Mixed");
        assertThat(texts(response.body().get("modes"))).containsExactly("CLASSIC", "STREAK", "SPEED", "COMBO");
    }

    @Test
    void creatingAGameReturns201WithAGameIdInNotStarted() {
        GameApi.ApiResponse response = api.createGame("Test", "COMBO");

        assertThat(response.status()).isEqualTo(201);
        assertThat(response.body().get("gameId").asString()).isNotBlank();
        assertThat(response.body().get("state").asString()).isEqualTo("NOT_STARTED");
    }

    @Test
    void creatingAMixedGameWorks() {
        assertThat(api.createGame("Mixed", "CLASSIC").status()).isEqualTo(201);
    }

    @Test
    void unknownModeReturns400() {
        GameApi.ApiResponse response = api.createGame("Test", "TURBO");

        assertThat(response.status()).isEqualTo(400);
        assertThat(response.body().get("detail").asString()).isNotBlank();
    }

    @Test
    void missingCategoryReturns400() {
        GameApi.ApiResponse response = api.post("/api/games", Map.of("mode", "CLASSIC"));

        assertThat(response.status()).isEqualTo(400);
        assertThat(response.body().get("detail").asString()).contains("category");
    }

    @Test
    void unknownCategoryReturns400() {
        assertThat(api.createGame("Cooking", "CLASSIC").status()).isEqualTo(400);
    }

    private static List<String> texts(JsonNode array) {
        List<String> values = new ArrayList<>();
        for (int i = 0; i < array.size(); i++) {
            values.add(array.get(i).asString());
        }
        return values;
    }
}
