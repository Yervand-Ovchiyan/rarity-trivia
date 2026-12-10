package com.ovchiyan.raritytrivia.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Body of POST /api/games/{gameId}/answers, for example { "answer": "kenya" }. */
public record AnswerRequest(@NotBlank @Size(max = 200) String answer) {
}
