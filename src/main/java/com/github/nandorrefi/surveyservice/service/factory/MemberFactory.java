package com.github.nandorrefi.surveyservice.service.factory;

import com.github.nandorrefi.surveyservice.domain.entity.Member;
import com.github.nandorrefi.surveyservice.domain.presentation.MemberDto;
import org.springframework.stereotype.Component;

@Component
public class MemberFactory {

    public MemberDto entityToDto(Member member) {
        return MemberDto.builder()
                .id(member.getId())
                .fullName(member.getFullName())
                .emailAddress(member.getEmailAddress())
                .isActive(member.getIsActive())
                .build();
    }
}

