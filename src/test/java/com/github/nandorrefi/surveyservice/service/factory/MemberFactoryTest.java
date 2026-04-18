package com.github.nandorrefi.surveyservice.service.factory;

import com.github.nandorrefi.surveyservice.domain.entity.Member;
import com.github.nandorrefi.surveyservice.domain.presentation.MemberDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MemberFactoryTest {

    private MemberFactory factory;

    @BeforeEach
    void setUp() {
        factory = new MemberFactory();
    }

    @Test
    void mapsAllFieldsFromMemberToDto() {
        Member member = Member.builder()
                .id(1L)
                .fullName("Jane Doe")
                .emailAddress("jane.doe@example.com")
                .isActive(true)
                .build();

        MemberDto dto = factory.entityToDto(member);

        assertThat(dto.getId()).isEqualTo(member.getId());
        assertThat(dto.getFullName()).isEqualTo(member.getFullName());
        assertThat(dto.getEmailAddress()).isEqualTo(member.getEmailAddress());
        assertThat(dto.getIsActive()).isEqualTo(member.getIsActive());
    }

    @Test
    void mapsInactiveMember() {
        Member member = Member.builder()
                .id(2L)
                .fullName("John Doe")
                .emailAddress("john.doe@example.com")
                .isActive(false)
                .build();

        MemberDto dto = factory.entityToDto(member);

        assertThat(dto.getIsActive()).isFalse();
    }
}

