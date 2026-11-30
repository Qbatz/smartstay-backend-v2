package com.smartstay.smartstay.controllers;

import com.smartstay.smartstay.payloads.expense.*;
import com.smartstay.smartstay.services.ExpenseCategoryService;
import com.smartstay.smartstay.services.ExpenseService;
import com.smartstay.smartstay.services.ExpenseSubCategoryService;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/v2/expense/")
@SecurityScheme(
        name = "Authorization",
        type = SecuritySchemeType.HTTP,
        bearerFormat = "JWT",
        scheme = "bearer"
)
@SecurityRequirement(name = "Authorization")
@CrossOrigin("*")
public class ExpenseController {

    @Autowired
    private ExpenseService expenseService;
    @Autowired
    private ExpenseCategoryService expenseCategoryService;
    @Autowired
    private ExpenseSubCategoryService expenseSubCategoryService;

    @PostMapping("/category/{hostelId}")
    public ResponseEntity<?> addExpenseCategory(@PathVariable("hostelId") String hostelId,
                                                @RequestBody(required = false) ExpenseCategory expenseCategory) {
        return expenseCategoryService.createExpenseCategory(expenseCategory, hostelId);
    }

    @PutMapping("/category/{hostelId}/{categoryId}")
    public ResponseEntity<?> updateExpenseCategory(@PathVariable("hostelId") String hostelId,
                                                   @PathVariable("categoryId") String categoryId,
                                                   @Valid @RequestBody UpdateExpenseCategory expenseCategory) {
        return expenseCategoryService.updateExpenseCategory(hostelId, categoryId, expenseCategory);
    }

    @PutMapping("/subCategory/{hostelId}/{subCategoryId}")
    public ResponseEntity<?> updateSubCategory(@PathVariable("hostelId") String hostelId,
                                               @PathVariable("subCategoryId") String subCategoryId,
                                               @Valid @RequestBody UpdateSubCategory subCategory) {
        return expenseCategoryService.updateExpenseSubCategory(hostelId, subCategoryId, subCategory);
    }

    @DeleteMapping("/category/{hostelId}/{categoryId}")
    public ResponseEntity<?> deleteExpenseCategory(@PathVariable("hostelId") String hostelId,
                                                   @PathVariable("categoryId") String categoryId) {
        return expenseCategoryService.deleteExpenseCategory(hostelId, categoryId);
    }

    @DeleteMapping("/subCategory/{hostelId}/{subCategoryId}")
    public ResponseEntity<?> deleteSubCategory(@PathVariable("hostelId") String hostelId,
                                               @PathVariable("subCategoryId") String subCategoryId) {
        return expenseSubCategoryService.deleteExpenseSubCategory(hostelId, subCategoryId);
    }

    @GetMapping("/category/{hostelId}")
    public ResponseEntity<?> getExpenseCategory(@PathVariable("hostelId") String hostelId) {
        return expenseCategoryService.getAllExpenses(hostelId);
    }

    @GetMapping("/initialize/{hostelId}")
    public ResponseEntity<?> initializeToAddExpense(@PathVariable("hostelId") String hostelId) {
        return expenseService.initializeToAddExpense(hostelId);
    }

    @PostMapping("/{hostelId}")
    public ResponseEntity<?> addExpenses(@PathVariable("hostelId") String hostelId,
                                         @RequestPart(value = "images", required = false) MultipartFile[] images,
                                         @Valid @RequestPart Expense expense) {
        return expenseService.addExpense(hostelId, images, expense);
    }

    @GetMapping("/{hostelId}")
    public ResponseEntity<?> getExpenses(@PathVariable("hostelId") String hostelId,
                                         @RequestParam(value = "query", required = false) String query,
                                         @RequestParam(value = "name", required = false) String name,
                                         @RequestParam(value = "category", required = false) Integer category,
                                         @RequestParam(value = "categoryId", required = false) Integer categoryId,
                                         @RequestParam(value = "paymentStatus", required = false) String paymentStatus,
                                         @RequestParam(value = "vendorId", required = false) Integer vendorId,
                                         @RequestParam(value = "subCategoryId", required = false) Long subCategoryId,
                                         @RequestParam(value = "paymentMode", required = false) String paymentMode,
                                         @RequestParam(value = "createdBy", required = false) String createdBy,
                                         @RequestParam(value = "minAmount", required = false) Double minAmount,
                                         @RequestParam(value = "maxAmount", required = false) Double maxAmount,
                                         @RequestParam(value = "startDate", required = false) String startDate,
                                         @RequestParam(value = "endDate", required = false) String endDate,
                                         @RequestParam(value = "period", required = false) String period,
                                         @RequestParam(value = "page", defaultValue = "1") int page,
                                         @RequestParam(value = "size", defaultValue = "10") int size) {
        // Prefer the documented parameter names (query/category); fall back to the legacy names
        // (name/categoryId) for backward compatibility.
        String search = (query != null && !query.isBlank()) ? query : name;
        Integer categoryFilter = category != null ? category : categoryId;
        return expenseService.getAllExpenses(hostelId, search, categoryFilter, paymentStatus,
                vendorId, subCategoryId, paymentMode, createdBy, minAmount, maxAmount, startDate, endDate, period,
                page, size);
    }

    @GetMapping("/{hostelId}/{expenseId}")
    public ResponseEntity<?> getExpenseDetails(@PathVariable("hostelId") String hostelId,
                                               @PathVariable("expenseId") String expenseId) {
        return expenseService.getExpenseDetails(hostelId, expenseId);
    }

    @PutMapping("/{hostelId}/{expenseId}")
    public ResponseEntity<?> updateExpenseAmount(@PathVariable("hostelId") String hostelId, @PathVariable("expenseId") String expenseId,
                                                 @Valid @RequestBody UpdateExpense updateExpense) {
        return expenseService.updateExpense(hostelId, expenseId, updateExpense);
    }

    @DeleteMapping("/{hostelId}/{expenseId}")
    public ResponseEntity<?> deleteExpense(@PathVariable("hostelId") String hostelId, @PathVariable("expenseId") String expenseId) {
        return expenseService.deleteExpense(hostelId, expenseId);
    }

    @PostMapping("/units")
    public ResponseEntity<?> addUnit(@Valid @RequestBody AddUnit payLoads) {
        return expenseService.addUnit(payLoads);
    }

    @GetMapping("/units")
    public ResponseEntity<?> getAllUnits(@RequestParam("hostelId") String hostelId) {
        return expenseService.getAllUnits(hostelId);
    }

    @PutMapping("/units/{unitId}")
    public ResponseEntity<?> updateUnit(@PathVariable("unitId") int unitId, @Valid @RequestBody AddUnit payLoads) {
        return expenseService.updateUnit(unitId, payLoads);
    }

    @DeleteMapping("/units/{unitId}")
    public ResponseEntity<?> deleteUnit(@PathVariable("unitId") int unitId, @RequestParam("hostelId") String hostelId) {
        return expenseService.deleteUnit(unitId, hostelId);
    }

    @PostMapping("/payment")
    public ResponseEntity<?> recordExpensePayment(@RequestPart(value = "images", required = false) MultipartFile[] images,
                                                  @Valid @RequestPart RecordExpensePayment payLoads) {
        return expenseService.recordExpensePayment(images, payLoads);
    }

    @PostMapping("/settle/{expenseId}")
    public ResponseEntity<?> settleExpense(@PathVariable("expenseId") String expenseId,
                                           @RequestPart(value = "images", required = false) MultipartFile[] images,
                                           @Valid @RequestPart SettleExpensePayment payLoads) {
        return expenseService.settleExpense(expenseId, images, payLoads);
    }
}
