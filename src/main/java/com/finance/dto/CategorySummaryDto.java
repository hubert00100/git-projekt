package com.finance.dto;

import java.math.BigDecimal;

public record CategorySummaryDto(String category, BigDecimal totalAmount) {
}