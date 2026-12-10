package com.ovchiyan.raritytrivia.persistence;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface QuestionRepository extends JpaRepository<Question, String> {

    List<Question> findByCategoryOrderByIdAsc(String category);

    List<Question> findAllByOrderByIdAsc();

    @Query("select distinct q.category from Question q order by q.category")
    List<String> findCategories();
}
