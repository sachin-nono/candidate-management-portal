package org.sachin.cmp.controller;

import org.sachin.cmp.dto.CandidateRequest;
import org.sachin.cmp.dto.CandidateResponse;
import org.sachin.cmp.entity.Candidate;
import org.sachin.cmp.mapper.CandidateMapper;
import org.sachin.cmp.service.CandidateService;
import org.sachin.cmp.enums.CandidateStatus;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestParam;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/candidates")
public class CandidateController {

    private final CandidateService candidateService;
    private final CandidateMapper candidateMapper;

    public CandidateController(
            CandidateService candidateService,
            CandidateMapper candidateMapper) {

        this.candidateService = candidateService;
        this.candidateMapper = candidateMapper;
    }

    @PostMapping
    public ResponseEntity<CandidateResponse> createCandidate(
            @RequestBody CandidateRequest request) {

        Candidate candidate =
                candidateMapper.toEntityForCreate(request);

        Candidate savedCandidate =
                candidateService.createCandidate(candidate);

        CandidateResponse response =
                candidateMapper.toResponse(savedCandidate);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequestUri()
                .path("/{id}")
                .buildAndExpand(savedCandidate.getId())
                .toUri();

        return ResponseEntity.created(location)
                .body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CandidateResponse> getCandidateById(
            @PathVariable("id") Long id) {

        Candidate candidate =
                candidateService.getCandidateById(id);

        CandidateResponse response =
                candidateMapper.toResponse(candidate);

        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<CandidateResponse>> getAllCandidates(

            @RequestParam(name = "search", required = false)
            String search,

            @RequestParam(name = "location", required = false)
            String location,

            @RequestParam(name = "minExperience", required = false)
            Integer minExperience,

            @RequestParam(name = "status", required = false)
            CandidateStatus status) {

        if (minExperience != null && minExperience < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Minimum experience cannot be negative."
            );
        }

        List<CandidateResponse> candidates = candidateService
                .searchCandidates(
                        search,
                        location,
                        minExperience,
                        status
                )
                .stream()
                .map(candidateMapper::toResponse)
                .toList();

        return ResponseEntity.ok(candidates);
    }


    @PutMapping("/{id}")
    public ResponseEntity<CandidateResponse> updateCandidate(
            @PathVariable("id") Long id,
            @RequestBody CandidateRequest request) {

        Candidate candidate =
                candidateMapper.toEntityForUpdate(request);

        Candidate updatedCandidate =
                candidateService.updateCandidate(id, candidate);

        CandidateResponse response =
                candidateMapper.toResponse(updatedCandidate);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCandidate(
            @PathVariable("id") Long id) {

        candidateService.deleteCandidate(id);

        return ResponseEntity.noContent().build();
    }
}
