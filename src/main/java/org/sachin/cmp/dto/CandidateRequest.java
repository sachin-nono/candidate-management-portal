package org.sachin.cmp.dto;

import org.sachin.cmp.enums.CandidateStatus;

public record CandidateRequest(

        String firstName,
        String lastName,
        String email,
        String phone,
        String skills,
        Integer experienceYears,
        String currentCompany,
        String location,
        CandidateStatus status

) {
}
