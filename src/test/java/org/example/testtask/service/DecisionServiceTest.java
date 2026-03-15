package org.example.testtask.service;

import org.example.testtask.enumerations.CreditSegment;
import org.example.testtask.model.CreditProfile;
import org.example.testtask.model.decision.Decision;
import org.example.testtask.model.decision.NegativeDecision;
import org.example.testtask.model.decision.PositiveDecision;
import org.example.testtask.repository.CreditProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.stream.Stream;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DecisionServiceTest {

    private static final String PERSONAL_CODE = "12345678901";
    @Mock
    private CreditProfileRepository creditProfileRepository;
    @InjectMocks
    private DecisionService decisionService;

    private static CreditProfile profileWithDebt() {
        return new CreditProfile(PERSONAL_CODE, CreditSegment.DEBT);
    }

    private static CreditProfile profileWithSegment(CreditSegment segment) {
        return new CreditProfile(PERSONAL_CODE, segment);
    }

    static Stream<Arguments> applicantWithDebtArguments() {
        return Stream.of(
                Arguments.of(profileWithDebt(), new BigDecimal("5000"), 12),
                Arguments.of(profileWithDebt(), new BigDecimal("10000"), 24),
                Arguments.of(profileWithDebt(), new BigDecimal("2000"), 6)
        );
    }

    static Stream<Arguments> testDataForCreditScoreEqualsOne() {
        return Stream.of(
                Arguments.of(profileWithSegment(CreditSegment.SEGMENT_1), new BigDecimal("2000"), 20),
                Arguments.of(profileWithSegment(CreditSegment.SEGMENT_2), new BigDecimal("3600"), 12)
        );
    }

    public static Stream<Arguments> testDataForCreditScoreGreaterThanOne() {
        return Stream.of(
                Arguments.of(profileWithSegment(CreditSegment.SEGMENT_1), new BigDecimal("2000"), 30, new BigDecimal("3000")),
                Arguments.of(profileWithSegment(CreditSegment.SEGMENT_1), new BigDecimal("3000"), 40, new BigDecimal("4000")),
                Arguments.of(profileWithSegment(CreditSegment.SEGMENT_1), new BigDecimal("4500"), 55, new BigDecimal("5500")),
                Arguments.of(profileWithSegment(CreditSegment.SEGMENT_1), new BigDecimal("6000"), 60, new BigDecimal("6000")),

                Arguments.of(profileWithSegment(CreditSegment.SEGMENT_2), new BigDecimal("3000"), 12, new BigDecimal("3600")),
                Arguments.of(profileWithSegment(CreditSegment.SEGMENT_2), new BigDecimal("4000"), 24, new BigDecimal("7200")),
                Arguments.of(profileWithSegment(CreditSegment.SEGMENT_2), new BigDecimal("5000"), 33, new BigDecimal("9900")),
                Arguments.of(profileWithSegment(CreditSegment.SEGMENT_2), new BigDecimal("5000"), 34, new BigDecimal("10000")),
                Arguments.of(profileWithSegment(CreditSegment.SEGMENT_2), new BigDecimal("5000"), 60, new BigDecimal("10000")),

                Arguments.of(profileWithSegment(CreditSegment.SEGMENT_3), new BigDecimal("2000"), 12, new BigDecimal("10000")),
                Arguments.of(profileWithSegment(CreditSegment.SEGMENT_3), new BigDecimal("5000"), 24, new BigDecimal("10000")),
                Arguments.of(profileWithSegment(CreditSegment.SEGMENT_3), new BigDecimal("8000"), 36, new BigDecimal("10000")),
                Arguments.of(profileWithSegment(CreditSegment.SEGMENT_3), new BigDecimal("10000"), 60, new BigDecimal("10000"))
        );
    }

    public static Stream<Arguments> testDataForCreditScoreBelowOneAndPotentialLoanAboveMin() {
        return Stream.of(
                Arguments.of(profileWithSegment(CreditSegment.SEGMENT_1), new BigDecimal("3000"), 24, new BigDecimal("2400")),
                Arguments.of(profileWithSegment(CreditSegment.SEGMENT_1), new BigDecimal("4000"), 36, new BigDecimal("3600")),
                Arguments.of(profileWithSegment(CreditSegment.SEGMENT_1), new BigDecimal("5000"), 48, new BigDecimal("4800")),
                Arguments.of(profileWithSegment(CreditSegment.SEGMENT_1), new BigDecimal("6000"), 55, new BigDecimal("5500")),

                Arguments.of(profileWithSegment(CreditSegment.SEGMENT_2), new BigDecimal("4000"), 12, new BigDecimal("3600")),
                Arguments.of(profileWithSegment(CreditSegment.SEGMENT_2), new BigDecimal("8000"), 20, new BigDecimal("6000")),
                Arguments.of(profileWithSegment(CreditSegment.SEGMENT_2), new BigDecimal("10000"), 30, new BigDecimal("9000")),
                Arguments.of(profileWithSegment(CreditSegment.SEGMENT_2), new BigDecimal("10000"), 33, new BigDecimal("9900"))
        );
    }

    public static Stream<Arguments> testDataForCreditScoreBelowOneAndPotentialLoanBelowMin() {
        return Stream.of(
                Arguments.of(profileWithSegment(CreditSegment.SEGMENT_1), new BigDecimal("2000"), 12, new BigDecimal("6000"), 60),
                Arguments.of(profileWithSegment(CreditSegment.SEGMENT_1), new BigDecimal("3000"), 15, new BigDecimal("6000"), 60),
                Arguments.of(profileWithSegment(CreditSegment.SEGMENT_1), new BigDecimal("4000"), 19, new BigDecimal("6000"), 60),
                Arguments.of(profileWithSegment(CreditSegment.SEGMENT_1), new BigDecimal("5000"), 13, new BigDecimal("6000"), 60)
        );
    }

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(decisionService, "minLoanAmount", new BigDecimal("2000"));
        ReflectionTestUtils.setField(decisionService, "maxLoanAmount", new BigDecimal("10000"));
        ReflectionTestUtils.setField(decisionService, "maxLoanPeriod", 60);
    }

    @DisplayName("Should return NegativeDecision when applicant has debt")
    @ParameterizedTest
    @MethodSource("applicantWithDebtArguments")
    void shouldReturnNegativeDecisionWhenApplicantHasDebt(CreditProfile profile, BigDecimal amount, int period) {
        mockProfile(profile);

        Decision decision = decisionService.makeDecision(PERSONAL_CODE, amount, period);

        assertThat(decision).isInstanceOf(NegativeDecision.class);
        NegativeDecision negativeDecision = (NegativeDecision) decision;
        assertThat(negativeDecision.getReason())
                .containsIgnoringCase("debt");
    }

    @DisplayName("Should approve with exact requested amount when credit score == 1")
    @ParameterizedTest
    @MethodSource("testDataForCreditScoreEqualsOne")
    void shouldApproveExactAmountWhenCreditScoreEqualsOne(CreditProfile profile, BigDecimal amount, int period) {
        mockProfile(profile);

        Decision decision = decisionService.makeDecision(PERSONAL_CODE, amount, period);

        assertThat(decision).isInstanceOf(PositiveDecision.class);
        PositiveDecision positive = (PositiveDecision) decision;
        assertThat(positive.getLoanAmount()).isEqualByComparingTo(amount);
        assertThat(positive.getLoanPeriod()).isEqualTo(period);
    }

    @DisplayName("Should approve higher amount when credit score > 1")
    @ParameterizedTest
    @MethodSource("testDataForCreditScoreGreaterThanOne")
    void shouldApproveHigherAmountWhenCreditScoreGreaterThanOne(
            CreditProfile profile,
            BigDecimal requestedAmount,
            int period,
            BigDecimal expectedAmount
    ) {
        mockProfile(profile);

        Decision decision = decisionService.makeDecision(PERSONAL_CODE, requestedAmount, period);

        assertThat(decision).isInstanceOf(PositiveDecision.class);
        PositiveDecision positive = (PositiveDecision) decision;
        assertThat(positive.getLoanAmount())
                .isEqualByComparingTo(expectedAmount);
    }

    @DisplayName("Should approve lower amount when credit score < 1 and potential loan >= minLoanAmount")
    @ParameterizedTest
    @MethodSource("testDataForCreditScoreBelowOneAndPotentialLoanAboveMin")
    void shouldApproveLowerAmountWhenCreditScoreBelowOneAndPotentialAboveMin(
            CreditProfile profile,
            BigDecimal requestedAmount,
            int period,
            BigDecimal expectedAmount
    ) {
        mockProfile(profile);

        Decision decision = decisionService.makeDecision(PERSONAL_CODE, requestedAmount, period);

        assertThat(decision).isInstanceOf(PositiveDecision.class);
        PositiveDecision positive = (PositiveDecision) decision;
        assertThat(positive.getLoanAmount()).isEqualByComparingTo(expectedAmount);
        assertThat(positive.getLoanPeriod()).isEqualTo(period);
    }

    @DisplayName("Should find longer period when credit score < 1 and potential loan < minLoanAmount")
    @ParameterizedTest
    @MethodSource("testDataForCreditScoreBelowOneAndPotentialLoanBelowMin")
    void shouldFindLongerPeriodWhenPotentialLoanBelowMin(
            CreditProfile profile,
            BigDecimal requestedAmount,
            int requestedPeriod,
            BigDecimal expectedAmount,
            int expectedPeriod
    ) {
        mockProfile(profile);

        Decision decision = decisionService.makeDecision(PERSONAL_CODE, requestedAmount, requestedPeriod);

        assertThat(decision).isInstanceOf(PositiveDecision.class);
        PositiveDecision positive = (PositiveDecision) decision;
        assertThat(positive.getLoanAmount()).isEqualByComparingTo(expectedAmount);
        assertThat(positive.getLoanPeriod()).isEqualTo(expectedPeriod);
    }

    private void mockProfile(CreditProfile profile) {
        when(creditProfileRepository.getCreditProfileByPersonalCode(PERSONAL_CODE))
                .thenReturn(profile);
    }
}
