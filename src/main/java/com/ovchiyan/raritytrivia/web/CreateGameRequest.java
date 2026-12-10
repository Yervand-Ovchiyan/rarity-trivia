package com.ovchiyan.raritytrivia.web;

import com.ovchiyan.raritytrivia.game.GameMode;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Body of POST /api/games, for example { "category": "Geography", "mode": "COMBO" }. */
public record CreateGameRequest(@NotBlank String category, @NotNull GameMode mode) {
}
