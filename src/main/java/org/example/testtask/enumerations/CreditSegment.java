package org.example.testtask.enumerations;

import lombok.Getter;

@Getter
public enum CreditSegment {
    DEBT(0),
    SEGMENT_1(100),
    SEGMENT_2(300),
    SEGMENT_3(1000);

    private final int modifier;

    CreditSegment(int modifier) {
        this.modifier = modifier;
    }
}