package com.github.nandorrefi.surveyservice.domain.presentation;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SurveyDto {

    private Long id;
    private String name;
    private Integer expectedCompletes;
    private Integer completionPoints;
    private Integer filteredPoints;
}
