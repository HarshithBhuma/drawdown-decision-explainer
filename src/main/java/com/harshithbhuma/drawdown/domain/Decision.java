package com.harshithbhuma.drawdown.domain;

import java.math.BigDecimal;
import java.util.List;

/** Deterministic decision. The rules engine is the only decision-maker. */
public record Decision(
        Outcome outcome,
        List<FiredRule> firedRules,
        BigDecimal utilizationAfterPercent,
        String explanation) {

    public enum Outcome { STP_ELIGIBLE, NEEDS_APPROVAL, REJECTED }

    /** A rule that fired, with the synthetic policy section behind it. */
    public record FiredRule(String ruleId, String policySection, String detail) {}
}
