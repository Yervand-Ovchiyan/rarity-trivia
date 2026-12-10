package com.ovchiyan.raritytrivia.persistence;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

/** One trivia question, such as "Name a country in Africa.", with its list of valid answers. */
@Entity
@Table(name = "questions")
public class Question {

    /** The id from the seed file, for example "africa-country". */
    @Id
    private String id;

    @Column(nullable = false)
    private String category;

    @Column(nullable = false, length = 500)
    private String text;

    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AnswerOption> answers = new ArrayList<>();

    /** JPA needs a no argument constructor. */
    protected Question() {
    }

    public Question(String id, String category, String text) {
        this.id = id;
        this.category = category;
        this.text = text;
    }

    /** Adds a valid answer to this question. Saving the question saves the answer too. */
    public AnswerOption addAnswer(String name, String cleanedName, int count) {
        AnswerOption answer = new AnswerOption(this, name, cleanedName, count);
        answers.add(answer);
        return answer;
    }

    public String getId() {
        return id;
    }

    public String getCategory() {
        return category;
    }

    public String getText() {
        return text;
    }
}
