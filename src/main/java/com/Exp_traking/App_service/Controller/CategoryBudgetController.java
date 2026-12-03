package com.Exp_traking.App_service.Controller;

import com.Exp_traking.App_service.Pojo.ApiResponse;
import com.Exp_traking.App_service.Pojo.Budget.BudgetDetails;
import com.Exp_traking.App_service.Pojo.Budget.BudgetRequest;
import com.Exp_traking.App_service.Pojo.Category.CategoryCreateRequest;
import com.Exp_traking.App_service.Pojo.Category.CategoryCreateResponse;
import com.Exp_traking.App_service.Pojo.Category.CategoryDeleteResponse;
import com.Exp_traking.App_service.Pojo.Category.CategoryResponse;
import com.Exp_traking.App_service.Pojo.Category.CategoryUpdateRequest;
import com.Exp_traking.App_service.Services.BudgetService;
import com.Exp_traking.App_service.Services.Categoty.CategotyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * Unified controller for category and budget operations.
 * Provides endpoints to manage categories with their embedded budgets.
 */
@RestController
@RequestMapping("/api/App/category-budget")
@RequiredArgsConstructor
public class CategoryBudgetController {

    private final CategotyService categotyService;
    private final BudgetService budgetService;

    /**
     * Get all categories for the authenticated user with optional year/month filter.
     */
    @GetMapping("/categories")
    public Mono<ApiResponse<List<CategoryResponse>>> getCategories(
            ServerWebExchange exchange,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month
    ) {
        String userId = requireUserId(exchange);
        return categotyService.GetCategoriesService(userId);
    }

    /**
     * Create a new category with optional budget.
     */
    @PostMapping("/categories")
    public Mono<ApiResponse<CategoryCreateResponse>> createCategory(
            ServerWebExchange exchange,
            @RequestBody CategoryCreateRequest request
    ) {
        String userId = requireUserId(exchange);
        request.setUserId(userId);
        return categotyService.CreateCategoryService(request);
    }

    /**
     * Get single category by ID.
     */
    @GetMapping("/categories/{id}")
    public Mono<ApiResponse<CategoryResponse>> getCategory(
            ServerWebExchange exchange,
            @PathVariable String id
    ) {
        String userId = requireUserId(exchange);
        return categotyService.GetCategoriesService(userId)
                .map(response -> {
                    if (response.getData() != null) {
                        CategoryResponse category = response.getData().stream()
                                .filter(c -> c.getId().equals(id))
                                .findFirst()
                                .orElse(null);
                        if (category != null) {
                            ApiResponse<CategoryResponse> singleResponse = new ApiResponse<>();
                            singleResponse.setData(category);
                            singleResponse.setError(false);
                            singleResponse.setMessage("Category fetched successfully");
                            return singleResponse;
                        }
                    }
                    ApiResponse<CategoryResponse> notFoundResponse = new ApiResponse<>();
                    notFoundResponse.setError(true);
                    notFoundResponse.setMessage("Category not found");
                    notFoundResponse.setData(null);
                    return notFoundResponse;
                });
    }

    /**
     * Update category details.
     */
    @PutMapping("/categories/{id}")
    public Mono<ApiResponse<CategoryResponse>> updateCategory(
            ServerWebExchange exchange,
            @PathVariable String id,
            @RequestBody CategoryUpdateRequest request
    ) {
        String userId = requireUserId(exchange);
        request.setId(id);
        request.setUserId(userId);
        return categotyService.UpdateCategoryService(request);
    }

    /**
     * Delete category and cascade delete all budgets.
     */
    @DeleteMapping("/categories/{id}")
    public Mono<ApiResponse<CategoryDeleteResponse>> deleteCategory(
            ServerWebExchange exchange,
            @PathVariable String id
    ) {
        String userId = requireUserId(exchange);
        return categotyService.DeleteCategoryService(id, userId);
    }

    /**
     * Get all budgets for a specific category.
     */
    @GetMapping("/categories/{id}/budgets")
    public Mono<ApiResponse<List<BudgetDetails>>> getCategoryBudgets(
            ServerWebExchange exchange,
            @PathVariable String id
    ) {
        String userId = requireUserId(exchange);
        return budgetService.getBudgets(userId)
                .map(budgets -> {
                    List<BudgetDetails> categoryBudgets = budgets.stream()
                            .filter(budget -> id.equals(String.valueOf(budget.getCategoryId())))
                            .toList();

                    ApiResponse<List<BudgetDetails>> response = new ApiResponse<>();
                    response.setData(categoryBudgets);
                    response.setError(false);
                    response.setMessage("Budgets fetched successfully");
                    return response;
                })
                .onErrorResume(error -> {
                    ApiResponse<List<BudgetDetails>> response = new ApiResponse<>();
                    response.setError(true);
                    response.setMessage("Failed to fetch budgets: " + error.getMessage());
                    response.setData(null);
                    return Mono.just(response);
                });
    }

    /**
     * Add a new budget to an existing category.
     */
    @PostMapping("/budgets")
    public Mono<ApiResponse<BudgetDetails>> createBudget(
            ServerWebExchange exchange,
            @Valid @RequestBody BudgetRequest request
    ) {
        String userId = requireUserId(exchange);
        return budgetService.createBudget(userId, request);
    }

    /**
     * Update an existing budget.
     */
    @PutMapping("/budgets/{id}")
    public Mono<ApiResponse<BudgetDetails>> updateBudget(
            ServerWebExchange exchange,
            @PathVariable String id,
            @Valid @RequestBody BudgetRequest request
    ) {
        String userId = requireUserId(exchange);
        return budgetService.updateBudget(id, userId, request);
    }

    /**
     * Delete a budget.
     */
    @DeleteMapping("/budgets/{id}")
    public Mono<ApiResponse<Boolean>> deleteBudget(
            ServerWebExchange exchange,
            @PathVariable String id
    ) {
        String userId = requireUserId(exchange);
        return budgetService.deleteBudget(id, userId);
    }

    private String requireUserId(ServerWebExchange exchange) {
        String userId = exchange.getAttribute("ID");
        if (userId == null || userId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication is required");
        }
        return userId;
    }
}
