package com.github.nandorrefi.surveyservice.service;

import com.github.nandorrefi.surveyservice.domain.entity.Member;
import com.github.nandorrefi.surveyservice.domain.presentation.MemberDto;
import com.github.nandorrefi.surveyservice.repository.MemberRepository;
import com.github.nandorrefi.surveyservice.service.factory.MemberFactory;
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
class SurveyServiceTest {

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private MemberFactory memberFactory;

    @InjectMocks
    private SurveyService surveyService;

    @Test
    void returnsMembersWhoCompletedSurvey() {
        Member member = Member.builder().id(1L).fullName("Jane Doe").emailAddress("jane@example.com").isActive(true).build();
        MemberDto dto = MemberDto.builder().id(1L).fullName("Jane Doe").emailAddress("jane@example.com").isActive(true).build();
        PageRequest pageable = PageRequest.of(0, 10);

        when(memberRepository.findAllByParticipationsSurveyIdAndParticipationsStatusName(10L, COMPLETED, pageable))
                .thenReturn(new SliceImpl<>(List.of(member), pageable, false));
        when(memberFactory.entityToDto(member)).thenReturn(dto);

        Slice<MemberDto> result = surveyService.getMembersWhoCompletedSurvey(10L, pageable);

        assertThat(result.getContent()).containsExactly(dto);
        assertThat(result.hasNext()).isFalse();
    }

    @Test
    void returnsEmptySliceWhenNoCompletedParticipations() {
        PageRequest pageable = PageRequest.of(0, 10);

        when(memberRepository.findAllByParticipationsSurveyIdAndParticipationsStatusName(10L, COMPLETED, pageable))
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

        when(memberRepository.findAllByParticipationsSurveyIdAndParticipationsStatusName(10L, COMPLETED, pageable))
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
}
