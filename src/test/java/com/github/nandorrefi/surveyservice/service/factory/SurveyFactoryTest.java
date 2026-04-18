package com.github.nandorrefi.surveyservice.service.factory;

import com.github.nandorrefi.surveyservice.domain.entity.Survey;
import com.github.nandorrefi.surveyservice.domain.presentation.SurveyDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SurveyFactoryTest {

    private SurveyFactory factory;

    @BeforeEach
    void setUp() {
        factory = new SurveyFactory();
    }

    @Test
    void mapsAllFieldsFromSurveyToDto() {
        Survey survey = Survey.builder()
                .id(1L)
                .name("Customer Satisfaction")
                .expectedCompletes(100)
                .completionPoints(50)
                .filteredPoints(10)
                .build();

        SurveyDto dto = factory.entityToDto(survey);

        assertThat(dto.getId()).isEqualTo(survey.getId());
        assertThat(dto.getName()).isEqualTo(survey.getName());
        assertThat(dto.getExpectedCompletes()).isEqualTo(survey.getExpectedCompletes());
        assertThat(dto.getCompletionPoints()).isEqualTo(survey.getCompletionPoints());
        assertThat(dto.getFilteredPoints()).isEqualTo(survey.getFilteredPoints());
    }

    @Test
    void mapsZeroPointsSurveyToDto() {
        Survey survey = Survey.builder()
                .id(2L)
                .name("Zero Points Survey")
                .expectedCompletes(0)
                .completionPoints(0)
                .filteredPoints(0)
                .build();

        SurveyDto dto = factory.entityToDto(survey);

        assertThat(dto.getExpectedCompletes()).isZero();
        assertThat(dto.getCompletionPoints()).isZero();
        assertThat(dto.getFilteredPoints()).isZero();
    }
}

