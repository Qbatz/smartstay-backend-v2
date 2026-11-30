package com.smartstay.smartstay.util;

import com.smartstay.smartstay.ennum.ActivitySource;
import com.smartstay.smartstay.ennum.ActivitySourceType;
import com.smartstay.smartstay.ennum.BankAccountTypeV2;

public class ActivityLogUtils {
    public static String getActivityDescription(String activitySource, String operationType) {
        if (activitySource.equalsIgnoreCase(ActivitySource.PROFILE.name())) {
            if (operationType.equalsIgnoreCase(ActivitySourceType.LOGGED_IN.name())) {
                return "Logged in to smartstay";
            }
            else if (operationType.equalsIgnoreCase(ActivitySourceType.CREATE.name())) {
                return "Created Account in smartstay";
            }
            else if (operationType.equalsIgnoreCase(ActivitySourceType.SETUP.name())) {
                return "Setup the login pin";
            }
            else if (operationType.equalsIgnoreCase(ActivitySourceType.ADD_ADMIN.name())) {
                return "Added admin user";
            }
            else if (operationType.equalsIgnoreCase(ActivitySourceType.ADD_USER.name())) {
                return "Added admin user";
            }
            else if (operationType.equalsIgnoreCase(ActivitySourceType.UPDATE.name())) {
                return "Updated Profile information";
            }
            else if (operationType.equalsIgnoreCase(ActivitySourceType.CHANGE_SELF_PASSWORD.name())) {
                return "Changes the password";
            }
            else if (operationType.equalsIgnoreCase(ActivitySourceType.CHANGE_ADMIN_PASSWORD.name())) {
                return "Changes the admin password";
            }
            else if (operationType.equalsIgnoreCase(ActivitySourceType.DELETE_ADMIN_USER.name())) {
                return "Deleted the admin user";
            }
            else if (operationType.equalsIgnoreCase(ActivitySourceType.LOGOUT.name())) {
                return "Logged out from the application";
            }
        }
        if (activitySource.equalsIgnoreCase(ActivitySource.AMENITY.name())) {
            if (operationType.equalsIgnoreCase(ActivitySourceType.CREATE.name())) {
                return "Created amenity";
            }
            else if (operationType.equalsIgnoreCase(ActivitySourceType.ASSIGN.name())) {
                return "Amenity has been assigned";
            }
            else if (operationType.equalsIgnoreCase(ActivitySourceType.UPDATE.name())) {
                return "Amenity has been updated";
            }
            else if (operationType.equalsIgnoreCase(ActivitySourceType.UNASSIGN.name())) {
                return "Amenity has been un-assigned";
            }
            else if (operationType.equalsIgnoreCase(ActivitySourceType.DELETE.name())) {
                return "Amenity has been deleted";
            }
        }
        if (activitySource.equalsIgnoreCase(ActivitySource.SETTLEMENT.name())) {
            if (operationType.equalsIgnoreCase(ActivitySourceType.CREATE.name())) {
                return "Generated final settlement";
            }
            else if (operationType.equalsIgnoreCase(ActivitySourceType.UPDATE.name())) {
                return "Updated final settlement";
            }
        }
        if (activitySource.equalsIgnoreCase(ActivitySource.ASSETS.name())) {
            if (operationType.equalsIgnoreCase(ActivitySourceType.CREATE.name())) {
                return "Added new assets";
            }
            else if (operationType.equalsIgnoreCase(ActivitySourceType.UPDATE.name())) {
                return "Assets has been updated";
            }
        }
        if (activitySource.equalsIgnoreCase(ActivitySource.EXPENSE.name())) {
            return getExpenseOperations(operationType);
        }

        if (activitySource.equalsIgnoreCase(ActivitySource.EXPENSE_CATEGORY.name())) {
            return getExpenseCategoryOperations(operationType);
        }
        if (activitySource.equalsIgnoreCase(ActivitySource.EXPENSE_SUB_CATEGORY.name())) {
            return getExpenseSubCategoryOperations(operationType);
        }
        if (activitySource.equalsIgnoreCase(ActivitySource.BANKING.name())) {
            return getBankingOperations(operationType);
        }
        if (activitySource.equalsIgnoreCase(ActivitySource.BEDS.name())) {
            return getBedsOperations(operationType);
        }

        if (activitySource.equalsIgnoreCase(ActivitySource.BOOKING.name())) {
            return getBookingsOperations(operationType);
        }

        if (activitySource.equalsIgnoreCase(ActivitySource.COMPLAINTS.name())) {
            return getComplaintsOperations(operationType);
        }
        if (activitySource.equalsIgnoreCase(ActivitySource.COMMENTS.name())) {
            return getCommentOperations(operationType);
        }
        if (activitySource.equalsIgnoreCase(ActivitySource.COMPLAINT_TYPE.name())) {
            return getComplaintTypeDescription(operationType);
        }
        if (activitySource.equalsIgnoreCase(ActivitySource.CUSTOMERS.name())) {
            return getCustomerDescription(operationType);
        }
        if (activitySource.equalsIgnoreCase(ActivitySource.ELECTRICITY.name())) {
            return getElectricityOperation(operationType);
        }
        if (activitySource.equalsIgnoreCase(ActivitySource.FLOORS.name())) {
            return getFloorsOperations(operationType);
        }
        if (activitySource.equalsIgnoreCase(ActivitySource.HOSTEL.name())) {
            return getHostelsOperations(operationType);
        }
        if (activitySource.equalsIgnoreCase(ActivitySource.INVOICE.name())) {
            return getInvoiceOperations(operationType);
        }
        if (activitySource.equalsIgnoreCase(ActivitySource.ROLE.name())) {
            return getRolesOperation(operationType);
        }
        if (activitySource.equalsIgnoreCase(ActivitySource.ROOMS.name())) {
            return getRoomsOperation(operationType);
        }
        if (activitySource.equalsIgnoreCase(ActivitySource.SUBSCRIPTION.name())) {
            return getSubscriptionOperations(operationType);
        }
        if (activitySource.equalsIgnoreCase(ActivitySource.TEMPLATES.name())) {
            return getTemplateOperations(operationType);
        }
        if (activitySource.equalsIgnoreCase(ActivitySource.TRANSACTIONS.name())) {
            return getTransactionOperations(operationType, null);
        }
        if (activitySource.equalsIgnoreCase(ActivitySource.PAYMENTS.name())) {
            return getPaymentsOperations(operationType);
        }
        if (activitySource.equalsIgnoreCase(ActivitySource.DRAFTS.name())) {
            return getDraftsOperations(operationType);
        }
        if (activitySource.equalsIgnoreCase(ActivitySource.KYC.name())) {
            return getKycOperations(operationType);
        }
        if (activitySource.equalsIgnoreCase(ActivitySource.RETAINER.name())) {
            return getRetainerOperations(operationType);
        }

        return null;
    }


    public static String getActivityDescriptionWithType(String activitySource, String operationType, String type) {
        if (activitySource.equalsIgnoreCase(ActivitySource.TEMPLATES.name())) {
            return getTemplateOperationsWithType(operationType, type);
        }
        if (activitySource.equalsIgnoreCase(ActivitySource.TRANSACTIONS.name())) {
            return getTransactionsOperationsWithType(operationType, type);
        }
        if (activitySource.equalsIgnoreCase(ActivitySource.BANKING.name())) {
            return getBankingOperationsWithType(operationType, type);
        }
        return null;
    }

    private static String getBankingOperationsWithType(String operationName, String type) {
        if (operationName.equalsIgnoreCase(ActivitySourceType.CREATE.name())) {
            if (type != null) {
                if (type.equalsIgnoreCase(BankAccountTypeV2.CASH.name())) {
                    return "Added a new cash account";
                }
                if (type.equalsIgnoreCase(BankAccountTypeV2.CARD.name())) {
                    return "Added a new credit card account";
                }
            }
            return "Added a new bank account";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.ADD_PAYMENT_METHOD.name())) {
            if (type != null && !type.trim().isEmpty()) {
                return "Linked " + type.trim() + " to the account";
            }
            return "Linked a payment method to the account";
        }
        return getBankingOperations(operationName);
    }

    private static String getExpenseSubCategoryOperations(String operationType) {
        if (operationType.equalsIgnoreCase(ActivitySourceType.CREATE.name())) {
            return "Added expense subcategories";
        }
        else if (operationType.equalsIgnoreCase(ActivitySourceType.UPDATE.name())) {
            return "Updated expense subcategory";
        }
        else if (operationType.equalsIgnoreCase(ActivitySourceType.DELETE.name())) {
            return "Deleted expense subcategory";
        }
        return null;
    }


    private static String getExpenseCategoryOperations(String operationName) {
        if (operationName.equalsIgnoreCase(ActivitySourceType.CREATE.name())) {
            return "Created expense category";
        }
        else if (operationName.equalsIgnoreCase(ActivitySourceType.UPDATE.name())) {
            return "Updated expense category";
        }
        else if (operationName.equalsIgnoreCase(ActivitySourceType.DELETE.name())) {
            return "Deleted expense category";
        }
        return null;
    }

    private static String getBankingOperations(String operationName) {
        if (operationName.equalsIgnoreCase(ActivitySourceType.CREATE.name())) {
            return "Added a new bank account";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.UPDATE.name())) {
            return "Updated bank account";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.ADD_MONEY.name())) {
            return "Deposited money into the account";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.ADD_PAYMENT_METHOD.name())) {
            return "Linked a payment method to the account";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.TRANSFER.name())) {
            return "Transferred money from ";
        }

        return null;
    }

    private static String getBedsOperations(String operationName) {
        if (operationName.equalsIgnoreCase(ActivitySourceType.CREATE.name())) {
            return "Created a new bed";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.UPDATE.name())) {
            return "Updated a bed";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.UPDATE_AMOUNT.name())) {
            return "Updated amount for bed";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.DELETE.name())) {
            return "Deleted a bed";
        }
        return null;
    }

    private static String getBookingsOperations(String operationName) {
        if (operationName.equalsIgnoreCase(ActivitySourceType.CANCEL.name())) {
            return "Cancelled a booking";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.CHECKOUT.name())) {
            return "Checkout a customer ";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.UPDATE_AMOUNT.name())) {
            return "Updated rent amount for";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.JOINING_DATE.name())) {
            return "Updated joining date for";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.ADVANCE_AMOUNT.name())) {
            return "Updated advance amount for";
        }
        return null;
    }

    private static String getComplaintsOperations(String opeationName) {
        if (opeationName.equalsIgnoreCase(ActivitySourceType.CREATE.name())) {
            return "Complain has been raised behalf of";
        }
        return null;
    }

    private static String getCommentOperations(String operationName) {
        if (operationName.equalsIgnoreCase(ActivitySourceType.CREATE.name())) {
            return "Added comments for ";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.UPDATE.name())) {
            return "Complaint has been updated";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.ASSIGN.name())) {
            return "Complaint has been assigned to";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.DELETE.name())) {
            return "Complaint has been deleted by";
        }

        return null;
    }

    private static String getComplaintTypeDescription(String operationName) {
        if (operationName.equalsIgnoreCase(ActivitySourceType.CREATE.name())) {
            return "Created complaint type";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.UPDATE.name())) {
            return "Updated the complaint type";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.DELETE.name())) {
            return "Deleted the complaint type";
        }
        return null;
    }

    private static String getCustomerDescription(String operationName) {
        if (operationName.equalsIgnoreCase(ActivitySourceType.CHECKIN.name())) {
            return "Checked in a customer";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.CREATE.name())) {
            return "Added a walk in customer";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.UPDATE.name())) {
            return "Updated customer information's";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.ASSIGN.name())) {
            return "Assigned a bed for";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.BOOKING.name())) {
            return "Created a booking for";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.NOTICE.name())) {
            return "Moved a customer to notice";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.SETTLEMENT.name())) {
            return "Generated settlement for";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.CHANGED_BED.name())) {
            return "Changed the bed for";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.CANCEL.name())) {
            return "Cancelled the checkout";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.DELETE.name())) {
            return "Deleted user.";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.FILES_UPLOAD.name())) {
            return "Files uploaded";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.FILE_DELETE.name())) {
            return "Deleted a file";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.ADDITIONAL_COTACT.name())) {
            return "Additional contact has been added";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.ADD_JOB.name())) {
            return "Job details has been added";
        }
        return null;
    }

    private static String getElectricityOperation(String operationName) {
        if (operationName.equalsIgnoreCase(ActivitySourceType.CREATE.name())) {
            return "Electricity reading added";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.UPDATE.name())) {
            return "Updated electricity date";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.UPDATE_READING.name())) {
            return "Updated electricity";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.DELETE.name())) {
            return "Deleted electricity entry";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.RESET.name())) {
            return "Eb has been reset successfully";
        }
        return null;
    }

    private static String getExpenseOperations(String operationName) {
        if (operationName.equalsIgnoreCase(ActivitySourceType.CREATE.name())) {
            return "New expense has been added";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.UPDATE.name())) {
            return "Expense has been updated";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.DELETE.name())) {
            return "Expense has been deleted";
        }
        return null;
    }

    private static String getFloorsOperations(String operationName) {
        if (operationName.equalsIgnoreCase(ActivitySourceType.CREATE.name())) {
            return "New Floor has been added";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.UPDATE.name())) {
            return "Floor has updated by";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.DELETE.name())) {
            return "Floor has been deleted";
        }
        return null;
    }

    public static String getHostelsOperations(String operationName) {
        if (operationName.equalsIgnoreCase(ActivitySourceType.CREATE.name())) {
            return "Created a hostel";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.REMOVE_USER.name())) {
            return "Removed user ";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.DELETE.name())) {
            return "Deleted hostel";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.UPDATE_EB_AMOUNT.name())) {
            return "Updated EB amount";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.UPDATE_EB_CONFIG.name())) {
            return "Updated EB configuration";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.UPDATE_BILLING_CONFIG.name())) {
            return "Updated billing rules";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.UPDATE.name())) {
            return "Updated hostel information";
        }

        return null;
    }

    private static String getInvoiceOperations(String operation) {
        if (operation.equalsIgnoreCase(ActivitySourceType.MANUAL_BILL.name())) {
            return "Created a manual invoice";
        }
        if (operation.equalsIgnoreCase(ActivitySourceType.UPDATE.name())) {
            return "Updated invoice";
        }
        if (operation.equalsIgnoreCase(ActivitySourceType.MARK_UNPAID.name())) {
            return "Invoice has been marked to unpaid";
        }
        if (operation.equalsIgnoreCase(ActivitySourceType.DISCOUNT.name())) {
            return "Applied discount for an invoice ";
        }
        if (operation.equalsIgnoreCase(ActivitySourceType.EDIT_DISCOUNT.name())) {
            return "Modified discount for invoice ";
        }
        if (operation.equalsIgnoreCase(ActivitySourceType.DELETE_DISCOUNT.name())) {
            return "Discount has been deleted for invoice ";
        }
        if (operation.equalsIgnoreCase(ActivitySourceType.REDEEMED.name())) {
            return "Booking/advance amount has been redeemed for ";
        }
        if (operation.equalsIgnoreCase(ActivitySourceType.DELETE.name())) {
            return "Invoice has been deleted";
        }
        return null;
    }

    private static String getRolesOperation(String operationName) {
        if (operationName.equalsIgnoreCase(ActivitySourceType.CREATE.name())) {
            return "Created a new Role";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.UPDATE.name())) {
            return "Updated a role";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.DELETE.name())) {
            return "Deleted a role";
        }
        return null;
    }
    private static String getRoomsOperation(String operationName) {
        if (operationName.equalsIgnoreCase(ActivitySourceType.CREATE.name())) {
            return "Created a new Room";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.UPDATE.name())) {
            return "Updated a room";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.DELETE.name())) {
            return "Deleted a room";
        }
        return null;
    }

    private static String getSubscriptionOperations(String operationName) {
        if (operationName.equalsIgnoreCase(ActivitySourceType.CREATE.name())) {
            return "Subscription is extended";
        }
        return null;
    }

    private static String getTemplateOperations(String operationName) {
        if (operationName.equalsIgnoreCase(ActivitySourceType.UPDATE.name())) {
            return "Hostel template has been updated";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.DELETE.name())) {
            return "Hostel template has been updated";
        }
        return null;
    }


    private static String getTemplateOperationsWithType(String operationName, String type) {
        if (operationName.equalsIgnoreCase(ActivitySourceType.DELETE.name())) {
            return type + " has been removed";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.DELETE_OTHER_FIELDS.name())) {
            return type + " has been removed";
        }
        return null;
    }

    private static String getTransactionsOperationsWithType(String operationName, String type) {
        if (operationName.equalsIgnoreCase(ActivitySourceType.DELETE.name())) {
            return type + " has been removed";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.DELETE_OTHER_FIELDS.name())) {
            return type + " has been removed";
        }
        return null;
    }

    private static String getTransactionOperations(String operationName, String type) {
        if (operationName.equalsIgnoreCase(ActivitySourceType.CREATE.name())) {
            return "Received payment for";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.REFUND.name())) {
            return "Refunded payment for";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.DELETE.name())) {
            return "Deleted receipt for invoice" + type;
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.DOWNLOAD.name())) {
            return "Downloaded receipt pdf";
        }
        if (operationName.equalsIgnoreCase(ActivitySourceType.WHATSAPP.name())) {
            return "Share receipts through whatsapp";
        }
        return null;
    }

    private static String getPaymentsOperations(String operationName) {
        if (operationName.equalsIgnoreCase(ActivitySourceType.CREATE_SESSION.name())) {
            return "Payment session has been created for subscription";
        }

        return null;
    }

    private static String getDraftsOperations(String operationName) {
        if (operationName.equalsIgnoreCase(ActivitySourceType.UPDATE.name())) {
            return "Draft information has been updated";
        }
        else if (operationName.equalsIgnoreCase(ActivitySourceType.CREATE.name())) {
            return "Added tenant to drafts";
        }
        return null;
    }

    public static String getKycOperations(String operationName) {
        if (operationName.equalsIgnoreCase(ActivitySourceType.REQUEST.name())) {
            return "KYC completion is requested";
        }
        else if (operationName.equalsIgnoreCase(ActivitySourceType.KYC_RE_REQUEST.name())) {
            return "KYC completion is requested again";
        }
        return null;
    }

    public static String getRetainerOperations(String operations) {
        if (operations.equalsIgnoreCase(ActivitySourceType.CREATE.name())) {
            return "Retainer Invoice has been created";
        }
        if (operations.equalsIgnoreCase(ActivitySourceType.REDEEMED.name())) {
            return "Retainer Invoice has been redeemed";
        }
        return null;
    }
}
