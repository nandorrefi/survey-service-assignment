package com.github.nandorrefi.surveyservice.controller;

import com.github.nandorrefi.surveyservice.domain.presentation.PointDto;
import com.github.nandorrefi.surveyservice.domain.presentation.SurveyDto;
import com.github.nandorrefi.surveyservice.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/member")
public class MemberController {
    private final MemberService memberService;

    @GetMapping("/{memberId}/completed-surveys")
    public Slice<SurveyDto> getCompletedSurveysByMember(@PathVariable("memberId") Long memberId, Pageable pageable) {
        return memberService.getCompletedSurveys(memberId, pageable);
    }

    @GetMapping("/{memberId}/collected-points")
    public Slice<PointDto> getCollectedPointsByMember(@PathVariable("memberId") Long memberId, Pageable pageable) {
        return memberService.getCollectedPoints(memberId, pageable);
    }
}
