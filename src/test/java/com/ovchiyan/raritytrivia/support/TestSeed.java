package com.ovchiyan.raritytrivia.support;

import java.util.Map;

/**
 * Facts about src/test/resources/seed/test-questions.json that tests rely on.
 * Every test question has a total count of 200, so the rarity percent is the count divided by 2.
 *
 * Tier picks (count, percent): COMMON 100 (50.0), UNCOMMON 25 (12.5), RARE 6 (3.0), LEGENDARY 1 (0.5).
 */
public final class TestSeed {

    public static final String CATEGORY = "Test";
    public static final int QUESTIONS_PER_GAME = 5;

    public static final String NORTH_AMERICA = "test-north-america";
    public static final String AFRICA = "test-africa";
    public static final String ELEMENT = "test-element";
    public static final String PLANET = "test-planet";
    public static final String RAINBOW = "test-rainbow";

    /** An answer that no test question accepts. */
    public static final String INVALID_ANSWER = "not a real answer";

    private static final Map<String, Map<String, String>> ANSWERS_BY_TIER = Map.of(
            NORTH_AMERICA, Map.of("COMMON", "United States", "UNCOMMON", "Mexico", "RARE", "Jamaica",
                    "LEGENDARY", "Belize"),
            AFRICA, Map.of("COMMON", "Nigeria", "UNCOMMON", "Kenya", "RARE", "Côte d'Ivoire",
                    "LEGENDARY", "Eswatini"),
            ELEMENT, Map.of("COMMON", "Oxygen", "UNCOMMON", "Carbon", "RARE", "Sulfur", "LEGENDARY", "Thulium"),
            PLANET, Map.of("COMMON", "Earth", "UNCOMMON", "Jupiter", "RARE", "Venus", "LEGENDARY", "Uranus"),
            RAINBOW, Map.of("COMMON", "Red", "UNCOMMON", "Green", "RARE", "Orange", "LEGENDARY", "Indigo"));

    /** The expected rarity percent for each tier pick above, on a fresh test seed. */
    public static final Map<String, Double> PERCENT_BY_TIER =
            Map.of("COMMON", 50.0, "UNCOMMON", 12.5, "RARE", 3.0, "LEGENDARY", 0.5);

    /** Base points from section 6 of the design decisions. */
    public static final Map<String, Integer> BASE_POINTS_BY_TIER =
            Map.of("COMMON", 10, "UNCOMMON", 25, "RARE", 50, "LEGENDARY", 100);

    private TestSeed() {
    }

    /** An answer to the given question that lands in the given tier, for example ("test-planet", "RARE"). */
    public static String answerFor(String questionId, String tier) {
        return ANSWERS_BY_TIER.get(questionId).get(tier);
    }
}
