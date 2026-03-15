package org.example.testtask.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.testtask.dto.LoanRequest;
import org.example.testtask.model.decision.Decision;
import org.example.testtask.service.DecisionService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/loans")
@Validated
@RequiredArgsConstructor
public class LoanController {

    private final DecisionService decisionService;

    @PostMapping
    public Decision makeLoanDecision(@Valid @RequestBody LoanRequest loanRequest) {
        return decisionService.makeDecision(
                loanRequest.getPersonalCode(),
                loanRequest.getLoanAmount(),
                loanRequest.getLoanPeriod()
        );
    }
}
