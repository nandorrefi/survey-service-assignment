package com.github.nandorrefi.surveyservice.controller;

import com.github.nandorrefi.surveyservice.domain.entity.Member;
import com.github.nandorrefi.surveyservice.domain.entity.Participation;
import com.github.nandorrefi.surveyservice.domain.entity.Status;
import com.github.nandorrefi.surveyservice.domain.entity.Survey;
import com.github.nandorrefi.surveyservice.repository.MemberRepository;
import com.github.nandorrefi.surveyservice.repository.ParticipationRepository;
import com.github.nandorrefi.surveyservice.repository.StatusRepository;
import com.github.nandorrefi.surveyservice.repository.SurveyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("controller")
class MemberControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ParticipationRepository participationRepository;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private SurveyRepository surveyRepository;

    @Autowired
    private StatusRepository statusRepository;

    @BeforeEach
    void setUp() {
        participationRepository.deleteAll();
        surveyRepository.deleteAll();
        memberRepository.deleteAll();
        statusRepository.deleteAll();

        statusRepository.save(Status.builder().id(2L).name(Status.StatusEnum.REJECTED.getName()).build());
        statusRepository.save(Status.builder().id(3L).name(Status.StatusEnum.FILTERED.getName()).build());
        statusRepository.save(Status.builder().id(4L).name(Status.StatusEnum.COMPLETED.getName()).build());

        Member member = memberRepository.save(Member.builder()
                .id(1L)
                .fullName("Jane Doe")
                .emailAddress("jane@example.com")
                .isActive(true)
                .build());

        Survey survey100 = surveyRepository.save(Survey.builder()
                .id(100L)
                .name("Survey 100")
                .expectedCompletes(30)
                .completionPoints(10)
                .filteredPoints(2)
                .build());
        Survey survey200 = surveyRepository.save(Survey.builder()
                .id(200L)
                .name("Survey 200")
                .expectedCompletes(40)
                .completionPoints(8)
                .filteredPoints(3)
                .build());
        Survey survey300 = surveyRepository.save(Survey.builder()
                .id(300L)
                .name("Survey 300")
                .expectedCompletes(20)
                .completionPoints(9)
                .filteredPoints(1)
                .build());
        Survey survey400 = surveyRepository.save(Survey.builder()
                .id(400L)
                .name("Survey 400")
                .expectedCompletes(25)
                .completionPoints(7)
                .filteredPoints(4)
                .build());

        Status completed = statusRepository.findById(4L).orElseThrow();
        Status filtered = statusRepository.findById(3L).orElseThrow();
        Status rejected = statusRepository.findById(2L).orElseThrow();

        participationRepository.save(Participation.builder().member(member).survey(survey100).status(completed).length(12).build());
        participationRepository.save(Participation.builder().member(member).survey(survey200).status(filtered).length(5).build());
        participationRepository.save(Participation.builder().member(member).survey(survey300).status(completed).length(15).build());
        participationRepository.save(Participation.builder().member(member).survey(survey400).status(rejected).length(9).build());
    }

    @Test
    void returnsCompletedSurveys() throws Exception {
        mockMvc.perform(get("/api/v1/member/1/completed-surveys")
                        .queryParam("page", "0")
                        .queryParam("size", "10")
                        .queryParam("sort", "id,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].id").value(100))
                .andExpect(jsonPath("$.content[0].name").value("Survey 100"))
                .andExpect(jsonPath("$.content[1].id").value(300))
                .andExpect(jsonPath("$.content[1].name").value("Survey 300"))
                .andExpect(jsonPath("$.last").value(true));
    }

    @Test
    void returnsCollectedPoints() throws Exception {
        mockMvc.perform(get("/api/v1/member/1/collected-points")
                        .queryParam("page", "0")
                        .queryParam("size", "10")
                        .queryParam("sort", "survey.id,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(3))
                .andExpect(jsonPath("$.content[0].surveyId").value(100))
                .andExpect(jsonPath("$.content[0].collectedPoints").value(10))
                .andExpect(jsonPath("$.content[1].surveyId").value(200))
                .andExpect(jsonPath("$.content[1].collectedPoints").value(3))
                .andExpect(jsonPath("$.content[2].surveyId").value(300))
                .andExpect(jsonPath("$.content[2].collectedPoints").value(9))
                .andExpect(jsonPath("$.last").value(true));
    }

    @Test
    void returnsEmptySlicesForUnknownMember() throws Exception {
        mockMvc.perform(get("/api/v1/member/999/completed-surveys")
                        .queryParam("page", "0")
                        .queryParam("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(0));

        mockMvc.perform(get("/api/v1/member/999/collected-points")
                        .queryParam("page", "0")
                        .queryParam("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(0));
    }
}

