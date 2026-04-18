package com.github.nandorrefi.surveyservice.repository;

import com.github.nandorrefi.surveyservice.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberRepository extends JpaRepository<Member, Long> {
}

