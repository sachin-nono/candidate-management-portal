package org.sachin.cmp.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.sachin.cmp.entity.Candidate;
import org.sachin.cmp.enums.CandidateStatus;
import org.sachin.cmp.exception.CandidateNotFoundException;
import org.sachin.cmp.exception.DuplicateEmailException;
import org.sachin.cmp.repository.CandidateRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.jpa.domain.Specification;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CandidateServiceTest {

    @Mock
    private CandidateRepository candidateRepository;

    @InjectMocks
    private CandidateService candidateService;

    private Candidate candidate;

    private static final Long CANDIDATE_ID = 1L;
    private static final String EMAIL = "rahul@example.com";

    @BeforeEach
    void setUp() {

        candidate = new Candidate();

        candidate.setFirstName("Rahul");
        candidate.setLastName("Sharma");
        candidate.setEmail(EMAIL);
        candidate.setPhone("+919876543210");
        candidate.setSkills("Java, Spring Boot, MySQL");
        candidate.setExperienceYears(3);
        candidate.setCurrentCompany("Example Technologies");
        candidate.setLocation("Delhi");
        candidate.setStatus(CandidateStatus.APPLIED);
    }

    // CREATE TESTS

    @Test
    void shouldCreateCandidateSuccessfully() {

        // Arrange
        when(candidateRepository.existsByEmail(EMAIL))
                .thenReturn(false);

        when(candidateRepository.saveAndFlush(candidate))
                .thenReturn(candidate);

        // Act
        Candidate result =
                candidateService.createCandidate(candidate);

        // Assert
        assertNotNull(result);
        assertEquals(EMAIL, result.getEmail());
        assertEquals("Rahul", result.getFirstName());

        verify(candidateRepository).existsByEmail(EMAIL);
        verify(candidateRepository).saveAndFlush(candidate);
    }

    @Test
    void shouldRejectDuplicateEmailDuringCreation() {

        when(candidateRepository.existsByEmail(EMAIL))
                .thenReturn(true);

        assertThrows(
                DuplicateEmailException.class,
                () -> candidateService.createCandidate(candidate)
        );

        verify(candidateRepository).existsByEmail(EMAIL);

        verify(candidateRepository, never())
                .saveAndFlush(any(Candidate.class));
    }

    @Test
    void shouldTranslateDatabaseDuplicateKeyException() {

        when(candidateRepository.existsByEmail(EMAIL))
                .thenReturn(false);

        SQLException sqlException = new SQLException(
                "Duplicate entry",
                "23000",
                1062
        );

        DataIntegrityViolationException databaseException =
                new DataIntegrityViolationException(
                        "Database constraint violation",
                        sqlException
                );

        when(candidateRepository.saveAndFlush(candidate))
                .thenThrow(databaseException);

        DuplicateEmailException exception = assertThrows(
                DuplicateEmailException.class,
                () -> candidateService.createCandidate(candidate)
        );

        assertSame(databaseException, exception.getCause());

        verify(candidateRepository).saveAndFlush(candidate);
    }

    @Test
    void shouldPropagateOtherIntegrityViolations() {

        when(candidateRepository.existsByEmail(EMAIL))
                .thenReturn(false);

        SQLException sqlException = new SQLException(
                "Check constraint violation",
                "HY000",
                3819
        );

        DataIntegrityViolationException databaseException =
                new DataIntegrityViolationException(
                        "Invalid candidate data",
                        sqlException
                );

        when(candidateRepository.saveAndFlush(candidate))
                .thenThrow(databaseException);

        DataIntegrityViolationException exception = assertThrows(
                DataIntegrityViolationException.class,
                () -> candidateService.createCandidate(candidate)
        );

        assertSame(databaseException, exception);
    }

    // READ TESTS

    @Test
    void shouldGetCandidateById() {

        when(candidateRepository.findById(CANDIDATE_ID))
                .thenReturn(Optional.of(candidate));

        Candidate result =
                candidateService.getCandidateById(CANDIDATE_ID);

        assertSame(candidate, result);
        assertEquals(EMAIL, result.getEmail());

        verify(candidateRepository).findById(CANDIDATE_ID);
    }

    @Test
    void shouldThrowExceptionWhenCandidateNotFound() {

        when(candidateRepository.findById(CANDIDATE_ID))
                .thenReturn(Optional.empty());

        CandidateNotFoundException exception = assertThrows(
                CandidateNotFoundException.class,
                () -> candidateService.getCandidateById(CANDIDATE_ID)
        );

        assertEquals(
                "Candidate not found with ID: " + CANDIDATE_ID,
                exception.getMessage()
        );

        verify(candidateRepository).findById(CANDIDATE_ID);
    }

    @Test
    void shouldGetAllCandidates() {

        Candidate secondCandidate = new Candidate();
        secondCandidate.setFirstName("Priya");
        secondCandidate.setEmail("priya@example.com");

        when(candidateRepository.findAll())
                .thenReturn(List.of(candidate, secondCandidate));

        List<Candidate> result =
                candidateService.getAllCandidates();

        assertEquals(2, result.size());
        assertEquals(EMAIL, result.get(0).getEmail());
        assertEquals(
                "priya@example.com",
                result.get(1).getEmail()
        );

        verify(candidateRepository).findAll();
    }

    @Test
    void shouldReturnEmptyListWhenNoCandidatesExist() {

        when(candidateRepository.findAll())
                .thenReturn(List.of());

        List<Candidate> result =
                candidateService.getAllCandidates();

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(candidateRepository).findAll();
    }

    // UPDATE TESTS

    @Test
    void shouldUpdateCandidateSuccessfully() {

        Candidate updatedCandidate = new Candidate();

        updatedCandidate.setFirstName("Rahul");
        updatedCandidate.setLastName("Verma");
        updatedCandidate.setEmail(EMAIL);
        updatedCandidate.setPhone("+919876543211");
        updatedCandidate.setSkills("Java, Spring Boot, Docker");
        updatedCandidate.setExperienceYears(5);
        updatedCandidate.setCurrentCompany("New Technologies");
        updatedCandidate.setLocation("Mumbai");
        updatedCandidate.setStatus(CandidateStatus.INTERVIEW);

        when(candidateRepository.findById(CANDIDATE_ID))
                .thenReturn(Optional.of(candidate));

        when(candidateRepository.existsByEmailAndIdNot(
                EMAIL, CANDIDATE_ID))
                .thenReturn(false);

        when(candidateRepository.saveAndFlush(candidate))
                .thenReturn(candidate);

        Candidate result = candidateService.updateCandidate(
                CANDIDATE_ID, updatedCandidate
        );

        assertSame(candidate, result);

        assertEquals("Rahul", result.getFirstName());
        assertEquals("Verma", result.getLastName());
        assertEquals(EMAIL, result.getEmail());
        assertEquals("+919876543211", result.getPhone());
        assertEquals(
                "Java, Spring Boot, Docker",
                result.getSkills()
        );
        assertEquals(5, result.getExperienceYears());
        assertEquals(
                "New Technologies",
                result.getCurrentCompany()
        );
        assertEquals("Mumbai", result.getLocation());
        assertEquals(
                CandidateStatus.INTERVIEW,
                result.getStatus()
        );

        verify(candidateRepository).findById(CANDIDATE_ID);

        verify(candidateRepository)
                .existsByEmailAndIdNot(EMAIL, CANDIDATE_ID);

        verify(candidateRepository).saveAndFlush(candidate);
    }

    @Test
    void shouldRejectUpdateWhenCandidateNotFound() {

        when(candidateRepository.findById(CANDIDATE_ID))
                .thenReturn(Optional.empty());

        assertThrows(
                CandidateNotFoundException.class,
                () -> candidateService.updateCandidate(
                        CANDIDATE_ID, candidate
                )
        );

        verify(candidateRepository, never())
                .existsByEmailAndIdNot(any(), any());

        verify(candidateRepository, never())
                .saveAndFlush(any(Candidate.class));
    }

    @Test
    void shouldRejectUpdateWithDuplicateEmail() {

        Candidate updatedCandidate = new Candidate();
        updatedCandidate.setEmail("priya@example.com");

        when(candidateRepository.findById(CANDIDATE_ID))
                .thenReturn(Optional.of(candidate));

        when(candidateRepository.existsByEmailAndIdNot(
                "priya@example.com", CANDIDATE_ID))
                .thenReturn(true);

        assertThrows(
                DuplicateEmailException.class,
                () -> candidateService.updateCandidate(
                        CANDIDATE_ID, updatedCandidate
                )
        );

        assertEquals(EMAIL, candidate.getEmail());

        verify(candidateRepository, never())
                .saveAndFlush(any(Candidate.class));
    }

    // DELETE TESTS

    @Test
    void shouldDeleteCandidateSuccessfully() {

        when(candidateRepository.findById(CANDIDATE_ID))
                .thenReturn(Optional.of(candidate));

        candidateService.deleteCandidate(CANDIDATE_ID);

        verify(candidateRepository).findById(CANDIDATE_ID);
        verify(candidateRepository).delete(candidate);
    }

    @Test
    void shouldRejectDeleteWhenCandidateNotFound() {

        when(candidateRepository.findById(CANDIDATE_ID))
                .thenReturn(Optional.empty());

        assertThrows(
                CandidateNotFoundException.class,
                () -> candidateService.deleteCandidate(CANDIDATE_ID)
        );

        verify(candidateRepository).findById(CANDIDATE_ID);

        verify(candidateRepository, never())
                .delete(any(Candidate.class));
    }
    @Test
    void shouldSearchCandidatesSuccessfully() {

        when(candidateRepository.findAll(
                org.mockito.ArgumentMatchers
                        .<Specification<Candidate>>any()
        )).thenReturn(List.of(candidate));

        List<Candidate> result =
                candidateService.searchCandidates(
                        "Java",
                        "Mumbai",
                        3,
                        CandidateStatus.INTERVIEW
                );

        assertEquals(1, result.size());
        assertSame(candidate, result.getFirst());

        verify(candidateRepository).findAll(
                org.mockito.ArgumentMatchers
                        .<Specification<Candidate>>any()
        );
    }

    @Test
    void shouldReturnEmptyListWhenNoCandidatesMatch() {

        when(candidateRepository.findAll(
                org.mockito.ArgumentMatchers
                        .<Specification<Candidate>>any()
        )).thenReturn(List.of());

        List<Candidate> result =
                candidateService.searchCandidates(
                        "UnknownSkill",
                        null,
                        null,
                        null
                );

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(candidateRepository).findAll(
                org.mockito.ArgumentMatchers
                        .<Specification<Candidate>>any()
        );
    }
}
