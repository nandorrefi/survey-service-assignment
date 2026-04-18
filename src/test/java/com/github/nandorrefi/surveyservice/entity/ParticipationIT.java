package com.github.nandorrefi.surveyservice.entity;

import com.github.nandorrefi.surveyservice.domain.entity.Member;
import com.github.nandorrefi.surveyservice.domain.entity.Participation;
import com.github.nandorrefi.surveyservice.domain.entity.Status;
import com.github.nandorrefi.surveyservice.domain.entity.Survey;
import com.github.nandorrefi.surveyservice.repository.MemberRepository;
import com.github.nandorrefi.surveyservice.repository.ParticipationRepository;
import com.github.nandorrefi.surveyservice.repository.StatusRepository;
import com.github.nandorrefi.surveyservice.repository.SurveyRepository;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class ParticipationIT {

    @Autowired
    private ParticipationRepository participationRepository;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private SurveyRepository surveyRepository;

    @Autowired
    private StatusRepository statusRepository;

    private Member member;
    private Survey survey;
    private Status status;

    @BeforeEach
    void setUp() {
        member = Member.builder()
                .id(10L)
                .fullName("Tom Member")
                .emailAddress("tom.member@example.com")
                .isActive(true)
                .build();
        memberRepository.saveAndFlush(member);

        survey = Survey.builder()
                .id(20L)
                .name("Survey X")
                .expectedCompletes(40)
                .completionPoints(6)
                .filteredPoints(2)
                .build();
        surveyRepository.saveAndFlush(survey);

        status = Status.builder()
                .id(30L)
                .name("Completed")
                .build();
        statusRepository.saveAndFlush(status);
    }

    @Test
    void saveParticipation() {
        Participation participation = Participation.builder()
                .member(member)
                .survey(survey)
                .status(status)
                .length(15)
                .build();

        participationRepository.saveAndFlush(participation);

        Participation.ParticipationId id = new Participation.ParticipationId(member.getId(), survey.getId());
        Optional<Participation> savedParticipation = participationRepository.findById(id);

        assertThat(savedParticipation).isPresent();
        assertThat(savedParticipation.get().getMember().getFullName()).isEqualTo(member.getFullName());
        assertThat(savedParticipation.get().getStatus().getName()).isEqualTo(status.getName());
        assertThat(savedParticipation.get().getSurvey().getExpectedCompletes()).isEqualTo(survey.getExpectedCompletes());
        assertThat(savedParticipation.get().getLength()).isEqualTo(15);
    }

    @Test
    void allowNullLength() {
        Participation participation = Participation.builder()
                .member(member)
                .survey(survey)
                .status(status)
                .length(null)
                .build();

        participationRepository.saveAndFlush(participation);

        Participation.ParticipationId id = new Participation.ParticipationId();
        id.setMember(member.getId());
        id.setSurvey(survey.getId());

        assertThat(participationRepository.findById(id)).isPresent();
    }

    @Test
    void rejectNegativeLength() {
        Participation participation = Participation.builder()
                .member(member)
                .survey(survey)
                .status(status)
                .length(-1)
                .build();

        assertThatThrownBy(() -> participationRepository.saveAndFlush(participation)).isInstanceOf(ConstraintViolationException.class);
    }
}
