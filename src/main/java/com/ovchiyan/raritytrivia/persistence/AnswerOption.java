package com.ovchiyan.raritytrivia.persistence;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/** One valid answer to a question, with how many players have given it so far. */
@Entity
@Table(name = "answer_options",
        uniqueConstraints = @UniqueConstraint(columnNames = {"question_id", "cleaned_name"}))
public class AnswerOption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "question_id")
    private Question question;

    /** The name shown to the player, for example "Côte d'Ivoire". */
    @Column(nullable = false)
    private String name;

    /** The name after cleanup, for example "cote d ivoire". Used for lookup. */
    @Column(name = "cleaned_name", nullable = false)
    private String cleanedName;

    @Column(name = "answer_count", nullable = false)
    private int answerCount;

    @OneToMany(mappedBy = "answerOption", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Alias> aliases = new ArrayList<>();

    /** JPA needs a no argument constructor. */
    protected AnswerOption() {
    }

    AnswerOption(Question question, String name, String cleanedName, int answerCount) {
        this.question = question;
        this.name = name;
        this.cleanedName = cleanedName;
        this.answerCount = answerCount;
    }

    /** Adds another accepted spelling, such as "ivory coast". Saving the answer saves the alias too. */
    public void addAlias(String text, String cleanedText) {
        aliases.add(new Alias(this, text, cleanedText));
    }

    /** Called after a player gives this answer. */
    public void incrementCount() {
        answerCount++;
    }

    public String getName() {
        return name;
    }

    public int getAnswerCount() {
        return answerCount;
    }
}
