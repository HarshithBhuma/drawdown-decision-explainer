package com.harshithbhuma.drawdown.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.harshithbhuma.drawdown.domain.Decision.Outcome;
import com.harshithbhuma.drawdown.domain.DrawdownRequest;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class DecisionServiceTest {

    private final DecisionService service = new DecisionService(new ExplanationService());

    private DrawdownRequest req(String status, String limit, String used, String amount) {
        return new DrawdownRequest("FAC-001", status,
                new BigDecimal(limit), new BigDecimal(used), new BigDecimal(amount));
    }

    @Test void stpEligibleWhenClean() {
        var d = service.evaluate(req("ACTIVE", "5000000", "1200000", "500000"));
        assertEquals(Outcome.STP_ELIGIBLE, d.outcome());
        assertEquals("R6", d.firedRules().get(0).ruleId());
    }

    @Test void suspendedBorrowerRejected() {
        var d = service.evaluate(req("SUSPENDED", "1000000", "100000", "50000"));
        assertEquals(Outcome.REJECTED, d.outcome());
        assertEquals("R1", d.firedRules().get(0).ruleId());
    }

    @Test void nonPositiveAmountRejected() {
        var d = service.evaluate(req("ACTIVE", "1000000", "0", "0"));
        assertEquals(Outcome.REJECTED, d.outcome());
    }

    @Test void overLimitRejected() {
        var d = service.evaluate(req("ACTIVE", "1000000", "900000", "200000"));
        assertEquals(Outcome.REJECTED, d.outcome());
        assertEquals("R3", d.firedRules().get(0).ruleId());
    }

    @Test void highUtilizationNeedsApproval() {
        var d = service.evaluate(req("ACTIVE", "2000000", "1650000", "200000"));
        assertEquals(Outcome.NEEDS_APPROVAL, d.outcome());
        assertTrue(d.explanation().contains("R4"));
    }

    @Test void largeAmountNeedsApproval() {
        var d = service.evaluate(req("ACTIVE", "10000000", "0", "1500000"));
        assertEquals(Outcome.NEEDS_APPROVAL, d.outcome());
        assertTrue(d.explanation().contains("R5"));
    }
}
