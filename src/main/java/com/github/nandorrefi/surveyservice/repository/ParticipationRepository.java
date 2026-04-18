package com.github.nandorrefi.surveyservice.repository;

import com.github.nandorrefi.surveyservice.domain.entity.Participation;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;

public interface ParticipationRepository extends JpaRepository<Participation, Participation.ParticipationId> {
    Slice<Participation> findAllByMemberIdAndStatusNameIn(Long memberId, Collection<String> statusNames, Pageable pageable);
}
