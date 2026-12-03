package com.Exp_traking.App_service.Services;

import com.Exp_traking.App_service.ApiHelper.CategoryBudgetAPIHelper;
import com.Exp_traking.App_service.Pojo.ApiResponse;
import com.Exp_traking.App_service.Pojo.CategoryBudget.CategoryBudgetCreateRequest;
import com.Exp_traking.App_service.Pojo.CategoryBudget.CategoryBudgetResponse;
import com.Exp_traking.App_service.Pojo.CategoryBudget.MonthlyBudgetResponse;
import com.Exp_traking.App_service.Pojo.GraphQL.GraphQLException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.List;

/**
 * Service for managing category budgets.
 * Provides methods to create, update, delete, and retrieve categories with their budgets.
 */
@Service
@RequiredArgsConstructor
public class CategoryBudgetService {

    private final CategoryBudgetAPIHelper categoryBudgetAPIHelper;

    /**
     * Retrieves all categories with their budgets for a user in a specific period.
     *
     * @param userId the user ID
     * @param year   the year
     * @param month  the month
     * @return Mono of list of category budget responses
     */
    public Mono<List<CategoryBudgetResponse>> getCategoriesWithBudgets(String userId, Integer year, Integer month) {
        return categoryBudgetAPIHelper.getCategoriesWithBudgets(userId, year, month)
                .collectList();
    }

    /**
     * Retrieves a single category with its budget details.
     *
     * @param userId     the user ID
     * @param categoryId the category ID
     * @return Mono of category budget response
     */
    public Mono<CategoryBudgetResponse> getCategoryBudget(String userId, String categoryId) {
        return categoryBudgetAPIHelper.getCategoryBudget(userId, categoryId);
    }

    /**
     * Creates a new category with an optional default budget.
     *
     * @param userId  the user ID
     * @param request the create request
     * @return Mono of API response containing the created category
     */
    public Mono<ApiResponse<CategoryBudgetResponse>> createCategoryWithBudget(String userId, CategoryBudgetCreateRequest request) {
        return categoryBudgetAPIHelper.createCategoryWithBudget(userId, request)
                .map(category -> response("Category created successfully", false, category))
                .onErrorResume(error -> Mono.just(errorResponse("Failed to create category", error)));
    }

    /**
     * Updates an existing category and its default budget.
     *
     * @param userId     the user ID
     * @param categoryId the category ID
     * @param request    the update request
     * @return Mono of API response containing the updated category
     */
    public Mono<ApiResponse<CategoryBudgetResponse>> updateCategoryBudget(String userId, String categoryId, CategoryBudgetCreateRequest request) {
        return categoryBudgetAPIHelper.updateCategoryBudget(userId, categoryId, request)
                .map(category -> response("Category updated successfully", false, category))
                .onErrorResume(error -> Mono.just(errorResponse("Failed to update category", error)));
    }

    /**
     * Deletes a category and all its associated budgets.
     *
     * @param userId     the user ID
     * @param categoryId the category ID
     * @return Mono of API response containing boolean indicating success
     */
    public Mono<ApiResponse<Boolean>> deleteCategoryBudget(String userId, String categoryId) {
        return categoryBudgetAPIHelper.deleteCategoryBudget(userId, categoryId)
                .map(deleted -> response(
                        deleted ? "Category deleted successfully" : "Category could not be deleted",
                        !deleted,
                        deleted
                ))
                .onErrorResume(error -> Mono.just(errorResponse("Failed to delete category", error)));
    }

    /**
     * Sets or creates a monthly budget for a specific category.
     *
     * @param userId     the user ID
     * @param categoryId the category ID
     * @param year       the year
     * @param month      the month
     * @param amount     the budget amount
     * @return Mono of API response containing the monthly budget
     */
    public Mono<ApiResponse<MonthlyBudgetResponse>> setMonthlyBudget(String userId, String categoryId, int year, int month, BigDecimal amount) {
        return categoryBudgetAPIHelper.setMonthlyBudget(userId, categoryId, year, month, amount)
                .map(budget -> response("Monthly budget set successfully", false, budget))
                .onErrorResume(error -> Mono.just(errorResponse("Failed to set monthly budget", error)));
    }

    /**
     * Updates an existing monthly budget amount.
     *
     * @param userId   the user ID
     * @param budgetId the budget ID
     * @param amount   the new amount
     * @return Mono of API response containing the updated monthly budget
     */
    public Mono<ApiResponse<MonthlyBudgetResponse>> updateMonthlyBudget(String userId, String budgetId, BigDecimal amount) {
        return categoryBudgetAPIHelper.updateMonthlyBudget(userId, budgetId, amount)
                .map(budget -> response("Monthly budget updated successfully", false, budget))
                .onErrorResume(error -> Mono.just(errorResponse("Failed to update monthly budget", error)));
    }

    /**
     * Removes a monthly budget.
     *
     * @param userId   the user ID
     * @param budgetId the budget ID
     * @return Mono of API response containing boolean indicating success
     */
    public Mono<ApiResponse<Boolean>> deleteMonthlyBudget(String userId, String budgetId) {
        return categoryBudgetAPIHelper.deleteMonthlyBudget(userId, budgetId)
                .map(deleted -> response(
                        deleted ? "Monthly budget deleted successfully" : "Monthly budget could not be deleted",
                        !deleted,
                        deleted
                ))
                .onErrorResume(error -> Mono.just(errorResponse("Failed to delete monthly budget", error)));
    }

    /**
     * Builds a successful API response.
     *
     * @param message the response message
     * @param error   whether the response represents an error
     * @param data    the response data
     * @param <T>     the type of the response data
     * @return the API response
     */
    private <T> ApiResponse<T> response(String message, boolean error, T data) {
        ApiResponse<T> response = new ApiResponse<>();
        response.setMessage(message);
        response.setError(error);
        response.setData(data);
        return response;
    }

    /**
     * Builds an error API response from a throwable.
     *
     * @param action the action that failed
     * @param error  the error that occurred
     * @param <T>    the type of the response data
     * @return the API response
     */
    private <T> ApiResponse<T> errorResponse(String action, Throwable error) {
        String detail;
        if (error instanceof GraphQLException ex) {
            String message = ex.getClassification() != null ? ex.getClassification() : ex.getMessage();
            detail = action + " [" + ex.getCode() + "]: " + message;
        } else {
            String message = error.getMessage() != null ? error.getMessage() : error.getClass().getSimpleName();
            detail = action + ": " + message;
        }
        return response(detail, true, null);
    }
}
