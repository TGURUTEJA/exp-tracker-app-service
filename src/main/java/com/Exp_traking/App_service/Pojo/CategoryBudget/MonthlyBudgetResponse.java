package com.Exp_traking.App_service.Pojo.CategoryBudget;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Response DTO for monthly budget information.
 * Contains budget details with computed spent and remaining amounts.
 */
@Data
@NoArgsConstructor
public class MonthlyBudgetResponse {
    private String id;
    private Integer year;
    private Integer month;
    private BigDecimal amount;
    private BigDecimal spent;
    private BigDecimal remaining;
    private Boolean isActive;
}
