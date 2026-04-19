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

import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("controller")
class SurveyControllerIT {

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

        Status notAsked = statusRepository.save(Status.builder().id(1L).name(Status.StatusEnum.NOT_ASKED.getName()).build());
        Status rejected = statusRepository.save(Status.builder().id(2L).name(Status.StatusEnum.REJECTED.getName()).build());
        Status filtered = statusRepository.save(Status.builder().id(3L).name(Status.StatusEnum.FILTERED.getName()).build());
        Status completed = statusRepository.save(Status.builder().id(4L).name(Status.StatusEnum.COMPLETED.getName()).build());

        Member member1 = memberRepository.save(Member.builder().id(1L).fullName("Member 1").emailAddress("m1@example.com").isActive(true).build());
        Member member2 = memberRepository.save(Member.builder().id(2L).fullName("Member 2").emailAddress("m2@example.com").isActive(true).build());
        Member member3 = memberRepository.save(Member.builder().id(3L).fullName("Member 3").emailAddress("m3@example.com").isActive(true).build());
        Member member4 = memberRepository.save(Member.builder().id(4L).fullName("Member 4").emailAddress("m4@example.com").isActive(false).build());
        Member member5 = memberRepository.save(Member.builder().id(5L).fullName("Member 5").emailAddress("m5@example.com").isActive(true).build());

        Survey survey500 = surveyRepository.save(Survey.builder().id(500L).name("Survey 500").expectedCompletes(10).completionPoints(8).filteredPoints(3).build());
        Survey survey600 = surveyRepository.save(Survey.builder().id(600L).name("Survey 600").expectedCompletes(12).completionPoints(6).filteredPoints(2).build());

        participationRepository.save(Participation.builder().member(member2).survey(survey500).status(rejected).length(null).build());
        participationRepository.save(Participation.builder().member(member3).survey(survey500).status(completed).length(20).build());
        participationRepository.save(Participation.builder().member(member5).survey(survey500).status(filtered).length(10).build());
        participationRepository.save(Participation.builder().member(member1).survey(survey600).status(rejected).length(null).build());
        participationRepository.save(Participation.builder().member(member4).survey(survey600).status(notAsked).length(null).build());
    }

    @Test
    void returnsMembersWhoCompletedSurvey() throws Exception {
        mockMvc.perform(get("/api/v1/survey/500/completed-by")
                        .queryParam("page", "0")
                        .queryParam("size", "10")
                        .queryParam("sort", "id,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id").value(3))
                .andExpect(jsonPath("$.content[0].fullName").value("Member 3"))
                .andExpect(jsonPath("$.last").value(true));
    }

    @Test
    void returnsEligibleMembers() throws Exception {
        mockMvc.perform(get("/api/v1/survey/500/eligible-members")
                        .queryParam("page", "0")
                        .queryParam("size", "10")
                        .queryParam("sort", "id,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].fullName").value("Member 1"))
                .andExpect(jsonPath("$.content[1].id").value(2))
                .andExpect(jsonPath("$.content[1].fullName").value("Member 2"))
                .andExpect(jsonPath("$.last").value(true));
    }

    @Test
    void returnsStatistics() throws Exception {
        mockMvc.perform(get("/api/v1/survey/statistics")
                        .queryParam("page", "0")
                        .queryParam("size", "10")
                        .queryParam("sort", "id,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].id").value(500))
                .andExpect(jsonPath("$.content[0].name").value("Survey 500"))
                .andExpect(jsonPath("$.content[0].numberOfCompletes").value(1))
                .andExpect(jsonPath("$.content[0].numberOfFilteredParticipants").value(1))
                .andExpect(jsonPath("$.content[0].numberOfRejectedParticipants").value(1))
                .andExpect(jsonPath("$.content[0].averageTimeSpentOnSurvey").value(15.0))
                .andExpect(jsonPath("$.content[1].id").value(600))
                .andExpect(jsonPath("$.content[1].numberOfCompletes").value(0))
                .andExpect(jsonPath("$.content[1].numberOfFilteredParticipants").value(0))
                .andExpect(jsonPath("$.content[1].numberOfRejectedParticipants").value(1))
                .andExpect(jsonPath("$.content[1].averageTimeSpentOnSurvey").value(nullValue()))
                .andExpect(jsonPath("$.last").value(true));
    }
}


