package com.ovchiyan.raritytrivia.persistence;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AliasRepository extends JpaRepository<Alias, Long> {

    Optional<Alias> findByAnswerOptionQuestionIdAndCleanedText(String questionId, String cleanedText);
}
