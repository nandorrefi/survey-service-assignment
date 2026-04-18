package com.github.nandorrefi.surveyservice.repository;

import com.github.nandorrefi.surveyservice.domain.entity.Member;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberRepository extends JpaRepository<Member, Long> {
    Slice<Member> findAllByParticipationsSurveyIdAndParticipationsStatusName(Long surveyId, String statusName, Pageable pageable);
}
