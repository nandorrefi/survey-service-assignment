package com.github.nandorrefi.surveyservice.controller;

import com.github.nandorrefi.surveyservice.domain.presentation.MemberDto;
import com.github.nandorrefi.surveyservice.domain.presentation.SurveyStatisticsDto;
import com.github.nandorrefi.surveyservice.service.SurveyService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/survey")
public class SurveyController {
    private final SurveyService surveyService;

    // Task 2a
    @GetMapping("/{surveyId}/completed-by")
    public Slice<MemberDto> getMembersWhoCompletedSurvey(@PathVariable("surveyId") long surveyId, Pageable pageable) {
        return surveyService.getMembersWhoCompletedSurvey(surveyId, pageable);
    }

    // Task 2d
    @GetMapping("/{surveyId}/eligible-members")
    public Slice<MemberDto> getEligibleMembers(@PathVariable("surveyId") long surveyId, Pageable pageable) {
        return surveyService.getEligibleMembers(surveyId, pageable);
    }

    // Task 2e
    @GetMapping("/statistics")
    public Slice<SurveyStatisticsDto> getStatistics(Pageable pageable) {
        return surveyService.getStatistics(pageable);
    }
}
