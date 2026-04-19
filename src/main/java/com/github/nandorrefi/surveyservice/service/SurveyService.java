package com.github.nandorrefi.surveyservice.service;

import com.github.nandorrefi.surveyservice.domain.presentation.MemberDto;
import com.github.nandorrefi.surveyservice.repository.MemberRepository;
import com.github.nandorrefi.surveyservice.service.factory.MemberFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;

import static com.github.nandorrefi.surveyservice.domain.entity.Status.Name.COMPLETED;

@Service
@RequiredArgsConstructor
public class SurveyService {

    private final MemberRepository memberRepository;
    private final MemberFactory memberFactory;

    public Slice<MemberDto> getMembersWhoCompletedSurvey(Long surveyId, Pageable pageable) {
        return memberRepository.findAllByParticipationsSurveyIdAndParticipationsStatusName(surveyId, COMPLETED, pageable)
                .map(memberFactory::entityToDto);
    }

    public Slice<MemberDto> getEligibleMembers(Long surveyId, Pageable pageable) {
        return memberRepository.findEligibleMembersForSurvey(surveyId, pageable)
                .map(memberFactory::entityToDto);
    }
}
