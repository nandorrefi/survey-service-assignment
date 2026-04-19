package com.github.nandorrefi.surveyservice.domain.presentation;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SurveyStatisticsDto {
    private Long id;
    private String name;
    private Integer numberOfCompletes;
    private Integer numberOfFilteredParticipants;
    private Integer numberOfRejectedParticipants;
    private Double averageTimeSpentOnSurvey;
}
