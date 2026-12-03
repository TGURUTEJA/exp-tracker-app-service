package com.Exp_traking.App_service.Pojo.CategoryBudget;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * Response DTO for unified category budget information.
 * Contains category details, default budget, monthly budgets, and utilization.
 */
@Data
@NoArgsConstructor
public class CategoryBudgetResponse {
    private String id;
    private String name;
    private String type;
    private String icon;
    private String color;
    private BigDecimal defaultBudgetAmount;
    private List<MonthlyBudgetResponse> budgets;
    private BudgetUtilizationResponse utilization;
}
