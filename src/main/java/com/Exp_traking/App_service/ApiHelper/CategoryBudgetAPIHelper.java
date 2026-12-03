package com.Exp_traking.App_service.ApiHelper;

import com.Exp_traking.App_service.Apicalls.CustomAPIHandler;
import com.Exp_traking.App_service.Pojo.CategoryBudget.CategoryBudgetCreateRequest;
import com.Exp_traking.App_service.Pojo.CategoryBudget.CategoryBudgetResponse;
import com.Exp_traking.App_service.Pojo.CategoryBudget.MonthlyBudgetResponse;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * API helper for category budget operations via GraphQL.
 * Provides methods to interact with the DB service for category and budget management.
 */
@Component
@RequiredArgsConstructor
public class CategoryBudgetAPIHelper {

    private final CustomAPIHandler customAPIHandler;

    private static final String QUERY_CATEGORIES_WITH_BUDGETS = """
            query CategoriesWithBudgets($userId: String!, $year: Int!, $month: Int!) {
                categoriesWithBudgets(userId: $userId, year: $year, month: $month) {
                    id
                    name
                    type
                    icon
                    color
                    defaultBudgetAmount
                    budgets {
                        id
                        year
                        month
                        amount
                        spent
                        remaining
                        isActive
                    }
                    utilization {
                        totalBudgeted
                        totalSpent
                        totalRemaining
                        utilizationPercentage
                        isOverBudget
                    }
                }
            }
            """;

    private static final String QUERY_CATEGORY_BUDGET = """
            query CategoryBudget($userId: String!, $id: ID!) {
                categoryBudget(userId: $userId, id: $id) {
                    id
                    name
                    type
                    icon
                    color
                    defaultBudgetAmount
                    budgets {
                        id
                        year
                        month
                        amount
                        spent
                        remaining
                        isActive
                    }
                    utilization {
                        totalBudgeted
                        totalSpent
                        totalRemaining
                        utilizationPercentage
                        isOverBudget
                    }
                }
            }
            """;

    private static final String MUTATION_CREATE_CATEGORY_WITH_BUDGET = """
            mutation CreateCategoryWithBudget($userId: String!, $input: CategoryBudgetInput!) {
                createCategoryWithBudget(userId: $userId, input: $input) {
                    id
                    name
                    type
                    icon
                    color
                    defaultBudgetAmount
                    budgets {
                        id
                        year
                        month
                        amount
                        spent
                        remaining
                        isActive
                    }
                    utilization {
                        totalBudgeted
                        totalSpent
                        totalRemaining
                        utilizationPercentage
                        isOverBudget
                    }
                }
            }
            """;

    private static final String MUTATION_UPDATE_CATEGORY_BUDGET = """
            mutation UpdateCategoryBudget($userId: String!, $id: ID!, $input: CategoryBudgetInput!) {
                updateCategoryBudget(userId: $userId, id: $id, input: $input) {
                    id
                    name
                    type
                    icon
                    color
                    defaultBudgetAmount
                    budgets {
                        id
                        year
                        month
                        amount
                        spent
                        remaining
                        isActive
                    }
                    utilization {
                        totalBudgeted
                        totalSpent
                        totalRemaining
                        utilizationPercentage
                        isOverBudget
                    }
                }
            }
            """;

    private static final String MUTATION_DELETE_CATEGORY_BUDGET = """
            mutation DeleteCategoryBudget($userId: String!, $id: ID!) {
                deleteCategoryBudget(userId: $userId, id: $id)
            }
            """;

    private static final String MUTATION_SET_MONTHLY_BUDGET = """
            mutation SetMonthlyBudget($userId: String!, $categoryId: ID!, $year: Int!, $month: Int!, $amount: BigDecimal!) {
                setMonthlyBudget(userId: $userId, categoryId: $categoryId, year: $year, month: $month, amount: $amount) {
                    id
                    year
                    month
                    amount
                    spent
                    remaining
                    isActive
                }
            }
            """;

    private static final String MUTATION_UPDATE_MONTHLY_BUDGET = """
            mutation UpdateMonthlyBudget($userId: String!, $budgetId: ID!, $amount: BigDecimal!) {
                updateMonthlyBudget(userId: $userId, budgetId: $budgetId, amount: $amount) {
                    id
                    year
                    month
                    amount
                    spent
                    remaining
                    isActive
                }
            }
            """;

    private static final String MUTATION_DELETE_MONTHLY_BUDGET = """
            mutation RemoveMonthlyBudget($userId: String!, $budgetId: ID!) {
                removeMonthlyBudget(userId: $userId, budgetId: $budgetId)
            }
            """;

    /**
     * Retrieves all categories with their budgets for a user in a specific period.
     *
     * @param userId the user ID
     * @param year   the year
     * @param month  the month
     * @return Flux of category budget responses
     */
    public Flux<CategoryBudgetResponse> getCategoriesWithBudgets(String userId, Integer year, Integer month) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("userId", userId);
        variables.put("year", year);
        variables.put("month", month);

        return customAPIHandler.GraphQlApiCall(
                QUERY_CATEGORIES_WITH_BUDGETS,
                variables,
                new TypeReference<List<CategoryBudgetResponse>>() {},
                "categoriesWithBudgets"
        ).flatMapMany(Flux::fromIterable);
    }

    /**
     * Retrieves a single category with its budget details.
     *
     * @param userId     the user ID
     * @param categoryId the category ID
     * @return Mono of category budget response
     */
    public Mono<CategoryBudgetResponse> getCategoryBudget(String userId, String categoryId) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("userId", userId);
        variables.put("id", categoryId);

        return customAPIHandler.GraphQlApiCall(
                QUERY_CATEGORY_BUDGET,
                variables,
                new TypeReference<CategoryBudgetResponse>() {},
                "categoryBudget"
        );
    }

    /**
     * Creates a new category with an optional default budget.
     *
     * @param userId  the user ID
     * @param request the create request
     * @return Mono of created category budget response
     */
    public Mono<CategoryBudgetResponse> createCategoryWithBudget(String userId, CategoryBudgetCreateRequest request) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("userId", userId);
        variables.put("input", buildInputMap(request));

        return customAPIHandler.GraphQlApiCall(
                MUTATION_CREATE_CATEGORY_WITH_BUDGET,
                variables,
                new TypeReference<CategoryBudgetResponse>() {},
                "createCategoryWithBudget"
        );
    }

    /**
     * Updates an existing category and its default budget.
     *
     * @param userId     the user ID
     * @param categoryId the category ID
     * @param request    the update request
     * @return Mono of updated category budget response
     */
    public Mono<CategoryBudgetResponse> updateCategoryBudget(String userId, String categoryId, CategoryBudgetCreateRequest request) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("userId", userId);
        variables.put("id", categoryId);
        variables.put("input", buildInputMap(request));

        return customAPIHandler.GraphQlApiCall(
                MUTATION_UPDATE_CATEGORY_BUDGET,
                variables,
                new TypeReference<CategoryBudgetResponse>() {},
                "updateCategoryBudget"
        );
    }

    /**
     * Deletes a category and all its associated budgets.
     *
     * @param userId     the user ID
     * @param categoryId the category ID
     * @return Mono of boolean indicating success
     */
    public Mono<Boolean> deleteCategoryBudget(String userId, String categoryId) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("userId", userId);
        variables.put("id", categoryId);

        return customAPIHandler.GraphQlApiCall(
                MUTATION_DELETE_CATEGORY_BUDGET,
                variables,
                new TypeReference<Boolean>() {},
                "deleteCategoryBudget"
        );
    }

    /**
     * Sets or creates a monthly budget for a specific category.
     *
     * @param userId     the user ID
     * @param categoryId the category ID
     * @param year       the year
     * @param month      the month
     * @param amount     the budget amount
     * @return Mono of monthly budget response
     */
    public Mono<MonthlyBudgetResponse> setMonthlyBudget(String userId, String categoryId, int year, int month, BigDecimal amount) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("userId", userId);
        variables.put("categoryId", categoryId);
        variables.put("year", year);
        variables.put("month", month);
        variables.put("amount", amount);

        return customAPIHandler.GraphQlApiCall(
                MUTATION_SET_MONTHLY_BUDGET,
                variables,
                new TypeReference<MonthlyBudgetResponse>() {},
                "setMonthlyBudget"
        );
    }

    /**
     * Updates an existing monthly budget amount.
     *
     * @param userId   the user ID
     * @param budgetId the budget ID
     * @param amount   the new amount
     * @return Mono of updated monthly budget response
     */
    public Mono<MonthlyBudgetResponse> updateMonthlyBudget(String userId, String budgetId, BigDecimal amount) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("userId", userId);
        variables.put("budgetId", budgetId);
        variables.put("amount", amount);

        return customAPIHandler.GraphQlApiCall(
                MUTATION_UPDATE_MONTHLY_BUDGET,
                variables,
                new TypeReference<MonthlyBudgetResponse>() {},
                "updateMonthlyBudget"
        );
    }

    /**
     * Removes a monthly budget.
     *
     * @param userId   the user ID
     * @param budgetId the budget ID
     * @return Mono of boolean indicating success
     */
    public Mono<Boolean> deleteMonthlyBudget(String userId, String budgetId) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("userId", userId);
        variables.put("budgetId", budgetId);

        return customAPIHandler.GraphQlApiCall(
                MUTATION_DELETE_MONTHLY_BUDGET,
                variables,
                new TypeReference<Boolean>() {},
                "removeMonthlyBudget"
        );
    }

    /**
     * Builds the input map for category budget create/update operations.
     *
     * @param request the request object
     * @return map of input fields
     */
    private Map<String, Object> buildInputMap(CategoryBudgetCreateRequest request) {
        Map<String, Object> input = new HashMap<>();
        input.put("name", request.getName());
        input.put("type", request.getType());
        input.put("icon", request.getIcon());
        input.put("color", request.getColor());
        input.put("defaultBudgetAmount", request.getDefaultBudgetAmount());

        if (request.getInitialBudget() != null) {
            Map<String, Object> initialBudget = new HashMap<>();
            initialBudget.put("year", request.getInitialBudget().getYear());
            initialBudget.put("month", request.getInitialBudget().getMonth());
            initialBudget.put("amount", request.getInitialBudget().getAmount());
            input.put("initialBudget", initialBudget);
        }

        return input;
    }
}
