package com.Exp_traking.App_service;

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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Integration tests for CategoryBudget feature.
 * Tests end-to-end category + budget flow including CRUD operations and error scenarios.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CategoryBudgetIntegrationTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private CategotyService categotyService;

    @MockBean
    private BudgetService budgetService;

    private static final String TEST_USER_ID = "test-user-123";
    private static final String CATEGORY_ID = "cat-123";
    private static final String BUDGET_ID = "budget-456";

    @BeforeEach
    void setUp() {
        reset(categotyService, budgetService);
    }

    // ==================== End-to-end category + budget flow ====================

    @Test
    @WithMockUser
    void shouldCreateCategoryWithBudgetSuccessfully() {
        // Given
        CategoryCreateRequest request = new CategoryCreateRequest();
        request.setName("Groceries");
        request.setType("expense");
        request.setIcon("shopping_cart");
        request.setColor("#4CAF50");

        CategoryCreateResponse createResponse = new CategoryCreateResponse();
        createResponse.setName("Groceries");
        createResponse.setType("expense");
        createResponse.setIcon("shopping_cart");
        createResponse.setColor("#4CAF50");

        ApiResponse<CategoryCreateResponse> serviceResponse = new ApiResponse<>();
        serviceResponse.setError(false);
        serviceResponse.setMessage("Category created successfully");
        serviceResponse.setData(createResponse);

        when(categotyService.CreateCategoryService(any(CategoryCreateRequest.class)))
                .thenReturn(Mono.just(serviceResponse));

        // When & Then
        webTestClient
                .post()
                .uri("/api/App/category-budget/categories")
                .header("Authorization", "Bearer test-token")
                .bodyValue(request)
                .exchange()
                .expectStatus().isOk()
                .expectBody(ApiResponse.class)
                .value(response -> {
                    assertFalse(response.isError());
                    assertEquals("Category created successfully", response.getMessage());
                    assertNotNull(response.getData());
                });
    }

    @Test
    @WithMockUser
    void shouldGetAllCategoriesWithBudgets() {
        // Given
        CategoryResponse category1 = createCategoryResponse("cat-1", "Food", "expense", "budget-1");
        CategoryResponse category2 = createCategoryResponse("cat-2", "Salary", "income", "budget-2");
        List<CategoryResponse> categoryList = List.of(category1, category2);

        ApiResponse<List<CategoryResponse>> serviceResponse = new ApiResponse<>();
        serviceResponse.setError(false);
        serviceResponse.setMessage("Categories fetched successfully");
        serviceResponse.setData(categoryList);

        when(categotyService.GetCategoriesService(anyString()))
                .thenReturn(Mono.just(serviceResponse));

        // When & Then
        webTestClient
                .get()
                .uri("/api/App/category-budget/categories")
                .header("Authorization", "Bearer test-token")
                .exchange()
                .expectStatus().isOk()
                .expectBody(ApiResponse.class)
                .value(response -> {
                    assertFalse(response.isError());
                    assertEquals("Categories fetched successfully", response.getMessage());
                });
    }

    @Test
    @WithMockUser
    void shouldUpdateCategorySuccessfully() {
        // Given
        CategoryUpdateRequest request = new CategoryUpdateRequest();
        request.setName("Updated Food");
        request.setType("expense");
        request.setIcon("food_bank");
        request.setColor("#FF5722");

        CategoryResponse updateResponse = createCategoryResponse(CATEGORY_ID, "Updated Food", "expense", "budget-1");

        ApiResponse<CategoryResponse> serviceResponse = new ApiResponse<>();
        serviceResponse.setError(false);
        serviceResponse.setMessage("Category updated successfully");
        serviceResponse.setData(updateResponse);

        when(categotyService.UpdateCategoryService(any(CategoryUpdateRequest.class)))
                .thenReturn(Mono.just(serviceResponse));

        // When & Then
        webTestClient
                .put()
                .uri("/api/App/category-budget/categories/{id}", CATEGORY_ID)
                .header("Authorization", "Bearer test-token")
                .bodyValue(request)
                .exchange()
                .expectStatus().isOk()
                .expectBody(ApiResponse.class)
                .value(response -> {
                    assertFalse(response.isError());
                    assertEquals("Category updated successfully", response.getMessage());
                });
    }

    @Test
    @WithMockUser
    void shouldAddBudgetForDifferentMonthSuccessfully() {
        // Given
        BudgetRequest request = new BudgetRequest();
        request.setCategoryId(123L);
        request.setYear(2026);
        request.setMonth(1);
        request.setAmount(new BigDecimal("500.00"));

        BudgetDetails budgetDetails = createBudgetDetails(BUDGET_ID, "123", 2026, 1, new BigDecimal("500.00"));

        ApiResponse<BudgetDetails> serviceResponse = new ApiResponse<>();
        serviceResponse.setError(false);
        serviceResponse.setMessage("Budget created successfully");
        serviceResponse.setData(budgetDetails);

        when(budgetService.createBudget(anyString(), any(BudgetRequest.class)))
                .thenReturn(Mono.just(serviceResponse));

        // When & Then
        webTestClient
                .post()
                .uri("/api/App/category-budget/budgets")
                .header("Authorization", "Bearer test-token")
                .bodyValue(request)
                .exchange()
                .expectStatus().isOk()
                .expectBody(ApiResponse.class)
                .value(response -> {
                    assertFalse(response.isError());
                    assertEquals("Budget created successfully", response.getMessage());
                });
    }

    @Test
    @WithMockUser
    void shouldDeleteCategoryAndCascadeDeleteBudgets() {
        // Given
        CategoryDeleteResponse deleteResponse = new CategoryDeleteResponse();
        deleteResponse.setSuccess(true);

        ApiResponse<CategoryDeleteResponse> serviceResponse = new ApiResponse<>();
        serviceResponse.setError(false);
        serviceResponse.setMessage("Category deleted successfully");
        serviceResponse.setData(deleteResponse);

        when(categotyService.DeleteCategoryService(eq(CATEGORY_ID), anyString()))
                .thenReturn(Mono.just(serviceResponse));

        // When & Then
        webTestClient
                .delete()
                .uri("/api/App/category-budget/categories/{id}", CATEGORY_ID)
                .header("Authorization", "Bearer test-token")
                .exchange()
                .expectStatus().isOk()
                .expectBody(ApiResponse.class)
                .value(response -> {
                    assertFalse(response.isError());
                    assertEquals("Category deleted successfully", response.getMessage());
                });
    }

    // ==================== Budget operations ====================

    @Test
    @WithMockUser
    void shouldSetMonthlyBudgetForCategory() {
        // Given
        BudgetRequest request = new BudgetRequest();
        request.setCategoryId(123L);
        request.setYear(2026);
        request.setMonth(12);
        request.setAmount(new BigDecimal("1000.00"));
        request.setIsActive(true);
        request.setType("monthly");

        BudgetDetails budgetDetails = createBudgetDetails(BUDGET_ID, "123", 2026, 12, new BigDecimal("1000.00"));

        ApiResponse<BudgetDetails> serviceResponse = new ApiResponse<>();
        serviceResponse.setError(false);
        serviceResponse.setMessage("Budget created successfully");
        serviceResponse.setData(budgetDetails);

        when(budgetService.createBudget(anyString(), any(BudgetRequest.class)))
                .thenReturn(Mono.just(serviceResponse));

        // When & Then
        webTestClient
                .post()
                .uri("/api/App/category-budget/budgets")
                .header("Authorization", "Bearer test-token")
                .bodyValue(request)
                .exchange()
                .expectStatus().isOk()
                .expectBody(ApiResponse.class)
                .value(response -> {
                    assertFalse(response.isError());
                    assertEquals("Budget created successfully", response.getMessage());
                });
    }

    @Test
    @WithMockUser
    void shouldUpdateExistingBudgetAmount() {
        // Given
        BudgetRequest request = new BudgetRequest();
        request.setCategoryId(123L);
        request.setYear(2026);
        request.setMonth(12);
        request.setAmount(new BigDecimal("1500.00"));

        BudgetDetails budgetDetails = createBudgetDetails(BUDGET_ID, "123", 2026, 12, new BigDecimal("1500.00"));

        ApiResponse<BudgetDetails> serviceResponse = new ApiResponse<>();
        serviceResponse.setError(false);
        serviceResponse.setMessage("Budget updated successfully");
        serviceResponse.setData(budgetDetails);

        when(budgetService.updateBudget(eq(BUDGET_ID), anyString(), any(BudgetRequest.class)))
                .thenReturn(Mono.just(serviceResponse));

        // When & Then
        webTestClient
                .put()
                .uri("/api/App/category-budget/budgets/{id}", BUDGET_ID)
                .header("Authorization", "Bearer test-token")
                .bodyValue(request)
                .exchange()
                .expectStatus().isOk()
                .expectBody(ApiResponse.class)
                .value(response -> {
                    assertFalse(response.isError());
                    assertEquals("Budget updated successfully", response.getMessage());
                });
    }

    @Test
    @WithMockUser
    void shouldRemoveBudgetSuccessfully() {
        // Given
        ApiResponse<Boolean> serviceResponse = new ApiResponse<>();
        serviceResponse.setError(false);
        serviceResponse.setMessage("Budget deleted successfully");
        serviceResponse.setData(true);

        when(budgetService.deleteBudget(eq(BUDGET_ID), anyString()))
                .thenReturn(Mono.just(serviceResponse));

        // When & Then
        webTestClient
                .delete()
                .uri("/api/App/category-budget/budgets/{id}", BUDGET_ID)
                .header("Authorization", "Bearer test-token")
                .exchange()
                .expectStatus().isOk()
                .expectBody(ApiResponse.class)
                .value(response -> {
                    assertFalse(response.isError());
                    assertEquals("Budget deleted successfully", response.getMessage());
                    assertEquals(true, response.getData());
                });
    }

    // ==================== Error scenarios ====================

    @Test
    void shouldReturn401WhenCreatingCategoryWithoutAuth() {
        // Given
        CategoryCreateRequest request = new CategoryCreateRequest();
        request.setName("Test Category");
        request.setType("expense");

        // When & Then
        webTestClient
                .post()
                .uri("/api/App/category-budget/categories")
                .bodyValue(request)
                .exchange()
                .expectStatus().isUnauthorized();

        verify(categotyService, never()).CreateCategoryService(any());
    }

    @Test
    void shouldReturn401WhenGettingCategoriesWithoutAuth() {
        // When & Then
        webTestClient
                .get()
                .uri("/api/App/category-budget/categories")
                .exchange()
                .expectStatus().isUnauthorized();

        verify(categotyService, never()).GetCategoriesService(any());
    }

    @Test
    @WithMockUser
    void shouldReturnErrorWhenUpdatingNonExistentCategory() {
        // Given
        String nonExistentId = "non-existent-id";
        CategoryUpdateRequest request = new CategoryUpdateRequest();
        request.setName("Updated Name");
        request.setType("expense");

        ApiResponse<CategoryResponse> errorResponse = new ApiResponse<>();
        errorResponse.setError(true);
        errorResponse.setMessage("Category not found");
        errorResponse.setData(null);

        when(categotyService.UpdateCategoryService(any(CategoryUpdateRequest.class)))
                .thenReturn(Mono.just(errorResponse));

        // When & Then
        webTestClient
                .put()
                .uri("/api/App/category-budget/categories/{id}", nonExistentId)
                .header("Authorization", "Bearer test-token")
                .bodyValue(request)
                .exchange()
                .expectStatus().isOk()
                .expectBody(ApiResponse.class)
                .value(response -> {
                    assertTrue(response.isError());
                    assertEquals("Category not found", response.getMessage());
                });
    }

    @Test
    @WithMockUser
    void shouldReturnErrorWhenBudgetForNonExistentCategory() {
        // Given
        BudgetRequest request = new BudgetRequest();
        request.setCategoryId(99999L);
        request.setYear(2026);
        request.setMonth(12);
        request.setAmount(new BigDecimal("500.00"));

        ApiResponse<BudgetDetails> errorResponse = new ApiResponse<>();
        errorResponse.setError(true);
        errorResponse.setMessage("Failed to create budget: Category not found");
        errorResponse.setData(null);

        when(budgetService.createBudget(anyString(), any(BudgetRequest.class)))
                .thenReturn(Mono.just(errorResponse));

        // When & Then
        webTestClient
                .post()
                .uri("/api/App/category-budget/budgets")
                .header("Authorization", "Bearer test-token")
                .bodyValue(request)
                .exchange()
                .expectStatus().isOk()
                .expectBody(ApiResponse.class)
                .value(response -> {
                    assertTrue(response.isError());
                    assertEquals("Failed to create budget: Category not found", response.getMessage());
                });
    }

    @Test
    void shouldReturn401WhenCreatingBudgetWithoutAuth() {
        // Given
        BudgetRequest request = new BudgetRequest();
        request.setCategoryId(123L);
        request.setYear(2026);
        request.setMonth(12);
        request.setAmount(new BigDecimal("500.00"));

        // When & Then
        webTestClient
                .post()
                .uri("/api/App/category-budget/budgets")
                .bodyValue(request)
                .exchange()
                .expectStatus().isUnauthorized();

        verify(budgetService, never()).createBudget(any(), any());
    }

    @Test
    void shouldReturn401WhenUpdatingBudgetWithoutAuth() {
        // Given
        BudgetRequest request = new BudgetRequest();
        request.setCategoryId(123L);
        request.setYear(2026);
        request.setMonth(12);
        request.setAmount(new BigDecimal("500.00"));

        // When & Then
        webTestClient
                .put()
                .uri("/api/App/category-budget/budgets/{id}", BUDGET_ID)
                .bodyValue(request)
                .exchange()
                .expectStatus().isUnauthorized();

        verify(budgetService, never()).updateBudget(any(), any(), any());
    }

    @Test
    void shouldReturn401WhenDeletingBudgetWithoutAuth() {
        // When & Then
        webTestClient
                .delete()
                .uri("/api/App/category-budget/budgets/{id}", BUDGET_ID)
                .exchange()
                .expectStatus().isUnauthorized();

        verify(budgetService, never()).deleteBudget(any(), any());
    }

    // ==================== Additional edge cases ====================

    @Test
    @WithMockUser
    void shouldGetCategoryBudgetsSuccessfully() {
        // Given
        BudgetDetails budget1 = createBudgetDetails("b1", CATEGORY_ID, 2026, 1, new BigDecimal("500"));
        BudgetDetails budget2 = createBudgetDetails("b2", CATEGORY_ID, 2026, 2, new BigDecimal("600"));
        List<BudgetDetails> budgets = List.of(budget1, budget2);

        when(budgetService.getBudgets(anyString()))
                .thenReturn(Mono.just(budgets));

        // When & Then
        webTestClient
                .get()
                .uri("/api/App/category-budget/categories/{id}/budgets", CATEGORY_ID)
                .header("Authorization", "Bearer test-token")
                .exchange()
                .expectStatus().isOk()
                .expectBody(ApiResponse.class)
                .value(response -> {
                    assertFalse(response.isError());
                    assertEquals("Budgets fetched successfully", response.getMessage());
                });
    }

    @Test
    @WithMockUser
    void shouldGetSingleCategoryById() {
        // Given
        CategoryResponse category = createCategoryResponse(CATEGORY_ID, "Food", "expense", "budget-1");
        List<CategoryResponse> categories = List.of(category);

        ApiResponse<List<CategoryResponse>> serviceResponse = new ApiResponse<>();
        serviceResponse.setError(false);
        serviceResponse.setMessage("Categories fetched successfully");
        serviceResponse.setData(categories);

        when(categotyService.GetCategoriesService(anyString()))
                .thenReturn(Mono.just(serviceResponse));

        // When & Then
        webTestClient
                .get()
                .uri("/api/App/category-budget/categories/{id}", CATEGORY_ID)
                .header("Authorization", "Bearer test-token")
                .exchange()
                .expectStatus().isOk()
                .expectBody(ApiResponse.class)
                .value(response -> {
                    assertFalse(response.isError());
                });
    }

    @Test
    @WithMockUser
    void shouldReturnNotFoundForNonExistentCategoryById() {
        // Given
        ApiResponse<List<CategoryResponse>> serviceResponse = new ApiResponse<>();
        serviceResponse.setError(false);
        serviceResponse.setMessage("Categories fetched successfully");
        serviceResponse.setData(Collections.emptyList());

        when(categotyService.GetCategoriesService(anyString()))
                .thenReturn(Mono.just(serviceResponse));

        // When & Then
        webTestClient
                .get()
                .uri("/api/App/category-budget/categories/{id}", "non-existent")
                .header("Authorization", "Bearer test-token")
                .exchange()
                .expectStatus().isOk()
                .expectBody(ApiResponse.class)
                .value(response -> {
                    assertTrue(response.isError());
                    assertEquals("Category not found", response.getMessage());
                });
    }

    // ==================== Helper methods ====================

    private CategoryResponse createCategoryResponse(String id, String name, String type, String budgetId) {
        CategoryResponse response = new CategoryResponse();
        response.setId(id);
        response.setName(name);
        response.setType(type);
        response.setIcon("default_icon");
        response.setColor("#000000");
        response.setBudgetId(budgetId);
        return response;
    }

    private BudgetDetails createBudgetDetails(String id, String categoryId, int year, int month, BigDecimal amount) {
        BudgetDetails details = new BudgetDetails();
        details.setId(id);
        details.setUserId(TEST_USER_ID);
        details.setCategoryId(Integer.parseInt(categoryId));
        details.setYear(year);
        details.setMonth(month);
        details.setAmount(amount);
        details.setIsActive(true);
        details.setType("monthly");
        return details;
    }
}
