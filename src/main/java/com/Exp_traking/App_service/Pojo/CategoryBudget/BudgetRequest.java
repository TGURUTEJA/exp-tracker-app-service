package com.Exp_traking.App_service.Pojo.CategoryBudget;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Request DTO for adding or updating a budget for a category.
 */
@Data
@NoArgsConstructor
public class BudgetRequest {
    @NotBlank
    private String categoryId;

    @NotNull
    @Min(1970)
    @Max(2100)
    private Integer year;

    @NotNull
    @Min(1)
    @Max(12)
    private Integer month;

    @NotNull
    @DecimalMin(value = "0.00", inclusive = true)
    private BigDecimal amount;

    private Boolean isActive;
}
