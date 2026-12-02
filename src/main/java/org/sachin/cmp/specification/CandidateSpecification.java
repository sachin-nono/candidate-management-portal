
package org.sachin.cmp.specification;

import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import org.sachin.cmp.entity.Candidate;
import org.sachin.cmp.enums.CandidateStatus;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class CandidateSpecification {

    private CandidateSpecification() {
    }

    public static Specification<Candidate> withFilters(
            String search,
            String location,
            Integer minExperience,
            CandidateStatus status) {

        return (root, query, criteriaBuilder) -> {

            List<Predicate> predicates = new ArrayList<>();

            // KEYWORD SEARCH

            if (search != null && !search.isBlank()) {

                String keyword = search.strip()
                        .toLowerCase(Locale.ROOT);

                String pattern =
                        "%" + escapeLike(keyword) + "%";

                Expression<String> fullName =
                        criteriaBuilder.concat(
                                criteriaBuilder.concat(
                                        root.<String>get("firstName"),
                                        " "
                                ),
                                root.<String>get("lastName")
                        );

                Predicate searchPredicate = criteriaBuilder.or(

                        criteriaBuilder.like(
                                criteriaBuilder.lower(
                                        root.<String>get("firstName")
                                ),
                                pattern,
                                '!'
                        ),

                        criteriaBuilder.like(
                                criteriaBuilder.lower(
                                        root.<String>get("lastName")
                                ),
                                pattern,
                                '!'
                        ),

                        criteriaBuilder.like(
                                criteriaBuilder.lower(fullName),
                                pattern,
                                '!'
                        ),

                        criteriaBuilder.like(
                                criteriaBuilder.lower(
                                        root.<String>get("email")
                                ),
                                pattern,
                                '!'
                        ),

                        criteriaBuilder.like(
                                criteriaBuilder.lower(
                                        root.<String>get("skills")
                                ),
                                pattern,
                                '!'
                        ),

                        criteriaBuilder.like(
                                criteriaBuilder.lower(
                                        root.<String>get("currentCompany")
                                ),
                                pattern,
                                '!'
                        )
                );

                predicates.add(searchPredicate);
            }

            // LOCATION FILTER

            if (location != null && !location.isBlank()) {

                predicates.add(
                        criteriaBuilder.equal(
                                root.<String>get("location"),
                                location.strip()
                        )
                );
            }

            // MINIMUM EXPERIENCE FILTER

            if (minExperience != null) {

                predicates.add(
                        criteriaBuilder.greaterThanOrEqualTo(
                                root.<Integer>get("experienceYears"),
                                minExperience
                        )
                );
            }

            // STATUS FILTER

            if (status != null) {

                predicates.add(
                        criteriaBuilder.equal(
                                root.<CandidateStatus>get("status"),
                                status
                        )
                );
            }

            // COMBINE ALL CONDITIONS

            return criteriaBuilder.and(
                    predicates.toArray(Predicate[]::new)
            );
        };
    }

    private static String escapeLike(String value) {

        return value
                .replace("!", "!!")
                .replace("%", "!%")
                .replace("_", "!_");
    }
}
