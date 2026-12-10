package com.ovchiyan.raritytrivia.persistence;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import com.ovchiyan.raritytrivia.matching.AnswerMatcher;

import tools.jackson.databind.json.JsonMapper;

/**
 * Loads the seed file into the database when the app starts, but only if the
 * question table is empty. That way the counts keep growing between runs.
 * It runs once all beans exist and before the web server starts, so no request
 * can arrive while the tables are still empty.
 */
@Component
public class SeedLoader implements SmartInitializingSingleton {

    private static final Logger log = LoggerFactory.getLogger(SeedLoader.class);

    // The shape of the seed file. Jackson fills these records from the JSON.
    record SeedFile(String notice, List<SeedQuestion> questions) {}
    record SeedQuestion(String id, String category, String text, List<SeedAnswer> answers) {}
    record SeedAnswer(String name, List<String> aliases, int count) {}

    private final QuestionRepository questionRepository;
    private final AnswerMatcher answerMatcher;
    private final JsonMapper jsonMapper;
    private final Resource seedFile;

    public SeedLoader(QuestionRepository questionRepository, AnswerMatcher answerMatcher, JsonMapper jsonMapper,
            @Value("${how-rare.seed-file}") Resource seedFile) {
        this.questionRepository = questionRepository;
        this.answerMatcher = answerMatcher;
        this.jsonMapper = jsonMapper;
        this.seedFile = seedFile;
    }

    @Override
    public void afterSingletonsInstantiated() {
        load();
    }

    /** Fills the tables from the seed file if they are empty. The tests call this to reset the data. */
    public void load() {
        long existing = questionRepository.count();
        if (existing > 0) {
            log.info("Seed data skipped: the database already has {} questions.", existing);
            return;
        }

        List<Question> questions = new ArrayList<>();
        for (SeedQuestion seedQuestion : readSeedFile().questions()) {
            questions.add(toQuestion(seedQuestion));
        }
        questionRepository.saveAll(questions);
        log.info("Seed data loaded: {} questions from {}.", questions.size(), seedFile.getFilename());
    }

    private Question toQuestion(SeedQuestion seedQuestion) {
        Question question = new Question(seedQuestion.id(), seedQuestion.category(), seedQuestion.text());
        for (SeedAnswer seedAnswer : seedQuestion.answers()) {
            // Names and aliases go through the same cleanup links as typed answers,
            // so the lookup compares both sides in the same form.
            AnswerOption answer = question.addAnswer(
                    seedAnswer.name(), answerMatcher.clean(seedAnswer.name()), seedAnswer.count());
            for (String alias : seedAnswer.aliases()) {
                answer.addAlias(alias, answerMatcher.clean(alias));
            }
        }
        return question;
    }

    private SeedFile readSeedFile() {
        try (InputStream in = seedFile.getInputStream()) {
            return jsonMapper.readValue(in, SeedFile.class);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read the seed file " + seedFile, e);
        }
    }
}
