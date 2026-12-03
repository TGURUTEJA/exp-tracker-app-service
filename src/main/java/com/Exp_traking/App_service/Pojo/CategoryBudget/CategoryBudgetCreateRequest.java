package com.Exp_traking.App_service.Pojo.CategoryBudget;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Request DTO for creating a new category with optional default budget and initial budget.
 */
@Data
@NoArgsConstructor
public class CategoryBudgetCreateRequest {
    @NotBlank
    @Size(max = 100)
    private String name;

    @NotBlank
    @Size(max = 50)
    private String type;

    @Size(max = 100)
    private String icon;

    @Size(max = 50)
    private String color;

    private BigDecimal defaultBudgetAmount;

    private InitialBudgetRequest initialBudget;
}
