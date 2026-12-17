package tr.edu.sakarya.bil002.dto;

import java.math.BigDecimal;

public record AccountSummary(BigDecimal totalDeposited, BigDecimal totalWithdrawn, int transactionCount) {
}
