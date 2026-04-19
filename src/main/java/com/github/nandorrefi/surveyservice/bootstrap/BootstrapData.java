package com.github.nandorrefi.surveyservice.bootstrap;

import com.github.nandorrefi.surveyservice.domain.entity.Member;
import com.github.nandorrefi.surveyservice.domain.entity.Participation;
import com.github.nandorrefi.surveyservice.domain.entity.Status;
import com.github.nandorrefi.surveyservice.domain.entity.Survey;
import com.github.nandorrefi.surveyservice.repository.MemberRepository;
import com.github.nandorrefi.surveyservice.repository.ParticipationRepository;
import com.github.nandorrefi.surveyservice.repository.StatusRepository;
import com.github.nandorrefi.surveyservice.repository.SurveyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.InputStreamReader;
import java.io.Reader;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class BootstrapData implements CommandLineRunner {

    public static final String STATUS_DATA_PATH = "data/statuses.csv";
    public static final String MEMBER_DATA_PATH = "data/members.csv";
    public static final String SURVEY_DATA_PATH = "data/surveys.csv";
    public static final String PARTICIPATION_DATA_PATH = "data/participation.csv";

    private final MemberRepository memberRepository;
    private final ParticipationRepository participationRepository;
    private final StatusRepository statusRepository;
    private final SurveyRepository surveyRepository;
    @Value("${data.bootstrap-enabled:true}")
    private final boolean isEnabled;

    @Override
    public void run(String... args) throws Exception {
        if (!isEnabled) {
            log.info("Bootstrap is disabled. Data is not loaded");
            return;
        }

        loadStatuses();
        loadMembers();
        loadSurveys();
        loadParticipation();
        log.info("Finished loading data");
    }

    private void loadStatuses() throws Exception {
        log.info("Loading Status data");
        try (Reader reader = new InputStreamReader(new ClassPathResource(STATUS_DATA_PATH).getInputStream())) {
            CSVParser parser = CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).get().parse(reader);
            for (CSVRecord record : parser) {
                statusRepository.save(Status.builder()
                        .id(Long.parseLong(record.get(0).trim()))
                        .name(record.get(1).trim())
                        .build());
            }
        } catch (Exception e) {
            log.error("Failed to load Status data");
            throw e;
        }
    }

    private void loadMembers() throws Exception {
        log.info("Loading Member data");
        try (Reader reader = new InputStreamReader(new ClassPathResource(MEMBER_DATA_PATH).getInputStream())) {
            CSVParser parser = CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).get().parse(reader);
            for (CSVRecord record : parser) {
                memberRepository.save(Member.builder()
                        .id(Long.parseLong(record.get(0).trim()))
                        .fullName(record.get(1).trim())
                        .emailAddress(record.get(2).trim())
                        .isActive(record.get(3).trim().equals("1"))
                        .build());
            }
        } catch (Exception e) {
            log.error("Failed to load Member data");
            throw e;
        }
    }

    private void loadSurveys() throws Exception {
        log.info("Loading Survey data");
        try (Reader reader = new InputStreamReader(new ClassPathResource(SURVEY_DATA_PATH).getInputStream())) {
            CSVParser parser = CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).get().parse(reader);
            for (CSVRecord record : parser) {
                surveyRepository.save(Survey.builder()
                        .id(Long.parseLong(record.get(0).trim()))
                        .name(record.get(1).trim())
                        .expectedCompletes(Integer.parseInt(record.get(2).trim()))
                        .completionPoints(Integer.parseInt(record.get(3).trim()))
                        .filteredPoints(Integer.parseInt(record.get(4).trim()))
                        .build());
            }
        } catch (Exception e) {
            log.error("Failed to load Survey data");
            throw e;
        }
    }

    private void loadParticipation() throws Exception {
        log.info("Loading Participation data");
        Map<Long, Member> members = new HashMap<>();
        memberRepository.findAll().forEach(m -> members.put(m.getId(), m));

        Map<Long, Survey> surveys = new HashMap<>();
        surveyRepository.findAll().forEach(s -> surveys.put(s.getId(), s));

        Map<Long, Status> statuses = new HashMap<>();
        statusRepository.findAll().forEach(s -> statuses.put(s.getId(), s));

        try (Reader reader = new InputStreamReader(new ClassPathResource(PARTICIPATION_DATA_PATH).getInputStream())) {
            CSVParser parser = CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).get().parse(reader);
            for (CSVRecord record : parser) {
                String rawLength = record.get(3).trim();
                participationRepository.save(Participation.builder()
                        .member(members.get(Long.parseLong(record.get(0).trim())))
                        .survey(surveys.get(Long.parseLong(record.get(1).trim())))
                        .status(statuses.get(Long.parseLong(record.get(2).trim())))
                        .length(rawLength.isEmpty() ? null : Integer.parseInt(rawLength))
                        .build());
            }
        } catch (Exception e) {
            log.error("Failed to load Participation data");
            throw e;
        }
    }
}
