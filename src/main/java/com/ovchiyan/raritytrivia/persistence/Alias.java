package com.ovchiyan.raritytrivia.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Another accepted way to write an answer, for example "usa" for "United States". */
@Entity
@Table(name = "aliases")
public class Alias {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "answer_option_id")
    private AnswerOption answerOption;

    @Column(nullable = false)
    private String text;

    @Column(name = "cleaned_text", nullable = false)
    private String cleanedText;

    /** JPA needs a no argument constructor. */
    protected Alias() {
    }

    Alias(AnswerOption answerOption, String text, String cleanedText) {
        this.answerOption = answerOption;
        this.text = text;
        this.cleanedText = cleanedText;
    }

    public AnswerOption getAnswerOption() {
        return answerOption;
    }
}
