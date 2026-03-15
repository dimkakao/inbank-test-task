package org.example.testtask.model.decision;

import lombok.Getter;
import lombok.Setter;
import org.example.testtask.enumerations.DecisionStatus;

@Getter
@Setter
public class NegativeDecision extends Decision {

    private String reason;

    public NegativeDecision(String reason) {
        this.status = DecisionStatus.REJECTED;
        this.reason = reason;
    }
}