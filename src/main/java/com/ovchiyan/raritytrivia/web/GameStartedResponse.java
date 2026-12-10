package com.ovchiyan.raritytrivia.web;

import com.ovchiyan.raritytrivia.game.GameStatus;

/** Body of POST /api/games/{gameId}/start. */
public record GameStartedResponse(String gameId, GameStatus state, QuestionResponse question) {
}
