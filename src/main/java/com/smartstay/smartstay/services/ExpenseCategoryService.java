package com.smartstay.smartstay.services;

import com.smartstay.smartstay.Wrappers.expenses.ExpensesCategoryMapper;
import com.smartstay.smartstay.config.Authentication;
import com.smartstay.smartstay.dao.ExpenseSubCategory;
import com.smartstay.smartstay.dao.Users;
import com.smartstay.smartstay.dto.expenses.ExpensesCategory;
import com.smartstay.smartstay.dto.expenses.ExpensesSubCategory;
import com.smartstay.smartstay.ennum.ActivitySource;
import com.smartstay.smartstay.ennum.ActivitySourceType;
import com.smartstay.smartstay.payloads.expense.ExpenseCategory;
import com.smartstay.smartstay.payloads.expense.UpdateExpenseCategory;
import com.smartstay.smartstay.payloads.expense.UpdateSubCategory;
import com.smartstay.smartstay.repositories.ExpenseCategoryRepository;
import com.smartstay.smartstay.responses.expenses.ExpensesCategories;
import com.smartstay.smartstay.responses.expenses.ExpensesSubCategories;
import com.smartstay.smartstay.util.Utils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class ExpenseCategoryService {

    @Autowired
    private Authentication authentication;
    @Autowired
    private UsersService usersService;
    @Autowired
    private UserHostelService userHostelService;
    @Autowired
    private RolesService rolesService;
    @Autowired
    private ExpenseCategoryRepository expensesCategoryRepository;
    @Autowired
    private ExpenseSubCategoryService expenseSubCategoryService;
    @Autowired
    private SubscriptionService subscriptionService;
    @Autowired
    @Lazy
    private ExpenseService expenseService;

    public ResponseEntity<?> createExpenseCategory(ExpenseCategory category, String hostelId) {

        if (category == null) {
            return new ResponseEntity<>(Utils.CATEGORY_NAME_CATEGORY_ID_ERROR, HttpStatus.BAD_REQUEST);
        }
        if (!authentication.isAuthenticated()) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        Users users = usersService.findUserByUserId(authentication.getName());
        if (users == null) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        if (!Utils.checkNullOrEmpty(hostelId)) {
            return new ResponseEntity<>(Utils.INVALID_HOSTEL_ID, HttpStatus.BAD_REQUEST);
        }
        if (!userHostelService.checkHostelAccess(users.getUserId(), hostelId)) {
            return new ResponseEntity<>(Utils.RESTRICTED_HOSTEL_ACCESS, HttpStatus.FORBIDDEN);
        }
        if (!rolesService.checkPermission(users.getRoleId(), Utils.MODULE_ID_EXPENSE, Utils.PERMISSION_WRITE)) {
            return new ResponseEntity<>(Utils.ACCESS_RESTRICTED, HttpStatus.FORBIDDEN);
        }

        if (!subscriptionService.validateSubscription(hostelId)) {
            return new ResponseEntity<>(Utils.SUBSCRIPTION_EXPIRED, HttpStatus.FORBIDDEN);
        }

        if (!Utils.checkNullOrEmpty(category.categoryId()) && !Utils.checkNullOrEmpty(category.categoryName())) {
            return new ResponseEntity<>(Utils.CATEGORY_NAME_CATEGORY_ID_ERROR, HttpStatus.BAD_REQUEST);
        }
        if (Utils.checkNullOrEmpty(category.categoryName()) && !Utils.checkNullOrEmpty(category.categoryId())) {
            if (checkCategoryNameExists(category.categoryName(), hostelId)) {
                return new ResponseEntity<>(Utils.CATEGORY_NAME_ALREADY_REGISTERED, HttpStatus.BAD_REQUEST);
            }
            else {
                com.smartstay.smartstay.dao.ExpenseCategory expenseCategory = new com.smartstay.smartstay.dao.ExpenseCategory();
                expenseCategory.setCategoryName(category.categoryName());
                expenseCategory.setHostelId(hostelId);
                expenseCategory.setCreatedBy(authentication.getName());
                expenseCategory.setCreatedAt(new Date());
                expenseCategory.setActive(true);

                if (Utils.checkNullOrEmpty(category.subCategory())) {
                    List<ExpenseSubCategory> listSubCategory = new ArrayList<>();
                    ExpenseSubCategory subCategory = new ExpenseSubCategory();
                    subCategory.setSubCategoryName(category.subCategory());
                    subCategory.setHostelId(hostelId);
                    subCategory.setCreatedBy(authentication.getName());
                    subCategory.setActive(true);
                    subCategory.setCreatedAt(new Date());

                    subCategory.setExpenseCategory(expenseCategory);

                    listSubCategory.add(subCategory);
                    expenseCategory.setListSubCategories(listSubCategory);
                }

                com.smartstay.smartstay.dao.ExpenseCategory expCat = expensesCategoryRepository.save(expenseCategory);
                usersService.addUserLog(hostelId, String.valueOf(expCat.getCategoryId()), ActivitySource.EXPENSE_CATEGORY, ActivitySourceType.CREATE, users);
                return new ResponseEntity<>(Utils.CREATED, HttpStatus.CREATED);
            }
        }
        else if (Utils.checkNullOrEmpty(category.categoryId()) && !Utils.checkNullOrEmpty(category.categoryName())) {
            if (!Utils.checkNullOrEmpty(category.subCategory())) {
                return new ResponseEntity<>(Utils.SUB_CATEGORY_NAME_REQUIRED, HttpStatus.BAD_REQUEST);
            }
            if (expenseSubCategoryService.checkSubCategoryExist(hostelId, category.categoryId(), category.subCategory())) {
                return new ResponseEntity<>(Utils.SUB_CATEGORY_NAME_ALREADY_REGISTERED, HttpStatus.BAD_REQUEST);
            }
            else {
                com.smartstay.smartstay.dao.ExpenseCategory expenseCategory = expensesCategoryRepository.findById(category.categoryId()).orElse(null);
                if (expenseCategory == null) {
                    return new ResponseEntity<>(Utils.INVALID_CATEGORY_ID, HttpStatus.BAD_REQUEST);
                }
                List<ExpenseSubCategory> listSubCategories = expenseCategory.getListSubCategories();
                long subCategoryWithName = listSubCategories
                        .stream()
                        .filter(item -> item.getSubCategoryName() != null && item.getSubCategoryName().equalsIgnoreCase(category.subCategory()))
                        .count();
                if (subCategoryWithName == 0) {
                    ExpenseSubCategory subCat = new ExpenseSubCategory();
                    subCat.setSubCategoryName(category.subCategory());
                    subCat.setActive(true);
                    subCat.setCreatedAt(new Date());
                    subCat.setCreatedBy(authentication.getName());
                    subCat.setHostelId(hostelId);
                    subCat.setExpenseCategory(expenseCategory);

                    listSubCategories.add(subCat);
                    expenseCategory.setListSubCategories(listSubCategories);

                    com.smartstay.smartstay.dao.ExpenseCategory expCategory = expensesCategoryRepository.save(expenseCategory);
                    usersService.addUserLog(hostelId, String.valueOf(expCategory.getCategoryId()), ActivitySource.EXPENSE_SUB_CATEGORY, ActivitySourceType.CREATE, users);
                    return new ResponseEntity<>(Utils.CREATED, HttpStatus.CREATED);

                }
                else {
                    return new ResponseEntity<>(Utils.SUB_CATEGORY_NAME_ALREADY_REGISTERED, HttpStatus.BAD_REQUEST);
                }
             }
        }
        else {
            return new ResponseEntity<>(Utils.CATEGORY_NAME_CATEGORY_ID_ERROR, HttpStatus.BAD_REQUEST);
        }
    }

    public boolean checkCategoryNameExists(String categoryName, String hostelId) {
        return expensesCategoryRepository.existsByCategoryNameIgnoreCaseAndHostelId(categoryName, hostelId);
    }

    public ResponseEntity<?> getAllExpenses(String hostelId) {
        if (!authentication.isAuthenticated()) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        if (!Utils.checkNullOrEmpty(hostelId)) {
            return new ResponseEntity<>(Utils.INVALID_HOSTEL_ID, HttpStatus.BAD_REQUEST);
        }
        Users users = usersService.findUserByUserId(authentication.getName());
        if (users == null) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        if (!userHostelService.checkHostelAccess(users.getUserId(), hostelId)) {
            return new ResponseEntity<>(Utils.RESTRICTED_HOSTEL_ACCESS, HttpStatus.FORBIDDEN);
        }
        if (!rolesService.checkPermission(users.getRoleId(), Utils.MODULE_ID_EXPENSE, Utils.PERMISSION_READ)) {
            return new ResponseEntity<>(Utils.ACCESS_RESTRICTED, HttpStatus.FORBIDDEN);
        }

        List<ExpensesCategories> listCategories = expensesCategoryRepository.findByHostelId(hostelId)
                .stream()
                .map(item -> {
                    List<ExpensesSubCategories> listSubCategories = item.getListSubCategories()
                            .stream()
                            .map(i -> new ExpensesSubCategories(i.getSubCategoryName(), i.getSubCategoryId()))
                            .toList();
                    return new ExpensesCategoryMapper(listSubCategories).apply(item);
                })
                .toList();

        return new ResponseEntity<>(listCategories, HttpStatus.OK);
    }

    public List<ExpensesCategory> getAllActiveCategories(String hostelId) {
        return expensesCategoryRepository.findAllByHostelIdAndIsActiveTrue(hostelId)
                .stream()
                .map(item -> {
                    List<ExpensesSubCategory> listSubCategories= item.getListSubCategories()
                            .stream()
                            .map(i -> {
                                return new ExpensesSubCategory(i.getSubCategoryId(), i.getSubCategoryName(), i.getExpenseCategory().getCategoryId());
                            })
                            .toList();
                    return new ExpensesCategory(item.getCategoryId(),
                            item.getCategoryName(),
                            listSubCategories);
                }).toList();
    }

    public boolean checkCategoryHavingSubCategory(String hostelId, Long categoryId) {
        com.smartstay.smartstay.dao.ExpenseCategory category = expensesCategoryRepository.findById(categoryId).orElse(null);
        if (category == null) {
            return false;
        }
        long counts = category.getListSubCategories()
                .stream()
                .filter(ExpenseSubCategory::isActive)
                .count();

        return counts > 0;
    }

    public ResponseEntity<?> updateExpenseCategory(String hostelId, String categoryId, UpdateExpenseCategory expenseCategory) {

        if (!authentication.isAuthenticated()) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        Users users = usersService.findUserByUserId(authentication.getName());
        if (users == null) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        if (!Utils.checkNullOrEmpty(hostelId)) {
            return new ResponseEntity<>(Utils.INVALID_HOSTEL_ID, HttpStatus.BAD_REQUEST);
        }
        if (!rolesService.checkPermission(users.getRoleId(), Utils.MODULE_ID_EXPENSE, Utils.PERMISSION_UPDATE)) {
            return new ResponseEntity<>(Utils.ACCESS_RESTRICTED, HttpStatus.FORBIDDEN);
        }
        if (!subscriptionService.validateSubscription(hostelId)) {
            return new ResponseEntity<>(Utils.SUBSCRIPTION_EXPIRED, HttpStatus.FORBIDDEN);
        }
        if (expenseCategory == null) {
            return new ResponseEntity<>(Utils.PAYLOADS_REQUIRED, HttpStatus.BAD_REQUEST);
        }
        Long catId = 0L;
        try {
            catId = Long.valueOf(categoryId);
        }
        catch (Exception e) {
            return new ResponseEntity<>(Utils.INVALID_REQUEST, HttpStatus.BAD_REQUEST);
        }

        com.smartstay.smartstay.dao.ExpenseCategory expCategory = expensesCategoryRepository.getReferenceById(catId);
        if (expCategory == null) {
            return new ResponseEntity<>(Utils.INVALID_CATEGORY_ID, HttpStatus.BAD_REQUEST);
        }
        if (!hostelId.equalsIgnoreCase(expCategory.getHostelId())) {
            return new ResponseEntity<>(Utils.INVALID_REQUEST, HttpStatus.BAD_REQUEST);
        }

        if (!userHostelService.checkHostelAccess(users.getUserId(), hostelId)) {
            return new ResponseEntity<>(Utils.RESTRICTED_HOSTEL_ACCESS, HttpStatus.FORBIDDEN);
        }

        if (expenseCategory.newCategoryName() != null) {
            List<com.smartstay.smartstay.dao.ExpenseCategory> existingCategory = expensesCategoryRepository.findByCategoryName(hostelId, expenseCategory.newCategoryName(), catId);
            if (existingCategory != null && !existingCategory.isEmpty()) {
                return new ResponseEntity<>(Utils.CATEGORY_NAME_ALREADY_REGISTERED, HttpStatus.BAD_REQUEST);
            }
            expCategory.setCategoryName(expenseCategory.newCategoryName());
            expensesCategoryRepository.save(expCategory);
            usersService.addUserLog(hostelId, String.valueOf(expCategory.getCategoryId()), ActivitySource.EXPENSE_CATEGORY, ActivitySourceType.UPDATE, users);
            return new ResponseEntity<>(HttpStatus.OK);
        }
        else {
            return new ResponseEntity<>(Utils.INVALID_REQUEST, HttpStatus.BAD_REQUEST);
        }
    }

    public ResponseEntity<?> updateExpenseSubCategory(String hostelId, String subCategoryId, UpdateSubCategory subCategory) {
        if (!authentication.isAuthenticated()) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        Users users = usersService.findUserByUserId(authentication.getName());
        if (users == null) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        if (!Utils.checkNullOrEmpty(hostelId)) {
            return new ResponseEntity<>(Utils.INVALID_HOSTEL_ID, HttpStatus.BAD_REQUEST);
        }
        if (!rolesService.checkPermission(users.getRoleId(), Utils.MODULE_ID_EXPENSE, Utils.PERMISSION_UPDATE)) {
            return new ResponseEntity<>(Utils.ACCESS_RESTRICTED, HttpStatus.FORBIDDEN);
        }
        if (subCategory == null) {
            return new ResponseEntity<>(Utils.PAYLOADS_REQUIRED, HttpStatus.BAD_REQUEST);
        }
        if (!userHostelService.checkHostelAccess(users.getUserId(), hostelId)) {
            return new ResponseEntity<>(Utils.RESTRICTED_HOSTEL_ACCESS, HttpStatus.FORBIDDEN);
        }
        if (!subscriptionService.validateSubscription(hostelId)) {
            return new ResponseEntity<>(Utils.SUBSCRIPTION_EXPIRED, HttpStatus.FORBIDDEN);
        }

        return expenseSubCategoryService.updateSubCategry(hostelId, subCategoryId, subCategory);
    }

    public ResponseEntity<?> deleteExpenseCategory(String hostelId, String categoryId) {

        String loggedInUserId = authentication.getName();

        Users loggedInUser = usersService.findUserByUserId(loggedInUserId);
        if (loggedInUser == null) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }

        if (!Utils.checkNullOrEmpty(hostelId)) {
            return new ResponseEntity<>(Utils.INVALID_HOSTEL_ID, HttpStatus.BAD_REQUEST);
        }

        if (!rolesService.checkPermission(loggedInUser.getRoleId(), Utils.MODULE_ID_EXPENSE, Utils.PERMISSION_DELETE)) {
            return new ResponseEntity<>(Utils.ACCESS_RESTRICTED, HttpStatus.FORBIDDEN);
        }

        if (!userHostelService.checkHostelAccess(loggedInUser.getUserId(), hostelId)) {
            return new ResponseEntity<>(Utils.RESTRICTED_HOSTEL_ACCESS, HttpStatus.FORBIDDEN);
        }

        if (!subscriptionService.validateSubscription(hostelId)) {
            return new ResponseEntity<>(Utils.SUBSCRIPTION_EXPIRED, HttpStatus.FORBIDDEN);
        }

        Long catId;
        try {
            catId = Long.valueOf(categoryId);
        }
        catch (Exception e) {
            return new ResponseEntity<>(Utils.INVALID_REQUEST, HttpStatus.BAD_REQUEST);
        }

        com.smartstay.smartstay.dao.ExpenseCategory expenseCategory = expensesCategoryRepository
                .findById(catId)
                .orElse(null);
        if (expenseCategory == null) {
            return new ResponseEntity<>(Utils.INVALID_CATEGORY_ID, HttpStatus.BAD_REQUEST);
        }

        if (!hostelId.equalsIgnoreCase(expenseCategory.getHostelId())) {
            return new ResponseEntity<>(Utils.INVALID_REQUEST, HttpStatus.BAD_REQUEST);
        }

        if (expenseService.existsByHostelIdAndCategoryId(hostelId, catId)) {
            return new ResponseEntity<>(Utils.EXPENSE_CATEGORY_IN_USE, HttpStatus.BAD_REQUEST);
        }

        // Sub categories are removed along with the category (cascade ALL + orphanRemoval).
        expensesCategoryRepository.delete(expenseCategory);

        usersService.addUserLog(hostelId, String.valueOf(catId), ActivitySource.EXPENSE_CATEGORY,
                ActivitySourceType.DELETE, loggedInUser);

        return new ResponseEntity<>(Utils.DELETED, HttpStatus.OK);
    }

    public com.smartstay.smartstay.dao.ExpenseCategory getExpenseCategoryById(Long id) {
        return expensesCategoryRepository.findByCategoryId(id);
    }

    public boolean checkSubCategoryValid(String hostelId, Long categoryId, Long subCategoryId) {
        com.smartstay.smartstay.dao.ExpenseCategory expenseCategory = expensesCategoryRepository.findByHostelIdAndCategoryId(hostelId, categoryId);
        if (expenseCategory == null) {
            return false;
        }

        List<ExpenseSubCategory> liseExpenseSubCategory = expenseCategory
                .getListSubCategories();
        if (liseExpenseSubCategory == null || liseExpenseSubCategory.isEmpty()) {
            return false;
        }

        ExpenseSubCategory expenseSubCategory1 = liseExpenseSubCategory
                .stream()
                .filter(i -> i.getSubCategoryId().equals(subCategoryId))
                .findFirst()
                .orElse(null);
        return expenseSubCategory1 != null;
    }

    public boolean checkCategoryIdValid(String hostelId, Long categoryId) {
        com.smartstay.smartstay.dao.ExpenseCategory expenseCategory = expensesCategoryRepository.findByHostelIdAndCategoryId(hostelId, categoryId);
        return expenseCategory != null;
    }

    public List<com.smartstay.smartstay.dao.ExpenseCategory> findAllByHostelIdAndIsActiveTrue(String hostelId) {
        return expensesCategoryRepository.findAllByHostelIdAndIsActiveTrue(hostelId);
    }

    public List<com.smartstay.smartstay.dao.ExpenseCategory> getCategoriesByHostelIdAndCategoryId(String hostelId, List<Long> expenseCategories) {
        List<com.smartstay.smartstay.dao.ExpenseCategory> listExpenseCategory = expensesCategoryRepository.findByHostelIdAndCategoryIdIn(hostelId, expenseCategories);
        if (listExpenseCategory == null) {
            return new ArrayList<>();
        }
        return listExpenseCategory;
    }
}
