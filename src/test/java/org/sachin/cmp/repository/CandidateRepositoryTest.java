
package org.sachin.cmp.repository;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.sachin.cmp.entity.Candidate;
import org.sachin.cmp.enums.CandidateStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CandidateRepositoryTest {

    @Autowired
    private CandidateRepository candidateRepository;

    @Autowired
    private EntityManager entityManager;

    private Candidate createCandidate() {
        Candidate candidate = new Candidate();

        candidate.setFirstName("Rahul");
        candidate.setLastName("Sharma");
        candidate.setEmail(UUID.randomUUID() + "@example.com");
        candidate.setPhone("+919876543210");
        candidate.setSkills("Java, Spring Boot, MySQL");
        candidate.setCurrentCompany("Example Technologies");
        candidate.setLocation("Delhi");

        return candidate;
    }

    @Test
    void shouldSaveCandidate() {
        Candidate candidate = createCandidate();

        Candidate saved = candidateRepository.saveAndFlush(candidate);

        assertNotNull(saved.getId());

        entityManager.clear();

        Candidate persisted = candidateRepository.findById(saved.getId())
                .orElseThrow();

        assertEquals("Rahul", persisted.getFirstName());
        assertEquals(candidate.getEmail(), persisted.getEmail());
        assertEquals(0, persisted.getExperienceYears());
        assertEquals(CandidateStatus.APPLIED, persisted.getStatus());

        assertNotNull(persisted.getCreatedAt());
        assertNotNull(persisted.getUpdatedAt());

        assertEquals(
                persisted.getCreatedAt(),
                persisted.getUpdatedAt()
        );
    }

    @Test
    void shouldFindCandidateById() {
        Candidate saved = candidateRepository.saveAndFlush(
                createCandidate()
        );

        entityManager.clear();

        Candidate found = candidateRepository.findById(saved.getId())
                .orElseThrow();

        assertEquals(saved.getId(), found.getId());
        assertEquals(saved.getEmail(), found.getEmail());
        assertEquals("Rahul", found.getFirstName());
        assertEquals("Sharma", found.getLastName());
        assertEquals("+919876543210", found.getPhone());
        assertEquals("Java, Spring Boot, MySQL", found.getSkills());
        assertEquals("Example Technologies", found.getCurrentCompany());
        assertEquals("Delhi", found.getLocation());
    }

    @Test
    void shouldFindAllCandidates() {
        Candidate first = candidateRepository.saveAndFlush(
                createCandidate()
        );

        Candidate second = candidateRepository.saveAndFlush(
                createCandidate()
        );

        entityManager.clear();

        List<Candidate> candidates = candidateRepository.findAll();

        assertTrue(candidates.stream()
                .anyMatch(c -> c.getId().equals(first.getId())));

        assertTrue(candidates.stream()
                .anyMatch(c -> c.getId().equals(second.getId())));
    }

    @Test
    void shouldUpdateCandidate() {
        Candidate saved = candidateRepository.saveAndFlush(
                createCandidate()
        );

        Long id = saved.getId();

        entityManager.clear();

        Candidate existing = candidateRepository.findById(id)
                .orElseThrow();

        LocalDateTime originalCreatedAt = existing.getCreatedAt();
        LocalDateTime originalUpdatedAt = existing.getUpdatedAt();

        existing.setLocation("Mumbai");
        existing.setExperienceYears(5);
        existing.setStatus(CandidateStatus.INTERVIEW);

        candidateRepository.saveAndFlush(existing);

        entityManager.clear();

        Candidate updated = candidateRepository.findById(id)
                .orElseThrow();

        assertEquals("Mumbai", updated.getLocation());
        assertEquals(5, updated.getExperienceYears());
        assertEquals(CandidateStatus.INTERVIEW, updated.getStatus());

        assertEquals(originalCreatedAt, updated.getCreatedAt());

        assertFalse(
                updated.getUpdatedAt().isBefore(originalUpdatedAt)
        );
    }

    @Test
    void shouldDeleteCandidate() {
        Candidate saved = candidateRepository.saveAndFlush(
                createCandidate()
        );

        Long id = saved.getId();

        candidateRepository.deleteById(id);
        candidateRepository.flush();

        entityManager.clear();

        assertTrue(candidateRepository.findById(id).isEmpty());
    }

    @Test
    void shouldRejectDuplicateEmail() {
        Candidate first = candidateRepository.saveAndFlush(
                createCandidate()
        );

        Candidate duplicate = createCandidate();
        duplicate.setEmail(first.getEmail());

        assertThrows(
                DataIntegrityViolationException.class,
                () -> candidateRepository.saveAndFlush(duplicate)
        );
    }

    @Test
    void shouldRejectNegativeExperience() {
        Candidate candidate = createCandidate();
        candidate.setExperienceYears(-1);

        assertThrows(
                DataIntegrityViolationException.class,
                () -> candidateRepository.saveAndFlush(candidate)
        );
    }
}
