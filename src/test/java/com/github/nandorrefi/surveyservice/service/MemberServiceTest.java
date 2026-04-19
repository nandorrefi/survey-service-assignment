package com.github.nandorrefi.surveyservice.service;

import com.github.nandorrefi.surveyservice.domain.entity.Member;
import com.github.nandorrefi.surveyservice.domain.entity.Participation;
import com.github.nandorrefi.surveyservice.domain.entity.Status;
import com.github.nandorrefi.surveyservice.domain.entity.Survey;
import com.github.nandorrefi.surveyservice.domain.presentation.PointDto;
import com.github.nandorrefi.surveyservice.domain.presentation.SurveyDto;
import com.github.nandorrefi.surveyservice.repository.ParticipationRepository;
import com.github.nandorrefi.surveyservice.repository.SurveyRepository;
import com.github.nandorrefi.surveyservice.service.factory.SurveyFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.SliceImpl;

import java.util.List;
import java.util.Set;

import static com.github.nandorrefi.surveyservice.domain.entity.Status.StatusEnum.COMPLETED;
import static com.github.nandorrefi.surveyservice.domain.entity.Status.StatusEnum.FILTERED;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MemberServiceTest {

    @Mock
    private ParticipationRepository participationRepository;

    @Mock
    private SurveyRepository surveyRepository;

    @Mock
    private SurveyFactory surveyFactory;

    @InjectMocks
    private MemberService memberService;

    @Test
    void returnsCompletedSurveysForMember() {
        Survey survey = Survey.builder().id(10L).name("Survey 01").expectedCompletes(30).completionPoints(5).filteredPoints(2).build();
        SurveyDto dto = SurveyDto.builder().id(10L).name("Survey 01").expectedCompletes(30).completionPoints(5).filteredPoints(2).build();
        PageRequest pageable = PageRequest.of(0, 10);

        when(surveyRepository.findAllByParticipationsMemberIdAndParticipationsStatusName(1L, COMPLETED.getName(), pageable))
                .thenReturn(new SliceImpl<>(List.of(survey), pageable, false));
        when(surveyFactory.entityToDto(survey)).thenReturn(dto);

        Slice<SurveyDto> result = memberService.getCompletedSurveys(1L, pageable);

        assertThat(result.getContent()).containsExactly(dto);
        assertThat(result.hasNext()).isFalse();
    }

    @Test
    void returnsEmptySliceWhenMemberHasNoCompletedSurveys() {
        PageRequest pageable = PageRequest.of(0, 10);

        when(surveyRepository.findAllByParticipationsMemberIdAndParticipationsStatusName(1L, COMPLETED.getName(), pageable))
                .thenReturn(new SliceImpl<>(List.of(), pageable, false));

        Slice<SurveyDto> result = memberService.getCompletedSurveys(1L, pageable);

        assertThat(result.getContent()).isEmpty();
        assertThat(result.hasNext()).isFalse();
    }

    @Test
    void indicatesNextPageWhenMoreSurveysExist() {
        Survey survey = Survey.builder().id(10L).name("Survey 01").expectedCompletes(30).completionPoints(5).filteredPoints(2).build();
        SurveyDto dto = SurveyDto.builder().id(10L).name("Survey 01").expectedCompletes(30).completionPoints(5).filteredPoints(2).build();
        PageRequest pageable = PageRequest.of(0, 1);

        when(surveyRepository.findAllByParticipationsMemberIdAndParticipationsStatusName(1L, COMPLETED.getName(), pageable))
                .thenReturn(new SliceImpl<>(List.of(survey), pageable, true));
        when(surveyFactory.entityToDto(survey)).thenReturn(dto);

        Slice<SurveyDto> result = memberService.getCompletedSurveys(1L, pageable);

        assertThat(result.hasNext()).isTrue();
        assertThat(result.getContent()).containsExactly(dto);
    }

    @Test
    void returnsCollectedPointsForCompletedAndFilteredParticipations() {
        Member member = Member.builder().id(1L).fullName("Jane Doe").emailAddress("jane@example.com").isActive(true).build();
        Survey completedSurvey = Survey.builder().id(10L).name("Survey 01").expectedCompletes(30).completionPoints(5).filteredPoints(2).build();
        Survey filteredSurvey = Survey.builder().id(11L).name("Survey 02").expectedCompletes(30).completionPoints(8).filteredPoints(3).build();
        Participation completedParticipation = Participation.builder()
                .member(member)
                .survey(completedSurvey)
                .status(Status.builder().id(COMPLETED.getId()).name(COMPLETED.getName()).build())
                .length(12)
                .build();
        Participation filteredParticipation = Participation.builder()
                .member(member)
                .survey(filteredSurvey)
                .status(Status.builder().id(FILTERED.getId()).name(FILTERED.getName()).build())
                .length(4)
                .build();
        PageRequest pageable = PageRequest.of(0, 10);

        when(participationRepository.findAllByMemberIdAndStatusNameIn(eq(1L), eq(Set.of(COMPLETED.getName(), FILTERED.getName())), eq(pageable)))
                .thenReturn(new SliceImpl<>(List.of(completedParticipation, filteredParticipation), pageable, false));

        Slice<PointDto> result = memberService.getCollectedPoints(1L, pageable);

        assertThat(result.getContent()).containsExactlyInAnyOrder(
                PointDto.builder().surveyId(10L).collectedPoints(5).build(),
                PointDto.builder().surveyId(11L).collectedPoints(3).build()
        );
        assertThat(result.hasNext()).isFalse();
    }

    @Test
    void returnsEmptySliceWhenMemberHasNoCollectedPoints() {
        PageRequest pageable = PageRequest.of(0, 10);

        when(participationRepository.findAllByMemberIdAndStatusNameIn(eq(1L), eq(Set.of(COMPLETED.getName(), FILTERED.getName())), eq(pageable)))
                .thenReturn(new SliceImpl<>(List.of(), pageable, false));

        Slice<PointDto> result = memberService.getCollectedPoints(1L, pageable);

        assertThat(result.getContent()).isEmpty();
        assertThat(result.hasNext()).isFalse();
    }

    @Test
    void indicatesNextPageWhenMoreCollectedPointsExist() {
        Member member = Member.builder().id(1L).fullName("Jane Doe").emailAddress("jane@example.com").isActive(true).build();
        Survey survey = Survey.builder().id(10L).name("Survey 01").expectedCompletes(30).completionPoints(5).filteredPoints(2).build();
        Participation participation = Participation.builder()
                .member(member)
                .survey(survey)
                .status(Status.builder().id(COMPLETED.getId()).name(COMPLETED.getName()).build())
                .length(12)
                .build();
        PageRequest pageable = PageRequest.of(0, 1);

        when(participationRepository.findAllByMemberIdAndStatusNameIn(eq(1L), eq(Set.of(COMPLETED.getName(), FILTERED.getName())), eq(pageable)))
                .thenReturn(new SliceImpl<>(List.of(participation), pageable, true));

        Slice<PointDto> result = memberService.getCollectedPoints(1L, pageable);

        assertThat(result.hasNext()).isTrue();
        assertThat(result.getContent()).containsExactly(PointDto.builder().surveyId(10L).collectedPoints(5).build());
    }
}
