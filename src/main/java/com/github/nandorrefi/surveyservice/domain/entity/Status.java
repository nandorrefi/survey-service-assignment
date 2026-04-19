package com.github.nandorrefi.surveyservice.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "statuses")
public class Status {

    @Getter
    @AllArgsConstructor
    public enum StatusEnum {
        NOT_ASKED(1L, "Not asked"),
        REJECTED(2L, "Rejected"),
        FILTERED(3L, "Filtered"),
        COMPLETED(4L, "Completed");

        private final long id;
        private final String name;
    }

    @Id
    @Column(name = "status_id")
    private Long id;

    @NotBlank
    @Column(name = "name", nullable = false, unique = true)
    private String name;
}
