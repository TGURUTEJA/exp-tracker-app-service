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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class CategoryBudgetControllerTest {

    private CategotyService categotyService;
    private BudgetService budgetService;
    private CategoryBudgetController controller;
    private ServerWebExchange exchange;

    @BeforeEach
    void setUp() {
        categotyService = mock(CategotyService.class);
        budgetService = mock(BudgetService.class);
        controller = new CategoryBudgetController(categotyService, budgetService);
        exchange = mock(ServerWebExchange.class);
    }

    // ==================== GET /api/App/category-budget/categories ====================

    @Test
    void getCategoriesReturnsCategoriesWithBudgetsForAuthenticatedUser() {
        when(exchange.getAttribute("ID")).thenReturn("user-123");

        CategoryResponse category = createSampleCategoryResponse("cat-1", "Food", "expense", "budget-1");
        List<CategoryResponse> categories = List.of(category);
        ApiResponse<List<CategoryResponse>> response = createSuccessResponse(categories, "Categories fetched successfully");

        when(categotyService.GetCategoriesService("user-123")).thenReturn(Mono.just(response));

        StepVerifier.create(controller.getCategories(exchange, null, null))
                .assertNext(result -> {
                    assertFalse(result.isError());
                    assertEquals("Categories fetched successfully", result.getMessage());
                    assertEquals(1, result.getData().size());
                    assertEquals("cat-1", result.getData().get(0).getId());
                    assertEquals("Food", result.getData().get(0).getName());
                    assertEquals("budget-1", result.getData().get(0).getBudgetId());
                })
                .verifyComplete();

        verify(categotyService).GetCategoriesService("user-123");
    }

    @Test
    void getCategoriesReturnsEmptyListWhenNoCategories() {
        when(exchange.getAttribute("ID")).thenReturn("user-123");

        List<CategoryResponse> emptyList = Collections.emptyList();
        ApiResponse<List<CategoryResponse>> response = createSuccessResponse(emptyList, "Categories fetched successfully");

        when(categotyService.GetCategoriesService("user-123")).thenReturn(Mono.just(response));

        StepVerifier.create(controller.getCategories(exchange, null, null))
                .assertNext(result -> {
                    assertFalse(result.isError());
                    assertEquals("Categories fetched successfully", result.getMessage());
                    assertTrue(result.getData().isEmpty());
                })
                .verifyComplete();

        verify(categotyService).GetCategoriesService("user-123");
    }

    @Test
    void getCategoriesReturns401WhenNotAuthenticated() {
        when(exchange.getAttribute("ID")).thenReturn(null);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> controller.getCategories(exchange, null, null)
        );

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
        verifyNoInteractions(categotyService);
    }

    // ==================== POST /api/App/category-budget/categories ====================

    @Test
    void createCategoryCreatesCategorySuccessfully() {
        when(exchange.getAttribute("ID")).thenReturn("user-123");

        CategoryCreateRequest request = new CategoryCreateRequest();
        request.setName("Food");
        request.setType("expense");
        request.setIcon("shopping_cart");
        request.setColor("#FF5722");

        CategoryCreateResponse createResponse = new CategoryCreateResponse();
        createResponse.setName("Food");
        createResponse.setType("expense");
        createResponse.setIcon("shopping_cart");
        createResponse.setColor("#FF5722");

        ApiResponse<CategoryCreateResponse> response = createSuccessResponse(createResponse, "Category created successfully");
        when(categotyService.CreateCategoryService(request)).thenReturn(Mono.just(response));

        StepVerifier.create(controller.createCategory(exchange, request))
                .assertNext(result -> {
                    assertFalse(result.isError());
                    assertEquals("Category created successfully", result.getMessage());
                    assertEquals("Food", result.getData().getName());
                    assertEquals("expense", result.getData().getType());
                    assertEquals("user-123", request.getUserId());
                })
                .verifyComplete();

        verify(categotyService).CreateCategoryService(request);
    }

    @Test
    void createCategoryWithInitialBudgetCreatesCategorySuccessfully() {
        when(exchange.getAttribute("ID")).thenReturn("user-123");

        CategoryCreateRequest request = new CategoryCreateRequest();
        request.setName("Entertainment");
        request.setType("expense");
        request.setIcon("movie");
        request.setColor("#9C27B0");

        CategoryCreateResponse createResponse = new CategoryCreateResponse();
        createResponse.setName("Entertainment");
        createResponse.setType("expense");
        createResponse.setIcon("movie");
        createResponse.setColor("#9C27B0");

        ApiResponse<CategoryCreateResponse> response = createSuccessResponse(createResponse, "Category created successfully");
        when(categotyService.CreateCategoryService(request)).thenReturn(Mono.just(response));

        StepVerifier.create(controller.createCategory(exchange, request))
                .assertNext(result -> {
                    assertFalse(result.isError());
                    assertEquals("Category created successfully", result.getMessage());
                    assertEquals("Entertainment", result.getData().getName());
                })
                .verifyComplete();

        verify(categotyService).CreateCategoryService(request);
    }

    @Test
    void createCategoryReturns400ForInvalidRequest() {
        when(exchange.getAttribute("ID")).thenReturn("user-123");

        CategoryCreateRequest request = new CategoryCreateRequest();
        request.setName("");

        CategoryCreateResponse createResponse = new CategoryCreateResponse();
        ApiResponse<CategoryCreateResponse> errorResponse = new ApiResponse<>();
        errorResponse.setError(true);
        errorResponse.setMessage("Invalid request: name is required");
        errorResponse.setData(null);

        when(categotyService.CreateCategoryService(request)).thenReturn(Mono.just(errorResponse));

        StepVerifier.create(controller.createCategory(exchange, request))
                .assertNext(result -> {
                    assertTrue(result.isError());
                    assertEquals("Invalid request: name is required", result.getMessage());
                    assertNull(result.getData());
                })
                .verifyComplete();

        verify(categotyService).CreateCategoryService(request);
    }

    @Test
    void createCategoryReturns401WhenNotAuthenticated() {
        when(exchange.getAttribute("ID")).thenReturn(null);

        CategoryCreateRequest request = new CategoryCreateRequest();
        request.setName("Food");

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> controller.createCategory(exchange, request)
        );

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
        verifyNoInteractions(categotyService);
    }

    // ==================== PUT /api/App/category-budget/categories/{id} ====================

    @Test
    void updateCategoryUpdatesCategorySuccessfully() {
        when(exchange.getAttribute("ID")).thenReturn("user-123");

        String categoryId = "cat-1";
        CategoryUpdateRequest request = new CategoryUpdateRequest();
        request.setName("Updated Food");
        request.setType("expense");
        request.setIcon("restaurant");
        request.setColor("#E91E63");

        CategoryResponse updatedResponse = new CategoryResponse();
        updatedResponse.setId(categoryId);
        updatedResponse.setName("Updated Food");
        updatedResponse.setType("expense");
        updatedResponse.setIcon("restaurant");
        updatedResponse.setColor("#E91E63");
        updatedResponse.setBudgetId("budget-1");

        ApiResponse<CategoryResponse> response = createSuccessResponse(updatedResponse, "Category updated successfully");
        when(categotyService.UpdateCategoryService(request)).thenReturn(Mono.just(response));

        StepVerifier.create(controller.updateCategory(exchange, categoryId, request))
                .assertNext(result -> {
                    assertFalse(result.isError());
                    assertEquals("Category updated successfully", result.getMessage());
                    assertEquals(categoryId, result.getData().getId());
                    assertEquals("Updated Food", result.getData().getName());
                    assertEquals("user-123", request.getUserId());
                    assertEquals(categoryId, request.getId());
                })
                .verifyComplete();

        verify(categotyService).UpdateCategoryService(request);
    }

    @Test
    void updateCategoryReturns404ForNonExistentCategory() {
        when(exchange.getAttribute("ID")).thenReturn("user-123");

        String categoryId = "non-existent";
        CategoryUpdateRequest request = new CategoryUpdateRequest();
        request.setName("Non-existent Category");

        ApiResponse<CategoryResponse> errorResponse = new ApiResponse<>();
        errorResponse.setError(true);
        errorResponse.setMessage("Category not found");
        errorResponse.setData(null);

        when(categotyService.UpdateCategoryService(request)).thenReturn(Mono.just(errorResponse));

        StepVerifier.create(controller.updateCategory(exchange, categoryId, request))
                .assertNext(result -> {
                    assertTrue(result.isError());
                    assertEquals("Category not found", result.getMessage());
                    assertNull(result.getData());
                })
                .verifyComplete();

        verify(categotyService).UpdateCategoryService(request);
    }

    @Test
    void updateCategoryReturns401WhenNotAuthenticated() {
        when(exchange.getAttribute("ID")).thenReturn(null);

        CategoryUpdateRequest request = new CategoryUpdateRequest();
        request.setName("Updated Name");

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> controller.updateCategory(exchange, "cat-1", request)
        );

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
        verifyNoInteractions(categotyService);
    }

    // ==================== DELETE /api/App/category-budget/categories/{id} ====================

    @Test
    void deleteCategoryDeletesCategoryAndBudgetsSuccessfully() {
        when(exchange.getAttribute("ID")).thenReturn("user-123");

        String categoryId = "cat-1";

        CategoryDeleteResponse deleteResponse = new CategoryDeleteResponse();
        deleteResponse.setSuccess(true);

        ApiResponse<CategoryDeleteResponse> response = createSuccessResponse(deleteResponse, "Category deleted successfully");
        when(categotyService.DeleteCategoryService(categoryId, "user-123")).thenReturn(Mono.just(response));

        StepVerifier.create(controller.deleteCategory(exchange, categoryId))
                .assertNext(result -> {
                    assertFalse(result.isError());
                    assertEquals("Category deleted successfully", result.getMessage());
                    assertTrue(result.getData().isSuccess());
                })
                .verifyComplete();

        verify(categotyService).DeleteCategoryService(categoryId, "user-123");
    }

    @Test
    void deleteCategoryReturns404ForNonExistentCategory() {
        when(exchange.getAttribute("ID")).thenReturn("user-123");

        String categoryId = "non-existent";

        CategoryDeleteResponse deleteResponse = new CategoryDeleteResponse();
        deleteResponse.setSuccess(false);

        ApiResponse<CategoryDeleteResponse> response = new ApiResponse<>();
        response.setError(true);
        response.setMessage("Failed to delete category");
        response.setData(deleteResponse);

        when(categotyService.DeleteCategoryService(categoryId, "user-123")).thenReturn(Mono.just(response));

        StepVerifier.create(controller.deleteCategory(exchange, categoryId))
                .assertNext(result -> {
                    assertTrue(result.isError());
                    assertEquals("Failed to delete category", result.getMessage());
                    assertFalse(result.getData().isSuccess());
                })
                .verifyComplete();

        verify(categotyService).DeleteCategoryService(categoryId, "user-123");
    }

    @Test
    void deleteCategoryReturns401WhenNotAuthenticated() {
        when(exchange.getAttribute("ID")).thenReturn(null);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> controller.deleteCategory(exchange, "cat-1")
        );

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
        verifyNoInteractions(categotyService);
    }

    // ==================== Budget operations ====================

    @Test
    void createBudgetCreatesBudgetSuccessfully() {
        when(exchange.getAttribute("ID")).thenReturn("user-123");

        BudgetRequest request = validBudgetRequest();

        BudgetDetails budgetDetails = sampleBudgetDetails("budget-1", 4L);
        ApiResponse<BudgetDetails> response = createSuccessResponse(budgetDetails, "Budget created successfully");

        when(budgetService.createBudget("user-123", request)).thenReturn(Mono.just(response));

        StepVerifier.create(controller.createBudget(exchange, request))
                .assertNext(result -> {
                    assertFalse(result.isError());
                    assertEquals("Budget created successfully", result.getMessage());
                    assertEquals("budget-1", result.getData().getId());
                    assertEquals(4, result.getData().getCategoryId().intValue());
                })
                .verifyComplete();

        verify(budgetService).createBudget("user-123", request);
    }

    @Test
    void updateBudgetUpdatesBudgetSuccessfully() {
        when(exchange.getAttribute("ID")).thenReturn("user-123");

        String budgetId = "budget-1";
        BudgetRequest request = validBudgetRequest();

        BudgetDetails updatedDetails = sampleBudgetDetails(budgetId, 4L);
        updatedDetails.setAmount(new BigDecimal("2000.00"));
        ApiResponse<BudgetDetails> response = createSuccessResponse(updatedDetails, "Budget updated successfully");

        when(budgetService.updateBudget(budgetId, "user-123", request)).thenReturn(Mono.just(response));

        StepVerifier.create(controller.updateBudget(exchange, budgetId, request))
                .assertNext(result -> {
                    assertFalse(result.isError());
                    assertEquals("Budget updated successfully", result.getMessage());
                })
                .verifyComplete();

        verify(budgetService).updateBudget(budgetId, "user-123", request);
    }

    @Test
    void deleteBudgetRemovesBudgetSuccessfully() {
        when(exchange.getAttribute("ID")).thenReturn("user-123");

        String budgetId = "budget-1";

        ApiResponse<Boolean> response = createSuccessResponse(true, "Budget deleted successfully");

        when(budgetService.deleteBudget(budgetId, "user-123")).thenReturn(Mono.just(response));

        StepVerifier.create(controller.deleteBudget(exchange, budgetId))
                .assertNext(result -> {
                    assertFalse(result.isError());
                    assertEquals("Budget deleted successfully", result.getMessage());
                    assertTrue(result.getData());
                })
                .verifyComplete();

        verify(budgetService).deleteBudget(budgetId, "user-123");
    }

    @Test
    void budgetOperationsReturn401WhenNotAuthenticated() {
        when(exchange.getAttribute("ID")).thenReturn(null);

        BudgetRequest request = validBudgetRequest();

        assertThrows(ResponseStatusException.class, () -> controller.createBudget(exchange, request));
        assertThrows(ResponseStatusException.class, () -> controller.updateBudget(exchange, "budget-1", request));
        assertThrows(ResponseStatusException.class, () -> controller.deleteBudget(exchange, "budget-1"));

        verifyNoInteractions(budgetService);
    }

    // ==================== Additional GET endpoints ====================

    @Test
    void getCategoryReturnsSingleCategory() {
        when(exchange.getAttribute("ID")).thenReturn("user-123");

        String categoryId = "cat-1";
        CategoryResponse category = createSampleCategoryResponse(categoryId, "Food", "expense", "budget-1");
        List<CategoryResponse> categories = List.of(category);
        ApiResponse<List<CategoryResponse>> response = createSuccessResponse(categories, "Categories fetched successfully");

        when(categotyService.GetCategoriesService("user-123")).thenReturn(Mono.just(response));

        StepVerifier.create(controller.getCategory(exchange, categoryId))
                .assertNext(result -> {
                    assertFalse(result.isError());
                    assertEquals("Category fetched successfully", result.getMessage());
                    assertEquals(categoryId, result.getData().getId());
                    assertEquals("Food", result.getData().getName());
                })
                .verifyComplete();

        verify(categotyService).GetCategoriesService("user-123");
    }

    @Test
    void getCategoryReturnsNotFoundForNonExistentCategory() {
        when(exchange.getAttribute("ID")).thenReturn("user-123");

        String categoryId = "non-existent";
        CategoryResponse category = createSampleCategoryResponse("cat-1", "Food", "expense", "budget-1");
        List<CategoryResponse> categories = List.of(category);
        ApiResponse<List<CategoryResponse>> response = createSuccessResponse(categories, "Categories fetched successfully");

        when(categotyService.GetCategoriesService("user-123")).thenReturn(Mono.just(response));

        StepVerifier.create(controller.getCategory(exchange, categoryId))
                .assertNext(result -> {
                    assertTrue(result.isError());
                    assertEquals("Category not found", result.getMessage());
                    assertNull(result.getData());
                })
                .verifyComplete();

        verify(categotyService).GetCategoriesService("user-123");
    }

    @Test
    void getCategoryBudgetsReturnsBudgetsForCategory() {
        when(exchange.getAttribute("ID")).thenReturn("user-123");

        String categoryId = "4";
        BudgetDetails budget1 = sampleBudgetDetails("budget-1", 4);
        BudgetDetails budget2 = sampleBudgetDetails("budget-2", 5);
        List<BudgetDetails> allBudgets = List.of(budget1, budget2);

        when(budgetService.getBudgets("user-123")).thenReturn(Mono.just(allBudgets));

        StepVerifier.create(controller.getCategoryBudgets(exchange, categoryId))
                .assertNext(result -> {
                    assertFalse(result.isError());
                    assertEquals("Budgets fetched successfully", result.getMessage());
                    assertEquals(1, result.getData().size());
                    assertEquals("budget-1", result.getData().get(0).getId());
                })
                .verifyComplete();

        verify(budgetService).getBudgets("user-123");
    }

    @Test
    void getCategoryBudgetsHandlesErrors() {
        when(exchange.getAttribute("ID")).thenReturn("user-123");

        String categoryId = "4";

        when(budgetService.getBudgets("user-123")).thenReturn(Mono.error(new RuntimeException("Database error")));

        StepVerifier.create(controller.getCategoryBudgets(exchange, categoryId))
                .assertNext(result -> {
                    assertTrue(result.isError());
                    assertTrue(result.getMessage().contains("Failed to fetch budgets"));
                })
                .verifyComplete();

        verify(budgetService).getBudgets("user-123");
    }

    @Test
    void getCategoryBudgetsReturns401WhenNotAuthenticated() {
        when(exchange.getAttribute("ID")).thenReturn(null);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> controller.getCategoryBudgets(exchange, "4")
        );

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
        verifyNoInteractions(budgetService);
    }

    @Test
    void getCategoryReturns401WhenNotAuthenticated() {
        when(exchange.getAttribute("ID")).thenReturn(null);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> controller.getCategory(exchange, "cat-1")
        );

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
        verifyNoInteractions(categotyService);
    }

    @Test
    void getCategoriesIgnoresYearMonthParameters() {
        when(exchange.getAttribute("ID")).thenReturn("user-123");

        CategoryResponse category = createSampleCategoryResponse("cat-1", "Food", "expense", "budget-1");
        List<CategoryResponse> categories = List.of(category);
        ApiResponse<List<CategoryResponse>> response = createSuccessResponse(categories, "Categories fetched successfully");

        when(categotyService.GetCategoriesService("user-123")).thenReturn(Mono.just(response));

        controller.getCategories(exchange, 2024, 6);

        verify(categotyService).GetCategoriesService("user-123");
    }

    // ==================== Helper methods ====================

    private CategoryResponse createSampleCategoryResponse(String id, String name, String type, String budgetId) {
        CategoryResponse category = new CategoryResponse();
        category.setId(id);
        category.setName(name);
        category.setType(type);
        category.setIcon("icon");
        category.setColor("#FF5722");
        category.setBudgetId(budgetId);
        return category;
    }

    private BudgetRequest validBudgetRequest() {
        BudgetRequest request = new BudgetRequest();
        request.setCategoryId(4L);
        request.setYear(2026);
        request.setMonth(11);
        request.setAmount(new BigDecimal("1500.00"));
        request.setIsActive(true);
        request.setRecurrence("monthly");
        return request;
    }

    private BudgetDetails sampleBudgetDetails(String id, long categoryId) {
        BudgetDetails details = new BudgetDetails();
        details.setId(id);
        details.setUserId("user-123");
        details.setCategoryId((int) categoryId);
        details.setYear(2026);
        details.setMonth(11);
        details.setAmount(new BigDecimal("1500.00"));
        details.setIsActive(true);
        details.setRecurrence("monthly");
        return details;
    }

    private <T> ApiResponse<T> createSuccessResponse(T data, String message) {
        ApiResponse<T> response = new ApiResponse<>();
        response.setError(false);
        response.setMessage(message);
        response.setData(data);
        return response;
    }
}
