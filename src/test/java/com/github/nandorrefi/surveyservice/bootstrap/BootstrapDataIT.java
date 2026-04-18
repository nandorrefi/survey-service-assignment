package com.github.nandorrefi.surveyservice.bootstrap;

import com.github.nandorrefi.surveyservice.domain.entity.Participation;
import com.github.nandorrefi.surveyservice.repository.MemberRepository;
import com.github.nandorrefi.surveyservice.repository.ParticipationRepository;
import com.github.nandorrefi.surveyservice.repository.StatusRepository;
import com.github.nandorrefi.surveyservice.repository.SurveyRepository;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("bootstrap")
@Import(BootstrapData.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class BootstrapDataIT {

    @Autowired
    private BootstrapData bootstrapData;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private SurveyRepository surveyRepository;

    @Autowired
    private StatusRepository statusRepository;

    @Autowired
    private ParticipationRepository participationRepository;

    @BeforeAll
    void setUp() throws Exception {
        bootstrapData.run();
    }

    @Test
    void loadsAllStatuses() {
        assertThat(statusRepository.count()).isEqualTo(4);
    }

    @Test
    void loadsAllMembers() {
        assertThat(memberRepository.count()).isEqualTo(300);
    }

    @Test
    void loadsAllSurveys() {
        assertThat(surveyRepository.count()).isEqualTo(100);
    }

    @Test
    void loadsAllParticipations() {
        assertThat(participationRepository.count()).isEqualTo(3000);
    }

    @Test
    void statusHasCorrectValues() {
        assertThat(statusRepository.findById(1L)).isPresent()
                .hasValueSatisfying(s -> assertThat(s.getName()).isEqualTo("Not asked"));
        assertThat(statusRepository.findById(4L)).isPresent()
                .hasValueSatisfying(s -> assertThat(s.getName()).isEqualTo("Completed"));
    }

    @Test
    void memberHasCorrectValues() {
        assertThat(memberRepository.findById(1L)).isPresent()
                .hasValueSatisfying(m -> {
                    assertThat(m.getFullName()).isEqualTo("Malissa Arn");
                    assertThat(m.getEmailAddress()).isEqualTo("MalissaArn0202@gmail.com");
                    assertThat(m.getIsActive()).isTrue();
                });
    }

    @Test
    void surveyHasCorrectValues() {
        assertThat(surveyRepository.findById(1L)).isPresent()
                .hasValueSatisfying(s -> {
                    assertThat(s.getName()).isEqualTo("Survey 01");
                    assertThat(s.getExpectedCompletes()).isEqualTo(30);
                    assertThat(s.getCompletionPoints()).isEqualTo(5);
                    assertThat(s.getFilteredPoints()).isEqualTo(2);
                });
    }

    @Test
    void participationHasCorrectValues() {
        Participation.ParticipationId id = new Participation.ParticipationId();
        id.setMember(1L);
        id.setSurvey(16L);

        Optional<Participation> participation = participationRepository.findById(id);
        assertThat(participation).isPresent()
                .hasValueSatisfying(p -> {
                    assertThat(p.getLength()).isEqualTo(10);
                    assertThat(p.getStatus().getId()).isEqualTo(4L);
                });
    }

    @Test
    void participationWithNullLengthIsLoaded() {
        Participation.ParticipationId id = new Participation.ParticipationId();
        id.setMember(1L);
        id.setSurvey(25L);

        Optional<Participation> participation = participationRepository.findById(id);
        assertThat(participation).isPresent()
                .hasValueSatisfying(p -> assertThat(p.getLength()).isNull());
    }
}

