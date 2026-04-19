package com.github.nandorrefi.surveyservice.service;

import com.github.nandorrefi.surveyservice.domain.entity.Member;
import com.github.nandorrefi.surveyservice.domain.entity.Participation;
import com.github.nandorrefi.surveyservice.domain.entity.Status;
import com.github.nandorrefi.surveyservice.domain.entity.Survey;
import com.github.nandorrefi.surveyservice.domain.presentation.MemberDto;
import com.github.nandorrefi.surveyservice.domain.presentation.SurveyStatisticsDto;
import com.github.nandorrefi.surveyservice.repository.MemberRepository;
import com.github.nandorrefi.surveyservice.repository.SurveyRepository;
import com.github.nandorrefi.surveyservice.service.factory.MemberFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.SliceImpl;

import java.util.Collections;
import java.util.List;
import java.util.Set;

import static com.github.nandorrefi.surveyservice.domain.entity.Status.StatusEnum.COMPLETED;
import static com.github.nandorrefi.surveyservice.domain.entity.Status.StatusEnum.FILTERED;
import static com.github.nandorrefi.surveyservice.domain.entity.Status.StatusEnum.REJECTED;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SurveyServiceTest {

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private MemberFactory memberFactory;

    @Mock
    private SurveyRepository surveyRepository;

    @InjectMocks
    private SurveyService surveyService;

    @Test
    void returnsMembersWhoCompletedSurvey() {
        Member member = Member.builder().id(1L).fullName("Jane Doe").emailAddress("jane@example.com").isActive(true).build();
        MemberDto dto = MemberDto.builder().id(1L).fullName("Jane Doe").emailAddress("jane@example.com").isActive(true).build();
        PageRequest pageable = PageRequest.of(0, 10);

        when(memberRepository.findAllByParticipationsSurveyIdAndParticipationsStatusName(10L, COMPLETED.getName(), pageable))
                .thenReturn(new SliceImpl<>(List.of(member), pageable, false));
        when(memberFactory.entityToDto(member)).thenReturn(dto);

        Slice<MemberDto> result = surveyService.getMembersWhoCompletedSurvey(10L, pageable);

        assertThat(result.getContent()).containsExactly(dto);
        assertThat(result.hasNext()).isFalse();
    }

    @Test
    void returnsEmptySliceWhenNoCompletedParticipations() {
        PageRequest pageable = PageRequest.of(0, 10);

        when(memberRepository.findAllByParticipationsSurveyIdAndParticipationsStatusName(10L, COMPLETED.getName(), pageable))
                .thenReturn(new SliceImpl<>(List.of(), pageable, false));

        Slice<MemberDto> result = surveyService.getMembersWhoCompletedSurvey(10L, pageable);

        assertThat(result.getContent()).isEmpty();
        assertThat(result.hasNext()).isFalse();
    }

    @Test
    void indicatesNextPageWhenMoreResultsExist() {
        Member member = Member.builder().id(1L).fullName("Jane Doe").emailAddress("jane@example.com").isActive(true).build();
        MemberDto dto = MemberDto.builder().id(1L).fullName("Jane Doe").emailAddress("jane@example.com").isActive(true).build();
        PageRequest pageable = PageRequest.of(0, 1);

        when(memberRepository.findAllByParticipationsSurveyIdAndParticipationsStatusName(10L, COMPLETED.getName(), pageable))
                .thenReturn(new SliceImpl<>(List.of(member), pageable, true));
        when(memberFactory.entityToDto(member)).thenReturn(dto);

        Slice<MemberDto> result = surveyService.getMembersWhoCompletedSurvey(10L, pageable);

        assertThat(result.hasNext()).isTrue();
        assertThat(result.getContent()).containsExactly(dto);
    }

    @Test
    void returnsEligibleMembersForSurvey() {
        Member member = Member.builder().id(1L).fullName("Jane Doe").emailAddress("jane@example.com").isActive(true).build();
        MemberDto dto = MemberDto.builder().id(1L).fullName("Jane Doe").emailAddress("jane@example.com").isActive(true).build();
        PageRequest pageable = PageRequest.of(0, 10);

        when(memberRepository.findEligibleMembersForSurvey(10L, pageable))
                .thenReturn(new SliceImpl<>(List.of(member), pageable, false));
        when(memberFactory.entityToDto(member)).thenReturn(dto);

        Slice<MemberDto> result = surveyService.getEligibleMembers(10L, pageable);

        assertThat(result.getContent()).containsExactly(dto);
        assertThat(result.hasNext()).isFalse();
    }

    @Test
    void returnsEmptySliceWhenNoEligibleMembersExist() {
        PageRequest pageable = PageRequest.of(0, 10);

        when(memberRepository.findEligibleMembersForSurvey(10L, pageable))
                .thenReturn(new SliceImpl<>(List.of(), pageable, false));

        Slice<MemberDto> result = surveyService.getEligibleMembers(10L, pageable);

        assertThat(result.getContent()).isEmpty();
        assertThat(result.hasNext()).isFalse();
    }

    @Test
    void indicatesNextPageWhenMoreEligibleMembersExist() {
        Member member = Member.builder().id(1L).fullName("Jane Doe").emailAddress("jane@example.com").isActive(true).build();
        MemberDto dto = MemberDto.builder().id(1L).fullName("Jane Doe").emailAddress("jane@example.com").isActive(true).build();
        PageRequest pageable = PageRequest.of(0, 1);

        when(memberRepository.findEligibleMembersForSurvey(10L, pageable))
                .thenReturn(new SliceImpl<>(List.of(member), pageable, true));
        when(memberFactory.entityToDto(member)).thenReturn(dto);

        Slice<MemberDto> result = surveyService.getEligibleMembers(10L, pageable);

        assertThat(result.hasNext()).isTrue();
        assertThat(result.getContent()).containsExactly(dto);
    }

    @Test
    void returnsStatisticsForSurvey() {
        Survey survey = Survey.builder().id(10L).name("Survey 01").build();
        survey.setParticipations(Set.of(
                participation(survey, 1L, COMPLETED, 10),
                participation(survey, 2L, COMPLETED, 20),
                participation(survey, 3L, FILTERED, 30),
                participation(survey, 4L, REJECTED, null)
        ));
        PageRequest pageable = PageRequest.of(0, 10);

        when(surveyRepository.findAllBy(pageable))
                .thenReturn(new SliceImpl<>(List.of(survey), pageable, false));

        Slice<SurveyStatisticsDto> result = surveyService.getStatistics(pageable);

        assertThat(result.getContent()).hasSize(1);
        SurveyStatisticsDto statistics = result.getContent().getFirst();
        assertThat(statistics.getId()).isEqualTo(10L);
        assertThat(statistics.getName()).isEqualTo("Survey 01");
        assertThat(statistics.getNumberOfCompletes()).isEqualTo(2);
        assertThat(statistics.getNumberOfFilteredParticipants()).isEqualTo(1);
        assertThat(statistics.getNumberOfRejectedParticipants()).isEqualTo(1);
        assertThat(statistics.getAverageTimeSpentOnSurvey()).isEqualTo(20.0);
        assertThat(result.hasNext()).isFalse();
    }

    @Test
    void returnsNullAverageWhenNoParticipationLengthExists() {
        Survey survey = Survey.builder().id(20L).name("Survey 02").build();
        survey.setParticipations(Set.of(
                participation(survey, 1L, COMPLETED, null),
                participation(survey, 2L, FILTERED, null)
        ));
        PageRequest pageable = PageRequest.of(0, 10);

        when(surveyRepository.findAllBy(pageable))
                .thenReturn(new SliceImpl<>(List.of(survey), pageable, false));

        Slice<SurveyStatisticsDto> result = surveyService.getStatistics(pageable);

        assertThat(result.getContent()).hasSize(1);
        SurveyStatisticsDto statistics = result.getContent().getFirst();
        assertThat(statistics.getAverageTimeSpentOnSurvey()).isNull();
    }

    @Test
    void returnsNullAverageWhenNoParticipationExists() {
        Survey survey = Survey.builder().id(20L).name("Survey 02").build();
        survey.setParticipations(Collections.emptySet());
        PageRequest pageable = PageRequest.of(0, 10);

        when(surveyRepository.findAllBy(pageable))
                .thenReturn(new SliceImpl<>(List.of(survey), pageable, false));

        Slice<SurveyStatisticsDto> result = surveyService.getStatistics(pageable);

        assertThat(result.getContent()).hasSize(1);
        SurveyStatisticsDto statistics = result.getContent().getFirst();
        assertThat(statistics.getNumberOfCompletes()).isEqualTo(0);
        assertThat(statistics.getNumberOfFilteredParticipants()).isEqualTo(0);
        assertThat(statistics.getNumberOfRejectedParticipants()).isEqualTo(0);
        assertThat(statistics.getAverageTimeSpentOnSurvey()).isNull();
    }

    private Participation participation(Survey survey, Long memberId, Status.StatusEnum statusEnum, Integer length) {
        return Participation.builder()
                .member(Member.builder().id(memberId).fullName("Member " + memberId).emailAddress("member" + memberId + "@example.com").isActive(true).build())
                .survey(survey)
                .status(Status.builder().id(statusEnum.getId()).name(statusEnum.getName()).build())
                .length(length)
                .build();
    }
}
