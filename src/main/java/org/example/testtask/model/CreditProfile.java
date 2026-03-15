package org.example.testtask.model;

import lombok.*;
import org.example.testtask.enumerations.CreditSegment;

@Getter
@Setter
@EqualsAndHashCode
public class CreditProfile {

    private String personalCode;
    private CreditSegment segment;

    public CreditProfile(String personalCode, CreditSegment segment) {
        this.personalCode = personalCode;
        this.segment = segment;
    }

    public boolean hasDebt() {
        return CreditSegment.DEBT == segment;
    }
}
