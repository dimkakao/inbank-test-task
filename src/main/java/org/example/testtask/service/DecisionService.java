package org.example.testtask.service;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.testtask.enumerations.CreditSegment;
import org.example.testtask.model.CreditProfile;
import org.example.testtask.model.decision.Decision;
import org.example.testtask.model.decision.NegativeDecision;
import org.example.testtask.model.decision.PositiveDecision;
import org.example.testtask.repository.CreditProfileRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static org.example.testtask.util.BigDecimalUtil.*;

@Service
@RequiredArgsConstructor
@Validated
@Slf4j
public class DecisionService {

    private static final BigDecimal APPROVAL_THRESHOLD = BigDecimal.ONE;
    private static final int CREDIT_SCORE_SCALE = 10;

    private final CreditProfileRepository creditProfileRepository;

    @Value("${app.loan.min-amount}")
    private BigDecimal minLoanAmount;
    @Value("${app.loan.max-amount}")
    private BigDecimal maxLoanAmount;
    @Value("${app.loan.max-term}")
    private Integer maxLoanPeriod;

    public Decision makeDecision(@NotBlank String personalCode, @NotNull BigDecimal loanAmount, @NotNull Integer loanPeriod) {
        CreditProfile creditProfile = creditProfileRepository.getCreditProfileByPersonalCode(personalCode);
        CreditSegment segment = creditProfile.getSegment();

        if (creditProfile.hasDebt()) {
            log.info("Applicant with personal code {} has outstanding debt, rejecting loan application.", personalCode);
            return new NegativeDecision("Applicant has outstanding debt.");
        }

        BigDecimal creditScore = getCreditScore(segment, loanAmount, loanPeriod);
        log.info("Calculated credit score for personal code {}: {}", personalCode, creditScore);

        BigDecimal resultLoanAmount = loanAmount;
        Integer resultLoanPeriod = loanPeriod;
        Decision decision = null;

        if (isEqualTo(creditScore, APPROVAL_THRESHOLD)) {
            log.info("Credit score = 1 for personal code {}. Loan amount and period remain unchanged.", personalCode);
            decision = new PositiveDecision(resultLoanAmount.setScale(2, RoundingMode.HALF_UP), resultLoanPeriod);
        } else if (isGreaterThan(creditScore, APPROVAL_THRESHOLD)) {
            BigDecimal potentialLoan = calculateMaxAmount(segment, loanPeriod);
            resultLoanAmount = potentialLoan.min(maxLoanAmount);
            log.info("Credit score > 1 for personal code {}, potential loan amount based on segment and period: {}", personalCode, potentialLoan);
            decision = new PositiveDecision(resultLoanAmount.setScale(2, RoundingMode.HALF_UP), resultLoanPeriod);
        } else if (isLessThan(creditScore, APPROVAL_THRESHOLD)) {
            BigDecimal potentialLoan = calculateMaxAmount(segment, loanPeriod);
            if (isGreaterThanOrEqualTo(potentialLoan, minLoanAmount)) {
                resultLoanAmount = potentialLoan.min(maxLoanAmount);
                log.info("Credit score < 1 for personal code {}, potential loan amount based on segment and period: {}", personalCode, potentialLoan);
                decision = new PositiveDecision(resultLoanAmount.setScale(2, RoundingMode.HALF_UP), resultLoanPeriod);
            } else if (isLessThan(potentialLoan, minLoanAmount)) {
                log.info("Credit score < 1 for personal code {}, potential loan amount based on segment and period is below minimum: {}", personalCode, potentialLoan);
                for (int period = maxLoanPeriod; period > loanPeriod; period--) {
                    log.info("Trying to find acceptable loan period for personal code {}: {}", personalCode, period);
                    potentialLoan = calculateMaxAmount(segment, period);
                    if (isGreaterThanOrEqualTo(potentialLoan, minLoanAmount)) {
                        resultLoanAmount = potentialLoan.min(maxLoanAmount);
                        resultLoanPeriod = period;
                        log.info("Found acceptable loan period for personal code {}: {}, potential loan amount: {}", personalCode, period, potentialLoan);
                        decision = new PositiveDecision(resultLoanAmount.setScale(2, RoundingMode.HALF_UP), resultLoanPeriod);
                        break;
                    }
                }
            }
        }

        if (decision != null) {
            log.info("Requested loan amount for personal code {}: {}. Requested period: {}", personalCode, loanAmount, loanPeriod);
            log.info("Final loan amount for personal code {}: {}. Period: {}", personalCode, resultLoanAmount, resultLoanPeriod);
        } else {
            log.info("No acceptable loan amount found for personal code {}, credit score is too low and potential loan amount is below minimum.", personalCode);
            decision = new NegativeDecision("Credit score is too low, resulting loan amount is below minimum.");
        }
        return decision;
    }

    // Calculate the maximum loan amount based on the credit segment and loan period
    // Formula: maxAmount = creditModifier * loanPeriod
    private BigDecimal calculateMaxAmount(CreditSegment segment, Integer loanPeriod) {
        return calculateAmount(segment, loanPeriod, APPROVAL_THRESHOLD);
    }

    // Calculate the loan amount based on the credit segment, loan period, and credit score
    // Formula: amount = creditModifier * loanPeriod / score
    private BigDecimal calculateAmount(CreditSegment segment, Integer loanPeriod, BigDecimal score) {
        return BigDecimal.valueOf(segment.getModifier())
                .multiply(BigDecimal.valueOf(loanPeriod))
                .divide(score, 2, RoundingMode.HALF_UP);
    }

    // Calculate the credit score based on the credit segment, loan amount, and loan period
    // Formula: score = (creditModifier / loanAmount) * loanPeriod
    private BigDecimal getCreditScore(CreditSegment segment, BigDecimal loanAmount, Integer loanPeriod) {
        BigDecimal creditModifier = BigDecimal.valueOf(segment.getModifier());
        return creditModifier.divide(loanAmount, CREDIT_SCORE_SCALE, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(loanPeriod));
    }
}
