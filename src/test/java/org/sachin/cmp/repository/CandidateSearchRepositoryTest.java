
package org.sachin.cmp.repository;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.sachin.cmp.entity.Candidate;
import org.sachin.cmp.enums.CandidateStatus;
import org.sachin.cmp.specification.CandidateSpecification;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CandidateSearchRepositoryTest {

    @Autowired
    private CandidateRepository candidateRepository;

    @Autowired
    private EntityManager entityManager;

    private Candidate rahul;
    private Candidate priya;
    private Candidate amit;
    private Candidate neha;

    @BeforeEach
    void setUp() {

        rahul = createCandidate(
                "Rahul", "Sharma",
                "Java, Spring Boot",
                "Infosys", "Mumbai", 5,
                CandidateStatus.INTERVIEW
        );

        priya = createCandidate(
                "Priya", "Verma",
                "Python, Django",
                "TCS", "Delhi", 3,
                CandidateStatus.APPLIED
        );

        amit = createCandidate(
                "Amit", "Kumar",
                "Java, MySQL",
                "Wipro", "Mumbai", 2,
                CandidateStatus.SCREENING
        );

        neha = createCandidate(
                "Neha", "Singh",
                "Java, Docker, 100%, CI_CD, Build!",
                "Accenture", "Bengaluru", 6,
                CandidateStatus.HIRED
        );

        candidateRepository.saveAll(
                List.of(rahul, priya, amit, neha)
        );

        candidateRepository.flush();
        entityManager.clear();
    }

    @Test
    void shouldReturnAllCandidatesWithoutFilters() {

        assertMatches(
                search(null, null, null, null),
                rahul, priya, amit, neha
        );
    }

    @Test
    void shouldSearchSkillsIgnoringCase() {

        assertMatches(
                search("jAvA", null, null, null),
                rahul, amit, neha
        );
    }

    @Test
    void shouldSearchByFirstName() {

        assertMatches(
                search("Rah", null, null, null),
                rahul
        );
    }

    @Test
    void shouldSearchByLastName() {

        assertMatches(
                search("Verma", null, null, null),
                priya
        );
    }

    @Test
    void shouldSearchByFullName() {

        assertMatches(
                search("  RAHUL SHARMA  ", null, null, null),
                rahul
        );
    }

    @Test
    void shouldSearchByEmail() {

        assertMatches(
                search(amit.getEmail(), null, null, null),
                amit
        );
    }

    @Test
    void shouldSearchByCompany() {

        assertMatches(
                search("accent", null, null, null),
                neha
        );
    }

    @Test
    void shouldFilterByLocationIgnoringCase() {

        assertMatches(
                search(null, "mumbai", null, null),
                rahul, amit
        );
    }

    @Test
    void shouldFilterByMinimumExperience() {

        assertMatches(
                search(null, null, 3, null),
                rahul, priya, neha
        );
    }

    @Test
    void shouldFilterByStatus() {

        assertMatches(
                search(null, null, null,
                        CandidateStatus.INTERVIEW),
                rahul
        );
    }

    @Test
    void shouldCombineAllSearchFilters() {

        assertMatches(
                search("Java", "Mumbai", 3,
                        CandidateStatus.INTERVIEW),
                rahul
        );

        assertMatches(
                search("Java", "Delhi", 3,
                        CandidateStatus.INTERVIEW)
        );
    }

    @Test
    void shouldIgnoreBlankSearchAndLocation() {

        assertMatches(
                search("   ", "   ", null, null),
                rahul, priya, amit, neha
        );
    }

    @Test
    void shouldTreatLikeWildcardsAsLiteralCharacters() {

        assertMatches(
                search("%", null, null, null),
                neha
        );

        assertMatches(
                search("_", null, null, null),
                neha
        );

        assertMatches(
                search("!", null, null, null),
                neha
        );
    }

    private List<Candidate> search(
            String keyword,
            String location,
            Integer minExperience,
            CandidateStatus status) {

        return candidateRepository.findAll(
                CandidateSpecification.withFilters(
                        keyword,
                        location,
                        minExperience,
                        status
                )
        );
    }

    private void assertMatches(
            List<Candidate> actual,
            Candidate... expected) {

        Set<Long> actualIds = actual.stream()
                .map(Candidate::getId)
                .collect(Collectors.toSet());

        Set<Long> expectedIds = List.of(expected)
                .stream()
                .map(Candidate::getId)
                .collect(Collectors.toSet());

        assertEquals(expectedIds, actualIds);
        assertEquals(expected.length, actual.size());
    }

    private Candidate createCandidate(
            String firstName,
            String lastName,
            String skills,
            String company,
            String location,
            Integer experience,
            CandidateStatus status) {

        Candidate candidate = new Candidate();

        candidate.setFirstName(firstName);
        candidate.setLastName(lastName);
        candidate.setEmail(
                UUID.randomUUID() + "@example.com"
        );
        candidate.setSkills(skills);
        candidate.setCurrentCompany(company);
        candidate.setLocation(location);
        candidate.setExperienceYears(experience);
        candidate.setStatus(status);

        return candidate;
    }
}
