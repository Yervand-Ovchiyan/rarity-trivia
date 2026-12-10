package com.ovchiyan.raritytrivia.web;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ovchiyan.raritytrivia.game.AnswerResult;
import com.ovchiyan.raritytrivia.game.GameMode;
import com.ovchiyan.raritytrivia.game.GameService;
import com.ovchiyan.raritytrivia.game.GameSession;

import jakarta.validation.Valid;

/** The JSON API from section 10 of the design decisions. Errors are handled in ApiExceptionHandler. */
@RestController
@RequestMapping("/api")
public class GameController {

    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    @GetMapping("/options")
    public OptionsResponse options() {
        return new OptionsResponse(gameService.getCategories(), List.of(GameMode.values()));
    }

    @PostMapping("/games")
    public ResponseEntity<GameCreatedResponse> createGame(@Valid @RequestBody CreateGameRequest request) {
        GameSession session = gameService.createGame(request.category(), request.mode());
        URI location = URI.create("/api/games/" + session.getId());
        return ResponseEntity.created(location).body(new GameCreatedResponse(session.getId(), session.getStatus()));
    }

    @PostMapping("/games/{gameId}/start")
    public GameStartedResponse startGame(@PathVariable String gameId) {
        GameSession session = gameService.startGame(gameId);
        return new GameStartedResponse(session.getId(), session.getStatus(), QuestionResponse.currentOf(session));
    }

    @PostMapping("/games/{gameId}/answers")
    public AnswerResultResponse submitAnswer(@PathVariable String gameId,
            @Valid @RequestBody AnswerRequest request) {
        AnswerResult result = gameService.submitAnswer(gameId, request.answer());
        return AnswerResultResponse.from(result, gameService.getGame(gameId));
    }

    @GetMapping("/games/{gameId}")
    public GameSummaryResponse getGame(@PathVariable String gameId) {
        return GameSummaryResponse.from(gameService.getGame(gameId));
    }
}
