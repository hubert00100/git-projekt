package com.finance.dto;

import java.math.BigDecimal;
import java.time.YearMonth;

public record MonthlySummaryDto(YearMonth month, BigDecimal totalAmount) {
}