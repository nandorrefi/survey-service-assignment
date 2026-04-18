package com.github.nandorrefi.surveyservice.repository;

import com.github.nandorrefi.surveyservice.entity.Status;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StatusRepository extends JpaRepository<Status, Long> {
}

