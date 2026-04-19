package com.github.nandorrefi.surveyservice.repository;

import com.github.nandorrefi.surveyservice.domain.entity.Member;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MemberRepository extends JpaRepository<Member, Long> {
    Slice<Member> findAllByParticipationsSurveyIdAndParticipationsStatusName(Long surveyId, String statusName, Pageable pageable);

    @Query("""
            SELECT DISTINCT m FROM Member m LEFT JOIN m.participations p
            WITH p.survey.id = :surveyId
            WHERE ( p IS NULL OR p.status.id IN (1, 2) ) AND m.isActive = True
            """)
    Slice<Member> findEligibleMembersForSurvey(@Param("surveyId") Long surveyId, Pageable pageable);
}
