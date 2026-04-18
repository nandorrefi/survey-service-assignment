package com.github.nandorrefi.surveyservice.service;

import com.github.nandorrefi.surveyservice.domain.entity.Survey;
import com.github.nandorrefi.surveyservice.domain.presentation.SurveyDto;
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

import static com.github.nandorrefi.surveyservice.domain.entity.Status.Name.COMPLETED;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MemberServiceTest {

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

        when(surveyRepository.findAllByParticipationsMemberIdAndParticipationsStatusName(1L, COMPLETED, pageable))
                .thenReturn(new SliceImpl<>(List.of(survey), pageable, false));
        when(surveyFactory.entityToDto(survey)).thenReturn(dto);

        Slice<SurveyDto> result = memberService.getCompletedSurveys(1L, pageable);

        assertThat(result.getContent()).containsExactly(dto);
        assertThat(result.hasNext()).isFalse();
    }

    @Test
    void returnsEmptySliceWhenMemberHasNoCompletedSurveys() {
        PageRequest pageable = PageRequest.of(0, 10);

        when(surveyRepository.findAllByParticipationsMemberIdAndParticipationsStatusName(1L, COMPLETED, pageable))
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

        when(surveyRepository.findAllByParticipationsMemberIdAndParticipationsStatusName(1L, COMPLETED, pageable))
                .thenReturn(new SliceImpl<>(List.of(survey), pageable, true));
        when(surveyFactory.entityToDto(survey)).thenReturn(dto);

        Slice<SurveyDto> result = memberService.getCompletedSurveys(1L, pageable);

        assertThat(result.hasNext()).isTrue();
        assertThat(result.getContent()).containsExactly(dto);
    }
}
