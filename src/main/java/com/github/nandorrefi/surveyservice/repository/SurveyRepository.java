package com.github.nandorrefi.surveyservice.repository;

import com.github.nandorrefi.surveyservice.domain.entity.Survey;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SurveyRepository extends JpaRepository<Survey, Long> {
}

