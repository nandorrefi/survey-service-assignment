package com.github.nandorrefi.surveyservice.entity;

import com.github.nandorrefi.surveyservice.domain.entity.Status;
import com.github.nandorrefi.surveyservice.repository.StatusRepository;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class StatusIT {

    @Autowired
    private StatusRepository statusRepository;

    @Test
    void saveAndFindById() {
        Status status = Status.builder()
                .id(1L)
                .name("Completed")
                .build();

        statusRepository.saveAndFlush(status);

        assertThat(statusRepository.findById(1L)).isPresent();
    }

    @Test
    void rejectBlankName() {
        Status status = Status.builder()
                .id(2L)
                .name("")
                .build();

        assertThatThrownBy(() -> statusRepository.saveAndFlush(status))
                .isInstanceOf(ConstraintViolationException.class);
    }
}
