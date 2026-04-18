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

    public class Name {
        public static final String NOT_ASKED = "Not asked";
        public static final String REJECTED = "Rejected";
        public static final String FILTERED = "Filtered";
        public static final String COMPLETED = "Completed";
    }

    @Id
    @Column(name = "status_id")
    private Long id;

    @NotBlank
    @Column(name = "name", nullable = false, unique = true)
    private String name;
}

