package org.example.testtask.repository;

import jakarta.validation.constraints.NotBlank;
import org.example.testtask.enumerations.CreditSegment;
import org.example.testtask.model.CreditProfile;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Repository;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Validated
@Repository
public class CreditProfileRepository {

    private List<CreditProfile> creditProfiles = List.of(
            new CreditProfile("49002010965", CreditSegment.DEBT),
            new CreditProfile("49002010976", CreditSegment.SEGMENT_1),
            new CreditProfile("49002010987", CreditSegment.SEGMENT_2),
            new CreditProfile("49002010998", CreditSegment.SEGMENT_3)
    );

    public CreditProfile getCreditProfileByPersonalCode(@NotBlank String personalCode) {
        return creditProfiles.stream()
                .filter(profile -> personalCode.equals(profile.getPersonalCode()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Credit profile not found for personal code: " + personalCode));
    }
}
