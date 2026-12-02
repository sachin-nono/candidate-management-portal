package org.sachin.cmp.service;

import org.sachin.cmp.entity.Candidate;
import org.sachin.cmp.exception.CandidateNotFoundException;
import org.sachin.cmp.exception.DuplicateEmailException;
import org.sachin.cmp.repository.CandidateRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.sachin.cmp.enums.CandidateStatus;
import org.sachin.cmp.specification.CandidateSpecification;
import org.springframework.data.jpa.domain.Specification;

import java.sql.SQLException;
import java.util.List;

@Service
public class CandidateService {

    private final CandidateRepository candidateRepository;

    public CandidateService(
            CandidateRepository candidateRepository) {
        this.candidateRepository = candidateRepository;
    }

    @Transactional
    public Candidate createCandidate(Candidate candidate) {

        if (candidateRepository.existsByEmail(
                candidate.getEmail())) {
            throw new DuplicateEmailException();
        }

        return saveCandidate(candidate);
    }

    @Transactional(readOnly = true)
    public Candidate getCandidateById(Long id) {

        return findCandidateOrThrow(id);
    }

    @Transactional(readOnly = true)
    public List<Candidate> getAllCandidates() {

        return candidateRepository.findAll();
    }

    @Transactional
    public Candidate updateCandidate(
            Long id, Candidate candidate) {

        Candidate existing = findCandidateOrThrow(id);

        if (candidateRepository.existsByEmailAndIdNot(
                candidate.getEmail(), id)) {
            throw new DuplicateEmailException();
        }

        existing.setFirstName(candidate.getFirstName());
        existing.setLastName(candidate.getLastName());
        existing.setEmail(candidate.getEmail());
        existing.setPhone(candidate.getPhone());
        existing.setSkills(candidate.getSkills());
        existing.setExperienceYears(candidate.getExperienceYears());
        existing.setCurrentCompany(candidate.getCurrentCompany());
        existing.setLocation(candidate.getLocation());
        existing.setStatus(candidate.getStatus());

        return saveCandidate(existing);
    }

    @Transactional
    public void deleteCandidate(Long id) {

        Candidate existing = findCandidateOrThrow(id);

        candidateRepository.delete(existing);
    }

    private Candidate findCandidateOrThrow(Long id) {

        return candidateRepository.findById(id)
                .orElseThrow(
                        () -> new CandidateNotFoundException(id)
                );
    }

    private Candidate saveCandidate(Candidate candidate) {

        try {
            return candidateRepository.saveAndFlush(candidate);

        } catch (DataIntegrityViolationException exception) {

            if (isDuplicateKeyViolation(exception)) {
                throw new DuplicateEmailException(exception);
            }

            throw exception;
        }
    }

    private boolean isDuplicateKeyViolation(Throwable exception) {

        Throwable cause = exception;

        while (cause != null) {

            if (cause instanceof SQLException sqlException
                    && sqlException.getErrorCode() == 1062) {
                return true;
            }

            cause = cause.getCause();
        }

        return false;
    }

    @Transactional(readOnly = true)
    public List<Candidate> searchCandidates(
            String search,
            String location,
            Integer minExperience,
            CandidateStatus status) {

        Specification<Candidate> specification =
                CandidateSpecification.withFilters(
                        search,
                        location,
                        minExperience,
                        status
                );

        return candidateRepository.findAll(specification);
    }

}
