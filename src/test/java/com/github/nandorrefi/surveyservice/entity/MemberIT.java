package com.github.nandorrefi.surveyservice.entity;

import com.github.nandorrefi.surveyservice.domain.entity.Member;
import com.github.nandorrefi.surveyservice.repository.MemberRepository;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DataJpaTest
class MemberIT {

    @Autowired
    private MemberRepository memberRepository;

    @Test
    void saveValidMember() {
        Member member = Member.builder()
                .id(1L)
                .fullName("Jane Doe")
                .emailAddress("jane.doe@example.com")
                .isActive(true)
                .build();

        memberRepository.saveAndFlush(member);

        Optional<Member> savedMember = memberRepository.findById(1L);

        assertThat(savedMember.isPresent()).isTrue();
        assertThat(savedMember.get().getFullName()).isEqualTo("Jane Doe");
        assertThat(savedMember.get().getEmailAddress()).isEqualTo("jane.doe@example.com");
        assertThat(savedMember.get().getIsActive()).isTrue();
    }

    @Test
    void rejectBlankFullName() {
        Member member = Member.builder()
                .id(2L)
                .fullName("")
                .emailAddress("valid2@example.com")
                .isActive(true)
                .build();

        assertThrows(ConstraintViolationException.class, () -> memberRepository.saveAndFlush(member));
    }

    @Test
    void rejectInvalidEmailAddress() {
        Member member = Member.builder()
                .id(3L)
                .fullName("John Doe")
                .emailAddress("invalid-email")
                .isActive(true)
                .build();

        assertThrows(ConstraintViolationException.class, () -> memberRepository.saveAndFlush(member));
    }

    @Test
    void rejectNullIsActive() {
        Member member = Member.builder()
                .id(4L)
                .fullName("John Doe")
                .emailAddress("valid4@example.com")
                .isActive(null)
                .build();

        assertThrows(ConstraintViolationException.class, () -> memberRepository.saveAndFlush(member));
    }

    @Test
    void rejectDuplicateEmailAddress() {
        Member first = Member.builder()
                .id(5L)
                .fullName("John Doe")
                .emailAddress("duplicate@example.com")
                .isActive(true)
                .build();
        Member second = Member.builder()
                .id(6L)
                .fullName("Jane Doe")
                .emailAddress("duplicate@example.com")
                .isActive(true)
                .build();

        memberRepository.saveAndFlush(first);

        assertThrows(DataIntegrityViolationException.class, () -> memberRepository.saveAndFlush(second));
    }
}