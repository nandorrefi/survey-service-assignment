package com.github.nandorrefi.surveyservice.service;

import com.github.nandorrefi.surveyservice.domain.presentation.SurveyDto;
import com.github.nandorrefi.surveyservice.repository.SurveyRepository;
import com.github.nandorrefi.surveyservice.service.factory.SurveyFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;

import static com.github.nandorrefi.surveyservice.domain.entity.Status.Name.COMPLETED;

@Service
@RequiredArgsConstructor
public class MemberService {

    private final SurveyRepository surveyRepository;
    private final SurveyFactory surveyFactory;

    public Slice<SurveyDto> getCompletedSurveys(Long memberId, Pageable pageable) {
        return surveyRepository.findAllByParticipationsMemberIdAndParticipationsStatusName(memberId, COMPLETED, pageable)
                .map(surveyFactory::entityToDto);
    }

}
