package org.example.testtask.model.decision;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.example.testtask.enumerations.DecisionStatus;

import java.math.BigDecimal;

@Getter
@Setter
public class PositiveDecision extends Decision {

    private BigDecimal loanAmount;
    private Integer loanPeriod;

    public PositiveDecision(BigDecimal loanAmount, Integer loanPeriod) {
        this.status = DecisionStatus.APPROVED;
        this.loanAmount = loanAmount;
        this.loanPeriod = loanPeriod;
    }
}