package org.example.testtask.model.decision;

import lombok.Getter;
import org.example.testtask.enumerations.DecisionStatus;

@Getter
public abstract class Decision {

    protected DecisionStatus status;
}