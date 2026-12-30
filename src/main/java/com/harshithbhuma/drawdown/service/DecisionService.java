package com.harshithbhuma.drawdown.service;

import com.harshithbhuma.drawdown.domain.Decision;
import com.harshithbhuma.drawdown.domain.Decision.FiredRule;
import com.harshithbhuma.drawdown.domain.Decision.Outcome;
import com.harshithbhuma.drawdown.domain.DrawdownRequest;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Deterministic validation rules R1-R6 (see docs/policy.md).
 * No probabilistic model participates in the decision.
 */
@Service
public class DecisionService {

    static final BigDecimal HIGH_UTILIZATION_PERCENT = new BigDecimal("85");
    static final BigDecimal APPROVAL_THRESHOLD = new BigDecimal("1000000");

    private final ExplanationService explanations;

    public DecisionService(ExplanationService explanations) {
        this.explanations = explanations;
    }

    public Decision evaluate(DrawdownRequest req) {
        List<FiredRule> fired = new ArrayList<>();
        BigDecimal utilizationAfter = utilizationAfterPercent(req);

        if (!"ACTIVE".equalsIgnoreCase(req.borrowerStatus())) {
            fired.add(new FiredRule("R1", "§1",
                    "Borrower status is " + req.borrowerStatus() + ", not ACTIVE."));
            return finish(Outcome.REJECTED, fired, utilizationAfter);
        }
        if (req.requestedAmount().signum() <= 0) {
            fired.add(new FiredRule("R2", "§2", "Requested amount must be positive."));
            return finish(Outcome.REJECTED, fired, utilizationAfter);
        }
        if (utilizationAfter.compareTo(new BigDecimal("100")) > 0) {
            fired.add(new FiredRule("R3", "§3",
                    "Utilization after drawdown would be " + utilizationAfter
                            + "% of the facility limit."));
            return finish(Outcome.REJECTED, fired, utilizationAfter);
        }
        if (utilizationAfter.compareTo(HIGH_UTILIZATION_PERCENT) > 0) {
            fired.add(new FiredRule("R4", "§4",
                    "Utilization after drawdown is " + utilizationAfter
                            + "%, above the 85% review line."));
        }
        if (req.requestedAmount().compareTo(APPROVAL_THRESHOLD) > 0) {
            fired.add(new FiredRule("R5", "§5",
                    "Amount " + req.requestedAmount()
                            + " exceeds the $1,000,000 approval threshold."));
        }
        if (!fired.isEmpty()) {
            return finish(Outcome.NEEDS_APPROVAL, fired, utilizationAfter);
        }
        fired.add(new FiredRule("R6", "§6",
                "All checks passed with no review trigger; straight-through eligible."));
        return finish(Outcome.STP_ELIGIBLE, fired, utilizationAfter);
    }

    private Decision finish(Outcome outcome, List<FiredRule> fired, BigDecimal utilization) {
        return new Decision(outcome, List.copyOf(fired), utilization,
                explanations.explain(outcome, fired));
    }

    private BigDecimal utilizationAfterPercent(DrawdownRequest req) {
        if (req.facilityLimit().signum() <= 0) {
            return new BigDecimal("100.00");
        }
        return req.currentUtilized().add(req.requestedAmount())
                .multiply(new BigDecimal("100"))
                .divide(req.facilityLimit(), 2, RoundingMode.HALF_UP);
    }
}
