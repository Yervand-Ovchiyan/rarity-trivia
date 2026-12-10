package com.ovchiyan.raritytrivia.unit;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.text.Normalizer;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import tools.jackson.databind.json.JsonMapper;

/**
 * Checks the seed file against the rules in section 5 of docs/design-decisions.md.
 * It reads the JSON directly, so it needs no Spring context and runs fast.
 */
class SeedDataTest {

    private static final String NOTICE = "Starting counts generated for this game. Not real survey results.";

    // The shape of the seed file. Jackson fills these records from the JSON.
    record SeedFile(String notice, List<SeedQuestion> questions) {}
    record SeedQuestion(String id, String category, String text, List<SeedAnswer> answers) {}
    record SeedAnswer(String name, List<String> aliases, int count) {}

    private static SeedFile seed;
    private static SeedFile testSeed;

    @BeforeAll
    static void loadSeedFiles() throws IOException {
        seed = read("/seed/questions.json");
        testSeed = read("/seed/test-questions.json");
    }

    @Test
    void noticeIsPresent() {
        assertThat(seed.notice()).isEqualTo(NOTICE);
    }

    @Test
    void hasSixQuestionsInEachCategory() {
        Map<String, Integer> perCategory = new HashMap<>();
        for (SeedQuestion question : seed.questions()) {
            perCategory.merge(question.category(), 1, Integer::sum);
        }
        assertThat(perCategory).containsOnly(
                Map.entry("Geography", 6), Map.entry("Science", 6), Map.entry("Sports", 6));
    }

    @Test
    void questionIdsAreUnique() {
        Set<String> ids = new HashSet<>();
        for (SeedQuestion question : seed.questions()) {
            assertThat(ids.add(question.id())).as("duplicate id %s", question.id()).isTrue();
        }
    }

    @Test
    void everyQuestionHas15To120Answers() {
        for (SeedQuestion question : seed.questions()) {
            assertThat(question.answers()).as(question.id()).hasSizeBetween(15, 120);
        }
    }

    @Test
    void everyQuestionHasATotalCountFrom500To2000() {
        for (SeedQuestion question : seed.questions()) {
            assertThat(total(question)).as(question.id()).isBetween(500, 2000);
        }
    }

    @Test
    void countsAreNeverNegative() {
        for (SeedQuestion question : seed.questions()) {
            for (SeedAnswer answer : question.answers()) {
                assertThat(answer.count()).as("%s: %s", question.id(), answer.name()).isNotNegative();
            }
        }
    }

    @Test
    void everyQuestionHasAtLeastTwoAnswersInEachTier() {
        for (SeedQuestion question : seed.questions()) {
            int total = total(question);
            Map<String, Integer> perTier = new HashMap<>();
            for (SeedAnswer answer : question.answers()) {
                double percent = answer.count() * 100.0 / total;
                perTier.merge(tierFor(percent), 1, Integer::sum);
            }
            for (String tier : List.of("COMMON", "UNCOMMON", "RARE", "LEGENDARY")) {
                assertThat(perTier.getOrDefault(tier, 0)).as("%s: %s answers", question.id(), tier)
                        .isGreaterThanOrEqualTo(2);
            }
        }
    }

    @Test
    void everyQuestionHasAtLeastTwoZeroCounts() {
        for (SeedQuestion question : seed.questions()) {
            long zeros = question.answers().stream().filter(answer -> answer.count() == 0).count();
            assertThat(zeros).as(question.id()).isGreaterThanOrEqualTo(2);
        }
    }

    @Test
    void aliasesAreLowercase() {
        for (SeedQuestion question : seed.questions()) {
            for (SeedAnswer answer : question.answers()) {
                for (String alias : answer.aliases()) {
                    assertThat(alias).as("%s: %s", question.id(), answer.name())
                            .isEqualTo(alias.toLowerCase(Locale.ROOT));
                }
            }
        }
    }

    @Test
    void namesAndAliasesNeverClashAfterCleanup() {
        assertNoClashes(seed);
    }

    @Test
    void testSeedHasFiveQuestionsInTheTestCategory() {
        assertThat(testSeed.notice()).isEqualTo(NOTICE);
        assertThat(testSeed.questions()).hasSize(5);
        assertThat(testSeed.questions()).allMatch(question -> question.category().equals("Test"));
        assertNoClashes(testSeed);
    }

    /** Fails if two names or aliases in one question clean up to the same text. */
    private static void assertNoClashes(SeedFile file) {
        for (SeedQuestion question : file.questions()) {
            Map<String, String> owners = new HashMap<>();
            for (SeedAnswer answer : question.answers()) {
                Set<String> forms = new HashSet<>();
                forms.add(clean(answer.name()));
                for (String alias : answer.aliases()) {
                    assertThat(forms.add(clean(alias)))
                            .as("%s: alias '%s' repeats another form of %s", question.id(), alias, answer.name())
                            .isTrue();
                }
                for (String form : forms) {
                    String earlier = owners.putIfAbsent(form, answer.name());
                    assertThat(earlier).as("%s: '%s' is used by %s and %s", question.id(), form, earlier, answer.name())
                            .isNull();
                }
            }
        }
    }

    /**
     * Temporary copy of the answer cleanup from section 4, steps 1 to 3.
     * Prompt 04 adds the real cleanup code in the app.
     */
    static String clean(String text) {
        String result = text.trim().replaceAll("\\s+", " ");
        result = result.toLowerCase(Locale.ROOT);
        result = Normalizer.normalize(result, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        result = result.replaceAll("[^\\p{L}\\p{N} ]", " ");
        return result.trim().replaceAll("\\s+", " ");
    }

    /** Tier cutoffs from section 6. */
    private static String tierFor(double percent) {
        if (percent >= 15) {
            return "COMMON";
        }
        if (percent >= 5) {
            return "UNCOMMON";
        }
        if (percent >= 1) {
            return "RARE";
        }
        return "LEGENDARY";
    }

    private static int total(SeedQuestion question) {
        return question.answers().stream().mapToInt(SeedAnswer::count).sum();
    }

    private static SeedFile read(String path) throws IOException {
        try (InputStream in = SeedDataTest.class.getResourceAsStream(path)) {
            assertThat(in).as("missing %s", path).isNotNull();
            return JsonMapper.builder().build().readValue(in, SeedFile.class);
        }
    }
}
