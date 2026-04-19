package com.github.nandorrefi.surveyservice.service;

import com.github.nandorrefi.surveyservice.domain.entity.Participation;
import com.github.nandorrefi.surveyservice.domain.entity.Status;
import com.github.nandorrefi.surveyservice.domain.entity.Survey;
import com.github.nandorrefi.surveyservice.domain.presentation.MemberDto;
import com.github.nandorrefi.surveyservice.domain.presentation.SurveyStatisticsDto;
import com.github.nandorrefi.surveyservice.repository.MemberRepository;
import com.github.nandorrefi.surveyservice.repository.SurveyRepository;
import com.github.nandorrefi.surveyservice.service.factory.MemberFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.OptionalDouble;
import java.util.Set;

import static com.github.nandorrefi.surveyservice.domain.entity.Status.StatusEnum.COMPLETED;
import static com.github.nandorrefi.surveyservice.domain.entity.Status.StatusEnum.FILTERED;
import static com.github.nandorrefi.surveyservice.domain.entity.Status.StatusEnum.REJECTED;

@Service
@RequiredArgsConstructor
public class SurveyService {

    private final MemberRepository memberRepository;
    private final SurveyRepository surveyRepository;
    private final MemberFactory memberFactory;

    public Slice<MemberDto> getMembersWhoCompletedSurvey(long surveyId, Pageable pageable) {
        return memberRepository.findAllByParticipationsSurveyIdAndParticipationsStatusId(surveyId, COMPLETED.getId(), pageable)
                .map(memberFactory::entityToDto);
    }

    public Slice<MemberDto> getEligibleMembers(long surveyId, Pageable pageable) {
        return memberRepository.findEligibleMembersForSurvey(surveyId, pageable)
                .map(memberFactory::entityToDto);
    }

    @Transactional
    public Slice<SurveyStatisticsDto> getStatistics(Pageable pageable) {
        return surveyRepository.findAllBy(pageable)
                .map(this::getStatisticsFromSurvey);
    }

    private SurveyStatisticsDto getStatisticsFromSurvey(Survey survey) {
        Map<Long, Set<Participation>> participationsByStatus = new HashMap<>();

        for (Status.StatusEnum statusEnum : Status.StatusEnum.values()) {
            participationsByStatus.put(statusEnum.getId(), new HashSet<>());
        }

        for (Participation participation : survey.getParticipations()) {
            participationsByStatus.get(participation.getStatus().getId())
                    .add(participation);
        }

        return SurveyStatisticsDto.builder()
                .id(survey.getId())
                .name(survey.getName())
                .numberOfCompletes(getNumberOfParticipationsInStatus(participationsByStatus, COMPLETED))
                .numberOfFilteredParticipants(getNumberOfParticipationsInStatus(participationsByStatus, FILTERED))
                .numberOfRejectedParticipants(getNumberOfParticipationsInStatus(participationsByStatus, REJECTED))
                .averageTimeSpentOnSurvey(getAverageTimeSpent(participationsByStatus))
                .build();
    }

    private int getNumberOfParticipationsInStatus(Map<Long, Set<Participation>> participationsByStatus, Status.StatusEnum statusEnum) {
        return participationsByStatus.get(statusEnum.getId()).size();
    }

    private Double getAverageTimeSpent(Map<Long, Set<Participation>> participationsByStatus) {
        OptionalDouble optionalDouble = participationsByStatus.values().stream()
                .flatMap(Collection::stream)
                .map(Participation::getLength)
                .filter(Objects::nonNull)
                .mapToInt(Integer::intValue)
                .average();

        return optionalDouble.isPresent() ? optionalDouble.getAsDouble() : null;
    }


}
