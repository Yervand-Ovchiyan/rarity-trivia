package com.ovchiyan.raritytrivia.web;

import java.util.List;

import com.ovchiyan.raritytrivia.game.GameMode;

/** Body of GET /api/options: what the setup form can offer. */
public record OptionsResponse(List<String> categories, List<GameMode> modes) {
}
