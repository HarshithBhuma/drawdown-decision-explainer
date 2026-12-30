package com.harshithbhuma.drawdown.service;

import com.harshithbhuma.drawdown.domain.Decision.FiredRule;
import com.harshithbhuma.drawdown.domain.Decision.Outcome;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

/**
 * Template-based, policy-grounded explanations. Every sentence cites the
 * rule and synthetic policy section that produced it — nothing is invented.
 * (Stretch: optional AI rephrasing behind a flag, exploration only.)
 */
@Service
public class ExplanationService {

    public String explain(Outcome outcome, List<FiredRule> fired) {
        String headline = switch (outcome) {
            case STP_ELIGIBLE -> "Approved straight-through (STP-eligible).";
            case NEEDS_APPROVAL -> "Routed for manual approval.";
            case REJECTED -> "Rejected.";
        };
        String reasons = fired.stream()
                .map(r -> "Rule " + r.ruleId() + " (policy " + r.policySection() + "): " + r.detail())
                .collect(Collectors.joining(" "));
        return headline + " " + reasons;
    }
}
