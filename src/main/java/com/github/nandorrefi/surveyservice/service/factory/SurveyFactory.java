package com.github.nandorrefi.surveyservice.service.factory;

import com.github.nandorrefi.surveyservice.domain.entity.Survey;
import com.github.nandorrefi.surveyservice.domain.presentation.SurveyDto;
import org.springframework.stereotype.Component;

@Component
public class SurveyFactory {

    public SurveyDto entityToDto(Survey survey) {
        return SurveyDto.builder()
                .id(survey.getId())
                .name(survey.getName())
                .expectedCompletes(survey.getExpectedCompletes())
                .completionPoints(survey.getCompletionPoints())
                .filteredPoints(survey.getFilteredPoints())
                .build();
    }
}

