package com.ovchiyan.raritytrivia.persistence;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AnswerOptionRepository extends JpaRepository<AnswerOption, Long> {

    Optional<AnswerOption> findByQuestionIdAndCleanedName(String questionId, String cleanedName);

    /** The total count of all answers to one question. */
    @Query("select coalesce(sum(a.answerCount), 0) from AnswerOption a where a.question.id = :questionId")
    long sumCountsByQuestionId(@Param("questionId") String questionId);
}
