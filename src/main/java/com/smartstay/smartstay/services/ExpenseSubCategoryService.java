package com.smartstay.smartstay.services;

import com.smartstay.smartstay.config.Authentication;
import com.smartstay.smartstay.dao.ExpenseSubCategory;
import com.smartstay.smartstay.dao.Users;
import com.smartstay.smartstay.ennum.ActivitySource;
import com.smartstay.smartstay.ennum.ActivitySourceType;
import com.smartstay.smartstay.payloads.expense.UpdateSubCategory;
import com.smartstay.smartstay.repositories.ExpenseSubCategoryRepository;
import com.smartstay.smartstay.util.Utils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ExpenseSubCategoryService {

    @Autowired
    private ExpenseSubCategoryRepository expenseSubCategoryRepository;
    @Autowired
    private Authentication authentication;
    @Autowired
    private UsersService usersService;
    @Autowired
    @Lazy
    private ExpenseService expenseService;
    @Autowired
    private SubscriptionService subscriptionService;
    @Autowired
    private UserHostelService userHostelService;
    @Autowired
    private RolesService rolesService;

    public boolean checkSubCategoryExist(String hostelId, String subcategoryName) {
        return expenseSubCategoryRepository.existsBySubCategoryNameIgnoreCaseAndHostelId(subcategoryName, hostelId);
    }

    public boolean checkSubCategoryExist(String hostelId, Long categoryId, String subcategoryName) {
        return expenseSubCategoryRepository.existsBySubCategoryNameIgnoreCaseAndHostelIdAndExpenseCategoryCategoryId(subcategoryName, hostelId, categoryId);
    }

    public ResponseEntity<?> updateSubCategry(String hostelId, String subCategoryId, UpdateSubCategory subCategory) {
        Long subCatId = 0L;
        try {
            subCatId = Long.valueOf(subCategoryId);
        }
        catch (Exception e) {
            return new ResponseEntity<>(Utils.INVALID_REQUEST, HttpStatus.BAD_REQUEST);
        }

        ExpenseSubCategory expSub = expenseSubCategoryRepository.getReferenceById(subCatId);

        if (expSub == null) {
            return new ResponseEntity<>(Utils.INVALID_SUB_CATEGORY_ID, HttpStatus.BAD_REQUEST);
        }
        if (!hostelId.equalsIgnoreCase(expSub.getHostelId())) {
            return new ResponseEntity<>(Utils.INVALID_REQUEST, HttpStatus.BAD_REQUEST);
        }


        if (subCategory.newSubCategoryName() == null) {
            return new ResponseEntity<>(Utils.PAYLOADS_REQUIRED, HttpStatus.BAD_REQUEST);
        }

        List<ExpenseSubCategory> listExpSubCate = expenseSubCategoryRepository.findBySUbCatNameAndId(hostelId, subCategory.newSubCategoryName(), subCatId, expSub.getExpenseCategory().getCategoryId());
        if (listExpSubCate != null && !listExpSubCate.isEmpty()) {
            return new ResponseEntity<>(Utils.SUB_CATEGORY_NAME_ALREADY_REGISTERED, HttpStatus.BAD_REQUEST);
        }

        expSub.setSubCategoryName(subCategory.newSubCategoryName());
        expenseSubCategoryRepository.save(expSub);

        Users users = usersService.findUserByUserId(authentication.getName());


        usersService.addUserLog(hostelId, String.valueOf(expSub.getSubCategoryId()), ActivitySource.EXPENSE_SUB_CATEGORY, ActivitySourceType.UPDATE, users);

        return new ResponseEntity<>(Utils.UPDATED, HttpStatus.OK);

    }

    public ResponseEntity<?> deleteExpenseSubCategory(String hostelId, String subCategoryId) {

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

        Long subCatId;
        try {
            subCatId = Long.valueOf(subCategoryId);
        }
        catch (Exception e) {
            return new ResponseEntity<>(Utils.INVALID_REQUEST, HttpStatus.BAD_REQUEST);
        }

        ExpenseSubCategory expenseSubCategory = expenseSubCategoryRepository
                .findById(subCatId)
                .orElse(null);
        if (expenseSubCategory == null) {
            return new ResponseEntity<>(Utils.INVALID_SUB_CATEGORY_ID, HttpStatus.BAD_REQUEST);
        }

        if (!hostelId.equalsIgnoreCase(expenseSubCategory.getHostelId())) {
            return new ResponseEntity<>(Utils.INVALID_REQUEST, HttpStatus.BAD_REQUEST);
        }

        if (expenseService.existsByHostelIdAndSubCategoryId(hostelId, subCatId)) {
            return new ResponseEntity<>(Utils.EXPENSE_SUB_CATEGORY_IN_USE, HttpStatus.BAD_REQUEST);
        }

        expenseSubCategoryRepository.delete(expenseSubCategory);

        usersService.addUserLog(hostelId, String.valueOf(subCatId), ActivitySource.EXPENSE_SUB_CATEGORY,
                ActivitySourceType.DELETE, loggedInUser);

        return new ResponseEntity<>(Utils.DELETED, HttpStatus.OK);
    }
}
