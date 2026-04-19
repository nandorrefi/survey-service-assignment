package com.github.nandorrefi.surveyservice.repository;

import com.github.nandorrefi.surveyservice.domain.entity.Survey;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SurveyRepository extends JpaRepository<Survey, Long> {
    Slice<Survey> findAllByParticipationsMemberIdAndParticipationsStatusName(Long memberId, String statusName, Pageable pageable);
    Slice<Survey> findAllBy(Pageable pageable);
}
