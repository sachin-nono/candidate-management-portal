package org.sachin.cmp.mapper;

import org.sachin.cmp.dto.CandidateRequest;
import org.sachin.cmp.dto.CandidateResponse;
import org.sachin.cmp.entity.Candidate;
import org.sachin.cmp.enums.CandidateStatus;
import org.springframework.stereotype.Component;

@Component
public class CandidateMapper {

    public Candidate toEntityForCreate(
            CandidateRequest request) {

        Candidate candidate = toEntityForUpdate(request);

        if (request.experienceYears() == null) {
            candidate.setExperienceYears(0);
        }

        if (request.status() == null) {
            candidate.setStatus(CandidateStatus.APPLIED);
        }

        return candidate;
    }

    public Candidate toEntityForUpdate(
            CandidateRequest request) {

        Candidate candidate = new Candidate();

        candidate.setFirstName(request.firstName());
        candidate.setLastName(request.lastName());
        candidate.setEmail(request.email());
        candidate.setPhone(request.phone());
        candidate.setSkills(request.skills());
        candidate.setExperienceYears(request.experienceYears());
        candidate.setCurrentCompany(request.currentCompany());
        candidate.setLocation(request.location());
        candidate.setStatus(request.status());

        return candidate;
    }

    public CandidateResponse toResponse(
            Candidate candidate) {

        return new CandidateResponse(
                candidate.getId(),
                candidate.getFirstName(),
                candidate.getLastName(),
                candidate.getEmail(),
                candidate.getPhone(),
                candidate.getSkills(),
                candidate.getExperienceYears(),
                candidate.getCurrentCompany(),
                candidate.getLocation(),
                candidate.getStatus(),
                candidate.getCreatedAt(),
                candidate.getUpdatedAt()
        );
    }
}
