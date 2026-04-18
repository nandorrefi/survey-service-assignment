package com.github.nandorrefi.surveyservice.domain.presentation;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MemberDto {

    private Long id;
    private String fullName;
    private String emailAddress;
    private Boolean isActive;
}
