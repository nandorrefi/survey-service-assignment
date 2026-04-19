package com.github.nandorrefi.surveyservice.service;

import com.github.nandorrefi.surveyservice.domain.entity.Participation;
import com.github.nandorrefi.surveyservice.domain.presentation.PointDto;
import com.github.nandorrefi.surveyservice.domain.presentation.SurveyDto;
import com.github.nandorrefi.surveyservice.repository.ParticipationRepository;
import com.github.nandorrefi.surveyservice.repository.SurveyRepository;
import com.github.nandorrefi.surveyservice.service.factory.SurveyFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;

import java.util.Set;

import static com.github.nandorrefi.surveyservice.domain.entity.Status.StatusEnum.COMPLETED;
import static com.github.nandorrefi.surveyservice.domain.entity.Status.StatusEnum.FILTERED;

@Service
@RequiredArgsConstructor
public class MemberService {

    public static final int ZERO_POINTS = 0;

    private final ParticipationRepository participationRepository;
    private final SurveyRepository surveyRepository;
    private final SurveyFactory surveyFactory;

    public Slice<SurveyDto> getCompletedSurveys(Long memberId, Pageable pageable) {
        return surveyRepository.findAllByParticipationsMemberIdAndParticipationsStatusName(memberId, COMPLETED.getName(), pageable)
                .map(surveyFactory::entityToDto);
    }

    public Slice<PointDto> getCollectedPoints(Long memberId, Pageable pageable) {
        return participationRepository.findAllByMemberIdAndStatusNameIn(memberId, Set.of(COMPLETED.getName(), FILTERED.getName()), pageable)
                .map(this::getPointsFromParticipation);
    }

    private PointDto getPointsFromParticipation(Participation participation) {
        if (participation.getStatus().getName().equals(COMPLETED.getName())) {
            return PointDto.builder()
                    .surveyId(participation.getSurvey().getId())
                    .collectedPoints(participation.getSurvey().getCompletionPoints())
                    .build();
        }

        if (participation.getStatus().getName().equals(FILTERED.getName())) {
            return PointDto.builder()
                    .surveyId(participation.getSurvey().getId())
                    .collectedPoints(participation.getSurvey().getFilteredPoints())
                    .build();
        }

        return PointDto.builder()
                .surveyId(participation.getSurvey().getId())
                .collectedPoints(ZERO_POINTS)
                .build();
    }

}
