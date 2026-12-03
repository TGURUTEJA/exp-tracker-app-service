package com.Exp_traking.App_service.Pojo.CategoryBudget;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Response DTO for budget utilization metrics.
 * Contains computed utilization statistics for a category.
 */
@Data
@NoArgsConstructor
public class BudgetUtilizationResponse {
    private BigDecimal totalBudgeted;
    private BigDecimal totalSpent;
    private BigDecimal totalRemaining;
    private BigDecimal utilizationPercentage;
    private Boolean isOverBudget;
}
