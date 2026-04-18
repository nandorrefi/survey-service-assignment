package com.github.nandorrefi.surveyservice.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "surveys")
public class Survey {

    @Id
    @Column(name = "survey_id")
    private Long id;

    @NotBlank
    @Column(name = "name", nullable = false)
    private String name;

    @NotNull
    @Min(0)
    @Column(name = "expected_completes", nullable = false)
    private Integer expectedCompletes;

    @NotNull
    @Min(0)
    @Column(name = "completion_points", nullable = false)
    private Integer completionPoints;

    @NotNull
    @Min(0)
    @Column(name = "filtered_points", nullable = false)
    private Integer filteredPoints;

    @Builder.Default
    @OneToMany(mappedBy = "survey")
    private Set<Participation> participations = new HashSet<>();

}

