package com.github.nandorrefi.surveyservice.controller;

import com.github.nandorrefi.surveyservice.domain.presentation.MemberDto;
import com.github.nandorrefi.surveyservice.domain.presentation.SurveyStatisticsDto;
import com.github.nandorrefi.surveyservice.service.SurveyService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.SliceImpl;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SurveyController.class)
class SurveyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SurveyService surveyService;

    @Test
    void returnsMembersWhoCompletedSurvey() throws Exception {
        MemberDto dto = MemberDto.builder().id(1L).fullName("Jane Doe").emailAddress("jane@example.com").isActive(true).build();
        when(surveyService.getMembersWhoCompletedSurvey(any(Long.class), any()))
                .thenReturn(new SliceImpl<>(List.of(dto), PageRequest.of(0, 10), false));

        mockMvc.perform(get("/api/v1/survey/10/completed-by"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].fullName").value("Jane Doe"))
                .andExpect(jsonPath("$.content[0].emailAddress").value("jane@example.com"))
                .andExpect(jsonPath("$.content[0].isActive").value(true))
                .andExpect(jsonPath("$.last").value(true));
    }

    @Test
    void returnsEmptySliceWhenNoMembersCompletedSurvey() throws Exception {
        when(surveyService.getMembersWhoCompletedSurvey(any(Long.class), any()))
                .thenReturn(new SliceImpl<>(List.of(), PageRequest.of(0, 10), false));

        mockMvc.perform(get("/api/v1/survey/10/completed-by"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty());
    }

    @Test
    void returnsEligibleMembers() throws Exception {
        MemberDto dto = MemberDto.builder().id(1L).fullName("Jane Doe").emailAddress("jane@example.com").isActive(true).build();
        when(surveyService.getEligibleMembers(any(Long.class), any()))
                .thenReturn(new SliceImpl<>(List.of(dto), PageRequest.of(0, 10), false));

        mockMvc.perform(get("/api/v1/survey/10/eligible-members"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].fullName").value("Jane Doe"))
                .andExpect(jsonPath("$.content[0].emailAddress").value("jane@example.com"))
                .andExpect(jsonPath("$.content[0].isActive").value(true))
                .andExpect(jsonPath("$.last").value(true));
    }

    @Test
    void returnsEmptySliceWhenNoEligibleMembersExist() throws Exception {
        when(surveyService.getEligibleMembers(any(Long.class), any()))
                .thenReturn(new SliceImpl<>(List.of(), PageRequest.of(0, 10), false));

        mockMvc.perform(get("/api/v1/survey/10/eligible-members"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty());
    }

    @Test
    void returnsSurveyStatistics() throws Exception {
        SurveyStatisticsDto dto = SurveyStatisticsDto.builder()
                .id(10L)
                .name("Survey 01")
                .numberOfCompletes(2)
                .numberOfFilteredParticipants(1)
                .numberOfRejectedParticipants(1)
                .averageTimeSpentOnSurvey(20.0)
                .build();

        when(surveyService.getStatistics(any()))
                .thenReturn(new SliceImpl<>(List.of(dto), PageRequest.of(0, 10), false));

        mockMvc.perform(get("/api/v1/survey/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(10))
                .andExpect(jsonPath("$.content[0].name").value("Survey 01"))
                .andExpect(jsonPath("$.content[0].numberOfCompletes").value(2))
                .andExpect(jsonPath("$.content[0].numberOfFilteredParticipants").value(1))
                .andExpect(jsonPath("$.content[0].numberOfRejectedParticipants").value(1))
                .andExpect(jsonPath("$.content[0].averageTimeSpentOnSurvey").value(20.0))
                .andExpect(jsonPath("$.last").value(true));
    }

    @Test
    void returnsSurveyStatisticsWithNullAverage() throws Exception {
        SurveyStatisticsDto dto = SurveyStatisticsDto.builder()
                .id(20L)
                .name("Survey 02")
                .numberOfCompletes(1)
                .numberOfFilteredParticipants(1)
                .numberOfRejectedParticipants(0)
                .averageTimeSpentOnSurvey(null)
                .build();

        when(surveyService.getStatistics(any()))
                .thenReturn(new SliceImpl<>(List.of(dto), PageRequest.of(0, 10), false));

        mockMvc.perform(get("/api/v1/survey/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(20))
                .andExpect(jsonPath("$.content[0].averageTimeSpentOnSurvey").value(nullValue()));
    }
}
