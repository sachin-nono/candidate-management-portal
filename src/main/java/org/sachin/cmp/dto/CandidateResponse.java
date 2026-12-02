package org.sachin.cmp.dto;

import org.sachin.cmp.enums.CandidateStatus;

import java.time.LocalDateTime;

public record CandidateResponse(

        Long id,
        String firstName,
        String lastName,
        String email,
        String phone,
        String skills,
        Integer experienceYears,
        String currentCompany,
        String location,
        CandidateStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {
}
