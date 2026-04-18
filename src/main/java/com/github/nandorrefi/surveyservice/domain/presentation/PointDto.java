package com.github.nandorrefi.surveyservice.domain.presentation;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PointDto {
    private Long surveyId;
    private Integer collectedPoints;
}
