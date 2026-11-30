package com.smartstay.smartstay.util;

import com.smartstay.smartstay.dao.OrderHistory;
import com.smartstay.smartstay.responses.customer.EffectiveMonth;
import org.springframework.security.core.parameters.P;

import java.io.File;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.regex.Pattern;

public class Utils {

    public static final String COUNTRY_CODE = "91";
    public static final String ENVIRONMENT_LOCAL = "LOCAL";
    public static final String ENVIRONMENT_DEV = "DEV";
    public static final String ENVIRONMENT_QA = "QA";
    public static final String ENVIRONMENT_PROD = "PROD";
    public static final String USER_INPUT_DATE_FORMAT = "dd-MM-yyyy";
    public static final String USER_INPUT_DATE_FORMAT_DD_MM = "MM-yyyy";
    public static final String OUTPUT_DATE_FORMAT = "dd/MM/yyyy";
    public static final String OUTPUT_TIME_FORMAT = "hh:mm:ss a";
    public static final String OUTPUT_MONTH_FORMAT = "MMM YYYY";
    public static final String OUTPUT_MONTH_ALONE_FORMAT = "MM";
    public static final String OUTPUT_DATE_ALONE_FORMAT = "dd";
    public static final String OUTPUT_YEAR_FORMAT = "YYYY";
    public static final String OUTPUT_DATE_MONTH_FORMAT = "dd MMM";
    public static final String OUTPUT_DATE_TIME_FORMAT = "dd/MM/yyyy hh:mm:ss a";
    public static final String INPUT_DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";
    public static final String DATE_FORMAT_YY = "yyyy/MM/dd";
    public static final String DATE_FORMAT_ZOHO = "yyyy-MM-dd";
    public static final String ACCESS_RESTRICTED = "Access Restricted";
    public static final String UN_AUTHORIZED = "Unauthorized";
    public static final String INVALID = "Invalid";
    public static final String INVALID_EMAIL = "Invalid Email";
    public static final String INVALID_VENDOR = "Invalid Vendor";
    public static final String INVALID_BANKING = "Invalid Banking";
    public static final String CANNOT_ADD_FOR_DELETED_BANKS = "Cannot add payment methods for deleted banks";
    public static final String INVALID_BANKING_DETAILS = "Bank details not found. Please add bank details first.";
    public static final String INVALID_ASSET = "Invalid Asset";
    public static final String INVALID_TEMPLATE_ID = "Invalid template id";
    public static final String INVALID_TEMPLAYE_TYPE_ID = "Invalid template type id";
    public static final String INVALID_EXPENSE_ID = "Invalid expense id";
    public static final String INVALID_COMMENT_ID = "Invalid comment id";
    public static final String INVALID_AMENITY = "Invalid Amenity";
    public static final String AMENITY_ALREADY_DELETED = "Amenity already deleted";
    public static final String DOCUMENT_ALREADY_DELETED = "Document is already deleted";
    public static final String CANNOT_DELETE_ASSIGNED_AMENITIES = "Amenities that are currently assigned cannot be deleted.";
    public static final String CANNOT_DELETE_ASSIGNED_ASSETS = "Assets that are currently assigned cannot be deleted.";
    public static final String INVALID_FLOOR = "Invalid Floor";
    public static final String INVALID_USER = "Invalid User";
    public static final String INVALID_USER_NAME_PASSWORD = "Invalid username/password";
    public static final String INVALID_OTP = "Invalid Otp";
    public static final String OTP_EXPIRED = "Otp Expired";
    public static final String ASSET_NAME_ALREADY_EXISTS = "Asset name already exists";
    public static final String SERIAL_NUMBER_ALREADY_EXISTS = "Serial number already exists";
    public static final String INVALID_PURCHASE_DATE = "Invalid purchase date";
    public static final String INVALID_DATE_FILTER = "Date filter must be in yyyy-MM-dd format";
    public static final String INVALID_DATE_FILTER_DD_MM_YYYY = "Date filter must be in dd-MM-yyyy format";
    public static final String INVALID_AMOUNT_RANGE = "Minimum amount cannot be greater than maximum amount";
    public static final String PURCHASE_DATE_AFTER_ASSIGNED_DATE = "Purchase date cannot be later than the date the asset was assigned";
    public static final String PASSWORD_RESET_SUCCESS = "Password reset successfully.";
    public static final String PASSWORD_CHANGED_SUCCESS = "Password changed successfully";
    public static final String PASSWORD_MISMATCH = "New password and confirm password is not matching";
    public static final String INCORRECT_PASSWORD = "Incorrect password";
    public static final String TEMPLATE_TYPE_NOT_FOUND = "Template type not found for given templateTypeId!";
    public static final String INVALID_JOINING_DATE = "Invalid Joining Date";
    public static final String ELECTRICITY_CONFIG_NOT_SET_UP = "Electricity configuration is not setup";
    public static final String ALREADY_READING_TAKEN_THIS_DATE = "Already Reading taken for this date";
    public static final String ALREADY_READING_EXIST_THIS_DATE = "Already reading exist for this date";
    public static final String PREVIOUS_CURRENT_READING_NOT_MATCHING = "Previous reading and current readings are not matching";
    public static final String USER_NOT_FOUND = "User not found.";
    public static final String UPDATED = "Updated Successfully";
    public static final String USER_ASSIGNED = "User Assigned Successfully";
    public static final String ASSIGNED = "Asset Assigned Successfully";
    public static final String STATUS_UPDATED = "Status Updated Successfully";
    public static final String CREATED = "Created Successfully";
    public static final String CUSTOMER_CREATED = "Customer created successfully.";
    public static final String INVALID_PAYMENT_DATE = "Invalid paymentDate format. Expected yyyy-MM-dd.";
    public static final String DELETED = "Deleted Successfully";
    public static final String EMAIL_ID_EXISTS = "Email Id already registered";
    public static final String MOBILE_NO_EXISTS = "Mobile number already registered";
    public static final String VENDOR_HAS_EXPENSES = "Vendor cannot be deleted because it has associated expense records.";
    public static final String VENDOR_CATEGORY_IN_USE = "Vendor category cannot be disabled because it is associated with existing expense records.";
    public static final String VENDOR_CATEGORY_ASSIGNED_TO_VENDORS = "Vendor category cannot be disabled because it is assigned to one or more vendors.";
    public static final String VENDOR_EMAIL_EXISTS = "A vendor with this email address already exists.";
    public static final String VENDOR_MOBILE_EXISTS = "A vendor with this mobile number already exists.";
    public static final String BUSINESS_MOBILE_CODE_REQUIRED = "Business mobile code is required";
    public static final String MOBILE_NO_REQUIRED = "Mobile number required";
    public static final String NAME_REQUIRED = "Name required";
    public static final String CITY_REQUIRED = "City required";
    public static final String DATE_REQUIRED = "Date required";
    public static final String INVALID_ROLE = "Invalid role";
    public static final String INVALID_ROOM_ID = "Invalid Room Id";
    public static final String ROLE_NAME_EXISTS = "Role name already exists";
    public static final String ACTIVE_USERS_FOUND = "Active users found";
    public static final String INVALID_CUSTOMER_ID = "Invalid customer id";
    public static final String DRAFT_NOT_FOUND = "No draft found for the given customer";
    public static final String INVALID_HOSTEL_ID = "Invalid hostel id";
    public static final String INVALID_READING_ID = "Invalid Reading Id";
    public static final String INVALID_TRANSACTION_ID = "Invalid transaction id";
    public static final String INVALID_INVOICE_ID = "Invalid invoice id";
    public static final String INVALID_INVOICE_ID_ON_SOURCE_LIST = "Invalid invoice id on source invoice list";
    public static final String APPLIED_AMOUNT_REQUIRED_FOR_REDEEM_LIST = "Applied amount is required for all the invoices";
    public static final String CANNOT_APPLY_TO_CANCELLED_INVOICES = "Cannot apply to cancelled invoices";
    public static final String INVALID_INVOICE_DATE = "Invalid invoice date";
    public static final String CANNOT_DELETE_RENT_AMOUNT = "Cannot delete the rent amount";
    public static final String INVALID_SUBSCRIPTION = "Invalid subscription";
    public static final String INVALID_SUBSCRIPTION_ID = "Invalid subscription id";
    public static final String PAYMENT_SUCCESS = "Payment Success";
    public static final String CUSTOMER_ON_NOTICE = "Customer is already on notice";
    public static final String CUSTOMER_BOOKING_NOT_FOUND = "Booking not found for this customer";
    public static final String CUSTOMER_NOT_FOUND = "Customer not found";
    public static final String RESTRICTED_HOSTEL_ACCESS = "Do not have the access to access this hostel";
    public static final String N0_FLOOR_FOUND_HOSTEL = "No floor found for the specified hostel.";
    public static final String N0_ROOM_FOUND_FLOOR = "No room found for the specified floor.";
    public static final String NO_ROOM_FOUND_HOSTEL = "No room found for specified hostel";
    public static final String N0_BED_FOUND_ROOM = "No bed found for the specified room.";
    public static final String BED_CURRENTLY_UNAVAILABLE = "Bed is unavailable";
    public static final String CUSTOMER_DID_THE_BED_CHANGE = "This customer did the bed change so can't edit.";
    public static final String RECHECK_DATE_SHOULD_BE_GREATER_THAN_JOINING_DATE = "Recheck date should be greater than joining date";
    public static final String BED_UNAVAILABLE_DATE = "Bed is unavailable for selected date";
    public static final String CHECK_IN_FUTURE_DATE_ERROR = "Check in cannot be accept for future dates";
    public static final String OTP_SENT_SUCCESSFULLY = "OTP has been sent successfully.";
    public static final String INVALID_BOOKING_ID = "Invalid booking id";
    public static final String NO_UPCOMING_RENT_REVISION_FOUND = "No upcoming rent revision found";
    public static final String PAYLOADS_REQUIRED = "Payloads required";
    public static final String PARAMS_REQUIRED = "Params required";
    public static final String TRY_AGAIN = "Try Again";
    public static final String SUBSCRIPTION_EXPIRED = "Subscription has expired. Please renew to continue.";
    public static final String INVALID_BED_ID = "Invalid bed id passed";
    public static final String INVALID_DOCUMENT_ID = "Invalid document id";
    public static final String NO_ADDITIONAL_IMAGES_FOUND = "No additional images found";
    public static final String BED_ALREADY_OCCUPIED = "Bed already occupied by another customer";
    public static final String IMAGES_NOT_FOUND = "Image not found";
    public static final String CANNOT_CREATE_CURRENT_MONTH_INVOICE_POSTPAID = "Current month manual bill creation is not allowed for postpaid hostels";
    public static final String NO_COMPLAINTS_FOUND = "No complaints found";
    public static final String COMPLAINT_DATE_FILTER_INVALID = "startDate and endDate must be in dd-MM-yyyy format";
    public static final String COMPLAINT_DATE_RANGE_INVALID = "startDate cannot be after endDate";
    public static final String CANNOT_DELETE_DEFAULT_ROLES = "Cannot delete default roles";
    public static final String CANNOT_EDIT_DEFAULT_ROLES = "Cannot edit default roles";
    public static final String FUTURE_DATES_NOT_ALLOWED = "Future Dates are not allowed";
    public static final String PAST_DATE_TIME_NOT_ALLOWED = "Past date and time are not allowed";
    public static final String ACCOUNT_NO_ALREAY_EXISTS = "Account number already exists";
    public static final String V2_ACCOUNT_TYPE_INVALID = "Account type should be BANK or CASH";
    public static final String V2_BANK_ACCOUNT_TYPE_INVALID = "Bank account type should be Savings or Current";
    public static final String V2_BANK_INVALID_PAYMENT_METHOD = "Invalid payment method";
    public static final String V2_BANK_ACCOUNT_NUMBER_REQUIRED = "Account number is required";
    public static final String V2_BANK_NAME_REQUIRED = "Bank name is required";
    public static final String V2_BANK_DETAILS_REQUIRED = "Holder name, bank name and display name are required for a BANK account";
    public static final String V2_CASH_DETAILS_REQUIRED = "Cash account type is required for a CASH account";
    public static final String V2_CASH_ACCOUNT_TYPE_INVALID = "Cash account type should be Petty Cash or Office Cash";
    public static final String QR_TYPE_INVALID = "Type should be UPI or CARD";
    public static final String QR_NAME_REQUIRED = "Name is required";
    public static final String QR_IMAGE_INVALID = "Image must be a valid image file";
    public static final String QR_TYPE_ALREADY_EXISTS = "This type and name already exists";
    public static final String QR_TYPE_NOT_FOUND = "QR bank type not found";
    public static final String QR_TYPE_DELETED = "Deleted successfully";
    public static final String BANKING_METHOD_PAYMENT_METHOD_INVALID = "Payment method should be UPI, Credit Card, Debit Card or QR Code";
    public static final String BANKING_METHOD_ONLY_FOR_BANK = "Payment methods can only be added to a BANK account";
    public static final String BANKING_METHOD_DISPLAY_NAME_REQUIRED = "Display name is required";
    public static final String BANKING_METHOD_UPI_ID_REQUIRED = "UPI id is required for UPI";
    public static final String BANKING_METHOD_UPI_APP_REQUIRED = "UPI app is required for UPI and QR Code";
    public static final String BANKING_METHOD_CARD_NUMBER_REQUIRED = "Card number is required";
    public static final String BANKING_METHOD_CARD_NUMBER_INVALID = "Card number must be at least 4 digits";
    public static final String BANKING_METHOD_CARD_NETWORK_REQUIRED = "Card network is required for Credit Card and Debit Card";
    public static final String CARD_NO_ALREADY_EXISTS = "Card number already exists";
    public static final String BANKING_METHOD_CARD_HOLDER_REQUIRED = "Card holder name is required for Credit Card and Debit Card";
    public static final String BANKING_METHOD_LINKED_UPI_REQUIRED = "Linked UPI id is required for QR Code";
    public static final String BANKING_METHOD_QR_IMAGE_REQUIRED = "QR image is required for QR Code";
    public static final String BANKING_METHOD_IMAGE_INVALID = "QR image must be a valid image file";
    public static final String BANKING_METHOD_BILLING_CYCLE_INVALID = "Billing cycle must be in DD/MM/YYYY format";
    public static final String BANKING_METHOD_UPI_ID_EXISTS = "This UPI id already exists for this bank";
    public static final String BANKING_METHOD_CARD_NUMBER_EXISTS = "This card number already exists for this bank";
    public static final String ADD_MONEY_AMOUNT_INVALID = "Amount must be greater than 0";
    public static final String ADD_MONEY_ACCOUNT_INACTIVE = "This account is inactive or deleted";
    public static final String ADD_MONEY_PAYMENT_METHOD_REQUIRED = "Payment method id is required for a BANK account";
    public static final String ADD_MONEY_INVALID_PAYMENT_METHOD = "Invalid payment method id";
    public static final String ADD_MONEY_PAYMENT_METHOD_MISMATCH = "Payment method does not belong to the specified bank";
    public static final String ADD_MONEY_TRANSACTION_DATE_INVALID = "Transaction date must be in dd-MM-yyyy format";
    public static final String TRANSFER_INVALID_SOURCE = "Invalid source account";
    public static final String TRANSFER_INVALID_DESTINATION = "Invalid destination account";
    public static final String TRANSFER_BANK_ACCOUNT_NOT_ALLOWED = "A BANK account cannot be used directly; use its payment method instead";
    public static final String TRANSFER_ACCOUNT_INACTIVE = "This account or payment method is inactive";
    public static final String TRANSFER_SAME_ACCOUNT = "Source and destination cannot be the same";
    public static final String TRANSFER_INSUFFICIENT_BALANCE = "Insufficient balance to complete the transfer";
    public static final String CREDIT_CARD_ACCOUNT_INVALID = "Invalid credit card account";
    public static final String SETTLEMENT_DATE_INVALID = "Settlement date must be in dd-MM-yyyy format";
    public static final String SETTLEMENT_DATE_FUTURE_NOT_ALLOWED = "Settlement date cannot be a future date";
    public static final String TRANSACTION_DATE_FILTER_INVALID = "Date filter should be ALL, THIS_MONTH, LAST_3_MONTHS, LAST_6_MONTHS or CUSTOM";
    public static final String TRANSACTION_SOURCE_INVALID = "Invalid source filter";
    public static final String TRANSACTION_CUSTOM_DATES_REQUIRED = "fromDate and toDate are required for a CUSTOM date filter";
    public static final String TRANSACTION_DATE_FORMAT_INVALID = "fromDate and toDate must be in DD/MM/YYYY format";
    public static final String TRANSACTION_DATE_RANGE_INVALID = "fromDate cannot be after toDate";
    public static final String TRANSACTION_TODATE_FUTURE = "toDate cannot be greater than the current date";
    public static final String OVERVIEW_DATE_FILTER_INVALID = "Date filter should be THIS_MONTH, LAST_3_MONTHS or LAST_6_MONTHS";
    public static final String CASH_ACCOUNT_ALREAY_EXISTS = "Cash Account already exists";
    public static final String REQUIRED_TRANSACTION_MODE = "Transaction mode required";
    public static final String INVALID_BANK_ID = "Invalid bank id";
    public static final String INVALID_LINKED_BANK_ID = "Invalid linked bank id";
    public static final String BANK_ID_REQUIRED = "Bank id required";
    public static final String SELECTED_BANK_SHOULD_BE_BANK_TYPE = "Selected Bank should be bank type";
    public static final String EXPENSE_FULL_PAYMENT_INVALID = "For FULL payment status, paidAmount must be equal to totalAmount.";
    public static final String EXPENSE_PARTIAL_PAYMENT_INVALID = "For PARTIAL payment status, paidAmount must be greater than 0 and less than totalAmount.";
    public static final String EXPENSE_PENDING_PAYMENT_INVALID = "For PENDING payment status, paidAmount must be 0 and totalAmount must be greater than 0.";
    public static final String AMOUNT_REQUIRED = "Amount required";
    public static final String INVALID_EXPENSE_ITEM_ID = "Invalid expense item id";
    public static final String INVALID_INVOICE_ITEMS_ID = "Invalid invoice items id";
    public static final String DUPLICATE_EXPENSE_ITEM_ID = "Duplicate expense item id";
    public static final String DUPLICATE_EXPENSE_ID = "Duplicate expense id";
    public static final String EXPENSE_ALREADY_SETTLED = "Expense is already fully settled";
    public static final String PAID_AMOUNT_NEGATIVE = "Paid amount cannot be negative";
    public static final String PAID_AMOUNT_EXCEEDS_ITEM = "Paid amount cannot exceed the expense item total amount";
    public static final String EXPENSE_OVERPAID = "Expense cannot be overpaid";
    public static final String VENDOR_EXPENSE_MISMATCH = "Vendor does not match the expense";
    public static final String MAX_IMAGES_EXCEEDED = "Maximum number of images exceeded";
    public static final String PAYMENT_METHOD_REQUIRED = "Payment method is required";
    public static final String TRANSACTION_ID_REQUIRED = "Transaction id is required for the selected payment method";
    public static final String NO_ACCOUNT_NO_FOUND = "No account number found";
    public static final String NO_FROM_ACCOUNT_NO_FOUND = "No 'from account' found for this hostel.";
    public static final String NO_TO_ACCOUNT_NO_FOUND = "No 'To account' found for this hostel.";
    public static final String INVALID_ACCOUNT_TYPE = "Invalid account type";
    public static final String INVALID_ACCOUNT_TYPE_FROM_ACC = "Invalid account type for From account";
    public static final String INVALID_ACCOUNT_TYPE_FROM_TO = "Invalid account type for To account";
    public static final String INVALID_TRANSACTION_TYPE_FROM_ACC = "This account does’t have Debit access";
    public static final String INVALID_TRANSACTION_TYPE = "This account does’t have Debit and Credit access";
    public static final String BANK_ACCOUNT_HOLDER_NAME_REQUIRED = "Bank account holder is required";
    public static final String INSUFFICIENT_BALANCE = "Insufficient balance";
    public static final String INVALID_TRANSACTION_TYPE_TO_ACC = "This account does’t have Credit access";
    public static final String PLAN_CODE_REQUIRED = "Plan code is required";
    public static final String PLAN_TYPE_REQUIRED = "Plan type is required";
    public static final String FLAT_RATE_REQUIRED = "Flat rate is required";
    public static final String INVALID_PLAN_CODE = "Invalid plan code";
    public static final String CANNOT_MAKE_PAYMENT_FOR_TRIAL_PERIOD = "Cannot make a payment for trial period";
    public static final String ADVANCE_PLAN_SUBSCRIPTION_NOT_AVAILABLE = "Advanced subscription is not available";
    public static final String TEMPLATE_NOT_AVAILABLE = "Template not available for this hostel";
    public static final String BILLING_RULE_NOT_AVAILABLE = "Billing Rule not found";
    public static final String CUSTOMER_ALREADY_CHECKED_IN = "Customer is already checked in";
    public static final String CUSTOMER_ALREADY_CHECKED_OUT = "Customer is already checked out";
    public static final String CUSTOMER_ALREADY_BOOKED = "Customer is already Booked";
    public static final String ELECTICITY_PRICE_REQUIRED = "Electricity Price Required";
    public static final String CUSTOMER_CHECKED_IN_INACTIVE_STATUS = "Cannot changed status to inactive for checked in customers";
    public static final String CUSTOMER_INACTIVE_VACTED_ERROR = "Cannot change status to inactive for vacated customers";
    public static final String CUSTOMER_ALREADY_INACTIVE_ERROR = "Customer is already inactive";
    public static final String CANNOT_INACTIVE_ACTIVE_CUSTOMERS = "Customer is currently active";
    public static final String INVOICE_ALREADY_PRESENT = "Invoice already exists for this dates";
    public static final String CUSTOMER_ALREADY_VACATED = "Customer already vacated";
    public static final String CUSTOMER_NOT_CHECKED_IN_ERROR = "Customer is not checked in";
    public static final String CUSTOMER_NOT_CHECKED_IN_DATE = "Customer is not checked in on this date";
    public static final String INVOICE_NUMBER_ALREADY_REGISTERED = "Invoice number already exists";
    public static final String CUSTOMER_CHECKED_NOT_IN_NOTICE = "Customer is not on notice";
    public static final String CANNOT_ENABLE_HOSTEL_ROOM_READINGS = "Cannot enable hostel based and room based together";
    public static final String CATEGORY_NAME_CATEGORY_ID_ERROR = "Category name or Category id is required";
    public static final String CATEGORY_NAME_ALREADY_REGISTERED = "Category name is already exists";
    public static final String CATEGORY_ALREADY_ADDED = "Already added";
    public static final String CATEGORY_NAME_REQUIRED = "Category name is required";
    public static final String UNIT_ALREADY_ADDED = "Already added";
    public static final String INVALID_UNIT = "Invalid unit";
    public static final String SUB_CATEGORY_NAME_ALREADY_REGISTERED = "Subcategory name is already exists";
    public static final String INSUFFICIENT_FUND_ERROR = "Insufficient funds";
    public static final String INVALID_CATEGORY_ID = "Invalid category id";
    public static final String INVALID_SUB_CATEGORY_ID = "Invalid Subcategory id";
    public static final String EXPENSE_CATEGORY_IN_USE = "Category cannot be deleted because it is associated with existing expenses";
    public static final String EXPENSE_SUB_CATEGORY_IN_USE = "Subcategory cannot be deleted because it is associated with existing expenses";
    public static final String INVALID_COMPLAINT_ID_PASSED = "Invalid complaint id passed";
    public static final String SUB_CATEGORY_NAME_REQUIRED = "Sub category name required";
    public static final String SUB_CATEGORY_ID_REQUIRED = "Sub category id required";
    public static final String ADVANCE_AMOUNT_REQUIRED = "Advance amount required";
    public static final String NO_BOOKING_INFORMATION_FOUND = "No booking information found";
    public static final String NO_BOOKINGS_FOUND = "No bookings found";
    public static final String TRANSFER_AMOUNT_REQUIRED = "Transfer amount is required";
    public static final String YOU_CANNOT_TRANSFER = "You cannot transfer funds to the same UPI account.";
    public static final String FINAL_SETTLEMENT_GENERATED = "Final settlement is already generated";
    public static final String FINAL_SETTLEMENT_NOT_GENERATED = "Final settlement is pending";
    public static final String FINAL_SETTLEMENT_NOT_PAID = "Final Settlement is not fully paid";
    public static final String CHANGE_BED_SAME_BED_ERROR = "Customer is currently staying on the same bed";
    public static final String CANNOT_MAKE_PAYMENT_CANCELLED_INVOICES = "Cannot make the payments for cancelled invoices";
    public static final String CHANGE_BED_SAME_DAY_ERROR = "Cannot change the bed on the same day customer is joined";
    public static final String DISCOUNT_AMOUNT_REQUIRED = "Discount amount is required";
    public static final String DISCOUNT_AMOUNT_VALIDATION = "Discount amount should not be greater than invoice amount";
    public static final String DISCOUNT_ALREADY_APPLIED = "Discount is already applied for this invoice";
    public static final String DISCOUNT_NOT_APPLIED_INVOICE = "Discount not applied for this invoice";
    public static final String INVALID_DISCOUNT_PERCENTAGE = "Invalid discount percentage";
    public static final String CANNOT_APPLY_DISCOUNT_PAID_INVOICES = "Cannot apply discount for paid/partially paid invoices";
    public static final String CANNOT_APPLY_DISCOUNT_REFUNDING = "Cannot apply discount for refundable invoices";
    public static final String CANNOT_APPLY_DISCOUNT_CANCELLED = "Cannot apply discount for cancelled invoices";
    public static final String CANNOT_APPLY_DISCOUNT_ADVANCE = "Cannot apply discount for advance invoices";
    public static final String CUSTOMER_VERIFIED_KYC = "Customer is already verified";
    public static final String KYC_VERIFICATION_ALREADY_REQUESTED = "Kyc verification is already requested";
    public static final String KYC_NOT_REQUESTED_ERROR = "KYC process is not initiated for this tenant";
    public static final String KYC_REQUEST_DISABLED = "Kyc request is disabled";
    public static final String KYC_REQUEST_LIMIT_EXCEEDED = "KYC request limit is exceeded";
    public static final String CANNOT_REQUEST_VACATED_TENANT = "Cannot request for vacated tenant";
    public static final String CANNOT_REQUEST_BOOKING_TENANT = "Cannot request for booked tenants";
    public static final String CANNOT_REQUEST_INACTIVE_TENANT = "Cannot request for inactive tenants";
    public static final String CANNOT_REQUEST_DRAFTED_TENANT = "Cannot request for drafted tenants";
    public static final String CANNOT_REQUEST_CANCELLED_TENANT = "Cannot request for cancelled tenants";
    public static final String CANNOT_CREATE_INVOICE_BOOKIED_CUSTOMER = "Cannot create invoice for booked customers";
    public static final String CANNOT_CREATE_INVOICE_DRAFTED_CUSTOMER = "Cannot create invoice for drafted customers";
    public static final String CANNOT_CREATE_INVOICE_SETTLEMENT_CUSTOMERS = "Cannot create invoice for settlement generated customers";
    public static final String CANNOT_CREATE_INVOICE_VACATED_CUSTOMERS = "Cannot create invoice for vacated customers";
    public static final String CANNOT_CREATE_CANCELLED_BOOKING_CUSTOMERS = "Cannot create invoice for cancelled bookings customers";
    public static final String CANNOT_CREATE_DELETED_CUSTOMERS = "Cannot create invoice for deleted customers";
    public static final String REQUIRED_INVOICE_ITEMS = "Required invoice items";
    public static final String MANUAL_INVOICE_CANNOT_CREATE_BEFORE_CHECKIN = "Invoice date must be after the joining date";
    public static final String CANNOT_CREATE_ADVANCE_RENTAL_TOGETHER = "Cannot create advance and rental invoice together";
    public static final String CANNOT_CREATE_CURRENT_MONTH_POSTPAID_INVOICE = "Cannot create current month rental invoice for postpaid hostels";
    public static final String INVALID_STARTING_DATE = "Invalid starting date";
    public static final String INVALID_DUE_DYS = "Invalid due days";
    public static final String INVALID_NOTICE_DAYS = "Invalid notice days";
    public static final String FULL_NAME_REQUIRES = "Full name is required";
    public static final String ATLEAST_ONE_COLUMN_REQUIRED = "Atleast one column required";
    public static final String INVOICE_ALREADY_PAID = "This invoice is already paid";
    public static final String INVALID_GRACE_PERIOD = "Invalid grace period.";
    public static final String PERMISSION_READ = "READ";
    public static final String PERMISSION_WRITE = "WRITE";
    public static final String PERMISSION_UPDATE = "UPDATE";
    public static final String PERMISSION_DELETE = "DELETE";
    public static final String SMART_STAY_SUPER_ADMIN = "SmartStay - Super Admin";
    public static final String SMART_STAY_ADMIN = "SmartStay - Admin";
    public static final String READ_ONLY = "readOnly";
    public static final String WRITE_ONLY = "writeOnly";
    public static final String IN_PROGRESS = "INPROGRESS";
    public static final String PENDING = "PENDING";
    public static final String RESOLVED = "RESOLVED";
    public static final String NO_RECORDS_FOUND = "No records found";
    public static final String CUSTOMER_NOT_CHECKED_IN = "Customer is not checked in";
    public static final String REFUND_COMPLETED = "Refund already completed";
    public static final String CANNOT_REFUND_CANCELLED_INVOICE = "Cannot refund for cancelled invoices";
    public static final String CANNOT_REFUND_FOR_OLD_INVOICES = "Cannot refund for old invoices";
    public static final String CANNOT_REFUND_FOR_UNPAID_INVOICES = "Cannot refund for unpaid invoices";
    public static final String CANNOT_INITIATE_REFUND = "Cannot initiate refund";
    public static final String REFUND_PROCESSED_SUCCESSFULLY = "Refund processed successfully";
    public static final String CANNOT_REDEEM_RENTAL_INVOICE = "Cannot redeem rental invoices";
    public static final String NO_INVOICE_AVAILABLE_TO_REDEEM = "No invoice available to redeem";
    public static final String INVOICE_NOT_FOUND = "No invoices are available";
    public static final String CANNOT_REDEEM_SETTLEMENT_INVOICE = "Cannot redeem settlement invoices";
    public static final String TARGET_INVOICE_ID_REQUIRED = "Target invoice id is required";
    public static final String CANNOT_CREATE_INVOICE_CHECKOUT_CUSTOMERS = "Cannot create manual invoice for checkout customers";
    public static final String INVALID_TARGET_INVOICE_ID = "Invalid target invoice id";
    public static final String CANNOT_REDEEM_FROM_CANCELLED_INVOICES = "Cannot redeem from cancelled invoices";
    public static final String NO_RETAINER_INVOICE_AVAILABLE = "No retainer invoice available to redeem";
    public static final String INSUFFICIENT_AMOUNT_TO_REDEEM = "Insufficient retainer balance to apply";
    public static final String REDEMPTION_AMOUNT_CANNOT_EXCEED_AVAILABLE_AMOUNT = "Redemption amount cannot exceed balance amount";
    public static final String CANNOT_REDEEM_FROM_UNPAID_INVOICES = "Cannot redeem from unpaid invoices";
    public static final String CANNOT_APPLY_FOR_PAID_INVOICES = "Cannot apply for paid invoices";
    public static final String CANNOT_CHANGE_BED_PAID_INVOICE_EXISTS = "Cannot change bed paid invoice exists";
    public static final String CANNOT_APPLY_TO_EB_HOLDING = "Cannot apply for EB advance";
    public static final String CANNOT_APPLY_TO_ADVANCE_HOLDING = "Cannot apply for advance holding";
    public static final String CANNOT_APPLY_TO_ADVANCE_INVOICE = "Cannot apply for advance invoice";
    public static final String CANNOT_APPLY_TO_BOOKING_INVOICE = "Cannot apply to booking invoice";
    public static final String TARGET_INVOICE_CANNOT_BE_CANCELLED = "Target invoice cannot be cancelled";
    public static final String REDEMPTION_AMOUNT_REQUIRED = "Invoice Redemption amount required";
    public static final String INVALID_REDEMPTION_AMOUNT = "Invalid redemption amount";
    public static final String INVALID_AMOUNT_PASSED = "Invalid amount is passed";
    public static final String RENT_ALREADY_EXIST = "Rent is already exist";
    public static final String SOURCE_INVOICES_REQUIRED_REDEMPTION = "Source invoice id is required";
    public static final String REDEMPTION_AMOUNT_CANNOT_EXCEED_PAYABLE_AMOUNT = "Cannot exceed payable amount";
    public static final String CANNOT_CREATE_INVOICE_SETTLEMET_CREATED_CUSTOMERS = "Settlement is created";
    public static final String OLD_BILLING_CYCLE_SETTLEMENT_GENERATION_NOT_ALLOWED = "Settlement cannot be generated for old months";
    // Date validation messages
    public static final String REQUEST_DATE_MUST_AFTER_JOINING_DATE = "Request date must be after joining date.";
    public static final String CHECKOUT_DATE_MUST_AFTER_REQUEST_DATE = "Checkout date must be after request date.";
    public static final String REQUEST_DATE_MUST_AFTER_BILLING_START_DATE = "Request date must be after current billing cycle start date: ";
    public static final String BED_CHANGE_DATE_MUST_BE_AFTER_JOINING_DATE = "Bed change date must be after the joining date: ";
    public static final String BED_CHANGE_DATE_MUST_BE_AFTER_LAST_BED_CHANGE = "Bed change date must be after the last bed change date: ";
    public static final String DELETE_RENT_INVOICES_AFTER_DATE = "Delete the rent invoices generated after ";
    public static final String CHECKOUT_DATE_MUST_AFTER_JOINING_DATE = "Checkout date must be after joining date.";
    public static final String ATLEAST_ONE_AMENITY_REQUIRED = "Atleast one amenity required";
    public static final String AMENITY_ALREADY_EXIST = "Amenity with the same name already exists in this hostel.";
    public static final String AMENITY_CNNOT_ADD_BOOKED_ERROR = "Amenity cannot be added for booked customers";
    public static final String AMENITY_CANNOT_ADD_SETTLEMENT_GENERATED_CUSTOMERS = "Amenity cannot be added for settlement generated customers";
    public static final String CANNOT_CHANGE_JOINING_DATE_VACATED_CUSTOMERS = "Cannot change joining date for the vacated customers";
    public static final String CANNOT_CHANGE_JOINING_DATE_SETTLEMENT_CUSTOMERS = "Cannot change joining date for the settlement generated customers";
    public static final String CANNOT_CHANGE_JOINING_DATE_CANCELLED_CUSTOMERS = "Cannot change joining date for the cancelled customers";
    public static final String CANNOT_UPDATE_JOINING_DATE_DUE_TO_INVOICES = "Cannot change the joining date. Already invoices are available for this customers";
    public static final String CANNOT_UPDATE_JOB_DETAILS_VACATED_TENANT = "Cannot update job details for vacated tenants";
    public static final String CANNOT_UPDATE_JOB_DETAILS_CANCELLED_TENANT = "Cannot update job details for cancelled tenants";
    public static final String CANNOT_CHANGE_JOINING_DATE_CUSTOMER_NOT_CHECKEDIN = "Cannot change the joining date, seems customer is not checked-In";
    public static final String CANNOT_CHANGE_JOINING_DATE_AFTER_RETAINER_DATE = "Joining Date cannot be later than the Retainer invoice date.";
    public static final String BED_OCCUPIED_ON_DATE = "Cannot change joining date. The bed was occupied by another tenant during the selected period.";
    public static final String RENT_AMOUNT_REQUIRED_TO_UPDATE_RENT = "Rent amount required";
    public static final String CANNOT_CHANGE_RENT_FOR_OLD_DATES = "Cannot change rent for old dates";
    public static final String CANNOT_CHANGE_ADVANCE_VACATED_CUSTOMERS = "Cannot change advance for vacated customers";
    public static final String CANNOT_CHANGE_ADVANCE_PAID_INVOICE = "Cannot change advance for paid advances";
    public static final String CANNOT_CHANGE_ADVANCE_CANCELLED_CUSTOMERS = "Cannot change advance for cancelled customers";
    public static final String CANNOT_CHANGE_ADVANCE_CANCELLED_INVOICE = "Cannot change advance for cancelled invoices";
    public static final String RENT_AMOUNT_REQUIRED = "Rent amount is required";
    public static final String CANNOT_EDIT_PAID_INVOICES = "Cannot edit paid invoices";
    public static final String CANNOT_EDIT_DISCOUNTED_INVOICES = "Cannot edit discounted applied invoices";
    public static final String CANNOT_ADD_ACCOUNT_NO_CASH_ACCOUNT = "Cannot add account no to cash account";
    public static final String COMPLAINT_NOT_FOUND = "Complaint not found";
    public static final String JOINING_DATE_CANNOT_BEFORE_BOOKING = "Check-in cannot be earlier than the booking date";
    public static final String CANNOT_DELETE_ACTIVE_CUSTOMERS = "Cannot delete active customers";
    public static final String INVALID_RECEIPT_ID_PASSED = "Invalid receipt id passed";
    public static final String INVALID_REQUEST = "Invalid request";
    public static final String INVOICE_NOT_FOUND_TRANSACTION = "Invoice is not found for this transaction";
    public static final String NO_TRANSACTIONS_FOUND = "No Transactions found";
    public static final String CANNOT_DELETE_OTHER_MODE_RECEIPTS = "Delete can be possible only for manually generated receipts";
    public static final String NO_BED_FOUND_ERROR = "No bed found";
    public static final String CANNOT_DELETE_OCCUPIED_BEDS = "Cannot delete the occupied beds";
    public static final String DATE_VALIDATION_ERROR_CANCEL_BOOKING = "Cancel date cannot be earlier than the booking date";
    public static final String CANNOT_MODIFY_BILLING_DATE_TENANT_EXIST_ERROR = "Cannot modify the billing rules. Tenant already exists.";
    public static final String CANNOT_MODIFY_BILLING_TYPE = "Cannot modify billing type, Check in tenant exist";
    public static final String CANNOT_DELETE_RECEIPT_SETTLMENT_GENERATED = "Cannot delete receipts for settlement generated customers";
    public static final String CANNOT_DELETE_RECEIPT_RETAINER_INVOICE = "Cannot delete receipts for retainer invoices";
    public static final String CANNOT_DELETE_REFUNDED_BOOKING_RECEIPT = "Cannot delete receipts for refunded booking invoices";
    public static final String CANNOT_DELETE_REDEEMED_RECEIPT = "Cannot delete receipt as the amount has already been redeemed";
    public static final String CANNOT_DELETE_PAID_INVOICES = "Cannot delete paid/partially paid invoices";
    public static final String CANNOT_DELETE_DISCOUNTED_INVOICES = "Cannot delete discounted invoices. Remove the discount and try again";
    public static final String CANNOT_DELETE_ADJUSTED_INVOICES = "Cannot delete invoices adjusted with other invoices";
    public static final String EDIT_ALLOWED_ONLY_RECURRING_INVOICE = "Edit is allowed only for recurring invoice";
    public static final String CANNOT_MARK_UNPAID_OTHERTHAN_MANUAL = "Only manual invoices are allowed to mark unpaid";
    public static final String CANNOT_MARK_UNPAID_DISCOUNT_APPLIED = "Cannot mark as unpaid for discounted invoices";
    public static final String REEIPTS_EXISTS_CANNOT_MARK_UNPAID = "Cannot mark unpaid, Please delete the receipts";
    public static final String EB_ENTRY_NOT_FOUND = "EB entry not found";
    public static final String EB_ENTRY_CANNOT_CHANGE_INVOICE_GENERATED = "Cannot modify invoice generated readings";
    public static final String EB_ENTRY_CANNOT_DELETE_INVOICE_GENERATED = "Cannot delete invoice generated readings";
    public static final String DELETE_AVAILABLE_ONLY_FOR_LAST_ENTRY = "Delete is available only for latest entries";
    public static final String PIN_REQUIRED = "Pin is required";
    public static final String PLATFORM_REQUIRED = "Platform is required";
    public static final String INVALID_PLATFORM = "Invalid platform. Allowed values are android or ios";
    public static final String IOS_SUBSCRIPTION_ONLY = "This action is allowed only from the iOS app";
    public static final String IOS_SUBSCRIPTION_NOT_ALLOWED = "iOS subscription renewal is not enabled for this account";
    public static final String IOS_SUBSCRIPTION_ALLOWED = "iOS subscription renewal allowed";
    public static final String IOS_RENEWAL_NOT_SUCCESSFUL = "Subscriptions were not updated because the renewal status is not success";
    public static final String IOS_NO_HOSTELS_TO_SUBSCRIBE = "No eligible hostels found for this account";
    public static final String IOS_INVALID_RENEWAL_DATES = "transactionDate and renewalDate are required in yyyy-MM-dd, dd-MM-yyyy or epoch milliseconds, and renewalDate cannot be before transactionDate";
    public static final String IOS_HOSTELS_SUBSCRIBED = "Subscription renewed for all hostels of this account";
    public static final String OTP_SENT_TO_REGISTERED_MOBILE = "OTP Has been sent to the registered mobile";
    public static final String PIN_RESET_SUCCESS = "PIN Successfully changed. Please login again.";
    public static final String PIN_ALREADY_SETUP = "Pin is added for this account";
    public static final String INVALID_PIN = "Invalid Pin";
    public static final String TOKEN_REQUIRED = "FCM token is required";
    public static final String REFUNDING_DATE_OLDER_THAN_INVOICE = "Refund date cannot be before the invoice date";
    public static final String SETTLEMENT_INFORMATION_NOT_AVAILABLE = "Settlement information is not available";
    public static final String CANNOT_GENERATE_FINAL_SETTLEMENT_PREVIOUS_HISTORY_EXISTS = "The final settlement can only be generated after the joining date or a bed switch.";
    public static final String CANNOT_GENERATE_FINAL_SETTLEMENT_INVALID_NOTICE_DATE = "The final settlement date must be after the notice date.";
    public static final String FILES_ARE_REQUIRED_TO_UPLOAD = "Files cannot be empty";
    public static final String EXPENSE_COUNT_REQUIRED = "Expense count is required";
    public static final String INVALID_COUNT = "Invalid expense count";
    public static final String EXPENSE_ALREADY_DELETED = "Expense is already deleted";
    public static final String SHARING_TYPE_SINGLE = "Single sharing";
    public static final String SHARING_TYPE_TWO = "Two sharing";
    public static final String SHARING_TYPE_THREE = "Three sharing";
    public static final String DEMO_REQUESTED_SUCCESSFULLY = "Demo requested successfully";
    public static final String RELATION_NAME_REQUIRED = "Relation name required";
    public static final String RELATION_NAME_OR_ID_REQUIRED = "Relation name or id is required";
    public static final String INVALID_RELATION_ID = "Invalid relation id";
    public static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    private static final String ALPHABETS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String ALPHANUMERIC = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final Random RANDOM = new Random();
    /**
     * Defining module Id's here
     * <p>
     * while doing so correct on smartstayApplication.java file aswell.
     * <p>
     * This always linked to the db
     */

    public static int MODULE_ID_DASHBOARD = 1;
    public static int MODULE_ID_ANNOUNCEMENT = 2;
    public static int MODULE_ID_UPDATES = 3;
    public static int MODULE_ID_PAYING_GUEST = 4;
    public static int MODULE_ID_CUSTOMERS = 5;
    public static int MODULE_ID_BOOKING = 6;
    public static int MODULE_ID_CHECKOUT = 7;
    public static int MODULE_ID_WALK_IN = 8;
    public static int MODULE_ID_ASSETS = 9;
    public static int MODULE_ID_VENDOR = 10;
    public static int MODULE_ID_BILLS = 11;
    public static int MODULE_ID_RECURRING_BILLS = 12;
    public static int MODULE_ID_COMPLAINTS = 13;
    public static int MODULE_ID_ELECTRIC_CITY = 14;
    public static int MODULE_ID_EXPENSE = 15;
    public static int MODULE_ID_REPORTS = 16;
    public static int MODULE_ID_BANKING = 17;
    public static int MODULE_ID_PROFILE = 18;
    public static int MODULE_ID_AMENITIES = 19;
    public static int MODULE_ID_RECEIPT = 20;
    public static int MODULE_ID_INVOICE = 21;
    public static int MODULE_ID_USER = 22;
    public static int MODULE_ID_ROLES = 23;
    public static int MODULE_ID_AGREEMENT = 24;
    public static int MODULE_ID_SUBSCRIPTION = 25;

    public static int generateOtp() {
        return (int) (Math.random() * 900000) + 100000;
    }

    public static boolean verifyEmail(String email) {
        return EMAIL_PATTERN.matcher(email).matches();
    }

    public static Date stringToDate(String date, String inputFormat) {
        try {
            return new SimpleDateFormat(inputFormat).parse(date);
        } catch (ParseException e) {
            throw new RuntimeException("Invalid date format");
        }
    }

    // this accepts only dd-MM-yyyy format
    public static String stringToDateFormat(String inputDate) {
        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat("dd-MM-yyyy");
            SimpleDateFormat outputFormat = new SimpleDateFormat("yyyy-MM-dd");
            Date date = inputFormat.parse(inputDate);
            return outputFormat.format(date);
        } catch (ParseException e) {
            throw new RuntimeException("Invalid date format. Expected format is dd-MM-yyyy.");
        }
    }

    public static Double roundOffDecimal(double origionalNumber) {
        DecimalFormat df = new DecimalFormat("#.##");
        return Double.parseDouble(df.format(origionalNumber));
    }

    public static Date convertStringToDate(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) return null;

        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            sdf.setLenient(false);
            return sdf.parse(dateStr);
        } catch (ParseException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static Date convertDmyStringToDate(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) return null;

        try {
            SimpleDateFormat sdf = new SimpleDateFormat(USER_INPUT_DATE_FORMAT);
            sdf.setLenient(false);
            return sdf.parse(dateStr.trim());
        } catch (ParseException e) {
            return null;
        }
    }

    public static String dateToString(Date date) {
        if (date == null) {
            return "";
        }
        return new SimpleDateFormat(OUTPUT_DATE_FORMAT).format(date);
    }

    public static String dateToTableFormat(Date date) {
        if (date == null) {
            return null;
        }
        return new SimpleDateFormat(INPUT_DATE_TIME_FORMAT).format(date);
    }

    public static Date stringToDateTime(String date) {
        if (date == null) {
            return null;
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(INPUT_DATE_TIME_FORMAT);
        LocalDateTime localDateTime = LocalDateTime.parse(date, formatter);

        return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    public static String dateToDateTime(Date date) {
        if (date == null) {
            return "";
        }
        return new SimpleDateFormat(OUTPUT_DATE_TIME_FORMAT).format(date);
    }

    public static String dateToDateMonth(Date date) {
        if (date == null) {
            return "";
        }
        return new SimpleDateFormat(OUTPUT_DATE_MONTH_FORMAT).format(date);
    }

    public static String dateToMonth(Date date) {
        if (date == null) {
            return "";
        }
        return new SimpleDateFormat(OUTPUT_MONTH_FORMAT).format(date);
    }

    public static Integer dateToMonthAlone(Date date) {
        if (date == null) {
            return null;
        }
        String month = new SimpleDateFormat(OUTPUT_MONTH_ALONE_FORMAT).format(date);
        return Integer.parseInt(month);
    }

    public static Integer dateToDate(Date date) {
        if (date == null) {
            return null;
        }
        String d = new SimpleDateFormat(OUTPUT_DATE_ALONE_FORMAT).format(date);
        return Integer.parseInt(d);
    }

    public static Date getStartOfCurrentWeek() {
        LocalDateTime localDateTime = LocalDate.now()
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY))
                .atStartOfDay();
        return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    public static Integer dateToYear(Date date) {
        if (date == null) {
            return null;
        }
        String year = new SimpleDateFormat(OUTPUT_YEAR_FORMAT).format(date);
        return Integer.parseInt(year);
    }

    public static String dateToTime(Date date) {
        if (date == null) {
            return "";
        }
        return new SimpleDateFormat(OUTPUT_TIME_FORMAT).format(date);
    }

    public static boolean compareWithTodayDate(Date date2) {
        String dateString = new SimpleDateFormat(OUTPUT_DATE_FORMAT).format(new Date());
        Date today;
        try {
            today = new SimpleDateFormat(OUTPUT_DATE_FORMAT).parse(dateString);
        } catch (ParseException e) {
            throw new RuntimeException("Invalid date");
        }

        return today.before(date2) || today.compareTo(date2) <= 0;
    }

    public static final String getDayFromDate(Date date) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd");
        return dateFormat.format(date);
    }

    public static String generateRandomUUID() {
        UUID uuid = UUID.randomUUID();
        return uuid.toString();
    }

    public static int calculateRemainingDays(Date nextBillingAt) {
        if (nextBillingAt == null) return 0;

        LocalDate billingDate = nextBillingAt.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

        long remainingDays = ChronoUnit.DAYS.between(LocalDate.now(), billingDate);
        return (int) Math.max(0, remainingDays);

    }

    public static int compareWithTwoDates(Date date1, Date date2) {
        LocalDate localDate1 = date1.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate localDate2 = date2.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

        return localDate1.compareTo(localDate2);
    }

    public static boolean checkNullOrEmpty(Object data) {
        if (data == null) {
            return false;
        }
        if (data instanceof String) {
            if (((String) data).equalsIgnoreCase("")) {
                return false;
            }
        }
        if (data instanceof Integer) {
            if ((Integer) data == 0) {
                return false;
            }
        }

        if (data instanceof Long) {
            return (Long) data != 0;
        }
        return true;
    }

    public static long findNumberOfDays(Date date1, Date date2) {
        LocalDate start = date1.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate end = date2.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

        return ChronoUnit.DAYS.between(start, end) + 1;
    }

    public static long findNoOfDaysLeftInCurrentMonth(Date date) {
        LocalDate localDate = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate lastDayOfMonth = localDate.withDayOfMonth(localDate.lengthOfMonth());
        return ChronoUnit.DAYS.between(localDate, lastDayOfMonth) + 1;
    }

    public static long findNoOfDaysInCurrentMonth(Date date) {
        LocalDate localDate = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

        return localDate.lengthOfMonth();
    }

    public static Date addDaysToDate(Date date, int noOfDays) {
        return Date.from(date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate().plusDays(noOfDays).atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    public static boolean isNotBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }

    public static final int findDateFromDate(Date date) {
        if (date != null) {
            Calendar cal = Calendar.getInstance();
            cal.setTime(date);

            return cal.get(Calendar.DAY_OF_MONTH);
        }
        return 0;
    }

    public static final Date findLastDate(Integer cycleStartDay, Date date) {
        LocalDate today = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate startDate = LocalDate.of(today.getYear(), today.getMonth(), cycleStartDay);

        LocalDate cycleEnd;
        if (cycleStartDay == 1) {
            YearMonth ym = YearMonth.from(startDate);
            cycleEnd = ym.atEndOfMonth();
        } else {
            LocalDate nextMonth = startDate.plusMonths(1);
            int endDay = cycleStartDay - 1;

            int lastDayOfNextMonth = YearMonth.from(nextMonth).lengthOfMonth();
            if (endDay > lastDayOfNextMonth) {
                endDay = lastDayOfNextMonth;
            }

            cycleEnd = nextMonth.withDayOfMonth(endDay);
        }

        return Date.from(cycleEnd.atStartOfDay(ZoneId.systemDefault()).toInstant());

    }

    public static int generateExpenseNumber() {
        Random random = new Random();
        int number = 10000000 + random.nextInt(90000000);

        return number;
    }

    public static String formMessageWithDate(Date date, String message) {
        return message + " " + dateToString(date);
    }

    public static String generateReference() {
        StringBuilder ref = new StringBuilder();

        // 4 letters
        for (int i = 0; i < 4; i++) {
            ref.append(ALPHABETS.charAt(RANDOM.nextInt(ALPHABETS.length())));
        }
        ref.append("-");

        // 4 digits
        for (int i = 0; i < 4; i++) {
            ref.append(RANDOM.nextInt(10));
        }
        ref.append("-");

        // 4 alphanumeric
        for (int i = 0; i < 4; i++) {
            ref.append(ALPHANUMERIC.charAt(RANDOM.nextInt(ALPHANUMERIC.length())));
        }

        return ref.toString();
    }

    public static String generatePlanCode() {
        StringBuilder ref = new StringBuilder();

        // 4 letters
        for (int i = 0; i < 2; i++) {
            ref.append(ALPHABETS.charAt(RANDOM.nextInt(ALPHABETS.length())));
        }

        // 4 digits
        for (int i = 0; i < 2; i++) {
            ref.append(RANDOM.nextInt(10));
        }
        ref.append("-");

        // 4 alphanumeric
        for (int i = 0; i < 3; i++) {
            ref.append(ALPHANUMERIC.charAt(RANDOM.nextInt(ALPHANUMERIC.length())));
        }

        return ref.toString();
    }

    public static Double roundOfMax(double number) {
        return Math.ceil(number);
    }

    public static Double roundOfDouble(double number) {
        return (double) Math.round(number);
    }

    public static Double roundOffWithTwoDigit(double number) {
        return Math.round(number * 100.0) / 100.0;
    }

    public static Date convertToTimeStamp(Date date) {
        LocalDate localDate = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalTime currentTime = LocalTime.now();

        LocalDateTime dateTime = LocalDateTime.of(localDate, LocalTime.now(ZoneId.systemDefault()));

        // Combine both
        // LocalDateTime dateTime = LocalDateTime.of(localDate, currentTime);
        return Date.from(dateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    public static String formPrefixSuffix(String invoiceNumber) {
        StringBuilder prefixSuffix = new StringBuilder();
        String[] invoicePrefixSuffix = invoiceNumber.split("-");
        if (invoicePrefixSuffix.length > 0) {
            prefixSuffix.append(invoicePrefixSuffix[0]);
            if (invoicePrefixSuffix.length > 1) {
                if (invoicePrefixSuffix.length > 2) {
                    for (int i = 0; i < invoicePrefixSuffix.length - 2; i++) {
                        prefixSuffix.append("-");
                        prefixSuffix.append(invoicePrefixSuffix[i]);
                    }
                }
                prefixSuffix.append("-");
                int lastNumber = Integer.parseInt(invoicePrefixSuffix[invoicePrefixSuffix.length - 1]) + 1;
                if (lastNumber < 10) {
                    prefixSuffix.append("00");
                    prefixSuffix.append(lastNumber);
                } else if (lastNumber < 100) {
                    prefixSuffix.append("0");
                    prefixSuffix.append(lastNumber);
                } else {
                    prefixSuffix.append(lastNumber);
                }
            }
        }

        return prefixSuffix.toString();
    }

    public static Date formDateFromDay(int day, Date currentDate) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(currentDate);
        calendar.set(Calendar.DAY_OF_MONTH, day);

        return calendar.getTime();
    }

    public static String capitalize(String value) {
        if (value == null || value.isEmpty()) return value;
        String[] words = value.split("[\\s_]+");
        StringBuilder sb = new StringBuilder();
        for (String word : words) {
            if (!word.isEmpty()) {
                sb.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1).toLowerCase());
                sb.append(" ");
            }
        }
        return sb.toString().trim();
    }

    public static String getInitials(String firstName, String lastName) {
        if (firstName == null || firstName.isEmpty()) {
            if (lastName != null && lastName.length() >= 2) {
                return lastName.substring(0, 2).toUpperCase();
            }
            return lastName != null ? lastName.toUpperCase() : "";
        }

        if (lastName == null || lastName.isEmpty()) {
            if (firstName.length() >= 2) {
                return firstName.substring(0, 2).toUpperCase();
            }
            return firstName.toUpperCase();
        }

        return (String.valueOf(firstName.charAt(0)) + lastName.charAt(0)).toUpperCase();
    }

    public static String fullName(String firstName, String lastName) {
        String fName = firstName != null ? firstName.trim() : "";
        String lName = lastName != null ? lastName.trim() : "";

        return (fName + " " + lName).trim();
    }

    public static int findLastDate(Date date) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));

        return cal.get(Calendar.DAY_OF_MONTH);
    }

    public static List<EffectiveMonth> getEffectiveBillingMonths(Date currentDate, Date joiningDate, int billingStartDay) {
        Date baseDate = currentDate;
        if (joiningDate != null && joiningDate.after(currentDate)) {
            baseDate = joiningDate;
        }

        Calendar cal = Calendar.getInstance();
        cal.setTime(baseDate);

        int currentDay = cal.get(Calendar.DAY_OF_MONTH);

        if (currentDay >= billingStartDay) {
            cal.add(Calendar.MONTH, 1);
        }

        List<EffectiveMonth> effectiveMonths = new ArrayList<>();
        SimpleDateFormat typeFormat = new SimpleDateFormat("MM-yyyy");
        SimpleDateFormat nameFormat = new SimpleDateFormat("MMMM");

        for (int i = 0; i < 3; i++) {
            String type = typeFormat.format(cal.getTime());
            String name = nameFormat.format(cal.getTime());
            effectiveMonths.add(new EffectiveMonth(type, name));
            cal.add(Calendar.MONTH, 1);
        }

        return effectiveMonths;
    }

    public static boolean isCurrentMonth(Date date) {
        if (date == null) {
            return false;
        }
        LocalDate localDate = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate now = LocalDate.now();
        return localDate.getYear() == now.getYear() && localDate.getMonth() == now.getMonth();
    }

    public static int compareNumericIds(String first, String second) {
        if (first == null && second == null) {
            return 0;
        }
        if (first == null) {
            return -1;
        }
        if (second == null) {
            return 1;
        }
        try {
            return Integer.compare(Integer.parseInt(first.trim()), Integer.parseInt(second.trim()));
        } catch (NumberFormatException ex) {
            return compareAlphanumeric(first, second);
        }
    }

    public static int compareAlphanumeric(String first, String second) {
        if (first == null && second == null) {
            return 0;
        }
        if (first == null) {
            return -1;
        }
        if (second == null) {
            return 1;
        }

        int firstIndex = 0;
        int secondIndex = 0;
        while (firstIndex < first.length() && secondIndex < second.length()) {
            char firstChar = first.charAt(firstIndex);
            char secondChar = second.charAt(secondIndex);

            if (Character.isDigit(firstChar) && Character.isDigit(secondChar)) {
                int firstNumberStart = firstIndex;
                int secondNumberStart = secondIndex;
                while (firstIndex < first.length() && Character.isDigit(first.charAt(firstIndex))) {
                    firstIndex++;
                }
                while (secondIndex < second.length() && Character.isDigit(second.charAt(secondIndex))) {
                    secondIndex++;
                }
                String firstNumber = first.substring(firstNumberStart, firstIndex);
                String secondNumber = second.substring(secondNumberStart, secondIndex);
                int numberCompare = compareNumericToken(firstNumber, secondNumber);
                if (numberCompare != 0) {
                    return numberCompare;
                }
                continue;
            }

            if (Character.toLowerCase(firstChar) != Character.toLowerCase(secondChar)) {
                return Character.compare(Character.toLowerCase(firstChar), Character.toLowerCase(secondChar));
            }
            firstIndex++;
            secondIndex++;
        }
        return Integer.compare(first.length(), second.length());
    }

    private static int compareNumericToken(String first, String second) {
        try {
            return Long.compare(Long.parseLong(first), Long.parseLong(second));
        } catch (NumberFormatException ex) {
            return first.compareTo(second);
        }
    }

    public static String resolvePaymentMethod(OrderHistory oh) {
        if (oh.getPaymentType() == null) return "N/A";
        if ("UPI".equalsIgnoreCase(oh.getPaymentType())) {
            return oh.getUpiId() != null ? "UPI - " + oh.getUpiId() : "UPI";
        }
        if ("CARD".equalsIgnoreCase(oh.getPaymentType())) {
            StringBuilder card = new StringBuilder();
            if (oh.getCardBrand() != null) card.append(oh.getCardBrand()).append(" ");
            if (oh.getCardType() != null) card.append(oh.getCardType()).append(" ");
            if (oh.getCardNo() != null) card.append("****").append(oh.getCardNo());
            String label = card.toString().trim();
            return label.isEmpty() ? "Card" : label;
        }
        return oh.getPaymentType();
    }

    public static Date getStartOfDay(Date date) {

        if (date == null) {
            return null;
        }

        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);

        return cal.getTime();
    }

    public static Date getLastMonthDateByNoOfMonths(Date date, int noOfMonths) {

        if (date == null) {
            return null;
        }

        Calendar cal = Calendar.getInstance();
        cal.setTime(date);

        int currentDay = cal.get(Calendar.DAY_OF_MONTH);

        cal.add(Calendar.MONTH, -noOfMonths);

        int lastDayOfPrevMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH);

        cal.set(Calendar.DAY_OF_MONTH, Math.min(currentDay, lastDayOfPrevMonth));

        return cal.getTime();
    }
}

