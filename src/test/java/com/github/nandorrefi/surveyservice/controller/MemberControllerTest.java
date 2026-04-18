package com.github.nandorrefi.surveyservice.controller;

import com.github.nandorrefi.surveyservice.domain.presentation.PointDto;
import com.github.nandorrefi.surveyservice.domain.presentation.SurveyDto;
import com.github.nandorrefi.surveyservice.service.MemberService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.SliceImpl;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MemberController.class)
class MemberControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MemberService memberService;

    @Test
    void returnsCompletedSurveysForMember() throws Exception {
        SurveyDto dto = SurveyDto.builder().id(10L).name("Survey 01").expectedCompletes(30).completionPoints(5).filteredPoints(2).build();
        when(memberService.getCompletedSurveys(any(Long.class), any()))
                .thenReturn(new SliceImpl<>(List.of(dto), PageRequest.of(0, 10), false));

        mockMvc.perform(get("/api/v1/member/1/completed-surveys"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(10))
                .andExpect(jsonPath("$.content[0].name").value("Survey 01"))
                .andExpect(jsonPath("$.content[0].expectedCompletes").value(30))
                .andExpect(jsonPath("$.content[0].completionPoints").value(5))
                .andExpect(jsonPath("$.content[0].filteredPoints").value(2))
                .andExpect(jsonPath("$.last").value(true));
    }

    @Test
    void returnsEmptySliceWhenMemberHasNoCompletedSurveys() throws Exception {
        when(memberService.getCompletedSurveys(any(Long.class), any()))
                .thenReturn(new SliceImpl<>(List.of(), PageRequest.of(0, 10), false));

        mockMvc.perform(get("/api/v1/member/1/completed-surveys"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty());
    }

    @Test
    void returnsCollectedPointsForMember() throws Exception {
        PointDto dto = PointDto.builder().surveyId(10L).collectedPoints(5).build();
        when(memberService.getCollectedPoints(any(Long.class), any()))
                .thenReturn(new SliceImpl<>(List.of(dto), PageRequest.of(0, 10), false));

        mockMvc.perform(get("/api/v1/member/1/collected-points"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].surveyId").value(10))
                .andExpect(jsonPath("$.content[0].collectedPoints").value(5))
                .andExpect(jsonPath("$.last").value(true));
    }

    @Test
    void returnsEmptySliceWhenMemberHasNoCollectedPoints() throws Exception {
        when(memberService.getCollectedPoints(any(Long.class), any()))
                .thenReturn(new SliceImpl<>(List.of(), PageRequest.of(0, 10), false));

        mockMvc.perform(get("/api/v1/member/1/collected-points"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty());
    }
}
