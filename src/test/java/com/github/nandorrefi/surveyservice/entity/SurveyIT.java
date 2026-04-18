package com.github.nandorrefi.surveyservice.entity;

import com.github.nandorrefi.surveyservice.domain.entity.Survey;
import com.github.nandorrefi.surveyservice.repository.SurveyRepository;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class SurveyIT {

    @Autowired
    private SurveyRepository surveyRepository;

    @Test
    void saveAndFindById() {
        Survey survey = Survey.builder()
                .id(1L)
                .name("Survey A")
                .expectedCompletes(30)
                .completionPoints(5)
                .filteredPoints(2)
                .build();

        surveyRepository.saveAndFlush(survey);

        Optional<Survey> savedSurvey = surveyRepository.findById(1L);
        assertThat(savedSurvey).isPresent();
        assertThat(savedSurvey.get().getName()).isEqualTo("Survey A");
        assertThat(savedSurvey.get().getExpectedCompletes()).isEqualTo(30);
        assertThat(savedSurvey.get().getCompletionPoints()).isEqualTo(5);
        assertThat(savedSurvey.get().getFilteredPoints()).isEqualTo(2);
    }

    @Test
    void rejectBlankName() {
        Survey survey = Survey.builder()
                .id(2L)
                .name("")
                .expectedCompletes(30)
                .completionPoints(5)
                .filteredPoints(2)
                .build();

        assertThatThrownBy(() -> surveyRepository.saveAndFlush(survey))
                .isInstanceOf(ConstraintViolationException.class);
    }

    @Test
    void rejectNegativeCompletionPoints() {
        Survey survey = Survey.builder()
                .id(3L)
                .name("Survey B")
                .expectedCompletes(30)
                .completionPoints(-1)
                .filteredPoints(2)
                .build();

        assertThatThrownBy(() -> surveyRepository.saveAndFlush(survey))
                .isInstanceOf(ConstraintViolationException.class);
    }

    @Test
    void rejectNegativeExpectedCompletes() {
        Survey survey = Survey.builder()
                .id(3L)
                .name("Survey B")
                .expectedCompletes(-1)
                .completionPoints(30)
                .filteredPoints(2)
                .build();

        assertThatThrownBy(() -> surveyRepository.saveAndFlush(survey))
                .isInstanceOf(ConstraintViolationException.class);
    }
}
