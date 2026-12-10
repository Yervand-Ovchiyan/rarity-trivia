package com.ovchiyan.raritytrivia.web;

import com.ovchiyan.raritytrivia.game.GameStatus;

/** Body of POST /api/games. */
public record GameCreatedResponse(String gameId, GameStatus state) {
}
