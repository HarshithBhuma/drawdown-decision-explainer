# Synthetic Drawdown Policy (demo only — invented)

## §1 Borrower standing
Only borrowers with status ACTIVE may draw. Suspended or closed
borrowers are rejected (Rule R1).

## §2 Valid amount
A drawdown request must be for a positive amount (Rule R2).

## §3 Facility limit
Utilization after the drawdown must not exceed 100% of the committed
facility limit (Rule R3).

## §4 High utilization review
Utilization above 85% after the drawdown requires manual approval,
even within the limit (Rule R4).

## §5 Large amount review
A single drawdown above $1,000,000 requires manual approval (Rule R5).

## §6 Straight-through processing
Requests passing §1–§5 with no review trigger are STP-eligible:
approved without manual touch (Rule R6).
