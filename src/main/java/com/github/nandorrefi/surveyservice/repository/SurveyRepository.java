package com.github.nandorrefi.surveyservice.repository;

import com.github.nandorrefi.surveyservice.entity.Survey;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SurveyRepository extends JpaRepository<Survey, Long> {
}

