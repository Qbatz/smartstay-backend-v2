package com.smartstay.smartstay.services;

import com.smartstay.smartstay.Wrappers.booking.AdvanceInvoicesMapper;
import com.smartstay.smartstay.Wrappers.booking.BookingsTableMapper;
import com.smartstay.smartstay.Wrappers.booking.InitializeRedemptionMapper;
import com.smartstay.smartstay.Wrappers.invoices.*;
import com.smartstay.smartstay.Wrappers.settlement.CurrentMonthEbInfo;
import com.smartstay.smartstay.Wrappers.settlement.CurrentRentBreakUp;
import com.smartstay.smartstay.Wrappers.settlement.CurrentRentInfo;
import com.smartstay.smartstay.Wrappers.transactions.TransactionsListMapper;
import com.smartstay.smartstay.config.Authentication;
import com.smartstay.smartstay.config.RestTemplateLoggingInterceptor;
import com.smartstay.smartstay.dao.InvoiceDiscounts;
import com.smartstay.smartstay.dao.InvoiceItems;
import com.smartstay.smartstay.dao.InvoiceRedemption;
import com.smartstay.smartstay.dao.*;
import com.smartstay.smartstay.dto.beds.BedDetails;
import com.smartstay.smartstay.dto.bills.BillTemplates;
import com.smartstay.smartstay.dto.bills.PaymentSummary;
import com.smartstay.smartstay.dto.customer.*;
import com.smartstay.smartstay.dto.hostel.BillingDates;
import com.smartstay.smartstay.dto.invoiceNotes.InvoiceNotes;
import com.smartstay.smartstay.dto.invoices.*;
import com.smartstay.smartstay.dto.pagination.PaginationSummary;
import com.smartstay.smartstay.dto.reports.ReportsDto;
import com.smartstay.smartstay.dto.retainer.RetainerSummary;
import com.smartstay.smartstay.dto.settlement.*;
import com.smartstay.smartstay.dto.settlement.RetainerItems;
import com.smartstay.smartstay.ennum.PaymentStatus;
import com.smartstay.smartstay.ennum.*;
import com.smartstay.smartstay.events.RecurringEvents;
import com.smartstay.smartstay.filterOptions.bookings.BookingsFilterOptions;
import com.smartstay.smartstay.filterOptions.invoice.CreatedBy;
import com.smartstay.smartstay.filterOptions.invoice.InvoiceFilterOptions;
import com.smartstay.smartstay.payloads.customer.NonRefundable;
import com.smartstay.smartstay.payloads.invoice.*;
import com.smartstay.smartstay.payloads.invoiceDrafts.AddDraftItems;
import com.smartstay.smartstay.payloads.invoiceDrafts.UpdateDraft;
import com.smartstay.smartstay.repositories.BillingRuleRepository;
import com.smartstay.smartstay.repositories.InvoicesV1Repository;
import com.smartstay.smartstay.responses.InvoiceRedemption.AvailableInvoices;
import com.smartstay.smartstay.responses.InvoiceRedemption.SelectedInvoiceInfo;
import com.smartstay.smartstay.responses.bookings.AdvanceInfo;
import com.smartstay.smartstay.responses.customer.AdditionalAdvanceItems;
import com.smartstay.smartstay.responses.invoiceDraft.DraftInvoiceList;
import com.smartstay.smartstay.responses.settlement.RetainerInfo;
import com.smartstay.smartstay.responses.settlement.WalletInfo;
import com.smartstay.smartstay.util.CustomerUtils;
import com.smartstay.smartstay.responses.bookings.*;
import com.smartstay.smartstay.responses.customer.UnpaidInvoices;
import com.smartstay.smartstay.responses.customer.*;
import com.smartstay.smartstay.responses.discount.InvoiceDiscount;
import com.smartstay.smartstay.responses.invoices.CustomerDetails;
import com.smartstay.smartstay.responses.invoices.CustomerInfo;
import com.smartstay.smartstay.responses.invoices.InvoiceInfo;
import com.smartstay.smartstay.responses.invoices.StayInfo;
import com.smartstay.smartstay.responses.invoices.*;
import com.smartstay.smartstay.responses.settlement.*;
import com.smartstay.smartstay.util.InvoiceUtils;
import com.smartstay.smartstay.util.NameUtils;
import com.smartstay.smartstay.util.Utils;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

@Service
public class InvoiceV1Service {
    private final RestTemplate restTemplate;
    @Autowired
    InvoicesV1Repository invoicesV1Repository;
    @Autowired
    Authentication authentication;
    @Autowired
    TemplatesService templateService;
    @Autowired
    PaymentSummaryService paymentSummaryService;
    @Value("${REPORTS_URL}")
    private String reportsUrl;
    @Autowired
    private UsersService usersService;
    private CustomersService customersService;
    @Autowired
    private RolesService rolesService;
    @Autowired
    private TemplatesService templatesService;
    @Autowired
    private UserHostelService userHostelService;
    @Autowired
    private CustomersBedHistoryService customersBedHistoryService;
    @Autowired
    private BankingService bankingService;
    @Autowired
    @Lazy
    private BankingServiceV2 bankingServiceV2;
    @Autowired
    private BankTransactionService bankTransactionService;
    @Autowired
    private InvoiceItemService invoiceItemService;
    @Autowired
    private InvoiceNotesService invoiceNotesService;
    @Autowired
    private CreditDebitNoteService creditDebitNoteService;
    @Autowired
    private RentHistoryService rentHistoryService;
    @Autowired
    private BillingRuleRepository billingRuleRepository;
    @Autowired
    private WhatsAppService whatsappService;
    @Autowired
    private ApplicationEventPublisher applicationEventPublisher;
    @Autowired
    private InvoiceDiscountService invoiceDiscountService;
    @Autowired
    @Lazy
    private RetainerService retainerService;
    @Autowired
    private InvoiceRedemptionService invoiceRedemptionService;
    @Autowired
    private TableColumnService tableColumnService;
    @Autowired
    private SettlementItemService settlementItemService;
    @Autowired
    private RetainerRelationService retainerRelationService;
    @Autowired
    private TenantBankTransactionService tenantBankTransactionService;
    @Autowired
    private CustomerNotificationService customerNotificationService;
    @Autowired
    private com.smartstay.smartstay.services.CredentialServices credentialServices;
    @Autowired
    private InvoiceDraftsService invoiceDraftsService;
    private TransactionService transactionService;

    private BookingsService bookingsService;
    private HostelService hostelService;
    private BedsService bedService;
    private RoomsService roomsService;
    private FloorsService floorsService;

    @Autowired
    private SubscriptionService subscriptionService;

    public InvoiceV1Service(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
        restTemplate.setInterceptors(Collections.singletonList(new RestTemplateLoggingInterceptor()));
    }

    @Autowired
    public void setCustomersService(@Lazy CustomersService customersService) {
        this.customersService = customersService;
    }

    @Autowired
    public void setBookingsService(@Lazy BookingsService bookingService) {
        this.bookingsService = bookingService;
    }

    @Autowired
    public void setHostelService(@Lazy HostelService hostelService) {
        this.hostelService = hostelService;
    }

    @Autowired
    public void setBedsService(@Lazy BedsService bedsService) {
        this.bedService = bedsService;
    }

    @Autowired
    public void setRoomsService(@Lazy RoomsService roomsService) {
        this.roomsService = roomsService;
    }

    @Autowired
    public void setFloorsService(@Lazy FloorsService floorsService) {
        this.floorsService = floorsService;
    }

    @Autowired
    public void setTransactionService(@Lazy TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    public void addAdvanceInvoice(String customerId, Double amount, String type, String hostelId, String customerMobile, String customerMailId, String joiningDate, BillingDates billingDates, double deductionAmount, List<Deductions> listDeductions) {
        if (authentication.isAuthenticated()) {
            StringBuilder invoiceNumber = new StringBuilder();
            BillTemplates templates = templateService.getBillTemplate(hostelId, type);
            InvoicesV1 existingV1 = null;

            double gstAmount = 0;
            double gstPercentile = 0;
            double baseAmount = 0;
            double cgst = 0;
            double sgst = 0;

            if (templates != null) {

                if (templates.gstPercentile() != null) {
                    gstPercentile = templates.gstPercentile();
                    cgst = templates.gstPercentile() / 2;
                    sgst = templates.gstPercentile() / 2;
                    baseAmount = amount / (1 + (templates.gstPercentile() / 100));
                    gstAmount = amount - baseAmount;
                    if (baseAmount == 0) {
                        baseAmount = amount;
                    }
                }

                invoiceNumber.append(templates.prefix());
                invoiceNumber.append("-");
                invoiceNumber.append(templates.suffix());
                existingV1 = invoicesV1Repository.findLatestInvoiceByPrefix(templates.prefix(), hostelId);
            }
            InvoicesV1 invoicesV1 = new InvoicesV1();
            if (existingV1 != null) {
                invoiceNumber = new StringBuilder();
                invoiceNumber.append(templates.prefix());

                String[] suffix = existingV1.getInvoiceNumber().split("-");
                if (suffix.length > 1) {
                    invoiceNumber.append("-");
                    int suff = Integer.parseInt(suffix[1]) + 1;
                    invoiceNumber.append(String.format("%03d", suff));
                } else {
                    invoiceNumber.append("-00");
                    invoiceNumber.append("1");

                }
            }

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(Utils.USER_INPUT_DATE_FORMAT);
            Date joiningDate1 = Utils.stringToDate(joiningDate.replace("/", "-"), Utils.USER_INPUT_DATE_FORMAT);
            Date dueDate = Utils.addDaysToDate(joiningDate1, billingDates.dueDays() - 1);
            Date endDate = billingDates.currentBillEndDate();

            if (listDeductions != null) {
                invoicesV1.setDeductions(listDeductions);
                invoicesV1.setDeductionAmount(deductionAmount);
            }
            invoicesV1.setTotalAmount(amount);
            invoicesV1.setPayableAmount(amount);
            invoicesV1.setInvoiceAmount(amount);
            invoicesV1.setBasePrice(amount - deductionAmount);
            invoicesV1.setSubTotal(baseAmount);

            invoicesV1.setBalanceAmount(0.0);
            invoicesV1.setInvoiceType(type);
            invoicesV1.setCustomerId(customerId);
            invoicesV1.setInvoiceNumber(invoiceNumber.toString());
            invoicesV1.setPaidAmount(0.0);
            invoicesV1.setPaymentStatus(PaymentStatus.PENDING.name());
            invoicesV1.setCreatedBy(authentication.getName());
            invoicesV1.setGst(gstAmount);
            invoicesV1.setCgst(cgst);
            invoicesV1.setSgst(sgst);
            invoicesV1.setGstPercentile(gstPercentile);
            invoicesV1.setInvoiceDueDate(Utils.convertToTimeStamp(dueDate));
            invoicesV1.setCustomerMobile(customerMobile);
            invoicesV1.setCustomerMailId(customerMailId);
            invoicesV1.setCreatedAt(new Date());
            invoicesV1.setInvoiceStartDate(Utils.convertToTimeStamp(joiningDate1));
            invoicesV1.setInvoiceEndDate(Utils.convertToTimeStamp(endDate));
            invoicesV1.setInvoiceDate(joiningDate1);
            invoicesV1.setInvoiceGeneratedDate(Utils.convertToTimeStamp(joiningDate1));
            invoicesV1.setInvoiceMode(InvoiceMode.AUTOMATIC.name());
            invoicesV1.setCancelled(false);
            invoicesV1.setHostelId(hostelId);

            List<InvoiceItems> listInvoiceItems = new ArrayList<>();

            InvoiceItems invoiceItems = new InvoiceItems();
            invoiceItems.setInvoice(invoicesV1);
            if (type.equalsIgnoreCase(InvoiceType.RENT.name())) {
                invoiceItems.setInvoiceItem(com.smartstay.smartstay.ennum.InvoiceItems.RENT.name());
            } else if (type.equalsIgnoreCase(InvoiceType.BOOKING.name())) {
                invoiceItems.setInvoiceItem(com.smartstay.smartstay.ennum.InvoiceItems.BOOKING.name());
            } else if (type.equalsIgnoreCase(InvoiceType.ADVANCE.name())) {
                invoiceItems.setInvoiceItem(com.smartstay.smartstay.ennum.InvoiceItems.ADVANCE.name());
            }

            invoiceItems.setAmount(amount - deductionAmount);
            listInvoiceItems.add(invoiceItems);

            invoicesV1.setInvoiceItems(listInvoiceItems);

            invoicesV1Repository.save(invoicesV1);
            String status = null;
            if (type.equalsIgnoreCase(InvoiceType.ADVANCE.name())) {
                status = "Active";
            } else if (type.equalsIgnoreCase(InvoiceType.RENT.name())) {
                status = "Active";
            }

            PaymentSummary summary = new PaymentSummary(hostelId, customerId, invoiceNumber.toString(), amount, customerMailId, customerMobile, status);
            paymentSummaryService.addInvoice(summary);
        }
    }

    public void addInvoice(String customerId, Double amount, String type, String hostelId, String customerMobile, String customerMailId, String joiningDate, BillingDates billingDates, double deductionAmount) {
        if (authentication.isAuthenticated()) {
            StringBuilder invoiceNumber = new StringBuilder();
            BillTemplates templates = templateService.getBillTemplate(hostelId, type);
            InvoicesV1 existingV1 = null;

            double gstAmount = 0;
            double gstPercentile = 0;
            double baseAmount = 0;
            double cgst = 0;
            double sgst = 0;

            if (templates != null) {

                if (templates.gstPercentile() != null) {
                    gstPercentile = templates.gstPercentile();
                    cgst = templates.gstPercentile() / 2;
                    sgst = templates.gstPercentile() / 2;
                    baseAmount = amount / (1 + (templates.gstPercentile() / 100));
                    gstAmount = amount - baseAmount;
                    if (baseAmount == 0) {
                        baseAmount = amount;
                    }
                }

                invoiceNumber.append(templates.prefix());
                invoiceNumber.append("-");
                invoiceNumber.append(templates.suffix());
                existingV1 = invoicesV1Repository.findLatestInvoiceByPrefix(templates.prefix(), hostelId);
            }
            InvoicesV1 invoicesV1 = new InvoicesV1();
            if (existingV1 != null) {
                invoiceNumber = new StringBuilder();
                invoiceNumber.append(templates.prefix());

                String[] suffix = existingV1.getInvoiceNumber().split("-");
                if (suffix.length > 1) {
                    invoiceNumber.append("-");
                    int suff = Integer.parseInt(suffix[1]) + 1;
                    invoiceNumber.append(String.format("%03d", suff));
                } else {
                    invoiceNumber.append("-00");
                    invoiceNumber.append("1");

                }
            }

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(Utils.USER_INPUT_DATE_FORMAT);
            Date joiningDate1 = Utils.stringToDate(joiningDate.replace("/", "-"), Utils.USER_INPUT_DATE_FORMAT);
            Date dueDate = Utils.addDaysToDate(joiningDate1, billingDates.dueDays() - 1);
            Date endDate = billingDates.currentBillEndDate();

            invoicesV1.setTotalAmount(amount);
            invoicesV1.setPayableAmount(amount);
            invoicesV1.setInvoiceAmount(amount);
            invoicesV1.setBasePrice(baseAmount);
            invoicesV1.setSubTotal(amount);
            invoicesV1.setDeductionAmount(0.0);
            invoicesV1.setDeductions(null);
            invoicesV1.setBalanceAmount(0.0);
            invoicesV1.setInvoiceType(type);
            invoicesV1.setCustomerId(customerId);
            invoicesV1.setInvoiceNumber(invoiceNumber.toString());
            invoicesV1.setPaidAmount(0.0);
            invoicesV1.setPaymentStatus(PaymentStatus.PENDING.name());
            invoicesV1.setCreatedBy(authentication.getName());
            invoicesV1.setGst(gstAmount);
            invoicesV1.setCgst(cgst);
            invoicesV1.setSgst(sgst);
            invoicesV1.setGstPercentile(gstPercentile);
            invoicesV1.setInvoiceDueDate(Utils.convertToTimeStamp(dueDate));
            invoicesV1.setCustomerMobile(customerMobile);
            invoicesV1.setCustomerMailId(customerMailId);
            invoicesV1.setCreatedAt(new Date());
            invoicesV1.setInvoiceDate(joiningDate1);
            invoicesV1.setInvoiceStartDate(Utils.convertToTimeStamp(joiningDate1));
            invoicesV1.setInvoiceEndDate(Utils.convertToTimeStamp(endDate));
            invoicesV1.setInvoiceGeneratedDate(Utils.convertToTimeStamp(joiningDate1));
            invoicesV1.setInvoiceMode(InvoiceMode.AUTOMATIC.name());
            invoicesV1.setCancelled(false);
            invoicesV1.setHostelId(hostelId);

            List<InvoiceItems> listInvoiceItems = new ArrayList<>();

            InvoiceItems invoiceItems = new InvoiceItems();
            invoiceItems.setInvoice(invoicesV1);
            if (type.equalsIgnoreCase(InvoiceType.RENT.name())) {
                invoiceItems.setInvoiceItem(com.smartstay.smartstay.ennum.InvoiceItems.RENT.name());
            } else if (type.equalsIgnoreCase(InvoiceType.BOOKING.name())) {
                invoiceItems.setInvoiceItem(com.smartstay.smartstay.ennum.InvoiceItems.BOOKING.name());
            } else if (type.equalsIgnoreCase(InvoiceType.ADVANCE.name())) {
                invoiceItems.setInvoiceItem(com.smartstay.smartstay.ennum.InvoiceItems.ADVANCE.name());
            }

            invoiceItems.setAmount(amount);
            listInvoiceItems.add(invoiceItems);

            invoicesV1.setInvoiceItems(listInvoiceItems);

            invoicesV1Repository.save(invoicesV1);
            String status = null;
            if (type.equalsIgnoreCase(InvoiceType.ADVANCE.name())) {
                status = "Active";
            } else if (type.equalsIgnoreCase(InvoiceType.RENT.name())) {
                status = "Active";
            }

            PaymentSummary summary = new PaymentSummary(hostelId, customerId, invoiceNumber.toString(), amount, customerMailId, customerMobile, status);
            paymentSummaryService.addInvoice(summary);
        }
    }

    public void addRentanInvoiceForPostpaid(Customers customers, Double rentAmount, String joiningDate, Date invoiceStartDate, Date invoiceEndDate, BillingDates invoiceRunningCycle, BillingDates currentMonthBillDates, List<NonRefundable> deductions) {
        String invoiceNumber = fetchNextRentalInvoiceNumber(customers.getHostelId());

        Date joiningDate1 = Utils.stringToDate(joiningDate.replace("/", "-"), Utils.USER_INPUT_DATE_FORMAT);
        Date dueDate = Utils.addDaysToDate(currentMonthBillDates.currentBillStartDate(), currentMonthBillDates.dueDays() - 1);
        Date invoiceDate = currentMonthBillDates.currentBillStartDate();

        Double deductionAmount = 0.0;
        if (deductions != null) {
            deductionAmount = deductions
                    .stream()
                    .mapToDouble(i -> {
                        if (i.amount() != null) {
                            return i.amount();
                        }
                        return 0.0;
                    })
                    .sum();
        }

        InvoicesV1 invoicesV1 = new InvoicesV1();
        invoicesV1.setTotalAmount(Utils.roundOfDouble(rentAmount));
        invoicesV1.setInvoiceAmount(Utils.roundOfDouble(rentAmount));
        invoicesV1.setPayableAmount(Utils.roundOfDouble(rentAmount));
        invoicesV1.setBasePrice(Utils.roundOfDouble(rentAmount));
        invoicesV1.setSubTotal(Utils.roundOfDouble(rentAmount));
        invoicesV1.setDeductionAmount(deductionAmount);
        invoicesV1.setDeductions(null);
        invoicesV1.setBalanceAmount(0.0);
        invoicesV1.setInvoiceType(InvoiceType.RENT.name());
        invoicesV1.setCustomerId(customers.getCustomerId());
        invoicesV1.setInvoiceNumber(invoiceNumber.toString());
        invoicesV1.setPaidAmount(0.0);
        invoicesV1.setPaymentStatus(PaymentStatus.PENDING.name());
        invoicesV1.setCreatedBy(authentication.getName());
        invoicesV1.setGst(0.0);
        invoicesV1.setCgst(0.0);
        invoicesV1.setSgst(0.0);
        invoicesV1.setGstPercentile(0.0);
        invoicesV1.setInvoiceDueDate(Utils.convertToTimeStamp(dueDate));
        invoicesV1.setCustomerMobile(customers.getMobile());
        invoicesV1.setCustomerMailId(customers.getEmailId());
        invoicesV1.setCreatedAt(new Date());
        invoicesV1.setInvoiceDate(invoiceDate);
        invoicesV1.setInvoiceStartDate(Utils.convertToTimeStamp(invoiceStartDate));
        invoicesV1.setInvoiceEndDate(Utils.convertToTimeStamp(invoiceEndDate));
        invoicesV1.setInvoiceGeneratedDate(Utils.convertToTimeStamp(invoiceStartDate));
        invoicesV1.setInvoiceMode(InvoiceMode.AUTOMATIC.name());
        invoicesV1.setCancelled(false);
        invoicesV1.setHostelId(customers.getHostelId());

        List<InvoiceItems> listInvoiceItems = new ArrayList<>();

        InvoiceItems invoiceItems = new InvoiceItems();
        invoiceItems.setInvoice(invoicesV1);
        invoiceItems.setInvoiceItem(com.smartstay.smartstay.ennum.InvoiceItems.RENT.name());

        invoiceItems.setAmount(rentAmount);
        listInvoiceItems.add(invoiceItems);

        invoicesV1.setInvoiceItems(listInvoiceItems);

        invoicesV1Repository.save(invoicesV1);
        String status = "Active";


        PaymentSummary summary = new PaymentSummary(customers.getHostelId(), customers.getCustomerId(), invoiceNumber.toString(), rentAmount, customers.getEmailId(), customers.getMobile(), status);
        paymentSummaryService.addInvoice(summary);

    }

    public void addInvoice(String customerId, Double amount, String type, String hostelId, String customerMobile, String customerMailId, String joiningDate, BillingDates billingDates, double rentAmount, double deductionAmount, List<Deductions> listDeductions) {
        if (authentication.isAuthenticated()) {
            StringBuilder invoiceNumber = new StringBuilder();
            BillTemplates templates = templateService.getBillTemplate(hostelId, type);
            InvoicesV1 existingV1 = null;

            double gstAmount = 0;
            double gstPercentile = 0;
            double baseAmount = 0;
            double cgst = 0;
            double sgst = 0;

            if (templates != null) {

                if (templates.gstPercentile() != null) {
                    gstPercentile = templates.gstPercentile();
                    cgst = templates.gstPercentile() / 2;
                    sgst = templates.gstPercentile() / 2;
                    baseAmount = amount / (1 + (templates.gstPercentile() / 100));
                    gstAmount = amount - baseAmount;
                    if (baseAmount == 0) {
                        baseAmount = amount;
                    }
                }

                invoiceNumber.append(templates.prefix());
                invoiceNumber.append("-");
                invoiceNumber.append(templates.suffix());
                existingV1 = invoicesV1Repository.findLatestInvoiceByPrefix(templates.prefix(), hostelId);
            }
            InvoicesV1 invoicesV1 = new InvoicesV1();
            if (existingV1 != null) {
                invoiceNumber = new StringBuilder();
                invoiceNumber.append(templates.prefix());

                String[] suffix = existingV1.getInvoiceNumber().split("-");
                if (suffix.length > 1) {
                    invoiceNumber.append("-");
                    int suff = Integer.parseInt(suffix[1]) + 1;
                    invoiceNumber.append(String.format("%03d", suff));
                } else {
                    invoiceNumber.append("-00");
                    invoiceNumber.append("1");

                }
            }

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(Utils.USER_INPUT_DATE_FORMAT);
            Date joiningDate1 = Utils.stringToDate(joiningDate.replace("/", "-"), Utils.USER_INPUT_DATE_FORMAT);
            Date dueDate = Utils.addDaysToDate(joiningDate1, billingDates.dueDays() - 1);
            Date endDate = billingDates.currentBillEndDate();

            invoicesV1.setTotalAmount(Utils.roundOfDouble(amount));
            invoicesV1.setBasePrice(Utils.roundOfDouble(baseAmount));
            invoicesV1.setSubTotal(Utils.roundOfDouble(amount));
            invoicesV1.setPayableAmount(Utils.roundOfDouble(amount));
            invoicesV1.setInvoiceAmount(Utils.roundOffWithTwoDigit(amount));
            invoicesV1.setDeductionAmount(deductionAmount);
            invoicesV1.setDeductions(null);
            invoicesV1.setBalanceAmount(0.0);
            invoicesV1.setInvoiceType(type);
            invoicesV1.setCustomerId(customerId);
            invoicesV1.setInvoiceNumber(invoiceNumber.toString());
            invoicesV1.setPaidAmount(0.0);
            invoicesV1.setPaymentStatus(PaymentStatus.PENDING.name());
            invoicesV1.setCreatedBy(authentication.getName());
            invoicesV1.setGst(gstAmount);
            invoicesV1.setCgst(cgst);
            invoicesV1.setSgst(sgst);
            invoicesV1.setGstPercentile(gstPercentile);
            invoicesV1.setInvoiceDueDate(Utils.convertToTimeStamp(dueDate));
            invoicesV1.setCustomerMobile(customerMobile);
            invoicesV1.setCustomerMailId(customerMailId);
            invoicesV1.setCreatedAt(new Date());
            invoicesV1.setInvoiceDate(joiningDate1);
            invoicesV1.setInvoiceStartDate(Utils.convertToTimeStamp(joiningDate1));
            invoicesV1.setInvoiceEndDate(Utils.convertToTimeStamp(endDate));
            invoicesV1.setInvoiceGeneratedDate(Utils.convertToTimeStamp(joiningDate1));
            invoicesV1.setInvoiceMode(InvoiceMode.AUTOMATIC.name());
            invoicesV1.setCancelled(false);
            invoicesV1.setHostelId(hostelId);
            if (listDeductions != null) {
                invoicesV1.setDeductions(listDeductions);
            }

            List<InvoiceItems> listInvoiceItems = new ArrayList<>();

            InvoiceItems invoiceItems = new InvoiceItems();
            invoiceItems.setInvoice(invoicesV1);
            if (type.equalsIgnoreCase(InvoiceType.RENT.name())) {
                invoiceItems.setInvoiceItem(com.smartstay.smartstay.ennum.InvoiceItems.RENT.name());
            } else if (type.equalsIgnoreCase(InvoiceType.BOOKING.name())) {
                invoiceItems.setInvoiceItem(com.smartstay.smartstay.ennum.InvoiceItems.BOOKING.name());
            } else if (type.equalsIgnoreCase(InvoiceType.ADVANCE.name())) {
                invoiceItems.setInvoiceItem(com.smartstay.smartstay.ennum.InvoiceItems.ADVANCE.name());
            }

            invoiceItems.setAmount(Utils.roundOffWithTwoDigit(rentAmount));
            listInvoiceItems.add(invoiceItems);

            invoicesV1.setInvoiceItems(listInvoiceItems);

            invoicesV1Repository.save(invoicesV1);
            String status = null;
            if (type.equalsIgnoreCase(InvoiceType.ADVANCE.name())) {
                status = "Active";
            } else if (type.equalsIgnoreCase(InvoiceType.RENT.name())) {
                status = "Active";
            }

            PaymentSummary summary = new PaymentSummary(hostelId, customerId, invoiceNumber.toString(), amount, customerMailId, customerMobile, status);
            paymentSummaryService.addInvoice(summary);
        }
    }

    public String fetchNextRentalInvoiceNumber(String hostelId) {
        StringBuilder invoiceNumber = new StringBuilder();
        BillTemplates templates = templateService.getBillTemplate(hostelId, BillConfigTypes.RENTAL.name());
        InvoicesV1 existingV1 = null;

        double gstAmount = 0;
        double gstPercentile = 0;
        double baseAmount = 0;
        double cgst = 0;
        double sgst = 0;

        if (templates != null) {

            invoiceNumber.append(templates.prefix());
            invoiceNumber.append("-");
            invoiceNumber.append(templates.suffix());
            existingV1 = invoicesV1Repository.findLatestInvoiceByPrefix(templates.prefix(), hostelId);
        }
        if (existingV1 != null) {
            invoiceNumber = new StringBuilder();
            invoiceNumber.append(templates.prefix());

            String[] suffix = existingV1.getInvoiceNumber().split("-");
            if (suffix.length > 1) {
                invoiceNumber.append("-");
                int suff = Integer.parseInt(suffix[1]) + 1;
                invoiceNumber.append(String.format("%03d", suff));
            } else {
                invoiceNumber.append("-00");
                invoiceNumber.append("1");

            }
        }

        return invoiceNumber.toString();
    }

    /**
     * this is used only for booking purpose. Do not use it any where
     */

    public String addBookingInvoice(String customerId, Double amount, String type, String hostelId, String customerMobile, String customerMailId, String bankId, String referenceNumber, Date bookingDate) {
        if (authentication.isAuthenticated()) {
            StringBuilder invoiceNumber = new StringBuilder();
            BillTemplates templates = templateService.getBillTemplate(hostelId, InvoiceType.ADVANCE.name());
            InvoicesV1 existingV1 = null;

            double gstAmount = 0;
            double gstPercentile = 0;
            double basePrice = 0;
            double cgst = 0;
            double sgst = 0;

            if (templates != null) {

                if (templates.gstPercentile() != null) {
                    gstPercentile = templates.gstPercentile();
                    cgst = templates.gstPercentile() / 2;
                    sgst = templates.gstPercentile() / 2;
                    basePrice = amount / (1 + (templates.gstPercentile() / 100));
                    gstAmount = amount - basePrice;
                }

                invoiceNumber.append(templates.prefix());
                invoiceNumber.append("-");
                invoiceNumber.append(templates.suffix());
                existingV1 = invoicesV1Repository.findLatestInvoiceByPrefix(templates.prefix(), hostelId);
            }
            InvoicesV1 invoicesV1 = new InvoicesV1();
            if (existingV1 != null) {
                invoiceNumber = new StringBuilder();
                invoiceNumber.append(templates.prefix());

                String[] suffix = existingV1.getInvoiceNumber().split("-");
                if (suffix.length > 1) {
                    invoiceNumber.append("-");
                    int suff = Integer.parseInt(suffix[1]) + 1;
                    invoiceNumber.append(String.format("%03d", suff));
                }
            }

            invoicesV1.setDeductions(null);
            invoicesV1.setDeductionAmount(0.0);
            invoicesV1.setSubTotal(amount);
            invoicesV1.setBasePrice(basePrice);
            invoicesV1.setTotalAmount(amount);
            invoicesV1.setInvoiceAmount(amount);
            invoicesV1.setPayableAmount(amount);
            invoicesV1.setPaidAmount(amount);
            invoicesV1.setBalanceAmount(amount);
            invoicesV1.setInvoiceType(type);
            invoicesV1.setCustomerId(customerId);
            invoicesV1.setInvoiceNumber(invoiceNumber.toString());
            invoicesV1.setInvoiceType(InvoiceType.BOOKING.name());
            invoicesV1.setPaymentStatus(PaymentStatus.PAID.name());
            invoicesV1.setCreatedBy(authentication.getName());
            invoicesV1.setInvoiceDate(bookingDate);
            invoicesV1.setInvoiceStartDate(bookingDate);
            invoicesV1.setInvoiceEndDate(bookingDate);
            invoicesV1.setInvoiceDueDate(bookingDate);
            invoicesV1.setCustomerMobile(customerMobile);
            invoicesV1.setCustomerMailId(customerMailId);
            invoicesV1.setCgst(cgst);
            invoicesV1.setSgst(sgst);
            invoicesV1.setGst(gstAmount);
            invoicesV1.setGstPercentile(gstPercentile);
            invoicesV1.setCreatedAt(new Date());
            invoicesV1.setInvoiceGeneratedDate(new Date());
            invoicesV1.setInvoiceMode(InvoiceMode.AUTOMATIC.name());
            invoicesV1.setCancelled(false);
            invoicesV1.setHostelId(hostelId);

            InvoiceItems invoiceItems = new InvoiceItems();
            invoiceItems.setAmount(amount);
            invoiceItems.setInvoiceItem(InvoiceType.BOOKING.name());
            invoiceItems.setInvoice(invoicesV1);
            List<InvoiceItems> listInvoiceItems = new ArrayList<>();
            listInvoiceItems.add(invoiceItems);

            invoicesV1.setInvoiceItems(listInvoiceItems);


            InvoicesV1 invV1 = invoicesV1Repository.save(invoicesV1);

            return invV1.getInvoiceId();
        }
        return null;
    }

    /**
     * Using in transaction service.
     * Changing anything here may impact in trasaction service
     * <p>
     * userd inside transaction service
     *
     * @param invoiceId
     * @return
     */
    public InvoicesV1 findInvoiceDetails(String invoiceId) {
        return invoicesV1Repository.findById(invoiceId).orElse(null);
    }

    public ResponseEntity<?> getAllInvoices(String hostelId, String startDate, String endDate, List<String> types, List<String> createdBy, List<String> mode, String searchKey, List<String> paymentStatus, Integer pageFromParams, Integer size) {
        if (!authentication.isAuthenticated()) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        Users users = usersService.findUserByUserId(authentication.getName());
        if (users == null) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        if (!rolesService.checkPermission(users.getRoleId(), Utils.MODULE_ID_INVOICE, Utils.PERMISSION_READ)) {
            return new ResponseEntity<>(Utils.ACCESS_RESTRICTED, HttpStatus.FORBIDDEN);
        }
        if (!userHostelService.checkHostelAccess(users.getUserId(), hostelId)) {
            return new ResponseEntity<>(Utils.RESTRICTED_HOSTEL_ACCESS, HttpStatus.FORBIDDEN);
        }
        Date dStartDate = null;
        Date dEndDate = null;
        if (startDate != null) {
            dStartDate = Utils.stringToDate(startDate.replaceAll("/", "-"), Utils.USER_INPUT_DATE_FORMAT);
        }
        if (endDate != null) {
            dEndDate = Utils.stringToDate(endDate.replaceAll("/", "-"), Utils.USER_INPUT_DATE_FORMAT);
        }
        List<String> invoiceTypes = null;
        if (types != null) {
            invoiceTypes = types;
        } else {
            invoiceTypes = new ArrayList<>();
            invoiceTypes.add(InvoiceType.RENT.name());
            invoiceTypes.add(InvoiceType.SETTLEMENT.name());
            invoiceTypes.add(InvoiceType.ADVANCE.name());
            invoiceTypes.add(InvoiceType.REASSIGN_RENT.name());
            invoiceTypes.add(InvoiceType.ADDITIONAL_ADVANCE.name());
            invoiceTypes.add(InvoiceType.EB.name());
            invoiceTypes.add(InvoiceType.OTHER.name());
        }

        List<String> createdByUsers = null;
        if (createdBy != null && !createdBy.isEmpty()) {
            createdByUsers = createdBy;
        }

        List<String> modes = null;
        if (mode != null && !mode.isEmpty()) {
            modes = mode;
        }
        List<String> pStatus = null;
        if (paymentStatus != null && !paymentStatus.isEmpty()) {
            List<String> allPaymentStatus = paymentStatus
                    .stream()
                    .filter(i -> i.equalsIgnoreCase("ALL"))
                    .toList();
            if (allPaymentStatus != null && !allPaymentStatus.isEmpty()) {
                pStatus = null;
            } else {
                pStatus = paymentStatus;
            }
        }

        List<String> userIds = null;
        if (searchKey != null && !searchKey.trim().equalsIgnoreCase("")) {
            List<Customers> listCustomers = customersService.searchCustomerByHostelName(hostelId, searchKey.trim());
            userIds = listCustomers.stream().map(Customers::getCustomerId).toList();
        }

        if (userIds != null) {
            if (userIds.isEmpty()) {
                userIds = null;
            }
        }

        List<UserHostel> listAdminUsers = userHostelService.findAllByHostelId(hostelId);
        List<String> adminIds = listAdminUsers.stream().map(UserHostel::getUserId).toList();
        List<Users> adminUsers = usersService.findAllUsersFromUserId(adminIds);

        List<CreatedBy> listCreatedBy = adminUsers.stream().map(i -> {
            StringBuilder fullName = new StringBuilder();
            if (i.getFirstName() != null) {
                fullName.append(i.getFirstName());
            }
            if (i.getLastName() != null && i.getLastName().trim().equalsIgnoreCase("")) {
                fullName.append(" ");
                fullName.append(i.getLastName());
            }
            return new CreatedBy(fullName.toString(), i.getUserId());
        }).toList();

        InvoiceFilterOptions invoiceFilterOptions = new InvoiceFilterOptions();
        if (listCreatedBy != null) {
            invoiceFilterOptions.setCreatedBy(listCreatedBy);
        }

        Pageable pageableRequest = PageRequest.of(pageFromParams - 1, size);
        List<InvoicesV1> listAllInvoice = new ArrayList<>();
        Page<InvoicesV1> pageList = invoicesV1Repository.findAllInvoicesByHostelId(hostelId, dStartDate, dEndDate, invoiceTypes, createdByUsers, modes, pStatus, userIds, searchKey, pageableRequest);

        listAllInvoice = invoicesV1Repository.findAllInvoicesByHostelIdForInvoice(hostelId, dStartDate, dEndDate, invoiceTypes, createdByUsers, modes, pStatus, userIds, searchKey);


        List<InvoiceRedemption> listInvoiceRedeemed;
        List<String> invoiceIds = new ArrayList<>();
        List<TransactionV1> listTransactions;
//        List<InvoicesV1> discountedInvoices = new ArrayList<>();
//        List<InvoiceDiscounts> listInvoiceDiscountes = new ArrayList<>();
        if (!listAllInvoice.isEmpty()) {
            invoiceIds = listAllInvoice
                    .stream()
                    .filter(InvoicesV1::isDiscounted)
                    .map(InvoicesV1::getInvoiceId)
                    .toList();
            List<String> invoicesId = listAllInvoice
                    .stream()
                    .map(InvoicesV1::getInvoiceId)
                    .toList();
            listTransactions = transactionService.getTransactionsByInvoiceIds(invoicesId);
            listInvoiceRedeemed = invoiceRedemptionService.getRedeemedInvoicesByInvoiceId(hostelId, invoicesId);
//            discountedInvoices = listAllInvoice
//                    .stream()
//                    .filter(InvoicesV1::isDiscounted)
//                    .toList();
//
//            if (discountedInvoices != null && !discountedInvoices.isEmpty()) {
//                List<String> discountedInvoiceIds = discountedInvoices
//                        .stream()
//                        .map(InvoicesV1::getInvoiceId)
//                        .toList();
//                listInvoiceDiscountes = invoiceDiscountService.getInvoiceDiscounts(hostelId, discountedInvoiceIds);
//            }

        } else {
            listTransactions = new ArrayList<>();
            listInvoiceRedeemed = null;
        }
        List<com.smartstay.smartstay.dao.InvoiceDiscounts> listInvoiceDiscounts;
        if (!invoiceIds.isEmpty()) {
            listInvoiceDiscounts = invoiceDiscountService.getInvoiceDiscounts(hostelId, invoiceIds);
        } else {
            listInvoiceDiscounts = new ArrayList<>();
        }
        List<String> customerIds = listAllInvoice.stream().map(InvoicesV1::getCustomerId).toList();
        List<InvoicesV1> listAllInvoiceForCustomer = invoicesV1Repository.findUnpaidInvoicesByCustomerIds(customerIds);
        List<Customers> lisAllCustomersForInvoices = customersService.getCustomerDetails(customerIds);
//        List<InvoicesV1> listAdvanceInvoice = listAllInvoice.stream().filter(i -> i.getInvoiceType().equalsIgnoreCase(InvoiceType.ADVANCE.name())).toList();

        List<String> listInvoiceTypes = new ArrayList<>();
        listInvoiceTypes.add(InvoiceType.ADVANCE.name());
        listInvoiceTypes.add(InvoiceType.AMOUNT_HOLDING.name());
        listInvoiceTypes.add(InvoiceType.EB_HOLDING.name());

        List<InvoicesV1> listRetainerInvoices = invoicesV1Repository.findRetainerInvoicesByHostelId(hostelId, listInvoiceTypes);

        Set<String> sourceInvoiceIds;
        if (!listAllInvoice.isEmpty()) {
            List<String> allInvoiceIds = listAllInvoice.stream().map(InvoicesV1::getInvoiceId).toList();
            sourceInvoiceIds = invoiceRedemptionService.getSourceInvoiceIds(allInvoiceIds);
        } else {
            sourceInvoiceIds = Collections.emptySet();
        }


        double currentMonthCollection = 0.0;
        if (listAllInvoice != null) {
            List<String> listInvoiceIds = listAllInvoice
                    .stream()
                    .map(InvoicesV1::getInvoiceId)
                    .toList();
            currentMonthCollection = transactionService.getCurrentMonthCollection(hostelId, listInvoiceIds);
        }

        List<InvoicesList> newInvoicesList = new ArrayList<>();
        if (pageList != null) {
            newInvoicesList = pageList.getContent().stream().map(i -> new NewInvoiceListMapper(lisAllCustomersForInvoices, adminUsers,
                    listInvoiceDiscounts, listInvoiceRedeemed, listRetainerInvoices, listAllInvoiceForCustomer, listTransactions, sourceInvoiceIds).apply(i)).toList();
        }

//        List<InvoicesList> newInvoicesList = listAllInvoice.stream().map(i -> new NewInvoiceListMapper(lisAllCustomersForInvoices, adminUsers,
//                listInvoiceDiscounts, listInvoiceRedeemed, listRetainerInvoices, listAllInvoiceForCustomer, listTransactions, sourceInvoiceIds).apply(i)).toList();

        if (authentication.getSource().equalsIgnoreCase("web")) {
//            List<InvoicesV1> listInvoices = invoicesV1Repository.findAllInvoicesByHostelId(hostelId, dStartDate, dEndDate, invoiceTypes, createdByUsers, modes, pStatus, userIds);
            return getAllInvoicesWebResponse(hostelId, invoiceFilterOptions, pageList, newInvoicesList, listAllInvoice, currentMonthCollection);
        } else {
            PaginationSummary paginationSummary = null;
            if (pageList != null) {
                Long totalItems =  pageList.getTotalElements();
                paginationSummary = new PaginationSummary(pageList.getTotalPages(),
                        totalItems.intValue(),
                        pageList.getPageable().getPageNumber() + 1,
                        pageList.getPageable().getPageSize());
            }
            List<InvoiceDrafts> invoiceDrafts = invoiceDraftsService.getAvailableInvoice(hostelId);
            int reviewCount = 0;
            boolean isInvoiceAvailableInDrafts  = false;
            if (invoiceDrafts != null) {
                reviewCount = invoiceDrafts.size();
                isInvoiceAvailableInDrafts = true;
            }
            NewInvoicesList newInvoicesListResponse = new NewInvoicesList(hostelId, paginationSummary, isInvoiceAvailableInDrafts, reviewCount, invoiceFilterOptions, newInvoicesList);
            return new ResponseEntity<>(newInvoicesListResponse, HttpStatus.OK);
        }
    }

    /**
     * Outstanding (not fully paid) invoices for the given customers, keyed by customer id and shaped exactly
     * like the bills API's {@code listInvoices} entries.
     *
     * <p>Added for the v3 tenant-initialize API and deliberately self-contained: it builds its own enrichment
     * and shares nothing with {@link #getAllInvoices}, so the bills API cannot be affected. Everything is
     * batched — one invoice query plus a fixed number of lookups regardless of how many tenants there are.
     *
     * @return an empty map when there are no customers or none of them owe anything
     */
    public Map<String, List<InvoicesList>> getOutstandingInvoicesByCustomerIds(String hostelId,
                                                                               List<String> customerIds) {
        if (customerIds == null || customerIds.isEmpty()) {
            return Collections.emptyMap();
        }

        List<InvoicesV1> outstanding = invoicesV1Repository.findOutstandingInvoicesByCustomerIds(
                hostelId, customerIds, PaymentStatus.PAID.name());
        if (outstanding.isEmpty()) {
            return Collections.emptyMap();
        }

        List<String> invoiceIds = outstanding.stream().map(InvoicesV1::getInvoiceId).toList();
        List<String> discountedInvoiceIds = outstanding.stream()
                .filter(InvoicesV1::isDiscounted)
                .map(InvoicesV1::getInvoiceId)
                .toList();

        List<TransactionV1> listTransactions = transactionService.getTransactionsByInvoiceIds(invoiceIds);
        List<InvoiceRedemption> listInvoiceRedeemed =
                invoiceRedemptionService.getRedeemedInvoicesByInvoiceId(hostelId, invoiceIds);
        List<InvoiceDiscounts> listInvoiceDiscounts = discountedInvoiceIds.isEmpty()
                ? new ArrayList<>()
                : invoiceDiscountService.getInvoiceDiscounts(hostelId, discountedInvoiceIds);
        Set<String> sourceInvoiceIds = invoiceRedemptionService.getSourceInvoiceIds(invoiceIds);
        List<Customers> listCustomers = customersService.getCustomerDetails(customerIds);

        List<String> retainerTypes = List.of(InvoiceType.ADVANCE.name(),
                InvoiceType.AMOUNT_HOLDING.name(), InvoiceType.EB_HOLDING.name());
        List<InvoicesV1> listRetainerInvoices =
                invoicesV1Repository.findRetainerInvoicesByHostelId(hostelId, retainerTypes);

        // createdBy is never read by the mapper, so an empty list keeps it from doing a pointless user lookup.
        NewInvoiceListMapper mapper = new NewInvoiceListMapper(listCustomers, new ArrayList<>(),
                listInvoiceDiscounts, listInvoiceRedeemed, listRetainerInvoices, outstanding,
                listTransactions, sourceInvoiceIds);

        return outstanding.stream()
                .map(mapper::apply)
                .collect(Collectors.groupingBy(InvoicesList::customerId));
    }

    public ResponseEntity<?> getAllInvoicesWebResponse(String hostelId, InvoiceFilterOptions filterOptions, Page<InvoicesV1> pageInvoices, List<InvoicesList> invoicesLists, List<InvoicesV1> listInvoicesForSummary, Double currentMonthCollection) {
        PaginationSummary paginationSummary = null;
        InvoiceSummaryInfo invoiceSummaryInfo = null;

        int totalInvoices = 0;

        if (pageInvoices != null) {
            int totalPages = pageInvoices.getTotalPages();
            totalInvoices = (int) pageInvoices.getTotalElements();
            int currentPage = pageInvoices.getPageable().getPageNumber();
            int pageSize = pageInvoices.getPageable().getPageSize();

            paginationSummary = new PaginationSummary(totalPages,
                    totalInvoices,
                    currentPage + 1,
                    pageSize);
        }

        if (listInvoicesForSummary != null) {
            invoiceSummaryInfo = getSummary(hostelId, totalInvoices, listInvoicesForSummary, currentMonthCollection);
        }
        List<InvoiceDrafts> invoiceDrafts = invoiceDraftsService.getAvailableInvoice(hostelId);
        int reviewCount = 0;
        boolean isInvoiceAvailableInDrafts  = false;
        if (invoiceDrafts != null) {
            reviewCount = invoiceDrafts.size();
            isInvoiceAvailableInDrafts = true;
        }

        InvoiceWebResponses invoiceWebResponses = new InvoiceWebResponses(hostelId, isInvoiceAvailableInDrafts, reviewCount, filterOptions, paginationSummary, invoiceSummaryInfo, invoicesLists);
        return new ResponseEntity<>(invoiceWebResponses, HttpStatus.OK);
    }

    public InvoiceSummaryInfo getSummary(String hostelId, Integer totalInvoices, List<InvoicesV1> invoiceList, double currentMonthCollection) {
        if (invoiceList == null) {
            return new InvoiceSummaryInfo(totalInvoices, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
        }

        BillingDates billingDates = hostelService.getCurrentBillStartAndEndDates(hostelId);

        List<InvoicesV1> validInvoices = invoiceList.stream()
                .filter(i -> !i.isCancelled())
                .toList();

        List<InvoicesV1> refundInvoices = validInvoices.stream()
                .filter(i -> i.getInvoiceType() != null
                        && i.getInvoiceType().equalsIgnoreCase(InvoiceType.SETTLEMENT.name())
                        && i.getTotalAmount() != null
                        && i.getTotalAmount() < 0)
                .toList();

        double pendingRefundInvoices = validInvoices
                .stream()
                .filter(i -> i.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PENDING_REFUND.name()) || i.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PARTIAL_REFUND.name()))
                .mapToDouble(i -> {
                    double pAmount = 0.0;
                    if (i.getPaidAmount() != null) {
                        pAmount = i.getPaidAmount();
                    }
                    if (i.getTotalAmount() == null) {
                        return 0.0;
                    }
                    if (i.getTotalAmount() < 0) {
                        return (i.getTotalAmount() + pAmount) * -1;
                    }
                    return i.getTotalAmount() - pAmount;
                })
                .sum();
        double refundedInvoices = validInvoices
                .stream()
                .filter(i -> i.getPaymentStatus().equalsIgnoreCase(PaymentStatus.REFUNDED.name()) || i.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PARTIAL_REFUND.name()))
                .mapToDouble(i -> {
                    if (i.getPaidAmount() == null) {
                        return 0.0;
                    }
                    return i.getPaidAmount();
                })
                .sum();

        List<InvoicesV1> nonRefundInvoices = validInvoices.stream()
                .filter(i -> !refundInvoices.contains(i))
                .toList();

        // All receivables figures operate only on non-refund invoices.
        Double totalAmount = nonRefundInvoices.stream()
                .mapToDouble(i -> i.getTotalAmount() != null ? i.getTotalAmount() : 0.0)
                .sum();

        Double outstandingPaid = nonRefundInvoices.stream()
                .mapToDouble(i -> i.getPaidAmount() != null ? i.getPaidAmount() : 0.0)
                .sum();

        Double outstandingAmount = totalAmount - outstandingPaid;

        Double dueToday = 0.0;
        Double overDueToday = 0.0;

        if (billingDates != null) {
            dueToday = nonRefundInvoices.stream()
                    .filter(i -> i.getPaymentStatus() != null && (i.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PENDING.name()) || i.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PARTIAL_PAYMENT.name())))
                    .filter(i -> i.getInvoiceDueDate() != null)
                    .filter(i -> i.getInvoiceStartDate() != null && Utils.compareWithTwoDates(i.getInvoiceStartDate(), billingDates.currentBillStartDate()) >= 0)
                    .filter(i -> Utils.compareWithTwoDates(i.getInvoiceDueDate(), new Date()) <= 0)
                    .mapToDouble(i -> {
                        double total = i.getTotalAmount() != null ? i.getTotalAmount() : 0.0;
                        double paid = i.getPaidAmount() != null ? i.getPaidAmount() : 0.0;
                        return total - paid;
                    })
                    .sum();

            overDueToday = nonRefundInvoices.stream()
                    .filter(i -> i.getPaymentStatus() != null && (i.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PENDING.name()) || i.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PARTIAL_PAYMENT.name())))
                    .filter(i -> i.getInvoiceDueDate() != null && Utils.compareWithTwoDates(i.getInvoiceDueDate(), new Date()) < 0)
                    .mapToDouble(i -> {
                        double total = i.getTotalAmount() != null ? i.getTotalAmount() : 0.0;
                        double paid = i.getPaidAmount() != null ? i.getPaidAmount() : 0.0;
                        return total - paid;
                    })
                    .sum();
        }

        Double refundAmount = refundInvoices.stream()
                .mapToDouble(i -> Math.abs(i.getTotalAmount()))
                .sum();

        return new InvoiceSummaryInfo(totalInvoices,
                Utils.roundOffWithTwoDigit(currentMonthCollection),
                Utils.roundOffWithTwoDigit(dueToday),
                Utils.roundOffWithTwoDigit(overDueToday),
                Utils.roundOffWithTwoDigit(outstandingAmount),
                Utils.roundOffWithTwoDigit(totalAmount),
                0.0,
                Utils.roundOffWithTwoDigit(refundedInvoices),
                Utils.roundOffWithTwoDigit(pendingRefundInvoices),
                Utils.roundOffWithTwoDigit(refundAmount));
    }


    public int recordPayment(String invoiceId, String status, double amount) {
        InvoicesV1 invoice = invoicesV1Repository.findById(invoiceId).orElse(null);
        if (invoice != null) {
            double paidAmount = 0.0;
            if (invoice.getPaidAmount() != null) {
                paidAmount = invoice.getPaidAmount();
            }
            if (invoice.getInvoiceType().equalsIgnoreCase(InvoiceType.ADVANCE.name()) || invoice.getInvoiceType().equalsIgnoreCase(InvoiceType.ADDITIONAL_ADVANCE.name())) {
                double deductionAmount = customersService.getDeductionAmount(invoice.getCustomerId());
                if (deductionAmount > 0 && (paidAmount + amount) < deductionAmount) {
                    List<Deductions> listDeductions = invoice.getDeductions();
                    if (listDeductions != null) {
                        final double[] tempAmount = {amount};
                        List<Deductions> newDeductions = listDeductions.stream().map(i -> {
                            if (Objects.equals(i.getPaidAmount(), i.getAmount())) {
                                return i;
                            }
                            if (i.getPaidAmount() < i.getAmount()) {
                                if (tempAmount[0] > 0) {
                                    double balance = i.getAmount() - i.getPaidAmount();
                                    if (balance > 0) {
                                        if (tempAmount[0] >= balance) {
                                            i.setPaidAmount(i.getAmount());
                                            tempAmount[0] = tempAmount[0] - balance;
                                        } else {
                                            i.setPaidAmount(i.getPaidAmount() + tempAmount[0]);
                                            tempAmount[0] = 0;
                                        }
                                    }
                                }
                            }
                            return i;
                        }).toList();

                        invoice.setDeductions(newDeductions);
                    }
                    double paidAfterDeduction = (paidAmount + amount) - deductionAmount;
                    if (paidAfterDeduction > 0) {
                        double redeemedAmount = invoiceRedemptionService.getRedeemedAmountFromINvoiceId(invoice.getHostelId(), invoice.getInvoiceId());
                        double amountToCredit = paidAfterDeduction - redeemedAmount;
                        invoice.setBalanceAmount(amountToCredit);
//                        if (invoice.getBalanceAmount() != null) {
//                            invoice.setBalanceAmount(paidAfterDeduction);
//                        }
                    }
                } else {
                    if (deductionAmount > 0) {
                        if (invoice.getDeductions() != null) {
                            double pendingAmount = invoice.getDeductions().stream().filter(i -> {
                                if (i.getPaidAmount() != null) {
                                    return !i.getPaidAmount().equals(i.getAmount());
                                }
                                return false;
                            }).mapToDouble(i1 -> i1.getAmount() - i1.getPaidAmount()).sum();
                            if (pendingAmount > 0) {
                                double pAmount = 0.0;
                                if (invoice.getPaidAmount() != null) {
                                    pAmount = invoice.getPaidAmount();
                                }
                                AtomicReference<Double> newDeductionAmount = new AtomicReference<>(amount);

                                List<Deductions> listDeductions = invoice.getDeductions();
                                List<Deductions> newDeductions = listDeductions.stream().map(i -> {
                                    if (Objects.equals(i.getPaidAmount(), i.getAmount())) {
                                        return i;
                                    }
                                    if (i.getPaidAmount() < i.getAmount()) {
                                        if (newDeductionAmount.get() > 0) {
                                            double balance = i.getAmount() - i.getPaidAmount();
                                            if (balance > 0) {
                                                if (newDeductionAmount.get() >= balance) {
                                                    i.setPaidAmount(i.getAmount());
                                                    newDeductionAmount.set(newDeductionAmount.get() - balance);
                                                } else {
                                                    i.setPaidAmount(i.getPaidAmount() + newDeductionAmount.get());
                                                    newDeductionAmount.set(0.0);
                                                }
                                            }
                                        }
                                    }
                                    return i;
                                }).toList();

                                invoice.setDeductions(newDeductions);
                                if (newDeductionAmount.get() > 0) {
                                    if (invoice.getBalanceAmount() != null) {
                                        invoice.setBalanceAmount(newDeductionAmount.get() + invoice.getBalanceAmount());
                                    } else {
                                        invoice.setBalanceAmount(newDeductionAmount.get());
                                    }
                                }
                            } else {
                                if (invoice.getBalanceAmount() != null) {
                                    invoice.setBalanceAmount(amount + invoice.getBalanceAmount());
                                } else {
                                    invoice.setBalanceAmount(paidAmount + amount);
                                }
                            }
                        } else {
                            if (invoice.getBalanceAmount() != null) {
                                invoice.setBalanceAmount(amount + invoice.getBalanceAmount());
                            } else {
                                invoice.setBalanceAmount(paidAmount + amount);
                            }
                        }

                    } else {
                        if (invoice.getBalanceAmount() != null) {
                            invoice.setBalanceAmount(amount + invoice.getBalanceAmount());
                        } else {
                            invoice.setBalanceAmount(paidAmount + amount);
                        }
                    }


                }
            } else {
                if (invoice.getDeductionAmount() != null) {
                    if (invoice.getDeductionAmount() > 0) {
                        double deductionAmount = invoice.getDeductionAmount();
                        if ((paidAmount + amount) < deductionAmount) {
                            List<Deductions> listDeductions = invoice.getDeductions();
                            if (listDeductions != null) {
                                final double[] tempAmount = {amount};
                                List<Deductions> newDeductions = listDeductions.stream().map(i -> {
                                    if (Objects.equals(i.getPaidAmount(), i.getAmount())) {
                                        return i;
                                    }
                                    if (i.getPaidAmount() < i.getAmount()) {
                                        if (tempAmount[0] > 0) {
                                            double balance = i.getAmount() - i.getPaidAmount();
                                            if (balance > 0) {
                                                if (tempAmount[0] >= balance) {
                                                    i.setPaidAmount(i.getAmount());
                                                    tempAmount[0] = tempAmount[0] - balance;
                                                } else {
                                                    i.setPaidAmount(i.getPaidAmount() + tempAmount[0]);
                                                    tempAmount[0] = 0;
                                                }
                                            }
                                        }
                                    }
                                    return i;
                                }).toList();

                                invoice.setDeductions(newDeductions);
                            }

                        } else {
                            if (deductionAmount > 0) {
                                if (invoice.getDeductions() != null) {
                                    double pendingAmount = invoice.getDeductions().stream().filter(i -> {
                                        if (i.getPaidAmount() != null) {
                                            return !i.getPaidAmount().equals(i.getAmount());
                                        }
                                        return false;
                                    }).mapToDouble(i1 -> i1.getAmount() - i1.getPaidAmount()).sum();
                                    if (pendingAmount > 0) {
                                        double pAmount = 0.0;
                                        if (invoice.getPaidAmount() != null) {
                                            pAmount = invoice.getPaidAmount();
                                        }
                                        AtomicReference<Double> newDeductionAmount = new AtomicReference<>(amount);

                                        List<Deductions> listDeductions = invoice.getDeductions();
                                        List<Deductions> newDeductions = listDeductions.stream().map(i -> {
                                            if (Objects.equals(i.getPaidAmount(), i.getAmount())) {
                                                return i;
                                            }
                                            if (i.getPaidAmount() < i.getAmount()) {
                                                if (newDeductionAmount.get() > 0) {
                                                    double balance = i.getAmount() - i.getPaidAmount();
                                                    if (balance > 0) {
                                                        if (newDeductionAmount.get() >= balance) {
                                                            i.setPaidAmount(i.getAmount());
                                                            newDeductionAmount.set(newDeductionAmount.get() - balance);
                                                        } else {
                                                            i.setPaidAmount(i.getPaidAmount() + newDeductionAmount.get());
                                                            newDeductionAmount.set(0.0);
                                                        }
                                                    }
                                                }
                                            }
                                            return i;
                                        }).toList();

                                        invoice.setDeductions(newDeductions);
//                                        if (newDeductionAmount.get() > 0) {
//                                            if (invoice.getBalanceAmount() != null) {
//                                                invoice.setBalanceAmount(newDeductionAmount.get() + invoice.getBalanceAmount());
//                                            } else {
//                                                invoice.setBalanceAmount(newDeductionAmount.get());
//                                            }
//                                        }
                                    }

                                }

                            }
                        }
                    }
                }
            }
            invoice.setPaymentStatus(status);
            invoice.setUpdatedAt(new Date());
            invoice.setPaidAmount(paidAmount + amount);
            invoice.setUpdatedBy(authentication.getName());
            invoicesV1Repository.save(invoice);
            return 1;
        }
        return 0;
    }

    public ResponseEntity<?> getAllReceiptsByHostelIdOld(String hostelId) {
        List<TransactionV1> listReceipts = transactionService.getAllReceiptsByHostelId(hostelId);
        List<String> customerIds = listReceipts.stream().map(TransactionV1::getCustomerId).toList();
        List<Customers> listCustomers = customersService.getCustomerDetails(customerIds);
        List<String> invoiceIds = listReceipts.stream().map(TransactionV1::getInvoiceId).toList();
        List<InvoicesV1> invoices = invoicesV1Repository.findByInvoiceIdIn(invoiceIds);
        Set<String> bankIds = listReceipts.stream().map(TransactionV1::getBankId).collect(Collectors.toSet());
//        List<BankingV1> listBanks = bankingService.findAllBanksById(bankIds);
        List<BankingV2> listBanks = bankingServiceV2.findAllByBankId(bankIds);


        List<ReceiptsList> receipts = listReceipts.stream().map(item -> new TransactionsListMapper(listCustomers, listBanks, invoices).apply(item)).toList();
        return new ResponseEntity<>(receipts, HttpStatus.OK);
    }

    /**
     * use only for getting booking amount
     *
     * @param customerId
     * @param hostelId
     * @return
     */
    public Double getBookingAmount(String customerId, String hostelId) {
        InvoicesV1 invoiceV1 = invoicesV1Repository.findByCustomerIdAndHostelIdAndInvoiceType(customerId, hostelId, InvoiceType.BOOKING.name());
        if (invoiceV1 != null) {
            if (invoiceV1.getPaidAmount() != null) {
                return invoiceV1.getPaidAmount();
            }
        }
        return 0.0;
    }

    public InvoicesV1 getBookingInvoice(String customerId, String hostelId) {
        return invoicesV1Repository.findByCustomerIdAndHostelIdAndInvoiceType(customerId, hostelId, InvoiceType.BOOKING.name());
    }

    /**
     * this is used only for cancel the booking
     *
     * @param customerId
     * @return
     */
    public InvoicesV1 getInvoiceDetails(String customerId, String hostelId) {
        return invoicesV1Repository.findByCustomerIdAndHostelIdAndInvoiceType(customerId, hostelId, InvoiceType.BOOKING.name());
    }

    public InvoicesV1 getAdvanceInvoiceDetails(String customerId, String hostelId) {
        return invoicesV1Repository.findByCustomerIdAndHostelIdAndInvoiceType(customerId, hostelId, InvoiceType.ADVANCE.name());
    }

    public List<InvoicesV1> getAllAdvanceInvoiceDetails(String customerId, String hostelId) {
        List<String> invoiceTypes = new ArrayList<>();
        invoiceTypes.add(InvoiceType.ADDITIONAL_ADVANCE.name());
        invoiceTypes.add(InvoiceType.ADVANCE.name());
        List<InvoicesV1> listInvoices = invoicesV1Repository.findByCustomerIdAndHostelIdAndInvoiceType(customerId, hostelId, invoiceTypes);
        if (listInvoices == null) {
            listInvoices = new ArrayList<>();
        }
        return listInvoices;
    }

    public String cancelBookingInvoice(InvoicesV1 invoicesV1, String bankId, Date cancelledDate, String referenceNumber, String paymentId) {
        invoicesV1.setPaymentStatus(PaymentStatus.CANCELLED.name());
        invoicesV1.setCancelledDate(cancelledDate);
        invoicesV1.setCancelled(true);
        invoicesV1Repository.save(invoicesV1);

        TransactionV1 transactionV1 = transactionService.cancelBooking(invoicesV1.getCustomerId(), invoicesV1.getInvoiceId(), invoicesV1.getHostelId(), invoicesV1.getTotalAmount(), bankId, paymentId, cancelledDate, referenceNumber);
        return transactionV1.getTransactionId();
    }

    public ResponseEntity<?> generateManualInvoice(String customerId, ManualInvoice manualInvoice) {
        if (!authentication.isAuthenticated()) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        Users users = usersService.findUserByUserId(authentication.getName());
        if (users == null) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        if (!rolesService.checkPermission(users.getRoleId(), Utils.MODULE_ID_INVOICE, Utils.PERMISSION_READ)) {
            return new ResponseEntity<>(Utils.ACCESS_RESTRICTED, HttpStatus.FORBIDDEN);
        }

        Customers customers = customersService.getCustomerInformation(customerId);
        if (customers == null) {
            return new ResponseEntity<>(Utils.INVALID_CUSTOMER_ID, HttpStatus.BAD_REQUEST);
        }
        if (customers.getCurrentStatus().equalsIgnoreCase(CustomerStatus.VACATED.name())) {
            return new ResponseEntity<>(Utils.CANNOT_CREATE_INVOICE_CHECKOUT_CUSTOMERS, HttpStatus.BAD_REQUEST);
        }
        if (customers.getCurrentStatus().equalsIgnoreCase(CustomerStatus.SETTLEMENT_GENERATED.name())) {
            return new ResponseEntity<>(Utils.CANNOT_CREATE_INVOICE_SETTLEMET_CREATED_CUSTOMERS, HttpStatus.BAD_REQUEST);
        }
        HostelV1 hostelV1 = hostelService.getHostelInfo(customers.getHostelId());
        if (hostelV1 == null) {
            return new ResponseEntity<>(Utils.INVALID_HOSTEL_ID, HttpStatus.BAD_REQUEST);
        }
        if (!Utils.checkNullOrEmpty(manualInvoice.invoiceDate())) {
            return new ResponseEntity<>(Utils.INVALID_INVOICE_DATE, HttpStatus.BAD_REQUEST);
        }
        if (!subscriptionService.validateSubscription(hostelV1.getHostelId())) {
            return new ResponseEntity<>(Utils.SUBSCRIPTION_EXPIRED, HttpStatus.FORBIDDEN);
        }


        Date invoiceDate = Utils.stringToDate(manualInvoice.invoiceDate(), Utils.USER_INPUT_DATE_FORMAT);
        BillingDates invoiceBillingDate = hostelService.getBillingRuleOnDate(hostelV1.getHostelId(), invoiceDate);
        BillingDates currentBillingDate = hostelService.getBillingRuleOnDate(hostelV1.getHostelId(), new Date());

        if (currentBillingDate.typeOfBilling().equalsIgnoreCase(BillingType.JOINING_DATE_BASED.name())) {
            return generateManualInvoiceForJoiningBasedTenants(hostelV1.getHostelId(), customers, manualInvoice, users);
        }

        if (currentBillingDate.billingModel().equalsIgnoreCase(BillingModel.POSTPAID.name())) {
            if (Utils.compareWithTwoDates(invoiceDate, currentBillingDate.currentBillStartDate()) >= 0) {
                return new ResponseEntity<>(Utils.CANNOT_CREATE_CURRENT_MONTH_INVOICE_POSTPAID, HttpStatus.BAD_REQUEST);
            }
        }

        List<ItemResponse> items = manualInvoice.items() != null ? manualInvoice.items() : Collections.emptyList();

        Optional<ItemResponse> rentItem = items.stream().filter(item -> com.smartstay.smartstay.ennum.InvoiceItems.RENT.name().equalsIgnoreCase(item.invoiceItem()) || "ROOM RENT".equalsIgnoreCase(item.invoiceItem())).findFirst();

        Double rentAmount = rentItem.map(ItemResponse::amount).orElse(0.0);

        String invoiceNumber = null;
        StringBuilder prefixSuffix = new StringBuilder();
        if (Utils.checkNullOrEmpty(manualInvoice.invoiceNumber())) {
            if (invoicesV1Repository.findByInvoiceNumberAndHostelId(manualInvoice.invoiceNumber(), customers.getHostelId()) != null) {
                return new ResponseEntity<>(Utils.INVOICE_NUMBER_ALREADY_REGISTERED, HttpStatus.BAD_REQUEST);
            } else {
                invoiceNumber = manualInvoice.invoiceNumber();
                prefixSuffix.append(invoiceNumber);
            }
        } else {
            String prefix = "INV";
            com.smartstay.smartstay.dao.BillTemplates templates = templatesService.getTemplateByHostelId(customers.getHostelId());
            if (templates != null && templates.getTemplateTypes() != null) {
                if (!templates.getTemplateTypes().isEmpty()) {
                    BillTemplateType rentTemplateType = templates.getTemplateTypes().stream().filter(i -> i.getInvoiceType().equalsIgnoreCase(BillConfigTypes.RENTAL.name())).findFirst().get();
                    prefix = rentTemplateType.getInvoicePrefix();
                }
                prefixSuffix.append(prefix);
            }
            InvoicesV1 inv = invoicesV1Repository.findLatestInvoiceByPrefix(prefix, hostelV1.getHostelId());
            if (inv != null) {
                String[] prefArr = inv.getInvoiceNumber().split("-");
                if (prefArr.length > 1) {
                    int suffix = Integer.parseInt(prefArr[1]) + 1;
                    prefixSuffix.append("-");
                    if (suffix < 10) {
                        prefixSuffix.append("00");
                        prefixSuffix.append(suffix);
                    } else if (suffix < 100) {
                        prefixSuffix.append("0");
                        prefixSuffix.append(suffix);
                    } else {
                        prefixSuffix.append(suffix);
                    }
                }
            } else {
                prefixSuffix.append("-");
                //this is going to be the first invoice
                prefixSuffix.append("001");
            }

        }

        boolean isCurrentCycle = Utils.compareWithTwoDates(invoiceDate, currentBillingDate.currentBillStartDate()) >= 0;

//        dateStartDate = cal.getTime();
//        Date dateEndDate = Utils.findLastDate(day, cal.getTime());

        if (Utils.compareWithTwoDates(invoiceDate, new Date()) > 0) {
            return new ResponseEntity<>(Utils.FUTURE_DATES_NOT_ALLOWED, HttpStatus.BAD_REQUEST);
        }

        BookingsV1 filteredBooking = bookingsService.getBookingByCustomerIdAndDate(customerId, invoiceDate, invoiceBillingDate.currentBillEndDate());
        if (filteredBooking == null) {
            return new ResponseEntity<>(Utils.CUSTOMER_NOT_CHECKED_IN_DATE, HttpStatus.BAD_REQUEST);
        }

        List<InvoicesV1> previousInvoices = invoicesV1Repository.findInvoiceByCustomerIdAndDate(customerId, invoiceBillingDate.currentBillStartDate(), invoiceBillingDate.currentBillEndDate());
        if (previousInvoices != null) {
            if (!previousInvoices.isEmpty()) {
                return new ResponseEntity<>(Utils.INVOICE_ALREADY_PRESENT, HttpStatus.BAD_REQUEST);
            }
        }

        Date invoiceStartDate = null;
        Date invoiceEndDate = null;
        Date invoiceDueDate = null;

        if (Utils.compareWithTwoDates(filteredBooking.getJoiningDate(), invoiceBillingDate.currentBillStartDate()) <= 0) {
            invoiceStartDate = invoiceBillingDate.currentBillStartDate();
            invoiceDueDate = Utils.addDaysToDate(invoiceStartDate, invoiceBillingDate.dueDays() - 1);
        } else {
            invoiceStartDate = filteredBooking.getJoiningDate();
            invoiceDueDate = Utils.addDaysToDate(filteredBooking.getJoiningDate(), invoiceBillingDate.dueDays() - 1);
        }


        if (filteredBooking.getLeavingDate() == null) {
            invoiceEndDate = invoiceBillingDate.currentBillEndDate();
        } else if (Utils.compareWithTwoDates(filteredBooking.getLeavingDate(), invoiceBillingDate.currentBillEndDate()) >= 0) {
            invoiceEndDate = invoiceBillingDate.currentBillEndDate();
        } else if (Utils.compareWithTwoDates(filteredBooking.getLeavingDate(), invoiceBillingDate.currentBillEndDate()) >= 0) {
            invoiceEndDate = filteredBooking.getLeavingDate();
        } else {
            invoiceEndDate = invoiceBillingDate.currentBillEndDate();
        }

        long noOfDaysOnThatMonth = Utils.findNumberOfDays(invoiceBillingDate.currentBillStartDate(), invoiceBillingDate.currentBillEndDate());
        long noOfDaysStayed = Utils.findNumberOfDays(invoiceStartDate, invoiceEndDate);
        double invoiceAmount = 0.0;

        if (noOfDaysOnThatMonth == noOfDaysStayed) {
            invoiceAmount = rentAmount;
        } else {
            double rentPerDay = rentAmount / noOfDaysOnThatMonth;
            invoiceAmount = rentPerDay * noOfDaysStayed;
        }

        double totalAmount = 0.0;
        InvoicesV1 invoicesV1 = new InvoicesV1();
        List<InvoiceItems> listInvoicesItems = new ArrayList<>();
        for (ItemResponse item : manualInvoice.items()) {
            InvoiceItems invoiceItem = new InvoiceItems();
            String itemName = item.invoiceItem().trim().toUpperCase();
            if (itemName.equalsIgnoreCase("EB")) {
                invoiceItem.setAmount(Utils.roundOffWithTwoDigit(item.amount()));
                invoiceItem.setInvoiceItem(com.smartstay.smartstay.ennum.InvoiceItems.EB.name());
            } else if (itemName.equalsIgnoreCase("RENT") || itemName.equalsIgnoreCase("ROOM RENT")) {
                invoiceItem.setAmount(Utils.roundOffWithTwoDigit(invoiceAmount));
                invoiceItem.setInvoiceItem(com.smartstay.smartstay.ennum.InvoiceItems.RENT.name());
            } else if (itemName.equalsIgnoreCase("AMENITY")) {
                invoiceItem.setAmount(Utils.roundOffWithTwoDigit(item.amount()));
                invoiceItem.setInvoiceItem(com.smartstay.smartstay.ennum.InvoiceItems.AMENITY.name());
            } else {
                invoiceItem.setAmount(Utils.roundOffWithTwoDigit(item.amount()));
                invoiceItem.setInvoiceItem(com.smartstay.smartstay.ennum.InvoiceItems.OTHERS.name());
                invoiceItem.setOtherItem(item.invoiceItem());
            }
            if (item.amount() != null) {
                if (itemName.equalsIgnoreCase("RENT") || itemName.equalsIgnoreCase("ROOM RENT")) {
                    totalAmount = totalAmount + invoiceAmount;
                } else {
                    totalAmount = totalAmount + item.amount();
                }
            }
            invoiceItem.setInvoice(invoicesV1);
            listInvoicesItems.add(invoiceItem);
        }

        invoicesV1.setDeductions(null);
        invoicesV1.setDeductionAmount(0.0);
        invoicesV1.setSubTotal(Utils.roundOfDouble(totalAmount));
        invoicesV1.setInvoiceNumber(prefixSuffix.toString());
        invoicesV1.setBasePrice(Utils.roundOfDouble(totalAmount));
        invoicesV1.setCustomerId(customerId);
        invoicesV1.setHostelId(customers.getHostelId());
        invoicesV1.setInvoiceType(InvoiceType.RENT.name());
        invoicesV1.setCustomerMailId(customers.getEmailId());
        invoicesV1.setCustomerMobile(customers.getMobile());
//        invoicesV1.setEbAmount(ebAmount);
        invoicesV1.setTotalAmount(Utils.roundOfDouble(totalAmount));
        invoicesV1.setPayableAmount(Utils.roundOffWithTwoDigit(totalAmount));
        invoicesV1.setInvoiceAmount(Utils.roundOffWithTwoDigit(totalAmount));
        invoicesV1.setGst(0.0);
        invoicesV1.setCgst(0.0);
        invoicesV1.setSgst(0.0);
        invoicesV1.setGstPercentile(0.0);

        if (isCurrentCycle) {
            invoicesV1.setPaymentStatus(PaymentStatus.PENDING.name());
            invoicesV1.setPaidAmount(0.0);
        } else {
            invoicesV1.setPaymentStatus(PaymentStatus.PAID.name());
            invoicesV1.setPaidAmount(Utils.roundOfDouble(totalAmount));
        }
        invoicesV1.setOthersDescription("");
        invoicesV1.setInvoiceMode(InvoiceMode.MANUAL.name());
        invoicesV1.setCreatedBy(authentication.getName());
        invoicesV1.setInvoiceDate(invoiceDate);
        invoicesV1.setInvoiceGeneratedDate(new Date());
        invoicesV1.setInvoiceStartDate(Utils.convertToTimeStamp(invoiceStartDate));
        invoicesV1.setInvoiceDueDate(Utils.convertToTimeStamp(invoiceDueDate));
        invoicesV1.setInvoiceEndDate(Utils.convertToTimeStamp(invoiceEndDate));
        invoicesV1.setCreatedAt(new Date());
        invoicesV1.setCancelled(false);

        invoicesV1.setInvoiceItems(listInvoicesItems);

        InvoicesV1 invoicesV11 = invoicesV1Repository.save(invoicesV1);
        usersService.addUserLog(hostelV1.getHostelId(), invoicesV11.getInvoiceId(), ActivitySource.INVOICE, ActivitySourceType.MANUAL_BILL, users);
        return new ResponseEntity<>(Utils.CREATED, HttpStatus.CREATED);


    }

    private ResponseEntity<?> generateManualInvoiceForJoiningBasedTenants(String hostelId, Customers customers, ManualInvoice manualInvoice, Users users) {
        BookingsV1 bookingsV1 = bookingsService.getBookingsByCustomerId(customers.getCustomerId());
        BillingDates currentBillStartAndEndDates = hostelService.getJoiningBasedCurrentMonthBillingDate(customers.getJoiningDate(), hostelId, new Date());

        Date requestedInvoiceDate = Utils.stringToDate(manualInvoice.invoiceDate().replaceAll("/", "-"), Utils.USER_INPUT_DATE_FORMAT);
        BillingDates billingDatesForRequestedDate = hostelService.getJoiningBasedCurrentMonthBillingDate(customers.getJoiningDate(), hostelId, requestedInvoiceDate);

        if (Utils.compareWithTwoDates(billingDatesForRequestedDate.currentBillStartDate(), bookingsV1.getJoiningDate()) < 0) {
            System.out.println(Utils.CUSTOMER_NOT_CHECKED_IN_DATE);
            return new ResponseEntity<>(Utils.CUSTOMER_NOT_CHECKED_IN_DATE, HttpStatus.BAD_REQUEST);
        }

        List<String> invoiceTypes = new ArrayList<>();
        invoiceTypes.add(InvoiceType.RENT.name());
        List<InvoicesV1> invoicesForSelectedDate = invoicesV1Repository.findInvoicesByCustomerIdAndTypeInAndDate(customers.getCustomerId(), invoiceTypes, billingDatesForRequestedDate.currentBillStartDate(), billingDatesForRequestedDate.currentBillEndDate());

        if (!invoicesForSelectedDate.isEmpty()) {
            return new ResponseEntity<>(Utils.INVOICE_ALREADY_PRESENT, HttpStatus.BAD_REQUEST);
        }


        List<ItemResponse> items = manualInvoice.items() != null ? manualInvoice.items() : Collections.emptyList();

        Optional<ItemResponse> rentItem = items.stream().filter(item -> com.smartstay.smartstay.ennum.InvoiceItems.RENT.name().equalsIgnoreCase(item.invoiceItem()) || "ROOM RENT".equalsIgnoreCase(item.invoiceItem())).findFirst();

        Double rentAmount = rentItem.map(ItemResponse::amount).orElse(0.0);

        String invoiceNumber = null;
        StringBuilder prefixSuffix = new StringBuilder();
        if (Utils.checkNullOrEmpty(manualInvoice.invoiceNumber())) {
            if (invoicesV1Repository.findByInvoiceNumberAndHostelId(manualInvoice.invoiceNumber(), customers.getHostelId()) != null) {
                return new ResponseEntity<>(Utils.INVOICE_NUMBER_ALREADY_REGISTERED, HttpStatus.BAD_REQUEST);
            } else {
                invoiceNumber = manualInvoice.invoiceNumber();
                prefixSuffix.append(invoiceNumber);
            }
        } else {
            String prefix = "INV";
            com.smartstay.smartstay.dao.BillTemplates templates = templatesService.getTemplateByHostelId(customers.getHostelId());
            if (templates != null && templates.getTemplateTypes() != null) {
                if (!templates.getTemplateTypes().isEmpty()) {
                    BillTemplateType rentTemplateType = templates.getTemplateTypes().stream().filter(i -> i.getInvoiceType().equalsIgnoreCase(BillConfigTypes.RENTAL.name())).findFirst().get();
                    prefix = rentTemplateType.getInvoicePrefix();
                }
                prefixSuffix.append(prefix);
            }
            InvoicesV1 inv = invoicesV1Repository.findLatestInvoiceByPrefix(prefix, hostelId);
            if (inv != null) {
                String[] prefArr = inv.getInvoiceNumber().split("-");
                if (prefArr.length > 1) {
                    int suffix = Integer.parseInt(prefArr[1]) + 1;
                    prefixSuffix.append("-");
                    if (suffix < 10) {
                        prefixSuffix.append("00");
                        prefixSuffix.append(suffix);
                    } else if (suffix < 100) {
                        prefixSuffix.append("0");
                        prefixSuffix.append(suffix);
                    } else {
                        prefixSuffix.append(suffix);
                    }
                }
            } else {
                prefixSuffix.append("-");
                //this is going to be the first invoice
                prefixSuffix.append("001");
            }

        }

        if (Utils.compareWithTwoDates(requestedInvoiceDate, new Date()) > 0) {
            return new ResponseEntity<>(Utils.FUTURE_DATES_NOT_ALLOWED, HttpStatus.BAD_REQUEST);
        }

        BookingsV1 filteredBooking = bookingsService.getBookingByCustomerIdAndDate(customers.getCustomerId(), billingDatesForRequestedDate.currentBillStartDate(), billingDatesForRequestedDate.currentBillEndDate());
        if (filteredBooking == null) {
            return new ResponseEntity<>(Utils.CUSTOMER_NOT_CHECKED_IN_DATE, HttpStatus.BAD_REQUEST);
        }

        List<InvoicesV1> previousInvoices = invoicesV1Repository.findInvoiceByCustomerIdAndDate(customers.getCustomerId(), billingDatesForRequestedDate.currentBillStartDate(), billingDatesForRequestedDate.currentBillEndDate());
        if (previousInvoices != null) {
            if (!previousInvoices.isEmpty()) {
                return new ResponseEntity<>(Utils.INVOICE_ALREADY_PRESENT, HttpStatus.BAD_REQUEST);
            }
        }

        boolean isCurrentCycle = Utils.compareWithTwoDates(currentBillStartAndEndDates.currentBillStartDate(), billingDatesForRequestedDate.currentBillStartDate()) <= 0;

        double totalAmount = 0.0;
        InvoicesV1 invoicesV1 = new InvoicesV1();
        List<InvoiceItems> listInvoicesItems = new ArrayList<>();
        for (ItemResponse item : manualInvoice.items()) {
            InvoiceItems invoiceItem = new InvoiceItems();
            String itemName = item.invoiceItem().trim().toUpperCase();
            if (itemName.equalsIgnoreCase("EB")) {
                invoiceItem.setAmount(item.amount());
                invoiceItem.setInvoiceItem(com.smartstay.smartstay.ennum.InvoiceItems.EB.name());
            } else if (itemName.equalsIgnoreCase("RENT") || itemName.equalsIgnoreCase("ROOM RENT")) {
                invoiceItem.setAmount(rentAmount);
                invoiceItem.setInvoiceItem(com.smartstay.smartstay.ennum.InvoiceItems.RENT.name());
            } else if (itemName.equalsIgnoreCase("AMENITY")) {
                invoiceItem.setAmount(item.amount());
                invoiceItem.setInvoiceItem(com.smartstay.smartstay.ennum.InvoiceItems.AMENITY.name());
            } else {
                invoiceItem.setAmount(item.amount());
                invoiceItem.setInvoiceItem(com.smartstay.smartstay.ennum.InvoiceItems.OTHERS.name());
                invoiceItem.setOtherItem(item.invoiceItem());
            }
            if (item.amount() != null) {
                if (itemName.equalsIgnoreCase("RENT") || itemName.equalsIgnoreCase("ROOM RENT")) {
                    totalAmount = totalAmount + rentAmount;
                } else {
                    totalAmount = totalAmount + item.amount();
                }
            }
            invoiceItem.setInvoice(invoicesV1);
            listInvoicesItems.add(invoiceItem);
        }

        invoicesV1.setSubTotal(Utils.roundOfDouble(totalAmount));
        invoicesV1.setDeductions(null);
        invoicesV1.setDeductionAmount(0.0);
        invoicesV1.setInvoiceNumber(prefixSuffix.toString());
        invoicesV1.setBasePrice(Utils.roundOfDouble(totalAmount));
        invoicesV1.setCustomerId(customers.getCustomerId());
        invoicesV1.setHostelId(hostelId);
        invoicesV1.setInvoiceType(InvoiceType.RENT.name());
        invoicesV1.setCustomerMailId(customers.getEmailId());
        invoicesV1.setCustomerMobile(customers.getMobile());
//        invoicesV1.setEbAmount(ebAmount);
        invoicesV1.setTotalAmount(Utils.roundOfDouble(totalAmount));
        invoicesV1.setInvoiceAmount(Utils.roundOffWithTwoDigit(totalAmount));
        invoicesV1.setPayableAmount(Utils.roundOffWithTwoDigit(totalAmount));
        invoicesV1.setGst(0.0);
        invoicesV1.setCgst(0.0);
        invoicesV1.setSgst(0.0);
        invoicesV1.setGstPercentile(0.0);

        if (isCurrentCycle) {
            invoicesV1.setPaymentStatus(PaymentStatus.PENDING.name());
            invoicesV1.setPaidAmount(0.0);
        } else {
            invoicesV1.setPaymentStatus(PaymentStatus.PAID.name());
            invoicesV1.setPaidAmount(Utils.roundOfDouble(totalAmount));
        }

        invoicesV1.setOthersDescription("");
        invoicesV1.setInvoiceMode(InvoiceMode.MANUAL.name());
        invoicesV1.setCreatedBy(authentication.getName());
        invoicesV1.setInvoiceGeneratedDate(new Date());
        invoicesV1.setInvoiceDate(billingDatesForRequestedDate.currentBillStartDate());
        invoicesV1.setInvoiceStartDate(Utils.convertToTimeStamp(billingDatesForRequestedDate.currentBillStartDate()));
        invoicesV1.setInvoiceDueDate(Utils.convertToTimeStamp(billingDatesForRequestedDate.dueDate()));
        invoicesV1.setInvoiceEndDate(Utils.convertToTimeStamp(billingDatesForRequestedDate.currentBillEndDate()));
        invoicesV1.setCancelled(false);

        invoicesV1.setInvoiceItems(listInvoicesItems);

        InvoicesV1 invoicesV11 = invoicesV1Repository.save(invoicesV1);
        usersService.addUserLog(hostelId, invoicesV11.getInvoiceId(), ActivitySource.INVOICE, ActivitySourceType.MANUAL_BILL, users);
        return new ResponseEntity<>(Utils.CREATED, HttpStatus.CREATED);
    }

    public List<InvoicesV1> listAllUnpaidInvoices(String customerId, String hostelId) {
        return invoicesV1Repository
                .findByHostelIdAndCustomerIdAndPaymentStatusNotIgnoreCaseAndIsCancelledFalse
                        (hostelId, customerId, PaymentStatus.PAID.name())
                .stream()
                .filter(i -> !i.getInvoiceType().equalsIgnoreCase(InvoiceType.SETTLEMENT.name()))
                .toList();
    }

    List<InvoicesV1> listAllOldUnpaidInvoices(String customerId, String hostelId) {
        BillingDates billingDates = hostelService.getCurrentBillStartAndEndDates(hostelId);
        return invoicesV1Repository.findOldRentalPendingInvoicesExcludeCurrentMonth(customerId, hostelId, billingDates.currentBillStartDate()).stream().filter(i -> !i.getInvoiceType().equalsIgnoreCase(InvoiceType.SETTLEMENT.name())).toList();
    }

    public InvoicesV1 getCurrentMonthInvoice(String customerId) {
        return invoicesV1Repository.findLatestInvoiceByCustomerId(customerId);
    }

    public ResponseEntity<?> getInvoiceDetailsByInvoiceId(String hostelId, String invoiceId) {
        if (!authentication.isAuthenticated()) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        Users users = usersService.findUserByUserId(authentication.getName());
        if (users == null) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        if (!rolesService.checkPermission(users.getRoleId(), Utils.MODULE_ID_INVOICE, Utils.PERMISSION_READ)) {
            return new ResponseEntity<>(Utils.ACCESS_RESTRICTED, HttpStatus.FORBIDDEN);
        }
        HostelV1 hostelV1 = hostelService.getHostelInfo(hostelId);
        if (hostelV1 == null) {
            return new ResponseEntity<>(Utils.INVALID_HOSTEL_ID, HttpStatus.BAD_REQUEST);
        }
        if (!userHostelService.checkHostelAccess(users.getUserId(), hostelId)) {
            return new ResponseEntity<>(Utils.RESTRICTED_HOSTEL_ACCESS, HttpStatus.BAD_REQUEST);
        }

        InvoicesV1 invoicesV1 = invoicesV1Repository.findById(invoiceId).orElse(null);
        if (invoicesV1 == null) {
            return new ResponseEntity<>(Utils.INVALID_INVOICE_ID, HttpStatus.BAD_REQUEST);
        }

        Double deductionAmount = 0.0;
        String paymentStatus = null;
        String cancelledOn = null;
        if (invoicesV1.getPaymentStatus() != null) {
            paymentStatus = InvoiceUtils.getInvoicePaymentStatusByStatus(invoicesV1.getPaymentStatus());
        }

        if (invoicesV1.isCancelled()) {
            paymentStatus = "Cancelled";
            if (invoicesV1.getCancelledDate() != null) {
                cancelledOn = Utils.dateToString(invoicesV1.getCancelledDate());
            }
        }

        StringBuilder invoiceMonth = new StringBuilder();
        StringBuilder invoiceRentalPeriod = new StringBuilder();

        String hostelPhone = null;
        String hostelEmail = null;
        String invoiceType = "Rent";
        String invoiceDate = null;
        StringBuilder hostelFullAddress = new StringBuilder();
        String invoiceSignatureUrl = null;
        String hostelLogo = null;

        if (invoicesV1.getInvoiceDate() != null) {
            invoiceDate = Utils.dateToString(invoicesV1.getInvoiceDate());
        } else {
            invoiceDate = Utils.dateToString(invoicesV1.getInvoiceStartDate());
        }

        if (invoicesV1.getInvoiceType().equalsIgnoreCase(InvoiceType.ADVANCE.name())) {
            invoiceType = "Advance";
        } else if (invoicesV1.getInvoiceType().equalsIgnoreCase(InvoiceType.BOOKING.name())) {
            invoiceType = "Booking";
        }

        if (hostelV1.getHouseNo() != null && !hostelV1.getHouseNo().trim().equalsIgnoreCase("")) {
            hostelFullAddress.append(hostelV1.getHouseNo());
            hostelFullAddress.append(", ");
        }
        if (hostelV1.getStreet() != null && !hostelV1.getStreet().trim().equalsIgnoreCase("")) {
            hostelFullAddress.append(hostelV1.getStreet());
            hostelFullAddress.append(", ");
        }
        if (hostelV1.getCity() != null && !hostelV1.getCity().trim().equalsIgnoreCase("")) {
            hostelFullAddress.append(hostelV1.getCity());
            hostelFullAddress.append(", ");
        }
        if (hostelV1.getState() != null && !hostelV1.getState().trim().equalsIgnoreCase("")) {
            hostelFullAddress.append(hostelV1.getState());
            hostelFullAddress.append("-");
        }
        if (hostelV1.getPincode() != 0) {
            hostelFullAddress.append(hostelV1.getPincode());
        }

        if (invoicesV1.getInvoiceType().equalsIgnoreCase(InvoiceType.RENT.name()) || invoicesV1.getInvoiceType().equalsIgnoreCase(InvoiceType.REASSIGN_RENT.name())) {
            invoiceRentalPeriod.append(Utils.dateToDateMonth(invoicesV1.getInvoiceStartDate()));
            invoiceRentalPeriod.append("-");
            invoiceRentalPeriod.append(Utils.dateToDateMonth(invoicesV1.getInvoiceEndDate()));
            BillingDates billingDates = hostelService.getBillingRuleOnDate(hostelId, invoicesV1.getInvoiceStartDate());
            if (billingDates != null) {
                invoiceMonth.append(Utils.dateToMonth(billingDates.currentBillStartDate()));
            }
        }

        AccountDetails accountDetails = null;
        ConfigInfo signatureInfo = null;
        com.smartstay.smartstay.dao.BillTemplates hostelTemplates = templatesService.getTemplateByHostelId(hostelId);
        if (hostelTemplates != null) {
            if (!hostelTemplates.isMobileCustomized()) {
                hostelPhone = hostelTemplates.getMobile();
            } else {
                if (invoicesV1.getInvoiceType().equalsIgnoreCase(InvoiceType.ADVANCE.name()) || invoicesV1.getInvoiceType().equalsIgnoreCase(InvoiceType.BOOKING.name()) || invoicesV1.getInvoiceType().equalsIgnoreCase(InvoiceType.ADDITIONAL_ADVANCE.name())) {
                    hostelPhone = hostelTemplates.getTemplateTypes().stream().filter(item -> item.getInvoiceType().equalsIgnoreCase(BillConfigTypes.ADVANCE.name())).map(BillTemplateType::getInvoicePhoneNumber).toList().getFirst();
                } else {
                    hostelPhone = hostelTemplates.getTemplateTypes().stream().filter(item -> item.getInvoiceType().equalsIgnoreCase(BillConfigTypes.RENTAL.name())).map(BillTemplateType::getInvoicePhoneNumber).toList().getFirst();
                }

            }

            if (!hostelTemplates.isEmailCustomized()) {
                hostelEmail = hostelTemplates.getEmailId();
            } else {
                if (invoicesV1.getInvoiceType().equalsIgnoreCase(InvoiceType.ADVANCE.name()) || invoicesV1.getInvoiceType().equalsIgnoreCase(InvoiceType.BOOKING.name()) || invoicesV1.getInvoiceType().equalsIgnoreCase(InvoiceType.ADDITIONAL_ADVANCE.name())) {
                    hostelEmail = hostelTemplates.getTemplateTypes().stream().filter(item -> item.getInvoiceType().equalsIgnoreCase(BillConfigTypes.ADVANCE.name())).map(BillTemplateType::getInvoiceMailId).toList().getFirst();
                } else {
                    hostelEmail = hostelTemplates.getTemplateTypes().stream().filter(item -> item.getInvoiceType().equalsIgnoreCase(BillConfigTypes.RENTAL.name())).map(BillTemplateType::getInvoiceMailId).toList().getFirst();
                }
            }

            BillTemplateType templateType = null;

            if (invoicesV1.getInvoiceType().equalsIgnoreCase(InvoiceType.ADVANCE.name()) || invoicesV1.getInvoiceType().equalsIgnoreCase(InvoiceType.ADDITIONAL_ADVANCE.name())) {
                templateType = hostelTemplates.getTemplateTypes().stream().filter(item -> item.getInvoiceType().equalsIgnoreCase(BillConfigTypes.ADVANCE.name())).toList().getFirst();
            } else {
                templateType = hostelTemplates.getTemplateTypes().stream().filter(item -> item.getInvoiceType().equalsIgnoreCase(BillConfigTypes.RENTAL.name())).toList().getFirst();
            }

            if (!hostelTemplates.isSignatureCustomized()) {
                invoiceSignatureUrl = hostelTemplates.getDigitalSignature();
            } else {
                invoiceSignatureUrl = templateType.getInvoiceSignatureUrl();
            }
            if (!hostelTemplates.isLogoCustomized()) {
                hostelLogo = hostelTemplates.getHostelLogo();
            } else {
                hostelLogo = templateType.getInvoiceLogoUrl();
            }

            if (templateType.getBankAccountId() != null) {
                BankingV1 bankingV1 = bankingService.getBankDetails(templateType.getBankAccountId());
                accountDetails = new AccountDetails(bankingV1.getAccountNumber(), bankingV1.getIfscCode(), bankingV1.getBankName(), bankingV1.getUpiId(), templateType.getQrCode());
            } else {
                accountDetails = new AccountDetails(null, null, null, null, templateType.getQrCode());
            }


            signatureInfo = new ConfigInfo(templateType.getInvoiceTermsAndCondition(), invoiceSignatureUrl, hostelLogo, hostelFullAddress.toString(), templateType.getInvoiceTemplateColor(), templateType.getInvoiceNotes(), invoiceType);
        }

        Customers customers = customersService.getCustomerInformation(invoicesV1.getCustomerId());
        CustomerInfo customerInfo = null;
        if (customers != null) {
            StringBuilder fullName = new StringBuilder();
            StringBuilder fullAddress = new StringBuilder();
            if (customers.getFirstName() != null) {
                fullName.append(customers.getFirstName());
            }
            if (customers.getLastName() != null && !customers.getLastName().trim().equalsIgnoreCase("")) {
                fullName.append(" ");
                fullName.append(customers.getLastName());
            }
            fullAddress.append(com.smartstay.smartstay.util.AddressUtils.formatCustomerAddress(customers.getHouseNo(),
                    customers.getStreet(), customers.getCity(), customers.getState(), customers.getPincode()));

            customerInfo = new CustomerInfo(customers.getFirstName(), customers.getLastName(), fullName.toString(), com.smartstay.smartstay.util.CustomerUtils.getProfilePic(customers), NameUtils.getInitials(customers.getFirstName(), customers.getLastName()), customers.getCustomerId(), customers.getMobile(), customers.getCountryCode(), fullAddress.toString(), Utils.dateToString(customers.getJoiningDate()));
        }

        StayInfo stayInfo = null;
        CustomersBedHistory bedHistory = null;

        if (invoicesV1.getInvoiceType().equalsIgnoreCase(InvoiceType.BOOKING.name())) {
            bedHistory = customersBedHistoryService.getCustomerBookedBed(invoicesV1.getCustomerId());
        } else {
            bedHistory = customersBedHistoryService.getCustomerBedByStartDate(customers.getCustomerId(), invoicesV1.getInvoiceStartDate(), invoicesV1.getInvoiceEndDate());
        }
        if (bedHistory != null) {
            BedDetails bedDetails = bedService.getBedDetails(bedHistory.getBedId());
            if (bedDetails != null) {
                stayInfo = new StayInfo(bedDetails.getBedName(), bedDetails.getFloorName(), bedDetails.getRoomName(), hostelV1.getHostelName());
            }
        }

        boolean isInvoicesAvailableForRedeem = false;
        double availableCreditAmount = 0.0;
        boolean isAdvanceAvailableForRedeem = false;
        boolean canApplyToOtherInvoice = false;
        Double availableAdvanceAmount = 0.0;


        InvoicesV1 bookingInvoice = invoicesV1Repository.findBookingInvoice(hostelId, customers.getCustomerId());
        if (bookingInvoice != null) {
            if (bookingInvoice.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PAID.name())) {
                if (bookingInvoice.getBalanceAmount() != null) {
                    if (bookingInvoice.getBalanceAmount() > 0) {
                        isInvoicesAvailableForRedeem = true;
                        availableCreditAmount = bookingInvoice.getBalanceAmount();
                    }
                }
            }
        }

        List<InvoicesV1> advanceInvoices = invoicesV1Repository.findAdditionalAdvanceInvoiceByCustomerId(customers.getCustomerId());
        if (advanceInvoices != null) {
            boolean canApply = advanceInvoices.stream()
                    .anyMatch(i ->
                            (i.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PAID.name())
                                    || i.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PARTIAL_PAYMENT.name()))
                                    && i.getBalanceAmount() != null
                                    && i.getBalanceAmount() > 0
                    );

            canApplyToOtherInvoice = canApply;
            InvoicesV1 selectedAdvanceInvoice = advanceInvoices
                    .stream()
                    .filter(i -> i.getInvoiceId().equalsIgnoreCase(invoicesV1.getInvoiceId()))
                    .findFirst()
                    .orElse(null);

            if (selectedAdvanceInvoice == null) {
                canApplyToOtherInvoice = false;
                if (canApply) {
                    isAdvanceAvailableForRedeem = true;
                    availableAdvanceAmount = advanceInvoices
                            .stream()
                            .mapToDouble(i -> {
                                if (i.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PAID.name()) || i.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PARTIAL_PAYMENT.name())) {
                                    if (i.getBalanceAmount() != null && i.getBalanceAmount() > 0) {
                                        return i.getBalanceAmount();
                                    }
                                }
                                return 0.0;
                            })
                            .sum();
                }
//                if (advanceInvoices.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PAID.name()) || advanceInvoices.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PARTIAL_PAYMENT.name())) {
//                    if (advanceInvoices.getBalanceAmount() != null && advanceInvoices.getBalanceAmount() > 0) {
//                        isAdvanceAvailableForRedeem = true;
//                        availableAdvanceAmount = advanceInvoices.getBalanceAmount();
//                    }
//                }
            }
        }

        if (canApplyToOtherInvoice) {
            List<InvoicesV1> unpaidRentInvoices = findUnpaidInvoices(customers.getCustomerId()).stream().filter(i -> i.getInvoiceType().equalsIgnoreCase(InvoiceType.RENT.name()) || i.getInvoiceType().equalsIgnoreCase(InvoiceType.REASSIGN_RENT.name())).toList();
            if (unpaidRentInvoices.isEmpty()) {
                canApplyToOtherInvoice = false;
            }
        }

        if (isInvoicesAvailableForRedeem) {
            if (invoicesV1.isCancelled()) {
                isInvoicesAvailableForRedeem = false;
                availableCreditAmount = 0.0;
            }
            if (invoicesV1.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PAID.name())) {
                isInvoicesAvailableForRedeem = false;
                availableCreditAmount = 0.0;
            }

        }

        if (isAdvanceAvailableForRedeem) {
            if (invoicesV1.isCancelled()) {
                isAdvanceAvailableForRedeem = false;
                availableCreditAmount = 0.0;
            }

            InvoicesV1 selectedAdvanceInvoice = advanceInvoices
                    .stream()
                    .filter(i -> i.getInvoiceId().equalsIgnoreCase(invoicesV1.getInvoiceId()))
                    .findFirst()
                    .orElse(null);

            if (selectedAdvanceInvoice == null) {
                if (invoicesV1.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PAID.name())) {
                    isAdvanceAvailableForRedeem = false;
                    availableCreditAmount = 0.0;
                }
            }

        }


        if (invoicesV1.getInvoiceType().equalsIgnoreCase(InvoiceType.SETTLEMENT.name())) {

            SettlementItems settlementItems = settlementItemService.getSettlemtItems(invoiceId);
            if (settlementItems != null) {
                return getSettlementInvoiceDetails(settlementItems, signatureInfo, stayInfo, accountDetails, customerInfo, invoicesV1, hostelV1);
            }
            double paidAmount = transactionService.findPaidAmountForInvoice(invoiceId);

            double balanceAmount = invoicesV1.getTotalAmount() - paidAmount;
            if (invoicesV1.getTotalAmount() < 0) {
                balanceAmount = invoicesV1.getTotalAmount() + paidAmount;
            }
            List<String> invoicesList = invoicesV1.getCancelledInvoices();
            List<com.smartstay.smartstay.responses.invoices.InvoiceItems> listInvoiceItems = new ArrayList<>();
            listInvoiceItems.add(new com.smartstay.smartstay.responses.invoices.InvoiceItems(invoicesV1.getInvoiceNumber(), InvoiceType.SETTLEMENT.name(), invoicesV1.getBasePrice()));
            List<Deductions> listDeductions = invoicesV1.getInvoiceItems().stream().map(i -> {
                Deductions d = new Deductions();
                if (i.getInvoiceItem().equalsIgnoreCase(com.smartstay.smartstay.ennum.InvoiceItems.OTHERS.name())) {
                    if (i.getOtherItem() != null) {
                        i.setInvoiceItem(i.getOtherItem());
                    }
                } else {
                    i.setInvoiceItem(i.getInvoiceItem());
                }
                d.setType(i.getInvoiceItem());
                d.setAmount(i.getAmount());

                return d;
            }).toList();

            double totalDeductionAmount = invoicesV1.getInvoiceItems().stream().mapToDouble(InvoiceItems::getAmount).sum();

            double discountedAmount = 0.0;
            double discountedPercentage = 0.0;
            String discountReason = null;
            if (invoicesV1.isDiscounted()) {
                com.smartstay.smartstay.dto.invoices.InvoiceDiscounts invoiceDiscounts = invoiceDiscountService.getInvoiceDiscounts(hostelId, invoiceId);
                if (invoiceDiscounts != null) {
                    discountedAmount = invoiceDiscounts.discountAmount();
                    discountedPercentage = invoiceDiscounts.discountPercentage();
                    discountReason = invoiceDiscounts.reason();
                }
            }

            Double total1 = 0.0;
            Double total2 = 0.0;
            if (invoicesV1.getBasePrice() != null) {
                total1 = invoicesV1.getBasePrice() - totalDeductionAmount;
                total2 = totalDeductionAmount;

            }

            double invoiceAmount = invoicesV1.getInvoiceAmount();
            double payableAmount = invoicesV1.getPayableAmount();
            double differenceAmount = Utils.roundOffWithTwoDigit(payableAmount - invoiceAmount);

            InvoiceInfo invoiceInfo = new InvoiceInfo(invoicesV1.getInvoiceId(),
                    invoiceDate,
                    Utils.roundOffWithTwoDigit(invoicesV1.getBasePrice()),
                    0.0, 0.0,
                    Utils.roundOffWithTwoDigit(invoicesV1.getTotalAmount()),
                    invoiceAmount,
                    payableAmount,
                    differenceAmount,
                    Utils.roundOffWithTwoDigit(paidAmount),
                    Utils.roundOffWithTwoDigit(balanceAmount),
                    Utils.roundOffWithTwoDigit(discountedAmount),
                    discountedPercentage,
                    invoiceRentalPeriod.toString(),
                    invoiceMonth.toString(), paymentStatus, invoicesV1.getInvoiceMode(),
                    invoicesV1.getInvoiceType(),
                    null,
                    null,
                    null,
                    invoicesV1.isCancelled(),
                    cancelledOn,
                    invoicesV1.isDiscounted(),
                    discountReason,
                    Utils.roundOffWithTwoDigit(totalDeductionAmount), false, false,
                    total1,
                    total2,
                    0.0,
                    false,
                    false,
                    0.0,
                    listInvoiceItems,
                    listDeductions,
                    null,
                    null,
                    null);
            List<InvoiceSummary> invoiceSummaries = invoicesV1Repository.findInvoiceSummariesByHostelId(hostelId, invoicesList);
            Map<String, List<InvoiceRefundHistory>> historyMap = getFinalSettlementHistoryList(invoicesV1, invoiceSummaries);
            FinalSettlementResponse finalSettlementResponse = new FinalSettlementResponse(invoicesV1.getInvoiceNumber(), invoicesV1.getInvoiceId(), Utils.dateToString(invoicesV1.getInvoiceStartDate()), Utils.dateToString(invoicesV1.getInvoiceDueDate()), hostelEmail, hostelPhone, "91", InvoiceType.SETTLEMENT.name(), customers.getHostelId(), customerInfo, stayInfo, accountDetails, signatureInfo, invoiceSummaries, invoiceInfo, historyMap.get("refundHistory"), historyMap.get("paymentHistory"));
            return new ResponseEntity<>(finalSettlementResponse, HttpStatus.OK);

        }

        Double subTotal = 0.0;
        Double paidAmount = 0.0;
        Double balanceAmount = 0.0;

//        paidAmount = transactionService.findPaidAmountForInvoice(invoiceId);
        if (invoicesV1.getPaidAmount() != null) {
            paidAmount = invoicesV1.getPaidAmount();
        }
        balanceAmount = invoicesV1.getTotalAmount() - paidAmount;
        subTotal = invoicesV1.getBasePrice();
        List<com.smartstay.smartstay.responses.invoices.InvoiceItems> listInvoiceItems = new ArrayList<>();
        List<Deductions> listDeductions = invoicesV1.getDeductions();

        for (InvoiceItems item : invoicesV1.getInvoiceItems()) {
            String description;
            switch (item.getInvoiceItem()) {
                case "RENT" -> description = "Rent";
                case "ADVANCE" -> description = "Advance";
                case "EB" -> description = "Electricity Bill";
                case "AMENITY" -> description = "Amenity";
                case "OTHERS" -> {
                    String otherItem = item.getOtherItem();
                    description = otherItem == null
                            ? "Others"
                            : switch (otherItem.toLowerCase()) {
                        case "eb_holding" -> "Advance EB";
                        case "amount_holding" -> "Advance Rent";
                        case "other_holding" -> "Other Retainer amount";
                        default -> otherItem;
                    };
                }
                default -> description = Utils.capitalize(item.getInvoiceItem());
            }
            com.smartstay.smartstay.responses.invoices.InvoiceItems responseItem =
                    new com.smartstay.smartstay.responses.invoices.InvoiceItems(
                            invoicesV1.getInvoiceNumber(),
                            description,
                            Utils.roundOffWithTwoDigit(item.getAmount())
                    );
            listInvoiceItems.add(responseItem);
        }
        List<InvoiceRefundHistory> paymentHistoryList = transactionService.findByInvoiceId(invoiceId);
        double discountedAmount = 0.0;
        double discountedPercentage = 0.0;
        String discountReason = null;
        if (invoicesV1.isDiscounted()) {
            com.smartstay.smartstay.dto.invoices.InvoiceDiscounts invoiceDiscounts = invoiceDiscountService.getInvoiceDiscounts(hostelId, invoiceId);
            if (invoiceDiscounts != null) {
                discountedAmount = invoiceDiscounts.discountAmount();
                discountedPercentage = invoiceDiscounts.discountPercentage();
                discountReason = invoiceDiscounts.reason();
            }
        }

        List<InvoiceRedemption> listInvoicesApplied = invoiceRedemptionService.getAmountRedeemedForInvoice(invoiceId, hostelId);
        AmountSettled amountSettled = null;
        List<AppliedInvoices> appliedInvoicesInfo = null;
        if (listInvoicesApplied != null && !listInvoicesApplied.isEmpty()) {
            List<String> sourceInvoiceIds = listInvoicesApplied.stream().map(InvoiceRedemption::getSourceInvoiceId).toList();
            List<InvoicesV1> sourceInvoices = invoicesV1Repository.findByInvoiceIdIn(sourceInvoiceIds);
            appliedInvoicesInfo = listInvoicesApplied.stream().map(i -> new AppliedInvoicesMapper(sourceInvoices, "APPLIED").apply(i)).toList();
            double appliedAmount = listInvoicesApplied.stream().mapToDouble(InvoiceRedemption::getRedemptionAmount).sum();
            amountSettled = new AmountSettled(Utils.roundOffWithTwoDigit(appliedAmount), listInvoicesApplied.size(), appliedInvoicesInfo);
        }

        AmountSettled retainerAppliedToOtherInvoices = null;
        if (invoicesV1.getInvoiceType().equalsIgnoreCase(InvoiceType.BOOKING.name())
        || invoicesV1.getInvoiceType().equalsIgnoreCase(InvoiceType.ADVANCE.name())
        || invoicesV1.getInvoiceType().equalsIgnoreCase(InvoiceType.AMOUNT_HOLDING.name())
        || invoicesV1.getInvoiceType().equalsIgnoreCase(InvoiceType.EB_HOLDING.name())) {
            List<InvoiceRedemption> listInvoiceAppliedTo = invoiceRedemptionService.getListAppliedToOtherInvoices(invoiceId, hostelId);
            if (listInvoiceAppliedTo != null && !listInvoiceAppliedTo.isEmpty()) {
                List<String> targetInvoiceIds = listInvoiceAppliedTo.stream().map(InvoiceRedemption::getTargetInvoiceId).toList();
                List<InvoicesV1> targetInvoices = invoicesV1Repository.findByInvoiceIdIn(targetInvoiceIds);
                List<AppliedInvoices> appliedInvoicesList = listInvoiceAppliedTo.stream().map(i -> new AppliedInvoicesMapper(targetInvoices, "SETTLED").apply(i)).toList();
                double appliedAmount = listInvoiceAppliedTo.stream().mapToDouble(InvoiceRedemption::getRedemptionAmount).sum();
                retainerAppliedToOtherInvoices = new AmountSettled(Utils.roundOffWithTwoDigit(appliedAmount), listInvoiceAppliedTo.size(), appliedInvoicesList);
            }
        }

        Double total1 = 0.0;
        Double total2 = 0.0;
        if (invoicesV1.getDeductionAmount() != null) {
            deductionAmount = invoicesV1.getDeductionAmount();

            total2 = deductionAmount;
        }
        if (invoicesV1.getBasePrice() != null) {
            total1 = invoicesV1.getBasePrice() - deductionAmount;

            if (invoicesV1.getInvoiceType().equalsIgnoreCase(InvoiceType.ADVANCE.name())) {
                total1 = invoicesV1.getSubTotal() - deductionAmount;
            }
        }


        InvoiceInfo invoiceInfo = null;

        if (invoicesV1.getInvoiceType().equalsIgnoreCase(InvoiceType.BOOKING.name())) {
            boolean canRedeemBooking = false;
            boolean isCustomerCheckedOut = customers != null && customers.getCurrentStatus() != null && customers.getCurrentStatus().equalsIgnoreCase(CustomerStatus.VACATED.name());
            if (!isCustomerCheckedOut) {
                if (invoicesV1.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PAID.name())) {
                    if (invoicesV1.getBalanceAmount() != null && invoicesV1.getBalanceAmount() > 0) {
                        canRedeemBooking = true;
                    }
                }
            }
            if (canRedeemBooking) {
                if (customers.getCurrentStatus().equalsIgnoreCase(CustomerStatus.BOOKED.name())) {
                    canRedeemBooking = false;
                }
            }

            double invoiceAmount = invoicesV1.getInvoiceAmount();
            double payableAmount = invoicesV1.getPayableAmount();
            double differenceAmount = Utils.roundOffWithTwoDigit(payableAmount - invoiceAmount);

            invoiceInfo = new InvoiceInfo(invoicesV1.getInvoiceId(),
                    invoiceDate,
                    Utils.roundOffWithTwoDigit(subTotal),
                    0.0,
                    0.0,
                    Utils.roundOffWithTwoDigit(invoicesV1.getTotalAmount()),
                    invoiceAmount,
                    payableAmount,
                    differenceAmount,
                    Utils.roundOffWithTwoDigit(paidAmount),
                    Utils.roundOffWithTwoDigit(balanceAmount),
                    Utils.roundOffWithTwoDigit(discountedAmount),
                    discountedPercentage,
                    invoiceRentalPeriod.toString(), invoiceMonth.toString(),
                    paymentStatus,
                    invoicesV1.getInvoiceMode(),
                    invoicesV1.getInvoiceType(),
                    null,
                    null,
                    null,
                    invoicesV1.isCancelled(),
                    cancelledOn,
                    invoicesV1.isDiscounted(),
                    discountReason,
                    0.0,
                    canRedeemBooking,
                    false,
                    paidAmount,
                    0.0,
                    Utils.roundOffWithTwoDigit(availableCreditAmount),
                    isAdvanceAvailableForRedeem,
                    false,
                    Utils.roundOffWithTwoDigit(availableAdvanceAmount),
                    listInvoiceItems, null,
                    amountSettled,
                    amountSettled,
                    retainerAppliedToOtherInvoices);
        } else {
            String paidBy = null;
            String description = null;
            String detailedDescription = null;

            if (invoicesV1.getInvoiceType().equalsIgnoreCase(InvoiceType.EB_HOLDING.name()) ||
                    invoicesV1.getInvoiceType().equalsIgnoreCase(InvoiceType.AMOUNT_HOLDING.name())) {
                paidBy = retainerRelationService.getRelationDetails(invoicesV1.getInvoiceId());
                InvoiceNotes invoiceNotes = invoiceNotesService.getInvoiceNotes(invoicesV1.getInvoiceId());
                if (invoiceNotes != null) {
                    description = invoiceNotes.description();
                    detailedDescription = invoiceNotes.detailedDescription();
                }
            }

            double invoiceAmount = 0.0;
            if (invoicesV1.getInvoiceAmount() != null) {
                invoiceAmount = invoicesV1.getInvoiceAmount();
            }
            double payableAmount = 0.0;
            if (invoicesV1.getPayableAmount() != null) {
                payableAmount = invoicesV1.getPayableAmount();
            }
            double differenceAmount = Utils.roundOffWithTwoDigit(payableAmount - invoiceAmount);

            invoiceInfo = new InvoiceInfo(invoicesV1.getInvoiceId(),
                    invoiceDate,
                    Utils.roundOffWithTwoDigit(subTotal), 0.0, 0.0,
                    Utils.roundOffWithTwoDigit(invoicesV1.getTotalAmount()),
                    invoiceAmount,
                    payableAmount,
                    differenceAmount,
                    Utils.roundOffWithTwoDigit(paidAmount), Utils.roundOffWithTwoDigit(balanceAmount),
                    Utils.roundOffWithTwoDigit(discountedAmount),
                    discountedPercentage,
                    invoiceRentalPeriod.toString(), invoiceMonth.toString(), paymentStatus,
                    invoicesV1.getInvoiceMode(),
                    invoicesV1.getInvoiceType(),
                    paidBy,
                    description,
                    detailedDescription,
                    invoicesV1.isCancelled(),
                    cancelledOn,
                    invoicesV1.isDiscounted(),
                    discountReason,
                    deductionAmount,
                    isInvoicesAvailableForRedeem,
                    false,
                    total1,
                    total2,
                    Utils.roundOffWithTwoDigit(availableCreditAmount),
                    isAdvanceAvailableForRedeem,
                    canApplyToOtherInvoice,
                    Utils.roundOffWithTwoDigit(availableAdvanceAmount),
                    listInvoiceItems,
                    listDeductions,
                    amountSettled,
                    amountSettled,
                    retainerAppliedToOtherInvoices);
        }


        InvoiceDetails details = new InvoiceDetails(invoicesV1.getInvoiceNumber(), invoicesV1.getInvoiceId(), invoiceDate, Utils.dateToString(invoicesV1.getInvoiceDueDate()), hostelEmail, hostelPhone, "91", customers.getHostelId(), customerInfo, stayInfo, invoiceInfo, accountDetails, paymentHistoryList, signatureInfo);
        return new ResponseEntity<>(details, HttpStatus.OK);

    }

    private ResponseEntity<?> getSettlementInvoiceDetails(SettlementItems settlementItems, ConfigInfo signatureInfo, StayInfo stayInfo, AccountDetails accountDetails, CustomerInfo customerInfo, InvoicesV1 invoicesV1, HostelV1 hostelV1) {

        double subTotal = 0.0;
        double deductionAmount = 0.0;
        double unpaidInvoiceAmount = 0.0;
        double electricityAmount = 0.0;
        double finalAmount = 0.0;
        boolean isFullRentSelected;
        double fullRentAmount;
        double differenceAmount = 0.0;
        double availableAdvanceBalance = 0.0;
        double availableBookingBalance = 0.0;
        double walletAmount = 0.0;
        double currentMonthRefundableAmount = 0.0;
        double currentMonthPayableAmount = 0.0;
        double discountPercentage = 0.0;
        double discountAmount = 0.0;
        String discountReason = null;
        boolean isDiscounted = false;
        double totalRefundable = 0.0;
        double totalPayable = 0.0;

        double currentPayablemount = 0.0;
        double currentPaidAmount = 0.0;
        double currentMonthOtherAmounts = 0.0;
        double currentMonthTotalAmount = 0.0;
        double stayDays = 0.0;
        double currentMonthPayableRent = 0.0;
        String currentMonthLabelText = null;

        SettlementAdditionalAdvance additionalAdvance = null;

        com.smartstay.smartstay.dto.invoices.InvoiceDiscounts invoiceDiscounts = invoiceDiscountService
                .getInvoiceDiscounts(hostelV1.getHostelId(), invoicesV1.getInvoiceId());

        if (invoiceDiscounts != null) {
            discountPercentage = invoiceDiscounts.discountPercentage();
            discountAmount = invoiceDiscounts.discountAmount();
            discountReason = invoiceDiscounts.reason();
            isDiscounted = true;
        }
        UnpaidInvoiceInfo unpaidInvoiceInfo = null;
        if (settlementItems.getUnpaidInvoices() != null) {
            if (!settlementItems.getUnpaidInvoices().isEmpty()) {
                int noOfInvoiceInfo = settlementItems.getUnpaidInvoices().size();
                double unpaidInvoiceTotalAmount = settlementItems.getUnpaidInvoices().stream().mapToDouble(i -> {
                    if (i.getPendingAmount() != null) {
                        return i.getPendingAmount();
                    }
                    return 0.0;
                }).sum();
                unpaidInvoiceAmount = unpaidInvoiceTotalAmount;
                List<UnpaidInvoiceItem> listUnpaidInvoiceItems = settlementItems.getUnpaidInvoices().stream().map(i -> {
                    double totalAmount = i.getInvoiceAmount();
                    double paidAmount = i.getInvoiceAmount() - i.getPendingAmount();
                    return new UnpaidInvoiceItem(i.getInvoiceNo(), Utils.roundOffWithTwoDigit(i.getInvoiceAmount()), Utils.roundOffWithTwoDigit(paidAmount), Utils.roundOffWithTwoDigit(i.getInvoiceAmount()));
                }).toList();
                unpaidInvoiceInfo = new UnpaidInvoiceInfo(noOfInvoiceInfo, Utils.roundOffWithTwoDigit(unpaidInvoiceTotalAmount), listUnpaidInvoiceItems);
            }
        }

        if (settlementItems.getIsFullRentCollected() != null && settlementItems.getIsFullRentCollected()) {
            isFullRentSelected = true;
            fullRentAmount = settlementItems.getFullRent();
        } else {
            fullRentAmount = 0.0;
            isFullRentSelected = false;
        }

        DeductionsInfo deductionsInfo = null;
        if (invoicesV1.getDeductions() != null) {
            if (!invoicesV1.getDeductions().isEmpty()) {
                double totalDeductionAmount = invoicesV1.getDeductions().stream().mapToDouble(i -> {
                    if (i.getAmount() != null) {
                        return i.getAmount();
                    }
                    return 0.0;
                }).sum();

                double paidAmount = invoicesV1.getDeductions().stream().mapToDouble(i -> {
                    if (i.getPaidAmount() != null) {
                        return i.getPaidAmount();
                    }
                    return 0.0;
                }).sum();
                double pendingAmount = totalDeductionAmount - paidAmount;
                deductionAmount = pendingAmount;
                List<DeductionsItem> listDeductionItems = invoicesV1.getDeductions().stream().map(i -> {
                    double pAmount = 0.0;
                    if (i.getPaidAmount() != null) {
                        pAmount = i.getAmount() - i.getPaidAmount();
                    } else {
                        pAmount = i.getAmount();
                    }
                    return new DeductionsItem(i.getType(), i.getPaidAmount() != null ? Utils.roundOffWithTwoDigit(i.getPaidAmount()) : null, Utils.roundOffWithTwoDigit(i.getAmount()), Utils.roundOffWithTwoDigit(pAmount));
                }).toList();

                deductionsInfo = new DeductionsInfo(Utils.roundOffWithTwoDigit(totalDeductionAmount), Utils.roundOffWithTwoDigit(paidAmount), Utils.roundOffWithTwoDigit(pendingAmount), listDeductionItems);
            }
        }

        AdvanceItems advanceItems = getRedeemedListFromAdvance(invoicesV1.getHostelId(), invoicesV1.getCustomerId());
        AdvanceItems bookingItems = getRedeemedListFromBookings(invoicesV1.getHostelId(), invoicesV1.getCustomerId());

        if (advanceItems == null) {
            advanceItems = new AdvanceItems("Refundable Advance", InvoiceType.ADVANCE.name(), 0.0, 0.0, 0.0, null, null);
        }

        if (advanceItems != null) {
            if (advanceItems.availableAdvanceBalance() != null) {
//                subTotal = subTotal - advanceItems.availableAdvanceBalance();
                availableAdvanceBalance = advanceItems.availableAdvanceBalance();
            }
        }
        if (bookingItems != null) {
            if (bookingItems.availableAdvanceBalance() != null) {
//                subTotal = subTotal - bookingItems.availableAdvanceBalance();
                availableBookingBalance = bookingItems.availableAdvanceBalance();
            }
        }

        if (settlementItems.getAdditionalAdvanceItems() != null) {
            List<AdditionalAdvance> listAdditionalAdvance = settlementItems.getAdditionalAdvanceItems();
            Double totalPaidAmount = listAdditionalAdvance
                    .stream()
                    .mapToDouble(i -> {
                        if (i.getPaidAmount() != null) {
                            return i.getPaidAmount();
                        }
                        return 0.0;
                    })
                    .sum();
            Double additionalRefundable = listAdditionalAdvance
                    .stream()
                    .mapToDouble(i -> {
                        if (i.getInvoiceBalance() != null) {
                            return i.getInvoiceBalance();
                        }
                        return 0.0;
                    })
                    .sum();

            totalRefundable = totalRefundable + additionalRefundable;

            List<com.smartstay.smartstay.dto.invoices.AdditionalAdvanceItems> listAdditionalAdvanceItesm = listAdditionalAdvance
                    .stream()
                    .map(i -> new com.smartstay.smartstay.dto.invoices.AdditionalAdvanceItems(i.getInvoiceId(), i.getInvoiceNumber(), i.getInvoiceBalance()))
                    .toList();
            additionalAdvance = new SettlementAdditionalAdvance(listAdditionalAdvance.size(),
                    Utils.roundOffWithTwoDigit(totalPaidAmount),
                    Utils.roundOffWithTwoDigit(additionalRefundable),
                    listAdditionalAdvanceItesm);
        }

        RentInfo rentInfo = null;
        WalletInfo walletInfo = null;
        CurrentRentInfo currentRentInfo = null;
        List<RentBreakUp> listRentBreakUp = null;
        CurrentMonthEbInfo currentMonthEbInfo = null;
        List<CurrentMonthOtherItems> listCurrentMonthOtherItems = null;
        if (settlementItems.getCurrentRentBreakUps() != null) {
            if (!settlementItems.getCurrentRentBreakUps().isEmpty()) {
                com.smartstay.smartstay.dto.settlement.CurrentRentBreakUp latestRent = settlementItems.getCurrentRentBreakUps().stream().max(Comparator.comparing(com.smartstay.smartstay.dto.settlement.CurrentRentBreakUp::getFromDate)).orElse(null);

                listRentBreakUp = settlementItems.getCurrentRentBreakUps().stream().map(i -> new CurrentRentBreakUp(latestRent, isFullRentSelected, fullRentAmount).apply(i)).toList();
            }
        }

        if (settlementItems.getCurrentMonthPayableAmount() != null) {

            if (settlementItems.getIsFullRentCollected() != null) {
                if (settlementItems.getIsFullRentCollected()) {
                    currentPayablemount = settlementItems.getFullRent();
                } else {
                    currentPayablemount = settlementItems.getCurrentMonthPayableAmount();
                }
            } else {
                currentPayablemount = settlementItems.getCurrentMonthPayableAmount();
            }

            currentMonthPayableAmount = currentPayablemount;
        }
        if (settlementItems.getCurrentMonthPaidAmount() != null) {
            currentPaidAmount = settlementItems.getCurrentMonthPaidAmount();
            currentPayablemount = currentPayablemount - currentPaidAmount;
//            subTotal = subTotal - currentPaidAmount;
            if (currentPayablemount < currentPaidAmount) {
                currentMonthRefundableAmount = currentPaidAmount - currentPayablemount;
            }
        }
        if (listRentBreakUp != null) {
            if (!listRentBreakUp.isEmpty()) {
                stayDays = listRentBreakUp.stream().mapToInt(i -> (int) i.noOfDays()).sum();
            }
        }

        if (settlementItems.getCurrentMonthOtherItems() != null) {
            currentMonthOtherAmounts = settlementItems.getCurrentMonthOtherItems().stream().mapToDouble(i -> {
                if (i.getAmount() != null) {
                    return i.getAmount();
                }
                return 0.0;
            }).sum();
        }

        if (settlementItems.getCurrentMonthOtherItems() != null) {
            if (!settlementItems.getCurrentMonthOtherItems().isEmpty()) {
                listCurrentMonthOtherItems = settlementItems.getCurrentMonthOtherItems().stream().map(i -> new CurrentMonthOtherItems(i.getOtherItem(), i.getAmount())).toList();
            }
        }

        if (settlementItems.getEbItems() != null) {
            if (!settlementItems.getEbItems().isEmpty()) {
                List<EBItems> ebItemsList = settlementItems.getEbItems().stream().map(i -> {
                    return new EBItems(i.getReadingId(), i.getCustomerEBId(), i.getFromDate(), i.getToDate(), i.getTotalAmount() != null ? Utils.roundOffWithTwoDigit(i.getTotalAmount()) : null, i.getConsumption() != null ? Utils.roundOffWithTwoDigit(i.getConsumption()) : null);
                }).toList();
                double ebTotalAmount = settlementItems.getEbItems().stream().mapToDouble(i -> {
                    if (i.getTotalAmount() == null) {
                        return 0.0;
                    }
                    return i.getTotalAmount();
                }).sum();
                electricityAmount = ebTotalAmount;

                currentMonthEbInfo = new CurrentMonthEbInfo(Utils.roundOffWithTwoDigit(ebTotalAmount), ebItemsList);
            }
        }

        if (settlementItems.getWalltetItems() != null) {
            int noOfWalletItems = settlementItems.getWalltetItems().size();
            List<WalltetItems> listWalletItems = settlementItems.getWalltetItems();
            walletAmount = listWalletItems.stream().mapToDouble(i -> {
                if (i.getAmount() != null) {
                    return i.getAmount();
                }
                return 0.0;
            }).sum();
            List<WalletItems> listwalletItems = listWalletItems.stream().map(i -> new WalletItems(i.getType(), i.getType(), Utils.roundOffWithTwoDigit(i.getAmount()))).toList();
            walletInfo = new WalletInfo(noOfWalletItems, Utils.roundOffWithTwoDigit(walletAmount), listwalletItems);
        }

        if (currentMonthPayableAmount < 0) {
            currentMonthLabelText = "Refundable Rent";
        } else {
            currentMonthLabelText = "Payable Rent";
        }

        currentRentInfo = new CurrentRentInfo(currentMonthLabelText, Utils.roundOffWithTwoDigit(currentPaidAmount), Utils.roundOffWithTwoDigit(currentPayablemount), Utils.roundOffWithTwoDigit(stayDays), Utils.roundOffWithTwoDigit(currentMonthPayableRent), Utils.roundOffWithTwoDigit(currentMonthOtherAmounts), listRentBreakUp, listCurrentMonthOtherItems);
        RetainerInfo retainerInfo = null;
        if (settlementItems.getRetainerItems() != null) {
            List<RetainerItems> listRetainerItems = settlementItems.getRetainerItems();
            int noOfRetaineApplied = listRetainerItems.size();
            double totalRetainerApplied = listRetainerItems
                    .stream()
                    .mapToDouble(i -> {
                        if (i.getAmount() != null) {
                            return i.getAmount();
                        }
                        return 0.0;
                    })
                    .sum();
            totalRefundable = totalRefundable + totalRetainerApplied;
            List<com.smartstay.smartstay.responses.settlement.RetainerItems> items = listRetainerItems
                    .stream()
                    .map(i -> new com.smartstay.smartstay.responses.settlement.RetainerItems(i.getInvoiceId(),
                            i.getInvoiceNo(),
                            i.getAmount()))
                    .toList();

            retainerInfo = new RetainerInfo(noOfRetaineApplied,
                    totalRetainerApplied,
                    items);
        }

        HeaderInfo headerInfo = null;
        if (hostelV1 != null) {
            headerInfo = new HeaderInfo(invoicesV1.getInvoiceNumber(), hostelV1.getHouseNo(), hostelV1.getStreet(), hostelV1.getCity(), hostelV1.getState(), hostelV1.getPincode(), null, hostelV1.getMobile(), "91", hostelV1.getMainImage(), hostelV1.getEmailId());
        }

        subTotal = subTotal + Utils.roundOfDouble(invoicesV1.getTotalAmount()) + deductionAmount;
        finalAmount = Utils.roundOfDouble(invoicesV1.getTotalAmount()) + deductionAmount;
        finalAmount = finalAmount + unpaidInvoiceAmount + electricityAmount;

        totalRefundable = totalRefundable + availableAdvanceBalance + availableBookingBalance;

        if (walletAmount <= 0) {
            totalRefundable = totalRefundable + (walletAmount * -1);
        } else {
            totalPayable = walletAmount;
        }

//        if (currentPayablemount < 0) {
//            totalRefundable = totalRefundable + (currentPayablemount * -1);
//        }
       totalRefundable = totalRefundable + currentPaidAmount;
       totalPayable = totalPayable + unpaidInvoiceAmount + electricityAmount;
//        totalPayable = totalPayable + currentMonthPayableAmount - currentPaidAmount;
        totalPayable = totalPayable + currentMonthPayableAmount;


        com.smartstay.smartstay.responses.settlement.InvoiceInfo invoiceInfo = null;
        if (invoicesV1 != null) {
            invoiceInfo = new com.smartstay.smartstay.responses.settlement.InvoiceInfo(invoicesV1.getInvoiceId(),
                    invoicesV1.getInvoiceNumber(),
                    Utils.dateToString(invoicesV1.getInvoiceStartDate()),
                    Utils.dateToString(invoicesV1.getInvoiceDueDate()),
                    null,
                    null,
                    Utils.roundOffWithTwoDigit(subTotal),
                    Utils.roundOffWithTwoDigit(totalRefundable),
                    Utils.roundOffWithTwoDigit(totalPayable),
                    Utils.roundOffWithTwoDigit(discountAmount),
                    discountPercentage,
                    Utils.roundOffWithTwoDigit(deductionAmount),
                    Utils.roundOffWithTwoDigit(unpaidInvoiceAmount),
                    Utils.roundOffWithTwoDigit(electricityAmount),
                    Utils.roundOfDouble(invoicesV1.getTotalAmount()),
                    true,
                    isDiscounted,
                    discountReason,
                    invoicesV1.getPaymentStatus());
        }

        List<String> invoicesList = invoicesV1.getCancelledInvoices();
        List<InvoiceSummary> invoiceSummaries = invoicesV1Repository.findInvoiceSummariesByHostelId(invoicesV1.getHostelId(), invoicesList);
        Map<String, List<InvoiceRefundHistory>> historyMap = getFinalSettlementHistoryList(invoicesV1, invoiceSummaries);

        FinalSettlementInvoice finalSettlementResponse = new FinalSettlementInvoice(headerInfo,
                stayInfo,
                accountDetails,
                signatureInfo,
                customerInfo,
                unpaidInvoiceInfo,
                deductionsInfo,
                advanceItems,
                bookingItems,
                additionalAdvance,
                currentRentInfo,
                currentMonthEbInfo,
                walletInfo,
                invoiceInfo,
                retainerInfo,
                historyMap.get("refundHistory"),
                historyMap.get("paymentHistory"));


        return new ResponseEntity<>(finalSettlementResponse, HttpStatus.OK);
    }


    public List<InvoiceResponse> getInvoiceResponseList(String customerId, List<String> invoiceTypes) {
        List<InvoicesV1> invoices = invoicesV1Repository.findNonRetainerInvoiceByCustomerId(customerId, invoiceTypes);

        return invoices.stream().map(InvoiceMapper::toResponse).toList();

    }

    public List<CancelledInvoice> cancelActiveInvoice(List<InvoicesV1> unpaidUpdated) {
        List<CancelledInvoice> listCancelledInvoices = new ArrayList<>(unpaidUpdated.stream().map(i -> {
            CancelledInvoice ci = new CancelledInvoice();
            ci.setInvoiceId(i.getInvoiceId());
            ci.setPaymentStatus(i.getPaymentStatus());
            return ci;
        }).toList());
        List<InvoicesV1> listNewInvoices = unpaidUpdated.stream().map(i -> {
            i.setCancelled(true);
            i.setPaymentStatus(PaymentStatus.CANCELLED.name());
            return i;
        }).toList();
        invoicesV1Repository.saveAll(listNewInvoices);

        return listCancelledInvoices;
    }

    public InvoicesV1 createSettlementInvoice(Customers customers, String hostelId, double totalAmountToBePaid,
                                              List<InvoicesV1> unpaidInvoices, List<Deductions> listDeductions,
                                              Double totalAmountWithoutDeduction, Date leavingDate, Users users,
                                              List<Deductions> checkInDeductions, List<CancelledInvoice> cancelledInvoices) {

        List<InvoicesV1> invoicesV1 = invoicesV1Repository.findByCustomerIdAndInvoiceType(customers.getCustomerId(),
                InvoiceType.SETTLEMENT.name());

        List<Deductions> settlementDeductions = listDeductions;
        if (checkInDeductions != null) {
            settlementDeductions.addAll(checkInDeductions);
        }
        if (settlementDeductions == null) {
            settlementDeductions = new ArrayList<>();
        }

        if (!invoicesV1.isEmpty()) {
            InvoicesV1 settlementInvoice = invoicesV1.get(0);

            List<String> listUnpaidInvoicesId = new ArrayList<>(unpaidInvoices.stream().map(InvoicesV1::getInvoiceId).toList());
//            List<CancelledInvoice> listNewCancelledInvoices = new ArrayList<>(unpaidInvoices
//                    .stream()
//                    .map(i -> {
//                        CancelledInvoice ci = new CancelledInvoice();
//                        ci.setInvoiceId(i.getInvoiceId());
//                        ci.setPaymentStatus(i.getPaymentStatus());
//                        return ci;
//                    }).toList());


            settlementInvoice.setSubTotal(Utils.roundOfDouble(totalAmountToBePaid));
            settlementInvoice.setDeductions(settlementDeductions);
            settlementInvoice.setCancelledInvoices(listUnpaidInvoicesId);
            settlementInvoice.setNewCancelledInvoices(cancelledInvoices);
            settlementInvoice.setBasePrice(Utils.roundOfDouble(totalAmountWithoutDeduction));
            settlementInvoice.setSubTotal(Utils.roundOfDouble(totalAmountToBePaid));
            settlementInvoice.setTotalAmount(Utils.roundOfDouble(totalAmountToBePaid));
            settlementInvoice.setInvoiceAmount(Utils.roundOffWithTwoDigit(totalAmountToBePaid));
            settlementInvoice.setPayableAmount(Utils.roundOffWithTwoDigit(totalAmountToBePaid));
//            settlementInvoice.setNewCancelledInvoices(listNewCancelledInvoices);
            if (Utils.roundOfDouble(totalAmountToBePaid) == 0) {
                settlementInvoice.setPaymentStatus(PaymentStatus.PAID.name());
            } else if (Utils.roundOfDouble(totalAmountToBePaid) > 0) {
                settlementInvoice.setPaymentStatus(PaymentStatus.PENDING.name());
            } else if (Utils.roundOfDouble(totalAmountToBePaid) < 0) {
                settlementInvoice.setPaymentStatus(PaymentStatus.PENDING_REFUND.name());
            }
            settlementInvoice.setInvoiceStartDate(leavingDate);
            settlementInvoice.setInvoiceDueDate(leavingDate);
            settlementInvoice.setInvoiceEndDate(leavingDate);
            settlementInvoice.setUpdatedAt(new Date());

            double deductionAmount = settlementDeductions.stream().mapToDouble(Deductions::getAmount).sum();

            settlementInvoice.setDeductionAmount(deductionAmount);

//            List<InvoiceItems> listInvoiceItems = listDeductions.stream().map(i -> {
//                InvoiceItems invoiceItems = new InvoiceItems();
//                invoiceItems.setAmount(i.getAmount());
//                deductionAmount = deductionAmount + i.getAmount();
//                if (i.getType().equalsIgnoreCase(com.smartstay.smartstay.ennum.InvoiceItems.MAINTENANCE.name())) {
//                    invoiceItems.setInvoiceItem(com.smartstay.smartstay.ennum.InvoiceItems.MAINTENANCE.name());
//                } else if (i.getType().equalsIgnoreCase(com.smartstay.smartstay.ennum.InvoiceItems.EB.name())) {
//                    invoiceItems.setInvoiceItem(com.smartstay.smartstay.ennum.InvoiceItems.EB.name());
//                } else if (i.getType().equalsIgnoreCase(com.smartstay.smartstay.ennum.InvoiceItems.AMENITY.name())) {
//                    invoiceItems.setInvoiceItem(com.smartstay.smartstay.ennum.InvoiceItems.AMENITY.name());
//                } else if (i.getType().equalsIgnoreCase(com.smartstay.smartstay.ennum.InvoiceItems.RENT.name())) {
//                    invoiceItems.setInvoiceItem(com.smartstay.smartstay.ennum.InvoiceItems.RENT.name());
//                } else {
//                    invoiceItems.setInvoiceItem(com.smartstay.smartstay.ennum.InvoiceItems.OTHERS.name());
//                    invoiceItems.setOtherItem(i.getType());
//
//                }
//                invoiceItems.setInvoice(settlementInvoice);
//                return invoiceItems;
//            }).toList();
//            if (!listInvoiceItems.isEmpty()) {
//                settlementInvoice.setInvoiceItems(listInvoiceItems);
//            }

            invoicesV1Repository.save(settlementInvoice);

            usersService.finalSettlementGenetated(hostelId, settlementInvoice.getInvoiceId(), ActivitySource.SETTLEMENT, ActivitySourceType.UPDATE, customers.getCustomerId(), users);
            return settlementInvoice;
        } else {
            double deductionAmount = settlementDeductions.stream().mapToDouble(Deductions::getAmount).sum();

            cancelActiveInvoice(unpaidInvoices);

            List<String> listUnpaidInvoicesId = unpaidInvoices.stream().map(InvoicesV1::getInvoiceId).toList();
//            List<CancelledInvoice> listCancelledNewInvoice = unpaidInvoices.stream().
//                    map(i -> {
//                        CancelledInvoice ci = new CancelledInvoice();
//                        ci.setInvoiceId(i.getInvoiceId());
//                        ci.setPaymentStatus(i.getPaymentStatus());
//
//                        return ci;
//                    }).toList();
            InvoicesV1 settlementInvoice = new InvoicesV1();
            settlementInvoice.setCancelledInvoices(listUnpaidInvoicesId);
            settlementInvoice.setCustomerId(customers.getCustomerId());
            settlementInvoice.setHostelId(hostelId);
            settlementInvoice.setInvoiceNumber(generateInvoiceNumber(hostelId, "RENT"));
            settlementInvoice.setCustomerMobile(customers.getMobile());
            settlementInvoice.setInvoiceType(InvoiceType.SETTLEMENT.name());
            settlementInvoice.setBasePrice(Utils.roundOfDouble(totalAmountToBePaid));
            settlementInvoice.setTotalAmount(Utils.roundOfDouble(totalAmountToBePaid));
            settlementInvoice.setInvoiceAmount(Utils.roundOffWithTwoDigit(totalAmountToBePaid));
            settlementInvoice.setPayableAmount(Utils.roundOffWithTwoDigit(totalAmountToBePaid));
            settlementInvoice.setSubTotal(Utils.roundOfDouble(totalAmountToBePaid));
            settlementInvoice.setDeductions(settlementDeductions);
            settlementInvoice.setDeductionAmount(Utils.roundOffWithTwoDigit(deductionAmount));
            settlementInvoice.setGst(0.0);
            settlementInvoice.setCgst(0.0);
            settlementInvoice.setSgst(0.0);
            settlementInvoice.setGst(0.0);
            if (Utils.roundOfDouble(totalAmountToBePaid) > 0) {
                settlementInvoice.setPaymentStatus(PaymentStatus.PENDING.name());
            } else if (Utils.roundOfDouble(totalAmountToBePaid) == 0) {
                settlementInvoice.setPaymentStatus(PaymentStatus.PAID.name());
            } else {
                settlementInvoice.setPaymentStatus(PaymentStatus.PENDING_REFUND.name());
            }

            settlementInvoice.setOthersDescription(null);
            settlementInvoice.setInvoiceMode(InvoiceMode.MANUAL.name());
            settlementInvoice.setCancelled(false);
            settlementInvoice.setCreatedBy(authentication.getName());
            settlementInvoice.setUpdatedBy(authentication.getName());
            settlementInvoice.setInvoiceGeneratedDate(new Date());
            settlementInvoice.setInvoiceStartDate(leavingDate);
            settlementInvoice.setInvoiceDueDate(leavingDate);
            settlementInvoice.setInvoiceEndDate(leavingDate);
            settlementInvoice.setCreatedAt(new Date());
            settlementInvoice.setUpdatedAt(new Date());
            settlementInvoice.setNewCancelledInvoices(cancelledInvoices);

            List<InvoiceItems> listInvoiceItems = settlementDeductions.stream().map(i -> {
                InvoiceItems invoiceItems = new InvoiceItems();
                invoiceItems.setAmount(i.getAmount());
                if (i.getType().equalsIgnoreCase(com.smartstay.smartstay.ennum.InvoiceItems.MAINTENANCE.name())) {
                    invoiceItems.setInvoiceItem(com.smartstay.smartstay.ennum.InvoiceItems.MAINTENANCE.name());
                } else if (i.getType().equalsIgnoreCase(com.smartstay.smartstay.ennum.InvoiceItems.EB.name())) {
                    invoiceItems.setInvoiceItem(com.smartstay.smartstay.ennum.InvoiceItems.EB.name());
                } else if (i.getType().equalsIgnoreCase(com.smartstay.smartstay.ennum.InvoiceItems.AMENITY.name())) {
                    invoiceItems.setInvoiceItem(com.smartstay.smartstay.ennum.InvoiceItems.AMENITY.name());
                } else if (i.getType().equalsIgnoreCase(com.smartstay.smartstay.ennum.InvoiceItems.RENT.name())) {
                    invoiceItems.setInvoiceItem(com.smartstay.smartstay.ennum.InvoiceItems.RENT.name());
                } else {
                    invoiceItems.setInvoiceItem(com.smartstay.smartstay.ennum.InvoiceItems.OTHERS.name());
                    invoiceItems.setOtherItem(i.getType());
                }
                invoiceItems.setInvoice(settlementInvoice);
                return invoiceItems;
            }).toList();

            settlementInvoice.setInvoiceItems(listInvoiceItems);

            InvoicesV1 invoicesV11 = invoicesV1Repository.save(settlementInvoice);
            usersService.finalSettlementGenetated(hostelId, invoicesV11.getInvoiceId(), ActivitySource.SETTLEMENT, ActivitySourceType.CREATE, customers.getCustomerId(), users);
            return invoicesV11;
        }
    }

    public String generateInvoiceNumber(String hostelId, String type) {
        StringBuilder invoiceNumber = new StringBuilder();
        BillTemplates templates = templateService.getBillTemplate(hostelId, type);
        InvoicesV1 existingV1 = null;

        if (templates != null) {
            existingV1 = invoicesV1Repository.findLatestInvoiceByPrefix(templates.prefix(), hostelId);
            invoiceNumber = new StringBuilder();
            invoiceNumber.append(templates.prefix());

            if (existingV1 == null) {
                invoiceNumber.append("-001");
            } else {
                String[] suffix = existingV1.getInvoiceNumber().split("-");
                if (suffix.length > 1) {
                    invoiceNumber.append("-");
                    int suff = Integer.parseInt(suffix[suffix.length - 1]) + 1;
                    invoiceNumber.append(String.format("%03d", suff));
                }
            }

        } else {
            invoiceNumber.append("INV");
            invoiceNumber.append("-");
            invoiceNumber.append("001");
        }

        return invoiceNumber.toString();
    }


    public ReassignRent calculateAndCreateInvoiceForReassignBed(Customers customers, String bedChangeDate, Double newRent, BillingDates billingDates) {
        if (billingDates == null) {
            return null;
        }
        Date changeDate = Utils.stringToDate(bedChangeDate.replace("/", "-"), Utils.USER_INPUT_DATE_FORMAT);

        double oldMonthlyRent = bookingsService.getCurrentRent(customers.getCustomerId());
        double newMonthlyRent = newRent;

        BillingDates changeCycle = findBillingCycleForReassign(customers, changeDate, billingDates);

        // invoice covering the change date. For postpaid hostels the current cycle is not billed yet,
        // the recurring job will bill it from the updated booking / bed history.
        InvoicesV1 existingInvoice = findActiveRentInvoices(customers.getCustomerId())
                .stream()
                .filter(i -> i.getInvoiceStartDate() != null && i.getInvoiceEndDate() != null)
                .filter(i -> Utils.compareWithTwoDates(i.getInvoiceStartDate(), changeDate) <= 0
                        && Utils.compareWithTwoDates(i.getInvoiceEndDate(), changeDate) >= 0)
                .max(Comparator.comparing(InvoicesV1::getInvoiceStartDate))
                .orElse(null);
        if (existingInvoice == null) {
            return null;
        }

        long noOfDaysInCycle = Utils.findNumberOfDays(changeCycle.currentBillStartDate(), changeCycle.currentBillEndDate());
        Date invoiceEndDate = existingInvoice.getInvoiceEndDate();

        double existingRentItemAmount = existingInvoice.getInvoiceItems() == null ? 0.0 : existingInvoice.getInvoiceItems()
                .stream()
                .filter(item -> com.smartstay.smartstay.ennum.InvoiceItems.RENT.name().equalsIgnoreCase(item.getInvoiceItem()))
                .mapToDouble(item -> item.getAmount() != null ? item.getAmount() : 0.0)
                .sum();
        double existingTotal = existingInvoice.getTotalAmount() != null ? existingInvoice.getTotalAmount() : 0.0;
        double paidAmount = existingInvoice.getPaidAmount() != null ? existingInvoice.getPaidAmount() : 0.0;

        // ---- existing invoice: start date -> day before bed change, old rent ----
        Date oldInvoiceEndDate = Utils.addDaysToDate(changeDate, -1);
        long noOfDaysInOldBed = Utils.findNumberOfDays(existingInvoice.getInvoiceStartDate(), oldInvoiceEndDate);
        double rentForOldBed = Math.round((oldMonthlyRent / noOfDaysInCycle) * noOfDaysInOldBed);
        double oldInvoiceTotal = (existingTotal - existingRentItemAmount) + rentForOldBed;

        if (existingInvoice.getInvoiceItems() != null) {
            existingInvoice.getInvoiceItems()
                    .stream()
                    .filter(item -> com.smartstay.smartstay.ennum.InvoiceItems.RENT.name().equalsIgnoreCase(item.getInvoiceItem()))
                    .findFirst()
                    .ifPresent(item -> item.setAmount(rentForOldBed));
        }

        existingInvoice.setInvoiceEndDate(Utils.convertToTimeStamp(oldInvoiceEndDate));
        existingInvoice.setBasePrice(Utils.roundOfDouble(oldInvoiceTotal));
        existingInvoice.setSubTotal(Utils.roundOfDouble(oldInvoiceTotal));
        existingInvoice.setTotalAmount(Utils.roundOfDouble(oldInvoiceTotal));
        existingInvoice.setInvoiceAmount(Utils.roundOfDouble(oldInvoiceTotal));
        existingInvoice.setPayableAmount(Utils.roundOffWithTwoDigit(oldInvoiceTotal));

        double paidForOldInvoice = Math.min(paidAmount, oldInvoiceTotal);
        double carryForward = paidAmount - paidForOldInvoice;
        existingInvoice.setPaidAmount(paidForOldInvoice);
        existingInvoice.setPaymentStatus(findPaymentStatus(paidForOldInvoice, oldInvoiceTotal));
        existingInvoice.setUpdatedBy(authentication.getName());
        existingInvoice.setUpdatedAt(new Date());
        invoicesV1Repository.save(existingInvoice);

        // ---- new invoice: bed change date -> end of the existing invoice, new rent ----
        long noOfDaysInNewBed = Utils.findNumberOfDays(changeDate, invoiceEndDate);
        double rentForNewBed = Math.round((newMonthlyRent / noOfDaysInCycle) * noOfDaysInNewBed);
        double paidForNewInvoice = Math.min(carryForward, rentForNewBed);
        double balanceAmount = carryForward - paidForNewInvoice;

        int dueDays = billingDates.dueDays() != null && billingDates.dueDays() > 0 ? billingDates.dueDays() : 1;
        Date invoiceDate;
        Date dueDate;
        if (BillingModel.POSTPAID.name().equalsIgnoreCase(billingDates.billingModel())) {
            // postpaid cycles are billed after the cycle ends - keep the original bill's dates
            invoiceDate = existingInvoice.getInvoiceDate() != null ? existingInvoice.getInvoiceDate() : Utils.addDaysToDate(invoiceEndDate, 1);
            dueDate = existingInvoice.getInvoiceDueDate() != null ? existingInvoice.getInvoiceDueDate() : Utils.addDaysToDate(invoiceDate, dueDays - 1);
        } else {
            invoiceDate = changeDate;
            dueDate = Utils.addDaysToDate(changeDate, dueDays - 1);
        }

        InvoicesV1 newInvoice = new InvoicesV1();
        newInvoice.setCustomerId(existingInvoice.getCustomerId());
        newInvoice.setHostelId(existingInvoice.getHostelId());
        newInvoice.setCustomerMobile(existingInvoice.getCustomerMobile());
        newInvoice.setCustomerMailId(existingInvoice.getCustomerMailId());
        newInvoice.setInvoiceNumber(generateInvoiceNumber(existingInvoice.getHostelId(), InvoiceType.RENT.name()));
        newInvoice.setInvoiceType(InvoiceType.REASSIGN_RENT.name());
        newInvoice.setInvoiceMode(InvoiceMode.AUTOMATIC.name());
        newInvoice.setBasePrice(rentForNewBed);
        newInvoice.setSubTotal(rentForNewBed);
        newInvoice.setTotalAmount(rentForNewBed);
        newInvoice.setInvoiceAmount(Utils.roundOfDouble(rentForNewBed));
        newInvoice.setPayableAmount(Utils.roundOffWithTwoDigit(rentForNewBed));
        newInvoice.setPaidAmount(paidForNewInvoice);
        newInvoice.setPaymentStatus(findPaymentStatus(paidForNewInvoice, rentForNewBed));
        newInvoice.setGst(0.0);
        newInvoice.setCgst(0.0);
        newInvoice.setSgst(0.0);
        newInvoice.setGstPercentile(0.0);
        newInvoice.setCancelled(false);
        newInvoice.setInvoiceStartDate(Utils.convertToTimeStamp(changeDate));
        newInvoice.setInvoiceEndDate(Utils.convertToTimeStamp(invoiceEndDate));
        newInvoice.setInvoiceDate(invoiceDate);
        newInvoice.setInvoiceDueDate(Utils.convertToTimeStamp(dueDate));
        newInvoice.setInvoiceGeneratedDate(new Date());
        newInvoice.setCreatedBy(authentication.getName());
        newInvoice.setCreatedAt(new Date());

        InvoiceItems rentItem = new InvoiceItems();
        rentItem.setInvoiceItem(com.smartstay.smartstay.ennum.InvoiceItems.RENT.name());
        rentItem.setAmount(rentForNewBed);
        rentItem.setInvoice(newInvoice);
        List<InvoiceItems> newItems = new ArrayList<>();
        newItems.add(rentItem);
        newInvoice.setInvoiceItems(newItems);

        InvoicesV1 savedInvoice = invoicesV1Repository.save(newInvoice);

        return new ReassignRent(existingInvoice.getInvoiceId(), savedInvoice.getInvoiceId(), balanceAmount, savedInvoice.getInvoiceStartDate());
    }

    /**
     * Billing cycle (start / end) that contains the given date.
     * FIXED_DATE        -> cycle starts on the hostel billing start day
     * JOINING_DATE_BASED -> cycle starts on the tenant's joining day
     */
    private BillingDates findBillingCycleForReassign(Customers customers, Date date, BillingDates billingDates) {
        if (BillingType.JOINING_DATE_BASED.name().equalsIgnoreCase(billingDates.typeOfBilling())) {
            return hostelService.getJoiningBasedCurrentMonthBillingDate(customers.getJoiningDate(), customers.getHostelId(), date);
        }

        int billStartDay = Utils.dateToDate(billingDates.currentBillStartDate());
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.DAY_OF_MONTH, Math.min(billStartDay, calendar.getActualMaximum(Calendar.DAY_OF_MONTH)));
        if (Utils.compareWithTwoDates(date, calendar.getTime()) < 0) {
            calendar.set(Calendar.DAY_OF_MONTH, 1);
            calendar.add(Calendar.MONTH, -1);
            calendar.set(Calendar.DAY_OF_MONTH, Math.min(billStartDay, calendar.getActualMaximum(Calendar.DAY_OF_MONTH)));
        }
        Date cycleStart = calendar.getTime();
        Date cycleEnd = Utils.findLastDate(billStartDay, cycleStart);

        return new BillingDates(cycleStart, cycleEnd, null, billingDates.dueDays(), billingDates.hasGracePeriod(),
                billingDates.gracePeriodDays(), billingDates.typeOfBilling(), billingDates.billingModel());
    }

    private List<InvoicesV1> findActiveRentInvoices(String customerId) {
        return invoicesV1Repository.findAllRentInvoicesByCustomerId(customerId)
                .stream()
                .filter(i -> !i.isCancelled())
                .filter(i -> !PaymentStatus.CANCELLED.name().equalsIgnoreCase(i.getPaymentStatus()))
                .toList();
    }

    private String findPaymentStatus(double paidAmount, double totalAmount) {
        if (paidAmount <= 0) {
            return totalAmount <= 0 ? PaymentStatus.PAID.name() : PaymentStatus.PENDING.name();
        }
        if (paidAmount >= totalAmount) {
            return PaymentStatus.PAID.name();
        }
        return PaymentStatus.PARTIAL_PAYMENT.name();
    }

    public ReassignRent calculateAndCreateInvoiceForReassign(Customers customers, String joiningDate, Double newRent) {

        Date dateJoiningDate = Utils.stringToDate(joiningDate.replace("/", "-"), Utils.USER_INPUT_DATE_FORMAT);
        BillingDates billingDates = hostelService.getBillingRuleOnDate(customers.getHostelId(), dateJoiningDate);
        if (billingDates != null) {
            if (billingDates.typeOfBilling().equalsIgnoreCase(BillingType.JOINING_DATE_BASED.name())) {
                return calculateAndCreateNewInvoiceForJoiningBasedHostels(customers, dateJoiningDate, newRent, joiningDate);
            }
//            List<InvoicesV1> listInvoices = invoicesV1Repository.findInvoiceByCustomerIdAndDate(customers.getCustomerId(), billingDates.currentBillStartDate(), billingDates.currentBillEndDate());
            InvoicesV1 latestInvoice = invoicesV1Repository.findCurrentRunningInvoice(customers.getCustomerId(), billingDates.currentBillStartDate());
            if (latestInvoice != null) {


                double rent = latestInvoice.getInvoiceItems().stream().filter(item -> com.smartstay.smartstay.ennum.InvoiceItems.RENT.name().equalsIgnoreCase(item.getInvoiceItem())).mapToDouble(InvoiceItems::getAmount).sum();
                long noOfDaysInBillingCycle = Utils.findNumberOfDays(billingDates.currentBillStartDate(), billingDates.currentBillEndDate());

                BookingsV1 booking = bookingsService.findBookingsByCustomerIdAndHostelId(customers.getCustomerId(), customers.getHostelId());
                if (booking == null || booking.getRentAmount() == null) {
                    throw new RuntimeException("Booking or rent amount not found for customerId: " + customers.getCustomerId());
                }
                double oldMonthlyRent = booking.getRentAmount();
                double rentPerDay = oldMonthlyRent / noOfDaysInBillingCycle;
                if (Utils.compareWithTwoDates(dateJoiningDate, latestInvoice.getInvoiceStartDate()) == 0) {
                    long noOfDaysInCurrentMonth = Utils.findNumberOfDays(billingDates.currentBillStartDate(), billingDates.currentBillEndDate());
                    double rentPerDayNew = newRent / noOfDaysInCurrentMonth;
                    long noOfDaysStaying = Utils.findNumberOfDays(dateJoiningDate, billingDates.currentBillEndDate());
                    double rentForNewInvoice = Math.round(noOfDaysStaying * rentPerDayNew);

                    double currentPaid = latestInvoice.getPaidAmount() != null ? latestInvoice.getPaidAmount() : 0.0;
                    double newBalanceAmount = 0.0;

                    latestInvoice.getInvoiceItems().stream().filter(item -> com.smartstay.smartstay.ennum.InvoiceItems.RENT.name().equalsIgnoreCase(item.getInvoiceItem())).findFirst().ifPresent(item -> {
                        item.setAmount(rentForNewInvoice);
                        invoiceItemService.updateInvoiceItems(item);
                    });

                    double totalAmountUpdate = (latestInvoice.getTotalAmount() - rent) + rentForNewInvoice;
                    latestInvoice.setTotalAmount(totalAmountUpdate);
                    latestInvoice.setPayableAmount(Utils.roundOffWithTwoDigit(totalAmountUpdate));
                    latestInvoice.setInvoiceAmount(Utils.roundOfDouble(totalAmountUpdate));
                    latestInvoice.setBasePrice(totalAmountUpdate);
                    latestInvoice.setSubTotal(totalAmountUpdate);
                    latestInvoice.setInvoiceType(InvoiceType.REASSIGN_RENT.name());

                    if (currentPaid >= totalAmountUpdate) {
                        latestInvoice.setPaymentStatus(PaymentStatus.PAID.name());
                        latestInvoice.setPaidAmount(totalAmountUpdate);
                        newBalanceAmount = currentPaid - totalAmountUpdate;
                    } else if (currentPaid > 0) {
                        latestInvoice.setPaymentStatus(PaymentStatus.PARTIAL_PAYMENT.name());
                        latestInvoice.setPaidAmount(currentPaid);
                    } else {
                        latestInvoice.setPaymentStatus(PaymentStatus.PENDING.name());
                        latestInvoice.setPaidAmount(0.0);
                    }

                    invoicesV1Repository.save(latestInvoice);
                    return new ReassignRent(latestInvoice.getInvoiceId(), latestInvoice.getInvoiceId(), newBalanceAmount, latestInvoice.getInvoiceStartDate());

                } else {
                    Calendar lastDayCal = Calendar.getInstance();
                    lastDayCal.setTime(dateJoiningDate);
                    lastDayCal.set(Calendar.DAY_OF_MONTH, lastDayCal.get(Calendar.DAY_OF_MONTH) - 1);
                    latestInvoice.setInvoiceEndDate(lastDayCal.getTime());

                    long noOfDaysStayed = Utils.findNumberOfDays(latestInvoice.getInvoiceStartDate(), lastDayCal.getTime());

                    double balanceAmount = 0.0;
                    double rentForOldInvoice = Math.round(noOfDaysStayed * rentPerDay);
                    double totalAmountForOldInvoice = (latestInvoice.getTotalAmount() - rent) + rentForOldInvoice;

                    if (latestInvoice.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PAID.name())) {
                        balanceAmount = latestInvoice.getTotalAmount() - totalAmountForOldInvoice;
                        latestInvoice.setPaidAmount(totalAmountForOldInvoice);
                    } else if (latestInvoice.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PARTIAL_PAYMENT.name())) {
                        balanceAmount = latestInvoice.getPaidAmount() - totalAmountForOldInvoice;

                        if (latestInvoice.getPaidAmount() >= rentForOldInvoice) {
                            latestInvoice.setPaymentStatus(PaymentStatus.PAID.name());
                            latestInvoice.setPaidAmount(totalAmountForOldInvoice);
                        } else {
                            if (latestInvoice.getPaidAmount() > 0) {
                                double paidAmountForOldRent = latestInvoice.getPaidAmount() - rentForOldInvoice;
                                latestInvoice.setPaymentStatus(PaymentStatus.PARTIAL_PAYMENT.name());
                                latestInvoice.setPaidAmount(paidAmountForOldRent);
                            }
                        }

                    } else {
                        balanceAmount = 0;
                    }

                    latestInvoice.setSubTotal(totalAmountForOldInvoice);
                    latestInvoice.setTotalAmount(totalAmountForOldInvoice);
                    latestInvoice.setPayableAmount(Utils.roundOffWithTwoDigit(totalAmountForOldInvoice));
                    latestInvoice.setInvoiceAmount(Utils.roundOfDouble(totalAmountForOldInvoice));
                    latestInvoice.setBasePrice(totalAmountForOldInvoice);

                    latestInvoice.getInvoiceItems().stream().filter(item -> com.smartstay.smartstay.ennum.InvoiceItems.RENT.name().equalsIgnoreCase(item.getInvoiceItem())).findFirst().map(item -> {
                        item.setAmount(rentForOldInvoice);
                        return item;
                    }).ifPresent(modifiedRentItems -> invoiceItemService.updateInvoiceItems(modifiedRentItems));

                    invoicesV1Repository.save(latestInvoice);

                    return createNewInvoice(latestInvoice, joiningDate, newRent, billingDates, balanceAmount);
                }

            }
        }

        return null;
    }

    private ReassignRent calculateAndCreateNewInvoiceForJoiningBasedHostels(Customers customers, Date joiningDate, Double newRent, String strJoiningDate) {
        BillingDates joiningBasedBillingRule = hostelService.getJoiningBasedCurrentMonthBillingDate(customers.getJoiningDate(), customers.getHostelId(), joiningDate);
        if (joiningBasedBillingRule != null) {
            InvoicesV1 latestInvoice = invoicesV1Repository.findCurrentRunningInvoice(customers.getCustomerId(), joiningBasedBillingRule.currentBillStartDate());
            if (latestInvoice != null) {
                CustomersBedHistory latestHistory = customersBedHistoryService.getLatestCustomerBed(customers.getCustomerId());
                Date startDate = joiningBasedBillingRule.currentBillStartDate();
                if (Utils.compareWithTwoDates(startDate, latestHistory.getStartDate()) < 0) {
                    startDate = latestHistory.getStartDate();
                }

//                double rent = latestInvoice.getInvoiceItems().stream().filter(item -> com.smartstay.smartstay.ennum.InvoiceItems.RENT.name().equalsIgnoreCase(item.getInvoiceItem())).mapToDouble(InvoiceItems::getAmount).sum();
                double rent = bookingsService.getCurrentRent(customers.getCustomerId());

                if (Utils.compareWithTwoDates(joiningDate, latestInvoice.getInvoiceStartDate()) == 0) {

                    double rentForNewInvoice = newRent;

                    double currentPaid = latestInvoice.getPaidAmount() != null ? latestInvoice.getPaidAmount() : 0.0;
                    double newBalanceAmount = 0.0;

                    latestInvoice.getInvoiceItems().stream().filter(item -> com.smartstay.smartstay.ennum.InvoiceItems.RENT.name().equalsIgnoreCase(item.getInvoiceItem())).findFirst().ifPresent(item -> {
                        item.setAmount(rentForNewInvoice);
                        invoiceItemService.updateInvoiceItems(item);
                    });

                    double totalAmountUpdate = (latestInvoice.getTotalAmount() - rent) + rentForNewInvoice;
                    latestInvoice.setTotalAmount(totalAmountUpdate);
                    latestInvoice.setBasePrice(totalAmountUpdate);
                    latestInvoice.setSubTotal(totalAmountUpdate);
                    latestInvoice.setPayableAmount(Utils.roundOffWithTwoDigit(totalAmountUpdate));
                    latestInvoice.setInvoiceAmount(Utils.roundOfDouble(totalAmountUpdate));
                    latestInvoice.setInvoiceType(InvoiceType.REASSIGN_RENT.name());

                    if (currentPaid >= totalAmountUpdate) {
                        latestInvoice.setPaymentStatus(PaymentStatus.PAID.name());
                        latestInvoice.setPaidAmount(totalAmountUpdate);
                        newBalanceAmount = currentPaid - totalAmountUpdate;
                    } else if (currentPaid > 0) {
                        latestInvoice.setPaymentStatus(PaymentStatus.PARTIAL_PAYMENT.name());
                        latestInvoice.setPaidAmount(currentPaid);
                    } else {
                        latestInvoice.setPaymentStatus(PaymentStatus.PENDING.name());
                        latestInvoice.setPaidAmount(0.0);
                    }

                    invoicesV1Repository.save(latestInvoice);
                    return new ReassignRent(latestInvoice.getInvoiceId(), latestInvoice.getInvoiceId(), newBalanceAmount, latestInvoice.getInvoiceStartDate());

                } else {
                    long noOfDaysInCurrentMonth = Utils.findNumberOfDays(joiningBasedBillingRule.currentBillStartDate(), joiningBasedBillingRule.currentBillEndDate());
                    double rentPerday = rent / noOfDaysInCurrentMonth;

                    Calendar lastDayCal = Calendar.getInstance();
                    lastDayCal.setTime(joiningDate);
                    lastDayCal.add(Calendar.DAY_OF_MONTH, -1);

                    long noOfDaysInOldInvoice = Utils.findNumberOfDays(startDate, lastDayCal.getTime());
                    latestInvoice.setInvoiceEndDate(lastDayCal.getTime());

                    double rentForOldInvoice = noOfDaysInOldInvoice * rentPerday;
                    double totalAmountForOldInvoice = rentForOldInvoice;

                    double balanceAmount = 0.0;
                    if (latestInvoice.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PAID.name())) {
                        balanceAmount = latestInvoice.getTotalAmount() - totalAmountForOldInvoice;
                        latestInvoice.setPaidAmount(totalAmountForOldInvoice);
                    } else if (latestInvoice.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PARTIAL_PAYMENT.name())) {
                        balanceAmount = latestInvoice.getPaidAmount() - totalAmountForOldInvoice;

                        if (latestInvoice.getPaidAmount() >= rentForOldInvoice) {
                            latestInvoice.setPaymentStatus(PaymentStatus.PAID.name());
                            latestInvoice.setPaidAmount(totalAmountForOldInvoice);
                        } else {
                            if (latestInvoice.getPaidAmount() > 0) {
                                double paidAmountForOldRent = latestInvoice.getPaidAmount() - rentForOldInvoice;
                                latestInvoice.setPaymentStatus(PaymentStatus.PARTIAL_PAYMENT.name());
                                latestInvoice.setPaidAmount(paidAmountForOldRent);
                            }
                        }

                    } else {
                        balanceAmount = 0;
                    }

                    latestInvoice.setSubTotal(totalAmountForOldInvoice);
                    latestInvoice.setTotalAmount(totalAmountForOldInvoice);
                    latestInvoice.setPayableAmount(Utils.roundOffWithTwoDigit(totalAmountForOldInvoice));
                    latestInvoice.setInvoiceAmount(Utils.roundOfDouble(totalAmountForOldInvoice));

                    latestInvoice.getInvoiceItems().stream().filter(item -> com.smartstay.smartstay.ennum.InvoiceItems.RENT.name().equalsIgnoreCase(item.getInvoiceItem())).findFirst().map(item -> {
                        item.setAmount(rentForOldInvoice);
                        return item;
                    }).ifPresent(modifiedRentItems -> invoiceItemService.updateInvoiceItems(modifiedRentItems));

                    invoicesV1Repository.save(latestInvoice);

                    return createNewInvoice(latestInvoice, strJoiningDate, newRent, joiningBasedBillingRule, balanceAmount);
                }

            }
            return null;
        }
        return null;
    }

    public ReassignRent createNewInvoice(InvoicesV1 oldInvoice, String joiningDate, Double rent, BillingDates billingDates, double balanceAmount) {
        double newBalanceAmount = 0.0;
        Date dateJoiningDate = Utils.stringToDate(joiningDate.replace("/", "-"), Utils.USER_INPUT_DATE_FORMAT);
        long noOfDaysInCurrentMonth = Utils.findNumberOfDays(billingDates.currentBillStartDate(), billingDates.currentBillEndDate());

        double rentPerDay = rent / noOfDaysInCurrentMonth;
        long noOfDaysStaying = Utils.findNumberOfDays(dateJoiningDate, billingDates.currentBillEndDate());

        double rentForNewInvoice = Math.round(noOfDaysStaying * rentPerDay);

        String invoiceNumber = null;
        BillTemplates templates = templateService.getBillTemplate(oldInvoice.getHostelId(), InvoiceType.RENT.name());
        if (templates != null) {
            InvoicesV1 inv = invoicesV1Repository.findLatestInvoiceByPrefix(templates.prefix(), oldInvoice.getHostelId());
            if (inv == null) {
                String invoice = templates.prefix() + "-" + templates.suffix();
                invoiceNumber = invoice;
            } else {
                invoiceNumber = Utils.formPrefixSuffix(inv.getInvoiceNumber());
            }
        }

        InvoicesV1 invoicesV1 = new InvoicesV1();
        invoicesV1.setBasePrice(rentForNewInvoice);
        invoicesV1.setSubTotal(rentForNewInvoice);
        invoicesV1.setTotalAmount(rentForNewInvoice);
        invoicesV1.setPayableAmount(Utils.roundOffWithTwoDigit(rentForNewInvoice));
        invoicesV1.setInvoiceAmount(Utils.roundOfDouble(rentForNewInvoice));
        invoicesV1.setInvoiceStartDate(Utils.convertToTimeStamp(dateJoiningDate));
        invoicesV1.setInvoiceEndDate(Utils.convertToTimeStamp(billingDates.currentBillEndDate()));
        invoicesV1.setCreatedBy(authentication.getName());
        invoicesV1.setCreatedAt(new Date());
        invoicesV1.setInvoiceType(InvoiceType.REASSIGN_RENT.name());
        invoicesV1.setCustomerId(oldInvoice.getCustomerId());
        invoicesV1.setCustomerMobile(oldInvoice.getCustomerMobile());
        invoicesV1.setCustomerMailId(oldInvoice.getCustomerMailId());
        invoicesV1.setInvoiceNumber(invoiceNumber);

        if (balanceAmount == 0) {
            invoicesV1.setPaymentStatus(PaymentStatus.PENDING.name());
            invoicesV1.setPaidAmount(0.0);
        } else {
            if (balanceAmount >= rentForNewInvoice) {
                invoicesV1.setPaymentStatus(PaymentStatus.PAID.name());
                invoicesV1.setPaidAmount(rentForNewInvoice);
                newBalanceAmount = balanceAmount - rentForNewInvoice;
            } else {
                invoicesV1.setPaymentStatus(PaymentStatus.PARTIAL_PAYMENT.name());
                invoicesV1.setPaidAmount(balanceAmount);
            }

        }

        invoicesV1.setCreatedBy(authentication.getName());
        invoicesV1.setInvoiceDueDate(Utils.convertToTimeStamp(Utils.addDaysToDate(dateJoiningDate, billingDates.dueDays() - 1)));
        invoicesV1.setCustomerMobile(invoicesV1.getCustomerMobile());
        invoicesV1.setCustomerMailId(invoicesV1.getCustomerMailId());
        invoicesV1.setGst(0.0);
        invoicesV1.setCgst(0.0);
        invoicesV1.setSgst(0.0);
        invoicesV1.setGstPercentile(0.0);
        invoicesV1.setCreatedAt(new Date());
        invoicesV1.setInvoiceDate(dateJoiningDate);
        invoicesV1.setInvoiceGeneratedDate(new Date());
        invoicesV1.setCancelled(false);
        invoicesV1.setInvoiceMode(InvoiceMode.AUTOMATIC.name());
        invoicesV1.setHostelId(oldInvoice.getHostelId());

        InvoiceItems invoiceItems = new InvoiceItems();
        invoiceItems.setInvoiceItem(com.smartstay.smartstay.ennum.InvoiceItems.RENT.name());
        invoiceItems.setAmount(rentForNewInvoice);
        invoiceItems.setInvoice(invoicesV1);

        List<InvoiceItems> listInvoiceItems = new ArrayList<>();
        listInvoiceItems.add(invoiceItems);
        invoicesV1.setInvoiceItems(listInvoiceItems);

        InvoicesV1 invoicesV11 = invoicesV1Repository.save(invoicesV1);

        return new ReassignRent(oldInvoice.getInvoiceId(), invoicesV11.getInvoiceId(), newBalanceAmount, invoicesV11.getInvoiceStartDate());
    }

    public InvoicesV1 getFinalSettlementStatus(String customerId) {
        List<InvoicesV1> listFinalSettlement = invoicesV1Repository.findByCustomerIdAndInvoiceType(customerId, InvoiceType.SETTLEMENT.name());
        if (listFinalSettlement == null || listFinalSettlement.isEmpty()) {
            return null;
        }

        return listFinalSettlement.stream().findAny().get();
    }

    public boolean isFinalSettlementPaid(InvoicesV1 invoicesV1) {
        Double finalSettlementPaidAmount = transactionService.getFinalSettlementPaidAmount(invoicesV1.getInvoiceId());
        if (invoicesV1.getPaymentStatus() == null) {
            return false;
        }
        if (invoicesV1.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PENDING.name()) || invoicesV1.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PAID.name()) || invoicesV1.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PARTIAL_PAYMENT.name()) || invoicesV1.getPaymentStatus().equalsIgnoreCase(PaymentStatus.REFUNDED.name()) || invoicesV1.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PARTIAL_REFUND.name())) {

            if (invoicesV1.getTotalAmount() < 0) {
                double finalSettlementAmount = -1 * invoicesV1.getTotalAmount();
                return finalSettlementPaidAmount >= finalSettlementAmount;

            }
            return finalSettlementPaidAmount >= invoicesV1.getTotalAmount();
        }

        return false;
    }

    public ResponseEntity<?> initializeRefund(String hostelId, String invoiceId) {
        if (!authentication.isAuthenticated()) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.BAD_REQUEST);
        }
        Users user = usersService.findUserByUserId(authentication.getName());
        if (user == null) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.BAD_REQUEST);
        }
        if (!userHostelService.checkHostelAccess(user.getUserId(), hostelId)) {
            return new ResponseEntity<>(Utils.RESTRICTED_HOSTEL_ACCESS, HttpStatus.BAD_REQUEST);
        }
        if (!rolesService.checkPermission(user.getRoleId(), Utils.MODULE_ID_BOOKING, Utils.PERMISSION_UPDATE)) {
            return new ResponseEntity<>(Utils.ACCESS_RESTRICTED, HttpStatus.FORBIDDEN);
        }
        InvoicesV1 invoicesV1 = invoicesV1Repository.findById(invoiceId).orElse(null);
        if (invoicesV1 == null) {
            return new ResponseEntity<>(Utils.INVALID_INVOICE_ID, HttpStatus.BAD_REQUEST);
        }
        if (invoicesV1.getPaymentStatus().equalsIgnoreCase(PaymentStatus.REFUNDED.name())) {
            return new ResponseEntity<>(Utils.REFUND_COMPLETED, HttpStatus.BAD_REQUEST);
        }
        if (invoicesV1.getPaymentStatus().equalsIgnoreCase(PaymentStatus.CANCELLED.name())) {
            return new ResponseEntity<>(Utils.CANNOT_REFUND_CANCELLED_INVOICE, HttpStatus.BAD_REQUEST);
        }

        double refundableAmount = 0.0;
        double refundedAmount = 0.0;
        double pendingRefund = 0.0;
        String invoiceDate = null;
        if (invoicesV1.getInvoiceType().equalsIgnoreCase(InvoiceType.SETTLEMENT.name())) {
            if (invoicesV1.getTotalAmount() != null && invoicesV1.getTotalAmount() < 0) {
                refundableAmount = -(invoicesV1.getTotalAmount());

                if (invoicesV1.getPaidAmount() != null) {
                    pendingRefund = refundableAmount - invoicesV1.getPaidAmount();
                    refundedAmount = invoicesV1.getPaidAmount();
                } else {
                    pendingRefund = invoicesV1.getTotalAmount() - 0;
                    refundedAmount = 0;
                }
            } else {
                return new ResponseEntity<>(Utils.CANNOT_INITIATE_REFUND, HttpStatus.BAD_REQUEST);
            }
        } else {
            BillingDates billingDates = hostelService.getBillingRuleOnDate(hostelId, new Date());
            if (billingDates != null && billingDates.currentBillStartDate() != null) {
                if (Utils.compareWithTwoDates(invoicesV1.getInvoiceStartDate(), billingDates.currentBillStartDate()) < 0) {
                    return new ResponseEntity<>(Utils.CANNOT_REFUND_FOR_OLD_INVOICES, HttpStatus.BAD_REQUEST);
                }
            }

            if (invoicesV1.getPaidAmount() != null && invoicesV1.getPaidAmount() > 0) {
                refundableAmount = invoicesV1.getPaidAmount();
            } else {
                return new ResponseEntity<>(Utils.CANNOT_REFUND_FOR_UNPAID_INVOICES, HttpStatus.BAD_REQUEST);
            }

        }

        CustomersBedHistory bedHistory = customersBedHistoryService.getLatestCustomerBed(invoicesV1.getCustomerId());
        String bedName = null;
        String floorName = null;
        String roomName = null;
        invoiceDate = Utils.dateToString(invoicesV1.getInvoiceStartDate());
        if (bedHistory != null) {
            com.smartstay.smartstay.dto.beds.BedDetails bedDetails = bedService.getBedDetails(bedHistory.getBedId());
            if (bedDetails != null) {
                bedName = bedDetails.getBedName();
                floorName = bedDetails.getFloorName();
                roomName = bedDetails.getRoomName();
            }
        }
        List<RefundableBanks> listBanks = bankingServiceV2.initializeRefund(invoicesV1.getHostelId());
        InitializeRefund refundInitializations = new InitializeRefund(roomName, floorName, bedName, refundableAmount, refundedAmount, pendingRefund, invoiceDate, listBanks,
                bankingServiceV2.buildAllPaymentMethods(hostelId));
        return new ResponseEntity<>(refundInitializations, HttpStatus.OK);
    }

    public void saveInvoice(InvoicesV1 invoicesV1) {
        invoicesV1Repository.save(invoicesV1);
    }

    public InvoicesV1 getCurrentMonthRentInvoice(String customerId) {
        return invoicesV1Repository.findLatestRentInvoiceByCustomerId(customerId);
    }

    public ResponseEntity<?> generateRecurringManually(String hostelId) {
        if (!authentication.isAuthenticated()) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }

        applicationEventPublisher.publishEvent(new RecurringEvents(this, hostelId));

//        List<com.smartstay.smartstay.dao.BillingRules> listBillingRules = hostelService.findAllHostelsHavingBillingToday();

//        List<HostelV1> listHostels = listBillingRules
//                .stream()
//                .map(BillingRules::getHostel)
//                .toList();
//
//        if (listHostels != null && !listHostels.isEmpty()) {
//           listHostels.forEach(item -> {
//
//           });

//            return new ResponseEntity<>(Utils.CREATED, HttpStatus.CREATED);
//        }
        return new ResponseEntity<>("Not today", HttpStatus.BAD_REQUEST);
    }

    public List<InvoiceCustomer> findDueCustomers(List<String> lisCustomerIds) {
        if (authentication.isAuthenticated()) {
            return invoicesV1Repository.findByCustomerIdAndBedIdsForDue(lisCustomerIds, new Date());
        }
        return null;
    }

    public Integer getPendingInvoiceCounts(String hostelId) {
        return invoicesV1Repository.findPendingInvoices(hostelId).size();
    }

    public void updateJoiningDateOnAdvanceInvoice(String customerId, Date joiningDate) {
        List<InvoicesV1> invoicesV1 = invoicesV1Repository.findByCustomerIdAndInvoiceType(customerId, InvoiceType.ADVANCE.name());
        if (invoicesV1 != null && !invoicesV1.isEmpty()) {
            BillingDates billingDates = hostelService.getBillingRuleOnDate(invoicesV1.get(0).getHostelId(), joiningDate);
            InvoicesV1 inv1 = invoicesV1.get(0);
            inv1.setInvoiceStartDate(Utils.convertToTimeStamp(joiningDate));
            inv1.setInvoiceDate(Utils.convertToTimeStamp(joiningDate));
            Date dueDate = Utils.addDaysToDate(joiningDate, billingDates.dueDays() - 1);
            inv1.setInvoiceDueDate(Utils.convertToTimeStamp(dueDate));

            invoicesV1Repository.save(inv1);
        }
    }

    public boolean updateJoiningDate(Customers customers, Date joinigDate, String hostelId, Date oldJoiningDate, Date newJoiningDate, Double rent) {
        BillingDates billingDatesForOldJoiningDates = hostelService.getBillingRuleOnDate(hostelId, oldJoiningDate);
        BillingDates currentMonthBillingDates = hostelService.getBillingRuleOnDate(hostelId, new Date());

        if (currentMonthBillingDates.typeOfBilling().equalsIgnoreCase(BillingType.JOINING_DATE_BASED.name())) {
            List<String> invoicesTypes = new ArrayList<>();
            invoicesTypes.add(InvoiceType.RENT.name());
            invoicesTypes.add(InvoiceType.REASSIGN_RENT.name());
            invoicesTypes.add(InvoiceType.ADDITIONAL_ADVANCE.name());
            invoicesTypes.add(InvoiceType.OTHER.name());

            List<InvoicesV1> listInvoices = invoicesV1Repository.findInvoicesByCustomerIdAndTypeIn(customers.getCustomerId(), invoicesTypes);
            if (exceedsJoiningDateChangeInvoiceLimit(listInvoices, currentMonthBillingDates)) {
                return false;
            }
            List<InvoicesV1> findPaidOrParialyPaidInvoices = listInvoices.stream().filter(i -> i.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PAID.name()) || i.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PARTIAL_PAYMENT.name())).toList();
            if (!findPaidOrParialyPaidInvoices.isEmpty()) {
                return false;
            }
            if (Utils.compareWithTwoDates(oldJoiningDate, currentMonthBillingDates.currentBillStartDate()) < 0) {
                if (Utils.compareWithTwoDates(newJoiningDate, currentMonthBillingDates.currentBillStartDate()) < 0) {
                    //old month to old month
                    if (!listInvoices.isEmpty()) {
                        return false;
                    }
                    findAndUpdateAdvanceInvoice(customers.getCustomerId(), hostelId, joinigDate, currentMonthBillingDates);
                    return true;
                }
                if (Utils.compareWithTwoDates(newJoiningDate, currentMonthBillingDates.currentBillStartDate()) >= 0) {
                    //old month to current month
                    if (!listInvoices.isEmpty()) {
                        return false;
                    }
                    if (!currentMonthBillingDates.billingModel().equalsIgnoreCase(BillingModel.POSTPAID.name())) {
                        createNewInvoiceForCurrentMonthForJoiningBasedBilling(customers, hostelId, joinigDate, rent, currentMonthBillingDates);
                    }
                    findAndUpdateAdvanceInvoice(customers.getCustomerId(), hostelId, joinigDate, currentMonthBillingDates);
                    return true;
                }
            } else {
                //old joining date is less than current month
                if (Utils.compareWithTwoDates(oldJoiningDate, currentMonthBillingDates.currentBillStartDate()) >= 0) {
                    //checking new joining date is less than month start
                    if (Utils.compareWithTwoDates(newJoiningDate, currentMonthBillingDates.currentBillStartDate()) < 0) {
                        findAndDeleteRentalInvoice(customers.getCustomerId(), oldJoiningDate);
                    } else {
                        //current month to current month
                        findAndUpdateRentalInvoice(customers.getCustomerId(), oldJoiningDate, joinigDate, currentMonthBillingDates, rent);
                    }

                    findAndUpdateAdvanceInvoice(customers.getCustomerId(), hostelId, joinigDate, currentMonthBillingDates);
                    return true;
                }
            }
        }
        else {
            if (currentMonthBillingDates.billingModel().equalsIgnoreCase(BillingModel.PREPAID.name())) {

                List<InvoicesV1> listInvoices = invoicesV1Repository.findAllInvoicesExceptCurrentMonth(customers.getCustomerId(), hostelId, currentMonthBillingDates.currentBillStartDate());
                if (listInvoices != null && listInvoices.size() > 1) {
                    return false;
                }
                List<InvoicesV1> listCurrentMonthOtherInvoices = invoicesV1Repository.findCurrentMonthOtherInvoices(customers.getCustomerId(), customers.getHostelId(), currentMonthBillingDates.currentBillStartDate());
                if (listCurrentMonthOtherInvoices != null && !listCurrentMonthOtherInvoices.isEmpty()) {
                    return false;
                }
                //old to old
                //old joining date was older than current month
                if (Utils.compareWithTwoDates(oldJoiningDate, currentMonthBillingDates.currentBillStartDate()) < 0) {
//                    updates date from old date to old date
                    if (Utils.compareWithTwoDates(newJoiningDate, currentMonthBillingDates.currentBillStartDate()) <= 0) {
                        updateJoiningDateOnAdvanceInvoice(customers.getCustomerId(), joinigDate);
                        return true;
                    }
                    //old to current
                    if (Utils.compareWithTwoDates(newJoiningDate, currentMonthBillingDates.currentBillStartDate()) >= 0) {
                        updateJoiningDateOnAdvanceInvoice(customers.getCustomerId(), joinigDate);
                        findAndUpdateCurrentMonthInvoiceDates(customers.getCustomerId(), hostelId, rent, currentMonthBillingDates, newJoiningDate);
                        return true;
                    }
                }
                //current to old
                else if (Utils.compareWithTwoDates(oldJoiningDate, currentMonthBillingDates.currentBillStartDate()) >= 0) {
                    if (Utils.compareWithTwoDates(newJoiningDate, currentMonthBillingDates.currentBillStartDate()) <= 0) {
                        updateJoiningDateOnAdvanceInvoice(customers.getCustomerId(), joinigDate);
                        findAndUpdateCurrentMonthInvoiceDates(customers.getCustomerId(), hostelId, rent, currentMonthBillingDates, newJoiningDate);

                        return true;
                    }
                    if (Utils.compareWithTwoDates(newJoiningDate, currentMonthBillingDates.currentBillStartDate()) >= 0) {
                        updateJoiningDateOnAdvanceInvoice(customers.getCustomerId(), joinigDate);
                        findAndUpdateCurrentMonthInvoiceDates(customers.getCustomerId(), hostelId, rent, currentMonthBillingDates, newJoiningDate);
//                        findOldInvoiceAndUpdate(customers.getCustomerId(), oldJoiningDate, joinigDate, hostelId, rent);
                        return true;
                    }

                }
            }
            else {
                List<InvoicesV1> listInvoices = invoicesV1Repository.findAllInvoicesExceptCurrentMonth(customers.getCustomerId(), hostelId, currentMonthBillingDates.currentBillStartDate());
                if (listInvoices != null && listInvoices.size() > 1) {
                    return false;
                }
                List<InvoicesV1> listCurrentMonthOtherInvoices = invoicesV1Repository.findCurrentMonthOtherInvoices(customers.getCustomerId(), customers.getHostelId(), currentMonthBillingDates.currentBillStartDate());
                if (listCurrentMonthOtherInvoices != null && !listCurrentMonthOtherInvoices.isEmpty()) {
                    return false;
                }
                Calendar calendar = Calendar.getInstance();
                calendar.setTime(currentMonthBillingDates.currentBillStartDate());
                calendar.add(Calendar.DAY_OF_MONTH, -1);

                BillingDates runningInvoiceDates = hostelService.getBillingRuleOnDate(hostelId, calendar.getTime());
                InvoicesV1 currentRunningInvoice = invoicesV1Repository.findCurrentRunningInvoice(customers.getCustomerId(), runningInvoiceDates.currentBillStartDate());


                if (Utils.compareWithTwoDates(oldJoiningDate, currentMonthBillingDates.currentBillStartDate()) < 0) {
                    updateJoiningDateOnAdvanceInvoice(customers.getCustomerId(), newJoiningDate);
                    //old to old
                    if (Utils.compareWithTwoDates(newJoiningDate, currentMonthBillingDates.currentBillStartDate()) < 0) {
                        //create full rental invoice for invoice running month
                        if (Utils.compareWithTwoDates(newJoiningDate, runningInvoiceDates.currentBillStartDate()) <= 0) {
                            return createFullRentRunningInvoice(customers, rent, currentRunningInvoice, runningInvoiceDates);
                        }
                        //new joining date is inside running invoice period
                        else if (Utils.compareWithTwoDates(newJoiningDate, runningInvoiceDates.currentBillStartDate()) > 0) {
                            return calculateAndCreateNewInvoiceForPostpaid(rent, customers, newJoiningDate, currentRunningInvoice, runningInvoiceDates);
                        } else if (Utils.compareWithTwoDates(newJoiningDate, runningInvoiceDates.currentBillEndDate()) > 0) {
                            if (currentRunningInvoice != null) {
                                invoicesV1Repository.delete(currentRunningInvoice);
                            }
                            return true;
                        }
                    } else if (Utils.compareWithTwoDates(newJoiningDate, currentMonthBillingDates.currentBillStartDate()) >= 0) {
                        if (currentRunningInvoice != null) {
                            invoicesV1Repository.delete(currentRunningInvoice);
                        }
                        return true;
                    }
                } else if (Utils.compareWithTwoDates(oldJoiningDate, currentMonthBillingDates.currentBillStartDate()) >= 0) {
                    if (Utils.compareWithTwoDates(newJoiningDate, currentMonthBillingDates.currentBillStartDate()) >= 0) {
                        updateJoiningDateOnAdvanceInvoice(customers.getCustomerId(), newJoiningDate);
                    } else {
                        updateJoiningDateOnAdvanceInvoice(customers.getCustomerId(), newJoiningDate);
                        if (Utils.compareWithTwoDates(newJoiningDate, runningInvoiceDates.currentBillStartDate()) <= 0) {
                            return createFullRentRunningInvoice(customers, rent, currentRunningInvoice, runningInvoiceDates);
                        } else if (Utils.compareWithTwoDates(newJoiningDate, runningInvoiceDates.currentBillStartDate()) > 0) {
                            return calculateAndCreateNewInvoiceForPostpaid(rent, customers, newJoiningDate, currentRunningInvoice, runningInvoiceDates);
                        }
                    }
                    return true;
                }
            }
        }


        return true;

    }

    private boolean calculateAndCreateNewInvoiceForPostpaid(Double rent, Customers customers, Date newJoiningDate, InvoicesV1 currentRunningInvoice, BillingDates runningInvoiceDates) {
        long noOfDaysInInvoiceMonth = Utils.findNumberOfDays(runningInvoiceDates.currentBillStartDate(), runningInvoiceDates.currentBillEndDate());
        long noOfDaysToStay = Utils.findNumberOfDays(newJoiningDate, runningInvoiceDates.currentBillEndDate());
        double rentPerDay = rent / noOfDaysInInvoiceMonth;
        double rentForStayedDays = rentPerDay * noOfDaysToStay;
        Date invoiceDate = new Date();
        Date invoiceStartDate = runningInvoiceDates.currentBillStartDate();
        Date invoiceDueDate = Utils.addDaysToDate(runningInvoiceDates.currentBillStartDate(), runningInvoiceDates.dueDays() - 1);
        if (Utils.compareWithTwoDates(runningInvoiceDates.currentBillStartDate(), newJoiningDate) < 0) {
            invoiceStartDate = newJoiningDate;
        }
        Calendar cal = Calendar.getInstance();
        cal.setTime(runningInvoiceDates.currentBillEndDate());
        cal.add(Calendar.DAY_OF_MONTH, 1);
        invoiceDate = cal.getTime();
        invoiceDueDate = Utils.addDaysToDate(invoiceDate, runningInvoiceDates.dueDays() - 1);

        if (runningInvoiceDates.hasGracePeriod()) {
            int gracePeriodDays = 0;
            if (runningInvoiceDates.gracePeriodDays() != null) {
                gracePeriodDays = runningInvoiceDates.gracePeriodDays();
            }
            Date gracePeriodDates = Utils.addDaysToDate(newJoiningDate, gracePeriodDays);
            if (Utils.compareWithTwoDates(newJoiningDate, gracePeriodDates) <= 0) {
                rentForStayedDays = rent;
            }
        }

        if (currentRunningInvoice == null) {
            InvoicesV1 invoicesV1 = new InvoicesV1();
            String invoiceNumber = generateInvoiceNumber(customers.getHostelId(), InvoiceType.RENT.name());
            invoicesV1.setCustomerId(customers.getCustomerId());
            invoicesV1.setHostelId(customers.getHostelId());
            invoicesV1.setInvoiceNumber(invoiceNumber);
            invoicesV1.setCustomerMobile(customers.getMobile());
            invoicesV1.setInvoiceType(InvoiceType.RENT.name());
            invoicesV1.setBasePrice(Utils.roundOfDouble(rentForStayedDays));
            invoicesV1.setTotalAmount(Utils.roundOfDouble(rentForStayedDays));
            invoicesV1.setSubTotal(Utils.roundOfDouble(rentForStayedDays));
            invoicesV1.setPayableAmount(Utils.roundOffWithTwoDigit(rentForStayedDays));
            invoicesV1.setInvoiceAmount(Utils.roundOfDouble(rentForStayedDays));
            invoicesV1.setGst(0.0);
            invoicesV1.setCgst(0.0);
            invoicesV1.setSgst(0.0);
            invoicesV1.setGst(0.0);
            invoicesV1.setPaymentStatus(PaymentStatus.PENDING.name());

            invoicesV1.setOthersDescription(null);
            invoicesV1.setInvoiceMode(InvoiceMode.AUTOMATIC.name());
            invoicesV1.setCancelled(false);
            invoicesV1.setCreatedBy(authentication.getName());
            invoicesV1.setUpdatedBy(authentication.getName());
            invoicesV1.setInvoiceGeneratedDate(new Date());
            invoicesV1.setInvoiceDate(Utils.convertToTimeStamp(invoiceDate));
            invoicesV1.setInvoiceStartDate(Utils.convertToTimeStamp(invoiceStartDate));
            invoicesV1.setInvoiceDueDate(Utils.convertToTimeStamp(invoiceDueDate));
            invoicesV1.setInvoiceEndDate(Utils.convertToTimeStamp(runningInvoiceDates.currentBillEndDate()));
            invoicesV1.setCreatedAt(new Date());
            invoicesV1.setUpdatedAt(new Date());

            List<InvoiceItems> listInvoiceItems = new ArrayList<>();
            InvoiceItems invoiceItems = new InvoiceItems();
            invoiceItems.setInvoice(invoicesV1);
            invoiceItems.setInvoiceItem(com.smartstay.smartstay.ennum.InvoiceItems.RENT.name());
            invoiceItems.setAmount(rentForStayedDays);
            listInvoiceItems.add(invoiceItems);

            invoicesV1.setInvoiceItems(listInvoiceItems);

            InvoicesV1 invoicesV11 = invoicesV1Repository.save(invoicesV1);
        } else {
            double totalInvoiceAmount = invoiceItemService.updateInvoiceRentAmount(currentRunningInvoice.getInvoiceId(), rentForStayedDays);
            currentRunningInvoice.setTotalAmount(Utils.roundOfDouble(totalInvoiceAmount));
            currentRunningInvoice.setSubTotal(Utils.roundOfDouble(totalInvoiceAmount));
            currentRunningInvoice.setPayableAmount(Utils.roundOffWithTwoDigit(rentForStayedDays));
            currentRunningInvoice.setInvoiceAmount(Utils.roundOfDouble(rentForStayedDays));
            currentRunningInvoice.setBasePrice(Utils.roundOfDouble(totalInvoiceAmount));
            currentRunningInvoice.setInvoiceStartDate(Utils.convertToTimeStamp(invoiceStartDate));
            currentRunningInvoice.setInvoiceEndDate(Utils.convertToTimeStamp(runningInvoiceDates.currentBillEndDate()));
            currentRunningInvoice.setInvoiceDate(Utils.convertToTimeStamp(invoiceDate));
            currentRunningInvoice.setInvoiceDueDate(invoiceDueDate);

            invoicesV1Repository.save(currentRunningInvoice);
        }
        return true;
    }

    private boolean createFullRentRunningInvoice(Customers customers, Double fullrent, InvoicesV1 currentRunningInvoice, BillingDates runningInvoiceDates) {
        if (currentRunningInvoice == null) {
            Date invoiceStartDate = runningInvoiceDates.currentBillStartDate();
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(runningInvoiceDates.currentBillEndDate());
            calendar.add(Calendar.DAY_OF_MONTH, 1);

            Date dueDate = Utils.addDaysToDate(calendar.getTime(), runningInvoiceDates.dueDays() - 1);

            InvoicesV1 invoicesV1 = new InvoicesV1();
            String invoiceNumber = generateInvoiceNumber(customers.getHostelId(), InvoiceType.RENT.name());
            invoicesV1.setCustomerId(customers.getCustomerId());
            invoicesV1.setHostelId(customers.getHostelId());
            invoicesV1.setInvoiceNumber(invoiceNumber);
            invoicesV1.setCustomerMobile(customers.getMobile());
            invoicesV1.setInvoiceType(InvoiceType.RENT.name());
            invoicesV1.setBasePrice(Utils.roundOfDouble(fullrent));
            invoicesV1.setTotalAmount(Utils.roundOfDouble(fullrent));
            invoicesV1.setPayableAmount(Utils.roundOffWithTwoDigit(fullrent));
            invoicesV1.setInvoiceAmount(Utils.roundOfDouble(fullrent));
            invoicesV1.setSubTotal(Utils.roundOfDouble(fullrent));
            invoicesV1.setGst(0.0);
            invoicesV1.setCgst(0.0);
            invoicesV1.setSgst(0.0);
            invoicesV1.setGst(0.0);
            invoicesV1.setPaymentStatus(PaymentStatus.PENDING.name());

            invoicesV1.setOthersDescription(null);
            invoicesV1.setInvoiceMode(InvoiceMode.AUTOMATIC.name());
            invoicesV1.setCancelled(false);
            invoicesV1.setCreatedBy(authentication.getName());
            invoicesV1.setUpdatedBy(authentication.getName());
            invoicesV1.setInvoiceGeneratedDate(new Date());
            invoicesV1.setInvoiceDate(Utils.convertToTimeStamp(calendar.getTime()));
            invoicesV1.setInvoiceStartDate(Utils.convertToTimeStamp(invoiceStartDate));
            invoicesV1.setInvoiceDueDate(Utils.convertToTimeStamp(dueDate));
            invoicesV1.setInvoiceEndDate(Utils.convertToTimeStamp(runningInvoiceDates.currentBillEndDate()));
            invoicesV1.setCreatedAt(new Date());
            invoicesV1.setUpdatedAt(new Date());

            List<InvoiceItems> listInvoiceItems = new ArrayList<>();
            InvoiceItems invoiceItems = new InvoiceItems();
            invoiceItems.setInvoice(invoicesV1);
            invoiceItems.setInvoiceItem(com.smartstay.smartstay.ennum.InvoiceItems.RENT.name());
            invoiceItems.setAmount(Utils.roundOffWithTwoDigit(fullrent));
            listInvoiceItems.add(invoiceItems);

            invoicesV1.setInvoiceItems(listInvoiceItems);

            InvoicesV1 invoicesV11 = invoicesV1Repository.save(invoicesV1);

        } else {
            Date invoiceStartDate = runningInvoiceDates.currentBillStartDate();
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(runningInvoiceDates.currentBillEndDate());
            calendar.add(Calendar.DAY_OF_MONTH, 1);

            Date dueDate = Utils.addDaysToDate(calendar.getTime(), runningInvoiceDates.dueDays() - 1);

            Double totalAmount = invoiceItemService.updateInvoiceRentAmount(currentRunningInvoice.getInvoiceId(), fullrent);
            currentRunningInvoice.setTotalAmount(totalAmount);
            currentRunningInvoice.setPayableAmount(Utils.roundOffWithTwoDigit(totalAmount));
            currentRunningInvoice.setInvoiceAmount(Utils.roundOfDouble(totalAmount));
            currentRunningInvoice.setBasePrice(totalAmount);
            currentRunningInvoice.setSubTotal(totalAmount);
            currentRunningInvoice.setGst(0.0);
            currentRunningInvoice.setSgst(0.0);
            currentRunningInvoice.setCgst(0.0);
            currentRunningInvoice.setGstPercentile(0.0);
            currentRunningInvoice.setGstPercentile(0.0);
            currentRunningInvoice.setInvoiceGeneratedDate(new Date());
            currentRunningInvoice.setInvoiceDate(Utils.convertToTimeStamp(calendar.getTime()));
            currentRunningInvoice.setInvoiceStartDate(Utils.convertToTimeStamp(invoiceStartDate));
            currentRunningInvoice.setInvoiceDueDate(Utils.convertToTimeStamp(dueDate));
            currentRunningInvoice.setInvoiceEndDate(Utils.convertToTimeStamp(runningInvoiceDates.currentBillEndDate()));


            invoicesV1Repository.save(currentRunningInvoice);
        }
        return true;
    }

    private void findAndUpdateCurrentMonthInvoiceDates(String customerId, String hostelId, Double rent, BillingDates currentMonthBillingDates, Date newJoiningDate) {
        InvoicesV1 currentMonthInvoice = invoicesV1Repository.findCurrentRunningInvoice(customerId, currentMonthBillingDates.currentBillStartDate());
        if (currentMonthInvoice != null) {
            Double newRent = 0.0;
            if (Utils.compareWithTwoDates(newJoiningDate, currentMonthBillingDates.currentBillStartDate()) <= 0) {
                newRent = rent;
                Date dueDate = Utils.addDaysToDate(currentMonthBillingDates.currentBillStartDate(), currentMonthBillingDates.dueDays() - 1);
                currentMonthInvoice.setCreatedAt(Utils.convertToTimeStamp(currentMonthBillingDates.currentBillStartDate()));
                currentMonthInvoice.setInvoiceStartDate(currentMonthBillingDates.currentBillStartDate());
                currentMonthInvoice.setInvoiceStartDate(currentMonthBillingDates.currentBillStartDate());
                currentMonthInvoice.setInvoiceDate(currentMonthBillingDates.currentBillStartDate());
                currentMonthInvoice.setInvoiceDueDate(dueDate);
            } else {
                long noOfDaysInCurrentMonth = Utils.findNumberOfDays(currentMonthBillingDates.currentBillStartDate(), currentMonthBillingDates.currentBillEndDate());
                long daysStayingInCurrentMonth = Utils.findNumberOfDays(newJoiningDate, currentMonthBillingDates.currentBillEndDate());
                double rentPerDay = rent / noOfDaysInCurrentMonth;
                newRent = rentPerDay * daysStayingInCurrentMonth;

                if (currentMonthBillingDates.hasGracePeriod()) {
                    int gracePeriodDays = 0;
                    if (currentMonthBillingDates.gracePeriodDays() != null) {
                        gracePeriodDays = currentMonthBillingDates.gracePeriodDays();
                    }

                    Date gracePeriodDate = Utils.addDaysToDate(currentMonthBillingDates.currentBillStartDate(), gracePeriodDays - 1);
                    if (Utils.compareWithTwoDates(newJoiningDate, gracePeriodDate) <= 0) {
                        newRent = rent;
                    }
                }


                Date dueDate = Utils.addDaysToDate(newJoiningDate, currentMonthBillingDates.dueDays() - 1);
                currentMonthInvoice.setCreatedAt(Utils.convertToTimeStamp(newJoiningDate));
                currentMonthInvoice.setInvoiceDate(newJoiningDate);
                currentMonthInvoice.setInvoiceStartDate(newJoiningDate);
                currentMonthInvoice.setInvoiceStartDate(newJoiningDate);
                currentMonthInvoice.setInvoiceDueDate(dueDate);
            }

            Double invoiceTotalAmount = invoiceItemService.updateInvoiceRentAmount(currentMonthInvoice.getInvoiceId(), newRent);
            currentMonthInvoice.setTotalAmount(Utils.roundOfDouble(invoiceTotalAmount));
            currentMonthInvoice.setPayableAmount(Utils.roundOffWithTwoDigit(invoiceTotalAmount));
            currentMonthInvoice.setInvoiceAmount(Utils.roundOfDouble(invoiceTotalAmount));
            currentMonthInvoice.setBasePrice(Utils.roundOfDouble(invoiceTotalAmount));
            currentMonthInvoice.setSubTotal(Utils.roundOfDouble(invoiceTotalAmount));

            invoicesV1Repository.save(currentMonthInvoice);
        }
    }

    private boolean exceedsJoiningDateChangeInvoiceLimit(List<InvoicesV1> invoices, BillingDates billingDates) {
        if (billingDates.billingModel().equalsIgnoreCase(BillingModel.POSTPAID.name())) {
            return invoices != null && !invoices.isEmpty();
        }
        return invoices != null && invoices.size() > 1;
    }

    private void findAndDeleteRentalInvoice(String customerId, Date oldJoiningDate) {
        List<String> invoiceTypes = new ArrayList<>();
        invoiceTypes.add(InvoiceType.RENT.name());

        Date endDate = Utils.findLastDate(Utils.dateToDate(oldJoiningDate), oldJoiningDate);
        List<InvoicesV1> listInvoices = invoicesV1Repository.findInvoicesByCustomerIdAndTypeInAndDate(customerId, invoiceTypes, oldJoiningDate, endDate);
        if (listInvoices.size() == 1) {
            invoicesV1Repository.deleteAll(listInvoices);
        }
    }

    private void findAndUpdateAdvanceInvoice(String customerId, String hostelId, Date joiningDate, BillingDates currentMonthBillingDates) {
        List<String> advanceType = new ArrayList<>();
        advanceType.add(InvoiceType.ADVANCE.name());
        List<InvoicesV1> advanceInvoice = invoicesV1Repository.findByCustomerIdAndInvoiceTypeIn(customerId, advanceType);
        if (advanceInvoice.size() == 1) {
            int join = Utils.dateToDate(joiningDate);
            Date endDate = Utils.findLastDate(join, joiningDate);
            Date dueDate = Utils.addDaysToDate(joiningDate, currentMonthBillingDates.dueDays() - 1);
            List<InvoicesV1> newAdvanceInvoice = advanceInvoice.stream().map(i -> {
                i.setInvoiceStartDate(joiningDate);
                i.setInvoiceDueDate(dueDate);
                i.setInvoiceEndDate(endDate);
                return i;
            }).toList();
            invoicesV1Repository.saveAll(newAdvanceInvoice);

        }
    }

    private void createNewInvoiceForCurrentMonthForJoiningBasedBilling(Customers customers, String hostelId, Date joinigDate, Double rent, BillingDates billingDates) {
        InvoicesV1 invoicesV1 = new InvoicesV1();

        Calendar currentMonthJoining = Calendar.getInstance();
        currentMonthJoining.set(Calendar.DAY_OF_MONTH, Utils.dateToDate(joinigDate));

        StringBuilder invoiceNumber = new StringBuilder();
        BillTemplates templates = templateService.getBillTemplate(customers.getHostelId(), InvoiceType.RENT.name());
        InvoicesV1 existingV1 = null;

        double gstAmount = 0;
        double gstPercentile = 0;
        double baseAmount = 0;
        double cgst = 0;
        double sgst = 0;

        if (templates != null) {

            if (templates.gstPercentile() != null) {
                gstPercentile = templates.gstPercentile();
                cgst = templates.gstPercentile() / 2;
                sgst = templates.gstPercentile() / 2;
//                baseAmount = payloads.rentalAmount() / (1 + (templates.gstPercentile() / 100));
                baseAmount = rent;
                gstAmount = rent - baseAmount;
//                if (baseAmount == 0) {
//                    baseAmount = amount;
//                }
            }

            invoiceNumber.append(templates.prefix());
            invoiceNumber.append("-");
            invoiceNumber.append(templates.suffix());
            existingV1 = invoicesV1Repository.findLatestInvoiceByPrefix(templates.prefix(), customers.getHostelId());
        }
        if (existingV1 != null) {
            invoiceNumber = new StringBuilder();
            invoiceNumber.append(templates.prefix());

            String[] suffix = existingV1.getInvoiceNumber().split("-");
            if (suffix.length > 1) {
                invoiceNumber.append("-");
                int suff = Integer.parseInt(suffix[1]) + 1;
                invoiceNumber.append(String.format("%03d", suff));
            } else {
                invoiceNumber.append("-00");
                invoiceNumber.append("1");

            }
        }

        Date newDateForCurrentMonth = currentMonthJoining.getTime();
//        Date joiningDate1 = Utils.stringToDate(joiningDate.replace("/", "-"), Utils.USER_INPUT_DATE_FORMAT);
        Date dueDate = Utils.addDaysToDate(newDateForCurrentMonth, billingDates.dueDays() - 1);
        Date endDate = Utils.findLastDate(Utils.dateToDate(newDateForCurrentMonth), newDateForCurrentMonth);

        invoicesV1.setTotalAmount(rent);
        invoicesV1.setPayableAmount(Utils.roundOffWithTwoDigit(rent));
        invoicesV1.setInvoiceAmount(Utils.roundOfDouble(rent));
        invoicesV1.setBasePrice(rent);
        invoicesV1.setSubTotal(rent);
        invoicesV1.setDeductionAmount(0.0);
        invoicesV1.setDiscounted(false);
        invoicesV1.setInvoiceType(InvoiceType.RENT.name());
        invoicesV1.setCustomerId(customers.getCustomerId());
        invoicesV1.setInvoiceNumber(invoiceNumber.toString());
        invoicesV1.setPaidAmount(0.0);
        invoicesV1.setPaymentStatus(PaymentStatus.PENDING.name());
        invoicesV1.setCreatedBy(authentication.getName());
        invoicesV1.setGst(gstAmount);
        invoicesV1.setCgst(cgst);
        invoicesV1.setSgst(sgst);
        invoicesV1.setGstPercentile(gstPercentile);
        invoicesV1.setInvoiceDueDate(Utils.convertToTimeStamp(dueDate));
        invoicesV1.setCustomerMobile(customers.getMobile());
        invoicesV1.setCustomerMailId(customers.getCustomerId());
        invoicesV1.setCreatedAt(new Date());
        invoicesV1.setInvoiceDate(newDateForCurrentMonth);
        invoicesV1.setInvoiceStartDate(Utils.convertToTimeStamp(newDateForCurrentMonth));
        invoicesV1.setInvoiceEndDate(Utils.convertToTimeStamp(endDate));
        invoicesV1.setInvoiceGeneratedDate(Utils.convertToTimeStamp(endDate));
        invoicesV1.setInvoiceMode(InvoiceMode.AUTOMATIC.name());
        invoicesV1.setCancelled(false);
        invoicesV1.setHostelId(customers.getHostelId());

        List<InvoiceItems> listInvoiceItems = new ArrayList<>();

        InvoiceItems invoiceItems = new InvoiceItems();
        invoiceItems.setInvoice(invoicesV1);
        invoiceItems.setInvoiceItem(com.smartstay.smartstay.ennum.InvoiceItems.RENT.name());

        invoiceItems.setAmount(rent);
        listInvoiceItems.add(invoiceItems);

        invoicesV1.setInvoiceItems(listInvoiceItems);

        invoicesV1Repository.save(invoicesV1);
    }

    private void findAndUpdateRentalInvoice(String customerId, Date oldJoiningDate, Date newJoiningDate, BillingDates billingDates, Double rent) {
        Date lastDateAsPerOldJoining = Utils.findLastDate(Utils.dateToDate(oldJoiningDate), oldJoiningDate);
        List<String> invoiceTypes = new ArrayList<>();
        invoiceTypes.add(InvoiceType.RENT.name());
        List<InvoicesV1> listInvoices = invoicesV1Repository.findInvoicesByCustomerIdAndTypeInAndDate(customerId, invoiceTypes, oldJoiningDate, lastDateAsPerOldJoining);
        if (listInvoices.size() == 1) {
            Date invoiceEndDate = Utils.findLastDate(Utils.dateToDate(newJoiningDate), newJoiningDate);
            Date dueDate = Utils.addDaysToDate(newJoiningDate, billingDates.dueDays() - 1);
            InvoicesV1 invoicesV1 = listInvoices.get(0);
            invoicesV1.setInvoiceStartDate(newJoiningDate);
            invoicesV1.setInvoiceEndDate(invoiceEndDate);
            invoicesV1.setInvoiceDueDate(dueDate);

            invoicesV1Repository.save(invoicesV1);

        }
    }

    private void createNewInvoiceAfterForCurrentBillingCycle(Customers customer, Date joinigDate, String hostelId, Double rent, BillingDates billingDates) {
        double totalRentForCurrentMonth = 0.0;
        if (billingDates.hasGracePeriod()) {
            Date gracePeriodEndingDate = Utils.addDaysToDate(billingDates.currentBillStartDate(), billingDates.gracePeriodDays());
            if (Utils.compareWithTwoDates(joinigDate, gracePeriodEndingDate) <= 0) {
                totalRentForCurrentMonth = rent;
            }
        }

        if (totalRentForCurrentMonth == 0.0) {
            long findNoOfDaysInCurrentMonth = Utils.findNumberOfDays(billingDates.currentBillStartDate(), billingDates.currentBillEndDate());
            long finNoOfDysGoingToStay = Utils.findNumberOfDays(joinigDate, billingDates.currentBillEndDate());
            double rentPerDay = rent / findNoOfDaysInCurrentMonth;

            totalRentForCurrentMonth = Math.round(rentPerDay * finNoOfDysGoingToStay);
        }

        InvoicesV1 invoicesV1 = new InvoicesV1();
        invoicesV1.setSubTotal(totalRentForCurrentMonth);
        invoicesV1.setDeductionAmount(0.0);
        invoicesV1.setBasePrice(totalRentForCurrentMonth);
        invoicesV1.setTotalAmount(totalRentForCurrentMonth);
        invoicesV1.setPayableAmount(Utils.roundOffWithTwoDigit(totalRentForCurrentMonth));
        invoicesV1.setInvoiceAmount(Utils.roundOfDouble(totalRentForCurrentMonth));
        invoicesV1.setInvoiceStartDate(joinigDate);
        invoicesV1.setInvoiceEndDate(billingDates.currentBillEndDate());
        invoicesV1.setCreatedBy(authentication.getName());
        invoicesV1.setCreatedAt(new Date());
        invoicesV1.setInvoiceDate(joinigDate);
        invoicesV1.setInvoiceType(InvoiceType.RENT.name());
        invoicesV1.setCustomerId(customer.getCustomerId());
        invoicesV1.setCustomerMobile(customer.getMobile());
        invoicesV1.setCustomerMailId(customer.getEmailId());
        invoicesV1.setInvoiceNumber(generateInvoiceNumber(hostelId, InvoiceType.RENT.name()));
        invoicesV1.setPaymentStatus(PaymentStatus.PENDING.name());
        invoicesV1.setPaidAmount(0.0);

        invoicesV1.setCreatedBy(authentication.getName());
        invoicesV1.setInvoiceDueDate(Utils.addDaysToDate(joinigDate, billingDates.dueDays() - 1));
        invoicesV1.setGst(0.0);
        invoicesV1.setCgst(0.0);
        invoicesV1.setSgst(0.0);
        invoicesV1.setGstPercentile(0.0);
        invoicesV1.setCreatedAt(Utils.convertToTimeStamp(new Date()));
        invoicesV1.setInvoiceGeneratedDate(Utils.convertToTimeStamp(joinigDate));
        invoicesV1.setCancelled(false);
        invoicesV1.setInvoiceMode(InvoiceMode.AUTOMATIC.name());
        invoicesV1.setHostelId(hostelId);

        InvoiceItems invoiceItems = new InvoiceItems();
        invoiceItems.setInvoiceItem(com.smartstay.smartstay.ennum.InvoiceItems.RENT.name());
        invoiceItems.setAmount(totalRentForCurrentMonth);
        invoiceItems.setInvoice(invoicesV1);

        List<InvoiceItems> listInvoiceItems = new ArrayList<>();
        listInvoiceItems.add(invoiceItems);
        invoicesV1.setInvoiceItems(listInvoiceItems);

        invoicesV1Repository.save(invoicesV1);

    }

    /**
     * this is to change the old rental amounts
     *
     * @param customers
     * @param newRentalAmount
     * @param joiningDate
     * @param billingDates
     * @return
     */
    public boolean canChangeRentalAmount(Customers customers, Double newRentalAmount, Date joiningDate, BillingDates billingDates) {
        List<InvoicesV1> listInvoices = invoicesV1Repository.findAllRentInvoicesByCustomerId(customers.getCustomerId());
        List<InvoicesV1> recurringInvoices = listInvoices.stream().filter(i -> i.getInvoiceMode().equalsIgnoreCase(InvoiceMode.RECURRING.name())).toList();

        if (!recurringInvoices.isEmpty()) {
            return false;
        }

        List<InvoicesV1> paidInvoice = listInvoices.stream().filter(i -> i.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PAID.name()) || i.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PARTIAL_PAYMENT.name())).toList();
        if (!paidInvoice.isEmpty()) {
            return false;
        }

        List<InvoicesV1> manualInvoices = listInvoices.stream().filter(i -> i.getInvoiceMode().equalsIgnoreCase(InvoiceMode.MANUAL.name())).toList();
        if (!manualInvoices.isEmpty()) {
            return false;
        }

        List<CustomersBedHistory> listCustomersBedHistory = customersBedHistoryService.getCheckedInReassignedHistory(customers.getCustomerId());
        if (listCustomersBedHistory.size() > 1) {
            return false;
        }

        double totalRentForCurrentMonth = 0.0;
        if (billingDates.hasGracePeriod()) {
            Date gracePeriodEndingDate = Utils.addDaysToDate(billingDates.currentBillStartDate(), billingDates.gracePeriodDays());
            if (Utils.compareWithTwoDates(joiningDate, gracePeriodEndingDate) <= 0) {
                totalRentForCurrentMonth = newRentalAmount;
            }
        }

        if (totalRentForCurrentMonth == 0.0) {
            long findNoOfDaysInJoiningMonth = Utils.findNumberOfDays(billingDates.currentBillStartDate(), billingDates.currentBillEndDate());
            double rentPerDay = newRentalAmount / findNoOfDaysInJoiningMonth;
            long findNoOfDaysStayedInTheMonth = Utils.findNumberOfDays(joiningDate, billingDates.currentBillEndDate());

            totalRentForCurrentMonth = Math.round(findNoOfDaysStayedInTheMonth * rentPerDay);
        }

        InvoicesV1 invoicesV1 = invoicesV1Repository.findLatestRentInvoiceByCustomerId(customers.getCustomerId());
        if (invoicesV1 != null) {
            invoicesV1.setSubTotal(totalRentForCurrentMonth);
            invoicesV1.setDeductionAmount(0.0);
            invoicesV1.setBasePrice(totalRentForCurrentMonth);
            invoicesV1.setTotalAmount(totalRentForCurrentMonth);
            invoicesV1.setPayableAmount(Utils.roundOffWithTwoDigit(totalRentForCurrentMonth));
            invoicesV1.setInvoiceAmount(Utils.roundOfDouble(totalRentForCurrentMonth));
            invoicesV1.setInvoiceStartDate(joiningDate);
            invoicesV1.setInvoiceEndDate(billingDates.currentBillEndDate());
            invoicesV1.setCreatedBy(authentication.getName());
            invoicesV1.setCreatedAt(new Date());
            invoicesV1.setInvoiceType(InvoiceType.RENT.name());
            invoicesV1.setCustomerId(customers.getCustomerId());
            invoicesV1.setCustomerMobile(customers.getMobile());
            invoicesV1.setCustomerMailId(customers.getEmailId());
            invoicesV1.setPaymentStatus(PaymentStatus.PENDING.name());
            invoicesV1.setPaidAmount(0.0);

            invoicesV1.setCreatedBy(authentication.getName());
            invoicesV1.setInvoiceDueDate(Utils.addDaysToDate(joiningDate, billingDates.dueDays() - 1));
            invoicesV1.setGst(0.0);
            invoicesV1.setCgst(0.0);
            invoicesV1.setSgst(0.0);
            invoicesV1.setGstPercentile(0.0);
            invoicesV1.setCreatedAt(Utils.convertToTimeStamp(new Date()));
            invoicesV1.setInvoiceGeneratedDate(Utils.convertToTimeStamp(joiningDate));
            invoicesV1.setCancelled(false);
            invoicesV1.setInvoiceMode(InvoiceMode.AUTOMATIC.name());
            invoicesV1.setHostelId(customers.getHostelId());

            double finalTotalRentForCurrentMonth = totalRentForCurrentMonth;
            invoicesV1.getInvoiceItems().stream().filter(item -> com.smartstay.smartstay.ennum.InvoiceItems.RENT.name().equalsIgnoreCase(item.getInvoiceItem())).findFirst().map(item -> {
                item.setAmount(finalTotalRentForCurrentMonth);
                return item;
            }).ifPresent(modifiedRentItems -> invoiceItemService.updateInvoiceItems(modifiedRentItems));


            invoicesV1Repository.save(invoicesV1);
        }


//        InvoiceItems invoiceItems = new InvoiceItems();
//        invoiceItems.setInvoiceItem(com.smartstay.smartstay.ennum.InvoiceItems.RENT.name());
//        invoiceItems.setAmount(totalRentForCurrentMonth);
//        invoiceItems.setInvoice(invoicesV1);
//
//        invoiceItemService.updateInvoiceItems(invoiceItems);


        return true;
    }

    public InvoicesV1 findRunningInvoice(String customerId, BillingDates billDate) {
        return invoicesV1Repository.findCurrentRunningInvoice(customerId, billDate.currentBillStartDate());
    }

    public List<InvoicesV1> findAllCurrentMonthRentalInvoice(String customerId, String hostelId, Date startDate) {
        List<InvoicesV1> listInvoices = invoicesV1Repository.findAllCurrentMonthInvoices(customerId, hostelId, startDate);
        if (listInvoices == null) {
            listInvoices = new ArrayList<>();
        }
        return listInvoices;
    }

    public void updateAdvaceAmount(InvoicesV1 advanceInvoice, Double newAdvance) {
        advanceInvoice.setBasePrice(newAdvance);

        advanceInvoice.getInvoiceItems().stream().filter(i -> i.getInvoiceItem().equalsIgnoreCase(com.smartstay.smartstay.ennum.InvoiceItems.ADVANCE.name())).findFirst().map(i -> {
            i.setAmount(newAdvance);
            return i;
        }).ifPresent(i -> invoiceItemService.updateInvoiceItems(i));
        double deductionAmount = 0.0;
        if (advanceInvoice.getDeductionAmount() != null) {
            deductionAmount = advanceInvoice.getDeductionAmount();
        }
        advanceInvoice.setTotalAmount(newAdvance + deductionAmount);
        advanceInvoice.setPayableAmount(Utils.roundOffWithTwoDigit(newAdvance + deductionAmount));
        advanceInvoice.setInvoiceAmount(Utils.roundOfDouble(newAdvance + deductionAmount));
        advanceInvoice.setSubTotal(newAdvance + deductionAmount);

        invoicesV1Repository.save(advanceInvoice);

    }

    public List<InvoicesV1> findInvoices(List<String> invoicesIds) {
        return invoicesV1Repository.findByInvoiceIdIn(invoicesIds);
    }

    public int findAllRentalInvoicesAmountExceptCurrentMonth(String customerId, String hostelId) {
        BillingDates billingDates = hostelService.getCurrentBillStartAndEndDates(hostelId);

        return invoicesV1Repository.findAllRentalInvoicesExceptCurrentMonth(customerId, hostelId, billingDates.currentBillStartDate()).size();
    }

    public InvoicesV1 findLatestInvoice(String customerId) {
        return invoicesV1Repository.findLatestInvoiceByCustomerId(customerId);
    }

    public List<InvoicesV1> findLatestInvoicesByCustomerIds(List<String> customerIds) {
        return invoicesV1Repository.findLatestInvoicesByCustomerIds(customerIds);
    }

    public InvoicesV1 deleteReceipt(InvoicesV1 invoicesV1, TransactionV1 transactionV1) {
        double receiptAmount = transactionV1.getPaidAmount();
        double newPaidAmount = invoicesV1.getPaidAmount() - receiptAmount;
        double newAvailableAmount = 0.0;

        invoicesV1.setPaidAmount(newPaidAmount);
        if (newPaidAmount > 0) {
            invoicesV1.setPaymentStatus(PaymentStatus.PARTIAL_PAYMENT.name());
        } else {
            invoicesV1.setPaymentStatus(PaymentStatus.PENDING.name());
        }

        if (invoicesV1.getInvoiceType().equalsIgnoreCase(InvoiceType.BOOKING.name())) {
            bookingsService.deleteBookingReceipt(invoicesV1.getCustomerId(), receiptAmount);
        }

        boolean isBalanceAvailable = false;
        double balanceAmount = receiptAmount;
        if (invoicesV1.getInvoiceType().equalsIgnoreCase(InvoiceType.ADVANCE.name())) {
            Double deductionAmount = invoicesV1.getDeductionAmount();
            if (deductionAmount != null && deductionAmount > 0) {
                if (invoicesV1.getPaidAmount() < deductionAmount) {
                    final double[] amountShouldRevert = {deductionAmount - invoicesV1.getPaidAmount()};
                    List<Deductions> listDeductions = invoicesV1.getDeductions().stream().map(i -> {
                        if (amountShouldRevert[0] > 0) {
                            if (i.getPaidAmount() >= 0) {
                                if (amountShouldRevert[0] > i.getPaidAmount()) {
                                    double balance = amountShouldRevert[0] - i.getPaidAmount();
                                    i.setPaidAmount(0.0);
                                    amountShouldRevert[0] = balance;
                                } else {
                                    i.setPaidAmount(i.getPaidAmount() - amountShouldRevert[0]);
                                    amountShouldRevert[0] = 0;
                                }
                            }
                        }

                        return i;
                    }).toList();


                    invoicesV1.setDeductions(listDeductions);
                    //no need to validate already paid mount is less than deduction amount
                    invoicesV1.setBalanceAmount(0.0);
                } else {
                    //paid amount is greater than deduction amount
                    double newBalance = invoicesV1.getPaidAmount() - deductionAmount;
                    invoicesV1.setBalanceAmount(newBalance);
                }
            }
            else {
               invoicesV1.setBalanceAmount(newPaidAmount);
            }
        }


        return invoicesV1Repository.save(invoicesV1);
    }

    public ResponseEntity<?> updateRecurringInvoice(String hostelId, String invoiceId, List<UpdateRecurringInvoice> recurringInvoiceItems) {
        if (!authentication.isAuthenticated()) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        Users users = usersService.findUserByUserId(authentication.getName());
        if (users == null) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        if (!rolesService.checkPermission(users.getRoleId(), Utils.MODULE_ID_INVOICE, Utils.PERMISSION_UPDATE)) {
            return new ResponseEntity<>(Utils.ACCESS_RESTRICTED, HttpStatus.FORBIDDEN);
        }
        InvoicesV1 invoicesV1 = invoicesV1Repository.findById(invoiceId).orElse(null);
        if (invoicesV1 == null) {
            return new ResponseEntity<>(Utils.INVALID_INVOICE_ID, HttpStatus.BAD_REQUEST);
        }
        if (!invoicesV1.getHostelId().equalsIgnoreCase(hostelId)) {
            return new ResponseEntity<>(Utils.INVALID_REQUEST, HttpStatus.BAD_REQUEST);
        }
        if (!userHostelService.checkHostelAccess(users.getUserId(), hostelId)) {
            return new ResponseEntity<>(Utils.RESTRICTED_HOSTEL_ACCESS, HttpStatus.FORBIDDEN);
        }

        if (!subscriptionService.validateSubscription(hostelId)) {
            return new ResponseEntity<>(Utils.SUBSCRIPTION_EXPIRED, HttpStatus.FORBIDDEN);
        }
        if (invoicesV1.isDiscounted()) {
            return new ResponseEntity<>(Utils.CANNOT_EDIT_DISCOUNTED_INVOICES, HttpStatus.BAD_REQUEST);
        }
        if (recurringInvoiceItems == null) {
            return new ResponseEntity<>(Utils.PAYLOADS_REQUIRED, HttpStatus.BAD_REQUEST);
        }
        if (invoicesV1.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PAID.name()) || invoicesV1.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PARTIAL_PAYMENT.name())) {
            return new ResponseEntity<>(Utils.CANNOT_EDIT_PAID_INVOICES, HttpStatus.BAD_REQUEST);
        }

        if (invoicesV1.getInvoiceMode().equalsIgnoreCase(InvoiceMode.AUTOMATIC.name()) || invoicesV1.getInvoiceMode().equalsIgnoreCase(InvoiceMode.MANUAL.name())) {
            return updateInvoice(recurringInvoiceItems, invoicesV1);
        }

        Double newInvoiceAmount = invoiceItemService.updateInvoiceItems(recurringInvoiceItems, invoicesV1.getInvoiceItems(), invoicesV1);

        double gstPercentile = invoicesV1.getGstPercentile() != null ? invoicesV1.getGstPercentile() : 0.0;
        double basePrice = Utils.roundOffWithTwoDigit(newInvoiceAmount / (1 + (gstPercentile / 100)));
        double gstAmount = newInvoiceAmount - basePrice;

        invoicesV1.setBasePrice(newInvoiceAmount);
        invoicesV1.setTotalAmount(newInvoiceAmount);
        invoicesV1.setPayableAmount(Utils.roundOffWithTwoDigit(newInvoiceAmount));
        invoicesV1.setInvoiceAmount(Utils.roundOfDouble(newInvoiceAmount));
        invoicesV1.setBasePrice(basePrice);
        invoicesV1.setGst(Utils.roundOfDouble(gstAmount));

        invoicesV1Repository.save(invoicesV1);

        return new ResponseEntity<>(HttpStatus.OK);

    }

    private ResponseEntity<?> updateInvoice(List<UpdateRecurringInvoice> recurringInvoiceItems, InvoicesV1 invoicesV1) {
        List<InvoiceItems> listInvoiceItemsFromSavedItesm = invoicesV1.getInvoiceItems();

        double newInvoiceAmount = invoiceItemService.updateInvoiceItems(recurringInvoiceItems, invoicesV1.getInvoiceItems(), invoicesV1);

        double gstPercentile = invoicesV1.getGstPercentile() != null ? invoicesV1.getGstPercentile() : 0.0;
        double basePrice = Utils.roundOffWithTwoDigit(newInvoiceAmount / (1 + (gstPercentile / 100)));
        double gstAmount = newInvoiceAmount - basePrice;
//        double subTotal = 0.0;
//        if (invoicesV1.getInvoiceType().equalsIgnoreCase(InvoiceType.ADVANCE.name())) {
//            double deductionAmount = 0.0;
//            if (invoicesV1.getDeductions() != null) {
//                deductionAmount = invoicesV1.getDeductionAmount();
//            }
//            subTotal = newInvoiceAmount - deductionAmount;
//        }
//        else {
//            subTotal = basePrice;
//        }

        invoicesV1.setTotalAmount(Utils.roundOffWithTwoDigit(newInvoiceAmount));
        invoicesV1.setPayableAmount(Utils.roundOffWithTwoDigit(newInvoiceAmount));
        invoicesV1.setInvoiceAmount(Utils.roundOfDouble(newInvoiceAmount));
        invoicesV1.setBasePrice(basePrice);
        invoicesV1.setSubTotal(basePrice);
        invoicesV1.setGst(Utils.roundOfDouble(gstAmount));
        invoicesV1Repository.save(invoicesV1);

        return new ResponseEntity<>(HttpStatus.OK);

    }

    public ResponseEntity<?> getInvoiceDetailsForEdit(String hostelId, String invoiceId) {
        if (!authentication.isAuthenticated()) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        Users users = usersService.findUserByUserId(authentication.getName());
        if (users == null) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        if (!rolesService.checkPermission(users.getRoleId(), Utils.MODULE_ID_INVOICE, Utils.PERMISSION_READ)) {
            return new ResponseEntity<>(Utils.ACCESS_RESTRICTED, HttpStatus.FORBIDDEN);
        }
        InvoicesV1 invoicesV1 = invoicesV1Repository.findById(invoiceId).orElse(null);
        if (invoicesV1 == null) {
            return new ResponseEntity<>(Utils.INVALID_INVOICE_ID, HttpStatus.BAD_REQUEST);
        }
        if (!invoicesV1.getHostelId().equalsIgnoreCase(hostelId)) {
            return new ResponseEntity<>(Utils.INVALID_REQUEST, HttpStatus.BAD_REQUEST);
        }
        if (!userHostelService.checkHostelAccess(users.getUserId(), hostelId)) {
            return new ResponseEntity<>(Utils.RESTRICTED_HOSTEL_ACCESS, HttpStatus.FORBIDDEN);
        }

        String invoiceMode = null;
        String paymentStatus = null;
        boolean canEdit = false;

        if (invoicesV1.getInvoiceMode().equalsIgnoreCase(InvoiceMode.RECURRING.name())) {
            canEdit = true;
            invoiceMode = "Recurring";
        } else if (invoicesV1.getInvoiceMode().equalsIgnoreCase(InvoiceMode.MANUAL.name())) {
            invoiceMode = "Manual";
        } else if (invoicesV1.getInvoiceMode().equalsIgnoreCase(InvoiceMode.AUTOMATIC.name())) {
            invoiceMode = "Automatic";
        }

        if (invoicesV1.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PAID.name())) {
            paymentStatus = "Paid";
        } else if (invoicesV1.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PENDING.name())) {
            paymentStatus = "Pending";
            canEdit = true;
        } else if (invoicesV1.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PARTIAL_PAYMENT.name())) {
            paymentStatus = "Partial Payment";
        } else if (invoicesV1.getPaymentStatus().equalsIgnoreCase(PaymentStatus.REFUNDED.name())) {
            paymentStatus = "Refunded";
        } else if (invoicesV1.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PENDING_REFUND.name())) {
            paymentStatus = "Pending Refund";
        } else if (invoicesV1.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PARTIAL_REFUND.name())) {
            paymentStatus = "Partially Refunded";
        } else if (invoicesV1.getPaymentStatus().equalsIgnoreCase(PaymentStatus.CANCELLED.name())) {
            paymentStatus = "Cancelled";
        }

        if (invoicesV1.isCancelled()) {
            paymentStatus = "Cancelled";
            canEdit = false;
        }

        List<com.smartstay.smartstay.responses.invoices.InvoiceItems> invoiceItems = invoicesV1.getInvoiceItems().stream().map(i -> {
            String invoiceItem = null;
            if (i.getInvoiceItem().equalsIgnoreCase(com.smartstay.smartstay.ennum.InvoiceItems.MAINTENANCE.name())) {
                invoiceItem = "Maintenance";
            } else if (i.getInvoiceItem().equalsIgnoreCase(com.smartstay.smartstay.ennum.InvoiceItems.RENT.name())) {
                invoiceItem = "Rent";
            } else if (i.getInvoiceItem().equalsIgnoreCase(com.smartstay.smartstay.ennum.InvoiceItems.EB.name())) {
                invoiceItem = "EB";
            } else if (i.getInvoiceItem().equalsIgnoreCase(com.smartstay.smartstay.ennum.InvoiceItems.OTHERS.name())) {
                invoiceItem = i.getOtherItem();
            } else if (i.getInvoiceItem().equalsIgnoreCase(com.smartstay.smartstay.ennum.InvoiceItems.AMENITY.name())) {
                invoiceItem = "Amenity";
            }
            com.smartstay.smartstay.responses.invoices.InvoiceItems item = new com.smartstay.smartstay.responses.invoices.InvoiceItems(invoicesV1.getInvoiceNumber(), invoiceItem, i.getAmount());
            return item;
        }).toList();


        Details details = new Details(invoicesV1.getInvoiceNumber(), Utils.dateToString(invoicesV1.getInvoiceStartDate()), Utils.dateToString(invoicesV1.getInvoiceEndDate()), Utils.dateToString(invoicesV1.getInvoiceDueDate()), invoiceMode, paymentStatus, invoicesV1.getTotalAmount(), canEdit, invoiceItems);

        return new ResponseEntity<>(details, HttpStatus.OK);
    }

    public InvoicesV1 findSettlementInvoiceByCustomerId(String customerId, String hostelId) {
        return invoicesV1Repository.findByCustomerIdAndHostelIdAndInvoiceType(customerId, hostelId, InvoiceType.SETTLEMENT.name());
    }

    public List<InvoicesV1> findByInvoiceIdIn(List<String> invoiceIds) {
        return invoicesV1Repository.findByInvoiceIdIn(invoiceIds);
    }


    public int countByHostelIdAndDateRange(String hostelId, Date startDate, Date endDate) {
        return invoicesV1Repository.countByHostelIdAndDateRange(hostelId, startDate, endDate);
    }

    public Double sumTotalAmountByHostelIdAndDateRangeExcludingSettlement(String hostelId, String invoiceType, Date startDate, Date endDate) {
        return invoicesV1Repository.sumTotalAmountByHostelIdAndDateRangeExcludingSettlement(hostelId, invoiceType, startDate, endDate);
    }

    public List<InvoicesV1> getCurrentMonthFinalSettlement(String hostelId, Date startDate, Date endDate) {
        return invoicesV1Repository.findSettlementByHostelIdAndStartDateAndEndDate(hostelId, startDate, endDate);
    }

    public List<Object[]> getDistinctCreators(String hostelId) {
        List<String> creatorIds = invoicesV1Repository.findDistinctCreatedBy(hostelId);
        if (creatorIds == null || creatorIds.isEmpty()) {
            return new ArrayList<>();
        }
        List<Users> users = usersService.findAllUsersFromUserId(creatorIds);
        return users.stream().map(u -> new Object[]{u.getUserId(), u.getFirstName(), u.getLastName()}).collect(Collectors.toList());
    }

    public List<InvoicesV1> getInvoicesForReport(String hostelId, Date startDate, Date endDate, String search,
                                                 List<String> paymentStatus, List<String> invoiceModes, List<String> invoiceTypes,
                                                 List<String> createdBy, Double minPaidAmount, Double maxPaidAmount,
                                                 Double minOutstandingAmount, Double maxOutstandingAmount) {

        Double minPaid = null;
        Double maxPaid = null;
        if (minPaidAmount != null && minPaidAmount != 0) {
            minPaid = minPaidAmount;
        }

        if (maxPaidAmount != null && maxPaidAmount != 0) {
            maxPaid = maxPaidAmount;
        }
        List<String> customerIds = null;
        if (search != null && !search.trim().isEmpty()) {
            List<Customers> customers = customersService.searchCustomerByHostelName(hostelId, search);
            if (customers != null && !customers.isEmpty()) {
                customerIds = customers.stream().map(Customers::getCustomerId).collect(Collectors.toList());
            } else {
                customerIds = new ArrayList<>();
            }

        }

        return invoicesV1Repository.findInvoicesByFilters(hostelId, startDate, endDate, customerIds, paymentStatus,
                invoiceModes, invoiceTypes, createdBy, minPaid, maxPaid, minOutstandingAmount, maxOutstandingAmount);
    }


    public List<String> findInvoiceIdsByHostelIdAndTypeIn(String hostelId, List<String> invoiceTypes) {
        List<String> listInvoiceIds = invoicesV1Repository.findInvoiceIdsByHostelIdAndTypeIn(hostelId, invoiceTypes);
        if (listInvoiceIds == null) {
            return new ArrayList<>();
        }
        return listInvoiceIds;
    }

    public ResponseEntity<?> downloadInvoice(String hostelId, String invoiceId) {
        if (!authentication.isAuthenticated()) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        Users users = usersService.findUserByUserId(authentication.getName());
        if (users == null) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        if (!rolesService.checkPermission(users.getRoleId(), Utils.MODULE_ID_REPORTS, Utils.PERMISSION_READ)) {
            return new ResponseEntity<>(Utils.ACCESS_RESTRICTED, HttpStatus.FORBIDDEN);
        }
        InvoicesV1 invoicesV1 = invoicesV1Repository.findById(invoiceId).orElse(null);
        if (invoicesV1 == null) {
            return new ResponseEntity<>(Utils.INVALID_INVOICE_ID, HttpStatus.BAD_REQUEST);
        }
        if (!invoicesV1.getHostelId().equalsIgnoreCase(hostelId)) {
            return new ResponseEntity<>(Utils.INVALID_REQUEST, HttpStatus.BAD_REQUEST);
        }
        if (!userHostelService.checkHostelAccess(users.getUserId(), hostelId)) {
            return new ResponseEntity<>(Utils.RESTRICTED_HOSTEL_ACCESS, HttpStatus.BAD_REQUEST);
        }

        if (invoicesV1.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PAID.name())) {
            if (invoicesV1.getInvoiceUrl() != null) {
                return new ResponseEntity<>(invoicesV1.getInvoiceUrl(), HttpStatus.OK);
            }
        }

        String token = credentialServices.getReportsAuthToken();
        if (token == null) {
            return new ResponseEntity<>(Utils.TRY_AGAIN, HttpStatus.BAD_REQUEST);
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        headers.setBearerAuth(token);

        String endpoint = reportsUrl + "/v2/reports/invoices/" + hostelId + "/" + invoiceId;
        HttpEntity<Void> request = new HttpEntity<>(headers);

        ResponseEntity<String> response = restTemplate.exchange(endpoint, HttpMethod.GET, request, String.class);
        if (response.getStatusCode() == HttpStatus.OK) {
            if (invoicesV1.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PAID.name())) {
                invoicesV1.setInvoiceUrl(response.getBody());

                invoicesV1Repository.save(invoicesV1);
            }
            return new ResponseEntity<>(response.getBody(), HttpStatus.OK);
        } else {
            return new ResponseEntity<>(Utils.TRY_AGAIN, HttpStatus.BAD_REQUEST);
        }

    }

    public ResponseEntity<?> shareInvoiceWhatsApp(String hostelId, String invoiceId) {
        if (!authentication.isAuthenticated()) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        Users users = usersService.findUserByUserId(authentication.getName());
        if (users == null) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        if (!rolesService.checkPermission(users.getRoleId(), Utils.MODULE_ID_INVOICE, Utils.PERMISSION_READ)) {
            return new ResponseEntity<>(Utils.ACCESS_RESTRICTED, HttpStatus.FORBIDDEN);
        }
        InvoicesV1 invoicesV1 = invoicesV1Repository.findById(invoiceId).orElse(null);
        if (invoicesV1 == null) {
            return new ResponseEntity<>(Utils.INVALID_INVOICE_ID, HttpStatus.BAD_REQUEST);
        }
        if (!invoicesV1.getHostelId().equalsIgnoreCase(hostelId)) {
            return new ResponseEntity<>(Utils.INVALID_REQUEST, HttpStatus.BAD_REQUEST);
        }
        if (!userHostelService.checkHostelAccess(users.getUserId(), hostelId)) {
            return new ResponseEntity<>(Utils.RESTRICTED_HOSTEL_ACCESS, HttpStatus.BAD_REQUEST);
        }

        String invoiceUrl = null;
        if (invoicesV1.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PAID.name()) && invoicesV1.getInvoiceUrl() != null) {
            invoiceUrl = invoicesV1.getInvoiceUrl();
        } else {
            String token = credentialServices.getReportsAuthToken();
            if (token == null) {
                return new ResponseEntity<>(Utils.TRY_AGAIN, HttpStatus.BAD_REQUEST);
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            headers.setBearerAuth(token);
            String endpoint = reportsUrl + "/v2/reports/invoices/" + hostelId + "/" + invoiceId;
            HttpEntity<Void> request = new HttpEntity<>(headers);
            try {
                ResponseEntity<String> response = restTemplate.exchange(endpoint, HttpMethod.GET, request, String.class);
                if (response.getStatusCode() == HttpStatus.OK) {
                    invoiceUrl = response.getBody();
                    if (invoicesV1.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PAID.name())) {
                        invoicesV1.setInvoiceUrl(invoiceUrl);
                        invoicesV1Repository.save(invoicesV1);
                    }
                }
            } catch (Exception e) {
                return new ResponseEntity<>(Utils.TRY_AGAIN, HttpStatus.BAD_REQUEST);
            }
        }

        if (invoiceUrl == null) {
            return new ResponseEntity<>(Utils.TRY_AGAIN, HttpStatus.BAD_REQUEST);
        }

        Customers customer = customersService.getCustomerInformation(invoicesV1.getCustomerId());
        String customerName = "Guest";
        if (customer != null) {
            customerName = customer.getFirstName();
            if (customer.getLastName() != null && !customer.getLastName().isEmpty()) {
                customerName += " " + customer.getLastName();
            }

            String mobileNumber = customer.getMobile();
            if (mobileNumber == null) {
                return new ResponseEntity<>("Customer mobile number not found", HttpStatus.BAD_REQUEST);
            }

            whatsappService.sendInvoiceNotification(mobileNumber, customerName, invoiceUrl);

        }


        return new ResponseEntity<>(invoiceUrl, HttpStatus.OK);

    }

    private Map<String, List<InvoiceRefundHistory>> getFinalSettlementHistoryList(InvoicesV1 settlementInvoice, List<InvoiceSummary> relatedInvoices123) {
        List<InvoiceRefundHistory> paymentHistory = new ArrayList<>();
        List<InvoiceRefundHistory> refundHistory = new ArrayList<>();

//        List<String> invoiceIds = new ArrayList<>();
//        if (relatedInvoices != null) {
//            invoiceIds.addAll(relatedInvoices.stream().map(InvoiceSummary::getInvoiceId).toList());
//        }
//        invoiceIds.add(settlementInvoice.getInvoiceId());

        List<TransactionV1> transactions = transactionService.getTransactionsByInvoiceId(settlementInvoice.getInvoiceId());
        Map<String, TransactionV1> transactionMap = transactions.stream().collect(Collectors.toMap(TransactionV1::getInvoiceId, t -> t, (t1, t2) -> t1));

        Set<String> bankIds = transactions.stream().map(TransactionV1::getBankId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<String, BankingV2> bankMap = new HashMap<>();
        if (!bankIds.isEmpty()) {
            List<BankingV2> banks = bankingServiceV2.findAllByBankId(bankIds);
            if (banks != null) {
                banks.forEach(b -> bankMap.put(b.getBankId(), b));
            }
        }

        if (transactions != null) {
            transactions.forEach(item -> {
                String paymentMode = null;
                if (item != null && item.getBankId() != null) {
                    BankingV2 bank = bankMap.get(item.getBankId());
//                    if (bank != null) {
//                        paymentMode = (bank.getAccountHolderName() != null ? bank.getAccountHolderName() : "") + "-" + (bank.getAccountType() != null ? bank.getAccountType() : "");
//                    }
                    if (bank != null) {
                        if (bank.getAccountType().equalsIgnoreCase(BankAccountType.BANK.name())) {
                            BankingMethods bankingMethods = bank
                                    .getBankingMethods()
                                    .stream()
                                    .filter(item1 -> item1.getPaymentMethodId().equalsIgnoreCase(item.getPaymentMethodId()))
                                    .findFirst()
                                    .orElse(null);
                            if (bankingMethods != null) {
                                paymentMode = (bankingMethods.getDisplayName() != null ? bankingMethods.getDisplayName() : "") + "-" + (bankingMethods.getPaymentMethod() != null ? bankingMethods.getPaymentMethod() : "");
                            }
                        }
                        else {
                            paymentMode = (bank.getAccountHolderName() != null ? bank.getAccountHolderName() : "") + "-" + (bank.getAccountType() != null ? bank.getAccountType() : "");
                        }
                    }
                }

                if (settlementInvoice.getPaymentStatus() != null) {
                    if (settlementInvoice.getPaymentStatus().equalsIgnoreCase(PaymentStatus.REFUNDED.name()) || settlementInvoice.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PARTIAL_REFUND.name())) {
                        refundHistory.add(new InvoiceRefundHistory(item.getTransactionReferenceId(), Utils.dateToString(item.getPaymentDate()), Utils.dateToTime(item.getPaymentDate()), paymentMode, item.getPaidAmount() != null ? item.getPaidAmount() : 0.0, paymentMode, paymentMode));
                    } else {
                        paymentHistory.add(new InvoiceRefundHistory(item.getTransactionReferenceId(), Utils.dateToString(item.getPaymentDate()), Utils.dateToTime(item.getPaymentDate()), paymentMode, item.getPaidAmount() != null ? item.getPaidAmount() : 0.0, paymentMode, paymentMode));
                    }
                }


            });
        }

        if (settlementInvoice.getTotalAmount() != null) {
            String invoiceDate = Utils.dateToString(settlementInvoice.getInvoiceStartDate());
            String createdAtTime = Utils.dateToTime(settlementInvoice.getCreatedAt());
            String createdBy = settlementInvoice.getCreatedBy() != null ? settlementInvoice.getCreatedBy() : "";

            String paymentMode = "";
            TransactionV1 settlementTransaction = transactionMap.get(settlementInvoice.getInvoiceId());

            if (settlementTransaction != null && settlementTransaction.getBankId() != null) {
                BankingV2 bank = bankMap.get(settlementTransaction.getBankId());
                if (bank != null) {
                    if (bank.getAccountType().equalsIgnoreCase(BankAccountType.BANK.name())) {
                        BankingMethods bankingMethods = bank
                                .getBankingMethods()
                                .stream()
                                .filter(item -> item.getPaymentMethodId().equalsIgnoreCase(settlementTransaction.getPaymentMethodId()))
                                .findFirst()
                                .orElse(null);
                        if (bankingMethods != null) {
                            paymentMode = (bankingMethods.getDisplayName() != null ? bankingMethods.getDisplayName() : "") + "-" + (bankingMethods.getPaymentMethod() != null ? bankingMethods.getPaymentMethod() : "");
                        }
                    }
                    else {
                        paymentMode = (bank.getAccountHolderName() != null ? bank.getAccountHolderName() : "") + "-" + (bank.getAccountType() != null ? bank.getAccountType() : "");
                    }
                }
            }
        }

        Map<String, List<InvoiceRefundHistory>> history = new HashMap<>();
        history.put("paymentHistory", paymentHistory);
        history.put("refundHistory", refundHistory);
        return history;
    }

    public Map<String, Object> getBillingSummary(String hostelId, Date startDate, Date endDate) {
        return invoicesV1Repository.getBillingSummary(hostelId, startDate, endDate);
    }

    public List<InvoicesV1> findTopOverdueInvoices(String hostelId, org.springframework.data.domain.Pageable pageable) {
        return invoicesV1Repository.findTopOverdueInvoices(hostelId, new Date(), pageable);
    }

    public Double getTotalPaidAmount(String hostelId, Date startDate, Date endDate) {
        return invoicesV1Repository.getTotalPaidAmount(hostelId, startDate, endDate);
    }

    public ResponseEntity<?> markInvoiceUnpaid(String hostelId, String invoiceId) {
        if (!authentication.isAuthenticated()) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        Users users = usersService.findUserByUserId(authentication.getName());
        if (users == null) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        if (!rolesService.checkPermission(users.getRoleId(), Utils.MODULE_ID_INVOICE, Utils.PERMISSION_UPDATE)) {
            return new ResponseEntity<>(Utils.ACCESS_RESTRICTED, HttpStatus.FORBIDDEN);
        }
        InvoicesV1 invoicesV1 = invoicesV1Repository.findById(invoiceId).orElse(null);
        if (invoicesV1 == null) {
            return new ResponseEntity<>(Utils.INVALID_INVOICE_ID, HttpStatus.BAD_REQUEST);
        }
        if (invoicesV1.isDiscounted()) {
            return new ResponseEntity<>(Utils.CANNOT_MARK_UNPAID_DISCOUNT_APPLIED, HttpStatus.BAD_REQUEST);
        }
        if (!invoicesV1.getHostelId().equalsIgnoreCase(hostelId)) {
            return new ResponseEntity<>(Utils.INVALID_REQUEST, HttpStatus.BAD_REQUEST);
        }
        if (!userHostelService.checkHostelAccess(users.getUserId(), hostelId)) {
            return new ResponseEntity<>(Utils.RESTRICTED_HOSTEL_ACCESS, HttpStatus.FORBIDDEN);
        }

        if (!subscriptionService.validateSubscription(hostelId)) {
            return new ResponseEntity<>(Utils.SUBSCRIPTION_EXPIRED, HttpStatus.FORBIDDEN);
        }

        if (!invoicesV1.getInvoiceMode().equalsIgnoreCase(InvoiceMode.MANUAL.name())) {
            return new ResponseEntity<>(Utils.CANNOT_MARK_UNPAID_OTHERTHAN_MANUAL, HttpStatus.BAD_REQUEST);
        }
        if (!invoicesV1.getInvoiceType().equalsIgnoreCase(InvoiceType.RENT.name())) {
            return new ResponseEntity<>(Utils.CANNOT_MARK_UNPAID_OTHERTHAN_MANUAL, HttpStatus.BAD_REQUEST);
        }

        List<TransactionV1> listTransactions = transactionService.getTransactionsByInvoiceId(invoiceId);
        if (!listTransactions.isEmpty()) {
            return new ResponseEntity<>(Utils.REEIPTS_EXISTS_CANNOT_MARK_UNPAID, HttpStatus.BAD_REQUEST);
        }

        invoicesV1.setPaymentStatus(PaymentStatus.PENDING.name());
        invoicesV1.setPaidAmount(0.0);
        invoicesV1.setUpdatedAt(new Date());
        invoicesV1.setUpdatedBy(authentication.getName());

        transactionService.markInvoiceUnpaid(invoicesV1.getCustomerId(), invoicesV1.getTotalAmount(), invoiceId);

        invoicesV1Repository.save(invoicesV1);
        usersService.addUserLog(hostelId, invoicesV1.getInvoiceId(), ActivitySource.INVOICE, ActivitySourceType.MARK_UNPAID, users);

        return new ResponseEntity<>(HttpStatus.OK);
    }

    public ResponseEntity<?> applyinvoiceDiscount(String hostelId, String invoiceId, ApplyDiscount discount) {
        if (!authentication.isAuthenticated()) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        Users users = usersService.findUserByUserId(authentication.getName());
        if (users == null) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        if (!rolesService.checkPermission(users.getRoleId(), Utils.MODULE_ID_INVOICE, Utils.PERMISSION_UPDATE)) {
            return new ResponseEntity<>(Utils.ACCESS_RESTRICTED, HttpStatus.FORBIDDEN);
        }
        InvoicesV1 invoicesV1 = invoicesV1Repository.findById(invoiceId).orElse(null);
        if (invoicesV1 == null) {
            return new ResponseEntity<>(Utils.INVALID_INVOICE_ID, HttpStatus.BAD_REQUEST);
        }
        if (!invoicesV1.getHostelId().equalsIgnoreCase(hostelId)) {
            return new ResponseEntity<>(Utils.INVALID_REQUEST, HttpStatus.BAD_REQUEST);
        }
        if (!userHostelService.checkHostelAccess(users.getUserId(), hostelId)) {
            return new ResponseEntity<>(Utils.RESTRICTED_HOSTEL_ACCESS, HttpStatus.FORBIDDEN);
        }

        if (!subscriptionService.validateSubscription(hostelId)) {
            return new ResponseEntity<>(Utils.SUBSCRIPTION_EXPIRED, HttpStatus.FORBIDDEN);
        }

        if (discount == null) {
            return new ResponseEntity<>(Utils.PAYLOADS_REQUIRED, HttpStatus.BAD_REQUEST);
        }
        if (discount.discountAmount() == null && discount.discountPercentage() == null) {
            return new ResponseEntity<>(Utils.DISCOUNT_AMOUNT_REQUIRED, HttpStatus.BAD_REQUEST);
        }
        if (invoicesV1.isDiscounted()) {
            return new ResponseEntity<>(Utils.DISCOUNT_ALREADY_APPLIED, HttpStatus.BAD_REQUEST);
        }
        if (invoicesV1.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PAID.name()) || invoicesV1.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PARTIAL_PAYMENT.name())) {
            return new ResponseEntity<>(Utils.CANNOT_APPLY_DISCOUNT_PAID_INVOICES, HttpStatus.BAD_REQUEST);
        }
        if (invoicesV1.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PENDING_REFUND.name()) || invoicesV1.getPaymentStatus().equalsIgnoreCase(PaymentStatus.REFUNDED.name())) {
            return new ResponseEntity<>(Utils.CANNOT_APPLY_DISCOUNT_REFUNDING, HttpStatus.BAD_REQUEST);
        }
        if (invoicesV1.isCancelled()) {
            return new ResponseEntity<>(Utils.CANNOT_APPLY_DISCOUNT_CANCELLED, HttpStatus.BAD_REQUEST);
        }
        if (invoicesV1.getInvoiceType().equalsIgnoreCase(InvoiceType.ADVANCE.name()) || invoicesV1.getInvoiceType().equalsIgnoreCase(InvoiceType.BOOKING.name())) {
            return new ResponseEntity<>(Utils.CANNOT_APPLY_DISCOUNT_ADVANCE, HttpStatus.BAD_REQUEST);
        }
        if (discount.discountAmount() != null && discount.discountAmount() < 1) {
            return new ResponseEntity<>(Utils.DISCOUNT_AMOUNT_REQUIRED, HttpStatus.BAD_REQUEST);
        }
        if (discount.discountAmount() != null && discount.discountAmount() > invoicesV1.getTotalAmount()) {
            return new ResponseEntity<>(Utils.DISCOUNT_AMOUNT_VALIDATION, HttpStatus.BAD_REQUEST);
        }

        double discountAmount = 0.0;
        if (discount.discountAmount() != null) {
            discountAmount = discount.discountAmount();
        }
        if (discount.discountPercentage() != null) {
            double percentage = discount.discountPercentage();
            if (percentage <= 0 || percentage > 100) {
                return new ResponseEntity<>(Utils.INVALID_DISCOUNT_PERCENTAGE, HttpStatus.BAD_REQUEST);
            }
            discountAmount = Utils.roundOfDouble((percentage / 100) * invoicesV1.getBasePrice());
        }

        double invoiceTotalAmount = invoicesV1.getTotalAmount();
        double totalAmount = Utils.roundOfDouble(invoiceTotalAmount);
        // payable amount is the unrounded invoice amount minus the discount
        double invoiceAmount = invoicesV1.getInvoiceAmount() != null ? invoicesV1.getInvoiceAmount() : invoiceTotalAmount;
        invoicesV1.setTotalAmount(Math.max(0, Utils.roundOfDouble(totalAmount - discountAmount)));
        invoicesV1.setPayableAmount(Math.max(0, Utils.roundOffWithTwoDigit(invoiceAmount - discountAmount)));
        invoicesV1.setDiscounted(true);

        double paidAmount = invoicesV1.getPaidAmount() != null ? invoicesV1.getPaidAmount() : 0.0;
        if (invoicesV1.getTotalAmount() == 0 || paidAmount >= invoicesV1.getTotalAmount()) {
            invoicesV1.setPaymentStatus(PaymentStatus.PAID.name());
        }

        invoicesV1Repository.save(invoicesV1);

        invoiceDiscountService.applyDiscount(hostelId, invoiceId, invoicesV1.getCustomerId(), discount, discountAmount, invoiceTotalAmount);
        paymentSummaryService.applyDiscount(invoicesV1.getCustomerId(), discountAmount);
        usersService.addUserLog(hostelId, invoiceId, ActivitySource.INVOICE, ActivitySourceType.DISCOUNT, users);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    public Double getTotalAdvanceAmount(String hostelId) {
        return invoicesV1Repository.getTotalAdvanceAmount(hostelId);
    }

    public Double getAdvanceHoldingAmount(String hostelId) {
        return invoicesV1Repository.getAdvanceHoldingAmount(hostelId);
    }

    public Double getRefundedAmount(String hostelId, Date startDate, Date endDate) {
        return invoicesV1Repository.getRefundedAmount(hostelId, startDate, endDate);
    }

    public Double getTotalPaidAmountIncludePartial(String hostelId, Date startDate, Date endDate) {
        return invoicesV1Repository.getTotalPaidAmountIncludePartial(hostelId, startDate, endDate);
    }

    public void createNewInvoiceCurrentMonthJoining(Customers customers, Date joiningDate, double rentalAmount, BillingDates billingDates) {
        InvoicesV1 invoicesV1 = new InvoicesV1();

        StringBuilder invoiceNumber = new StringBuilder();
        BillTemplates templates = templateService.getBillTemplate(customers.getHostelId(), InvoiceType.RENT.name());
        InvoicesV1 existingV1 = null;

        double gstAmount = 0;
        double gstPercentile = 0;
        double baseAmount = 0;
        double cgst = 0;
        double sgst = 0;

        if (templates != null) {

            if (templates.gstPercentile() != null) {
                gstPercentile = templates.gstPercentile();
                cgst = templates.gstPercentile() / 2;
                sgst = templates.gstPercentile() / 2;
//                baseAmount = payloads.rentalAmount() / (1 + (templates.gstPercentile() / 100));
                baseAmount = rentalAmount;
                gstAmount = rentalAmount - baseAmount;
//                if (baseAmount == 0) {
//                    baseAmount = amount;
//                }
            }

            invoiceNumber.append(templates.prefix());
            invoiceNumber.append("-");
            invoiceNumber.append(templates.suffix());
            existingV1 = invoicesV1Repository.findLatestInvoiceByPrefix(templates.prefix(), customers.getHostelId());
        }
        if (existingV1 != null) {
            invoiceNumber = new StringBuilder();
            invoiceNumber.append(templates.prefix());

            String[] suffix = existingV1.getInvoiceNumber().split("-");
            if (suffix.length > 1) {
                invoiceNumber.append("-");
                int suff = Integer.parseInt(suffix[1]) + 1;
                invoiceNumber.append(String.format("%03d", suff));
            } else {
                invoiceNumber.append("-00");
                invoiceNumber.append("1");

            }
        }

//        Date joiningDate1 = Utils.stringToDate(joiningDate.replace("/", "-"), Utils.USER_INPUT_DATE_FORMAT);
        Date dueDate = Utils.addDaysToDate(joiningDate, billingDates.dueDays() - 1);
        Date endDate = Utils.findLastDate(Utils.dateToDate(joiningDate), joiningDate);

            invoicesV1.setTotalAmount(rentalAmount);
            invoicesV1.setPayableAmount(Utils.roundOffWithTwoDigit(rentalAmount));
            invoicesV1.setInvoiceAmount(Utils.roundOfDouble(rentalAmount));
        invoicesV1.setBasePrice(rentalAmount);
        invoicesV1.setSubTotal(rentalAmount);
        invoicesV1.setInvoiceType(InvoiceType.RENT.name());
        invoicesV1.setCustomerId(customers.getCustomerId());
        invoicesV1.setInvoiceNumber(invoiceNumber.toString());
        invoicesV1.setPaidAmount(0.0);
        invoicesV1.setPaymentStatus(PaymentStatus.PENDING.name());
        invoicesV1.setCreatedBy(authentication.getName());
        invoicesV1.setGst(gstAmount);
        invoicesV1.setCgst(cgst);
        invoicesV1.setSgst(sgst);
        invoicesV1.setGstPercentile(gstPercentile);
        invoicesV1.setInvoiceDueDate(Utils.convertToTimeStamp(dueDate));
        invoicesV1.setCustomerMobile(customers.getMobile());
        invoicesV1.setCustomerMailId(customers.getCustomerId());
        invoicesV1.setCreatedAt(new Date());
        invoicesV1.setInvoiceDate(joiningDate);
        invoicesV1.setInvoiceStartDate(Utils.convertToTimeStamp(joiningDate));
        invoicesV1.setInvoiceEndDate(Utils.convertToTimeStamp(endDate));
        invoicesV1.setInvoiceGeneratedDate(Utils.convertToTimeStamp(joiningDate));
        invoicesV1.setInvoiceMode(InvoiceMode.AUTOMATIC.name());
        invoicesV1.setCancelled(false);
        invoicesV1.setHostelId(customers.getHostelId());

        List<InvoiceItems> listInvoiceItems = new ArrayList<>();

        InvoiceItems invoiceItems = new InvoiceItems();
        invoiceItems.setInvoice(invoicesV1);
        invoiceItems.setInvoiceItem(com.smartstay.smartstay.ennum.InvoiceItems.RENT.name());

        invoiceItems.setAmount(rentalAmount);
        listInvoiceItems.add(invoiceItems);

        invoicesV1.setInvoiceItems(listInvoiceItems);

        invoicesV1Repository.save(invoicesV1);

    }

    public void createNewInvoiceCurrentMonthJoining(Customers customers, Date joiningDate, double rentalAmount, BillingDates billingDates, List<Deductions> listDeductions, double deductionAmount) {
        InvoicesV1 invoicesV1 = new InvoicesV1();

        StringBuilder invoiceNumber = new StringBuilder();
        BillTemplates templates = templateService.getBillTemplate(customers.getHostelId(), InvoiceType.RENT.name());
        InvoicesV1 existingV1 = null;

        double gstAmount = 0;
        double gstPercentile = 0;
        double baseAmount = 0;
        double cgst = 0;
        double sgst = 0;

        if (templates != null) {

            if (templates.gstPercentile() != null) {
                gstPercentile = templates.gstPercentile();
                cgst = templates.gstPercentile() / 2;
                sgst = templates.gstPercentile() / 2;
//                baseAmount = payloads.rentalAmount() / (1 + (templates.gstPercentile() / 100));
                baseAmount = rentalAmount;
                gstAmount = rentalAmount - baseAmount;
//                if (baseAmount == 0) {
//                    baseAmount = amount;
//                }
            }

            invoiceNumber.append(templates.prefix());
            invoiceNumber.append("-");
            invoiceNumber.append(templates.suffix());
            existingV1 = invoicesV1Repository.findLatestInvoiceByPrefix(templates.prefix(), customers.getHostelId());
        }
        if (existingV1 != null) {
            invoiceNumber = new StringBuilder();
            invoiceNumber.append(templates.prefix());

            String[] suffix = existingV1.getInvoiceNumber().split("-");
            if (suffix.length > 1) {
                invoiceNumber.append("-");
                int suff = Integer.parseInt(suffix[1]) + 1;
                invoiceNumber.append(String.format("%03d", suff));
            } else {
                invoiceNumber.append("-00");
                invoiceNumber.append("1");

            }
        }

//        Date joiningDate1 = Utils.stringToDate(joiningDate.replace("/", "-"), Utils.USER_INPUT_DATE_FORMAT);
        Date dueDate = Utils.addDaysToDate(joiningDate, billingDates.dueDays() - 1);
        Date endDate = Utils.findLastDate(Utils.dateToDate(joiningDate), joiningDate);

        invoicesV1.setTotalAmount(rentalAmount);
        invoicesV1.setPayableAmount(Utils.roundOffWithTwoDigit(rentalAmount));
        invoicesV1.setInvoiceAmount(Utils.roundOfDouble(rentalAmount));
        invoicesV1.setBasePrice(rentalAmount);
        invoicesV1.setSubTotal(rentalAmount);
        invoicesV1.setDeductionAmount(deductionAmount);
        invoicesV1.setInvoiceType(InvoiceType.RENT.name());
        invoicesV1.setCustomerId(customers.getCustomerId());
        invoicesV1.setInvoiceNumber(invoiceNumber.toString());
        invoicesV1.setPaidAmount(0.0);
        invoicesV1.setPaymentStatus(PaymentStatus.PENDING.name());
        invoicesV1.setCreatedBy(authentication.getName());
        invoicesV1.setGst(gstAmount);
        invoicesV1.setCgst(cgst);
        invoicesV1.setSgst(sgst);
        invoicesV1.setGstPercentile(gstPercentile);
        invoicesV1.setInvoiceDueDate(Utils.convertToTimeStamp(dueDate));
        invoicesV1.setCustomerMobile(customers.getMobile());
        invoicesV1.setCustomerMailId(customers.getCustomerId());
        invoicesV1.setCreatedAt(new Date());
        invoicesV1.setInvoiceDate(joiningDate);
        invoicesV1.setInvoiceStartDate(Utils.convertToTimeStamp(joiningDate));
        invoicesV1.setInvoiceEndDate(Utils.convertToTimeStamp(endDate));
        invoicesV1.setInvoiceGeneratedDate(Utils.convertToTimeStamp(joiningDate));
        invoicesV1.setInvoiceDate(joiningDate);
        invoicesV1.setDeductions(listDeductions);
        invoicesV1.setInvoiceMode(InvoiceMode.AUTOMATIC.name());
        invoicesV1.setCancelled(false);
        invoicesV1.setHostelId(customers.getHostelId());

        List<InvoiceItems> listInvoiceItems = new ArrayList<>();

        InvoiceItems invoiceItems = new InvoiceItems();
        invoiceItems.setInvoice(invoicesV1);
        invoiceItems.setInvoiceItem(com.smartstay.smartstay.ennum.InvoiceItems.RENT.name());

        invoiceItems.setAmount(rentalAmount - deductionAmount);
        listInvoiceItems.add(invoiceItems);

        invoicesV1.setInvoiceItems(listInvoiceItems);

        invoicesV1Repository.save(invoicesV1);

    }

    public double invoicesPaidAmountByType(String customerId, String name) {
        List<String> listTypes = new ArrayList<>();
        listTypes.add(name);

        double paidAmount = 0.0;

        List<InvoicesV1> listInvoices = invoicesV1Repository.findInvoicesByCustomerIdAndTypeIn(customerId, listTypes);
        if (listInvoices != null) {
            paidAmount = listInvoices.stream().mapToDouble(i -> {
                if (i.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PAID.name()) || i.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PARTIAL_PAYMENT.name())) {
                    if (i.getPaidAmount() != null) {
                        return i.getPaidAmount();
                    }
                    return 0.0;
                }
                return 0.0;
            }).sum();
            return paidAmount;
        }
        return paidAmount;
    }

    public double findAdvanceBalancesByType(String customerId, String name) {
        List<String> listTypes = new ArrayList<>();
        listTypes.add(name);

        double paidAmount = 0.0;

        List<InvoicesV1> listInvoices = invoicesV1Repository.findInvoicesByCustomerIdAndTypeIn(customerId, listTypes);
        if (listInvoices != null) {
            paidAmount = listInvoices.stream().mapToDouble(i -> {
                if (i.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PAID.name()) || i.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PARTIAL_PAYMENT.name())) {
                    if (i.getBalanceAmount() != null) {
                        return i.getBalanceAmount();
                    }
                    return 0.0;
                }
                return 0.0;
            }).sum();
            return paidAmount;
        }
        return paidAmount;
    }

    @Deprecated
    public List<UnpaidInvoices> getUnpaidInvoices(String customerId, String hostelId, Date leavingDate) {

        BillingDates billingDates = hostelService.getCurrentBillStartAndEndDates(hostelId);

        List<String> invoicesTypes = new ArrayList<>();
        invoicesTypes.add(InvoiceType.RENT.name());
        invoicesTypes.add(InvoiceType.REASSIGN_RENT.name());

        List<InvoicesV1> listOldInvoices = invoicesV1Repository
                .findOldMonthPendingInvoices(customerId, billingDates.currentBillStartDate(), invoicesTypes);

        return listOldInvoices.stream().map(i -> new UnpaidInvoicesMapper().apply(i)).toList();
    }

    /**
     * this is for generating current month info
     *
     * @param hostelId
     * @param customers
     * @param leavingDate
     * @return
     */
    public RentInfo getRentInfoForSettlement(String hostelId, Customers customers, Date leavingDate, double monthlyRent) {
        BillingDates billingDates = hostelService.getCurrentBillStartAndEndDates(hostelId);
        if (billingDates.typeOfBilling().equalsIgnoreCase(BillingType.JOINING_DATE_BASED.name())) {
            billingDates = hostelService.getJoiningBasedCurrentMonthBillingDate(customers.getJoiningDate(), customers.getHostelId(), leavingDate);
        }
        List<InvoicesV1> listInvoices = invoicesV1Repository.findAllCurrentMonthInvoices(customers.getCustomerId(), hostelId, billingDates.currentBillStartDate());
        InvoicesV1 runningInvoice = invoicesV1Repository.findCurrentRunningInvoice(customers.getCustomerId(), billingDates.currentBillStartDate());
        List<String> discountedInvoiceIds = new ArrayList<>();

        Date currentMonthStartDate = null;
        if (Utils.compareWithTwoDates(customers.getJoiningDate(), billingDates.currentBillStartDate()) < 0) {
            currentMonthStartDate = billingDates.currentBillStartDate();
        } else {
            currentMonthStartDate = customers.getJoiningDate();
        }
        AtomicBoolean isDiscountApplied = new AtomicBoolean(false);
        double discountAmount = 0.0;
        double payableAmountForCurrentInvoiceRent = 0.0;
        double currentMonthPaidRent = 0.0;
        double currentMonthPayableAmount = 0.0;
        double currentInvoiceAmount = 0.0;

        AtomicReference<Double> otherItemAmount = new AtomicReference<>(0.0);
        List<CurrentMonthOtherItems> otherItems = new ArrayList<>();
        listInvoices.forEach(item -> {
            if (item.isDiscounted()) {
                isDiscountApplied.set(true);
                discountedInvoiceIds.add(item.getInvoiceId());
            }
            otherItems.addAll(item.getInvoiceItems().stream().filter(i -> !i.getInvoiceItem().equalsIgnoreCase(com.smartstay.smartstay.ennum.InvoiceItems.RENT.name())).map(i -> {
                if (i.getAmount() != null) {
                    otherItemAmount.set(otherItemAmount.get() + i.getAmount());
                }
                String itemName = null;
                if (i.getInvoiceItem().equalsIgnoreCase(com.smartstay.smartstay.ennum.InvoiceItems.OTHERS.name())) {
                    itemName = i.getOtherItem();
                } else {
                    if (i.getInvoiceItem().equalsIgnoreCase(com.smartstay.smartstay.ennum.InvoiceItems.EB.name())) {
                        itemName = "Electricity";
                    } else if (i.getInvoiceItem().equalsIgnoreCase(com.smartstay.smartstay.ennum.InvoiceItems.AMENITY.name())) {
                        itemName = "Amenities";
                    }
                }
                return new CurrentMonthOtherItems(itemName, i.getAmount());
            }).toList());
        });
        if (runningInvoice != null) {
            if (runningInvoice.isDiscounted()) {
                isDiscountApplied.set(true);
                discountedInvoiceIds.add(runningInvoice.getInvoiceId());
            }
            List<InvoicesV1> oldInvoices = listInvoices.stream().filter(i -> !i.getInvoiceId().equalsIgnoreCase(runningInvoice.getInvoiceId())).toList();
            payableAmountForCurrentInvoiceRent = oldInvoices.stream().mapToDouble(i -> {
                if (i.getTotalAmount() != null) {
                    return i.getTotalAmount();
                }
                return 0.0;
            }).sum();
            currentMonthPaidRent = oldInvoices.stream().mapToDouble(i -> {
                if (i.getPaidAmount() != null) {
                    return i.getPaidAmount();
                }
                return 0.0;
            }).sum();
            double runningInvoicePaidAmount = 0.0;
            if (runningInvoice.getPaidAmount() != null) {
                runningInvoicePaidAmount = runningInvoice.getPaidAmount();
            }

            long totalDaysStayed = 0;
            double currentMonthTotalPayableAmount = 0.0;
            long noOfDaysInCurrentMonth = Utils.findNoOfDaysInCurrentMonth(billingDates.currentBillStartDate());
            double rentPerDay = monthlyRent / noOfDaysInCurrentMonth;
            long noOfDaysStayed = Utils.findNumberOfDays(runningInvoice.getInvoiceStartDate(), leavingDate);
            double rentForRunningInvoice = rentPerDay * noOfDaysStayed;

            List<com.smartstay.smartstay.dao.InvoiceDiscounts> listInvoiceDiscounts = invoiceDiscountService.getInvoiceDiscounts(hostelId, discountedInvoiceIds);
            if (listInvoiceDiscounts != null) {
                discountAmount = listInvoiceDiscounts.stream().mapToDouble(com.smartstay.smartstay.dao.InvoiceDiscounts::getDiscountAmount).sum();
            }
            payableAmountForCurrentInvoiceRent = payableAmountForCurrentInvoiceRent + rentForRunningInvoice;
            currentMonthPaidRent = currentMonthPaidRent + runningInvoicePaidAmount;
            currentMonthPayableAmount = payableAmountForCurrentInvoiceRent - currentMonthPaidRent + otherItemAmount.get();
            double currentMonthTotalAmount = payableAmountForCurrentInvoiceRent + otherItemAmount.get();

            List<RentBreakUp> listRentBreakup = customersBedHistoryService.getBreakupBasedOnRentHistory(customers, leavingDate, billingDates);
            double fullRent = 0.0;
            double priceDifference = 0.0;

            if (listRentBreakup != null) {
                totalDaysStayed = listRentBreakup.stream().mapToLong(RentBreakUp::noOfDays).sum();
                if (listRentBreakup.size() > 1) {
                    RentBreakUp rbu = listRentBreakup.stream().max(Comparator.comparing(RentBreakUp::rent)).orElse(null);
                    if (rbu != null) {
                        fullRent = rbu.rent();
                    }
                } else if (!listRentBreakup.isEmpty()) {
                    fullRent = listRentBreakup.getFirst().rent();

                }
            }
            double currentMonthRentOnly = currentMonthTotalAmount - otherItemAmount.get();
            priceDifference = fullRent - currentMonthRentOnly;
            if (currentMonthPaidRent > 0) {
                if (currentMonthPaidRent >= (fullRent + otherItemAmount.get())) {

                    priceDifference = currentMonthPayableAmount * -1;
                } else if (currentMonthPaidRent <= currentMonthTotalAmount) {
                    //do nothing
//                    priceDifference = priceDifference + otherItemAmount.get();
                } else {
                    if (currentMonthPaidRent < fullRent) {
//                        double diff = (currentMonthPaidRent - otherItemAmount.get()) - currentMonthRentOnly;
//                        priceDifference = priceDifference - diff ;
                    } else {
                        double diff = (currentMonthPaidRent - otherItemAmount.get()) - currentMonthRentOnly;
                        priceDifference = priceDifference - diff;
                    }

                }
            }

//            OtherInvoicesInfo otherInvoicesInfo = getCurrentMonthOtherInvoices(customers.getHostelId(), customers.getCustomerId(), billingDates);

            return new RentInfo(Utils.roundOffWithTwoDigit(payableAmountForCurrentInvoiceRent),
                    Utils.roundOffWithTwoDigit(currentMonthPaidRent),
                    (int) totalDaysStayed,
                    Utils.roundOffWithTwoDigit(monthlyRent),
                    Utils.roundOffWithTwoDigit(currentMonthTotalAmount),
                    Utils.roundOffWithTwoDigit(currentMonthPayableAmount),
                    Utils.dateToString(currentMonthStartDate),
                    Utils.dateToString(billingDates.currentBillEndDate()),
                    runningInvoice.getInvoiceId(),
                    otherItemAmount.get(),
                    isDiscountApplied.get(),
                    discountAmount, fullRent,
                    Utils.roundOffWithTwoDigit(priceDifference),
                    otherItems,
                    listRentBreakup,
                    null);

        }
        return null;
    }


    public RentInfo getRentInfoForBedChange(String customerId, Customers customers, Date leavingDate, BillingDates billingDates, BookingsV1 bookingsV1) {
//        BillingDates billingDates = hostelService.getCurrentBillStartAndEndDates(cu);
        if (billingDates.typeOfBilling().equalsIgnoreCase(BillingType.JOINING_DATE_BASED.name())) {
            billingDates = hostelService.getJoiningBasedCurrentMonthBillingDate(customers.getJoiningDate(), customers.getHostelId(), leavingDate);
        }
        Double monthlyRent = bookingsV1.getRentAmount();

//        RentHistory rentHistory123 = rentHistoryService.getRentByDate(customerId, leavingDate);
//        if (rentHistory != null) {
//            monthlyRent = rentHistory.getRent();
//        }

        List<InvoicesV1> listInvoices = invoicesV1Repository.findAllCurrentMonthInvoices(customers.getCustomerId(), customers.getHostelId(), billingDates.currentBillStartDate());
        InvoicesV1 runningInvoice = invoicesV1Repository.findCurrentRunningInvoice(customers.getCustomerId(), billingDates.currentBillStartDate());
        List<String> discountedInvoiceIds = new ArrayList<>();

        Date currentMonthStartDate = null;
        if (Utils.compareWithTwoDates(customers.getJoiningDate(), billingDates.currentBillStartDate()) < 0) {
            currentMonthStartDate = billingDates.currentBillStartDate();
        } else {
            currentMonthStartDate = customers.getJoiningDate();
        }
        AtomicBoolean isDiscountApplied = new AtomicBoolean(false);
        AtomicReference<Double> otherItemAmount = new AtomicReference<>(0.0);
        List<CurrentMonthOtherItems> otherItems = new ArrayList<>();

        List<String> invoiceIds = listInvoices.stream().map(InvoicesV1::getInvoiceId).toList();
        Double discountAmount = 0.0;
        double payableAmountForCurrentInvoiceRent = 0.0;
        double currentMonthPaidRent = 0.0;
        double currentMonthPayableAmount = 0.0;

        List<InvoiceDiscounts> listInvoiceDiscounts = invoiceDiscountService.getInvoiceDiscounts(customers.getHostelId(), invoiceIds);
        if (listInvoiceDiscounts != null) {
            isDiscountApplied.set(true);
            discountAmount = listInvoiceDiscounts.stream().mapToDouble(i -> {
                if (i.getDiscountAmount() != null) {
                    return i.getDiscountAmount();
                }
                return 0.0;
            }).sum();
        }
        listInvoices.forEach(item -> {
            if (item.isDiscounted()) {
                discountedInvoiceIds.add(item.getInvoiceId());
            }

            otherItems.addAll(item.getInvoiceItems().stream().filter(i -> !i.getInvoiceItem().equalsIgnoreCase(com.smartstay.smartstay.ennum.InvoiceItems.RENT.name())).map(i -> {
                if (i.getAmount() != null) {
                    otherItemAmount.set(otherItemAmount.get() + i.getAmount());
                }
                String itemName = null;
                if (i.getInvoiceItem().equalsIgnoreCase(com.smartstay.smartstay.ennum.InvoiceItems.OTHERS.name())) {
                    itemName = i.getOtherItem();
                } else {
                    if (i.getInvoiceItem().equalsIgnoreCase(com.smartstay.smartstay.ennum.InvoiceItems.EB.name())) {
                        itemName = "Electricity";
                    } else if (i.getInvoiceItem().equalsIgnoreCase(com.smartstay.smartstay.ennum.InvoiceItems.AMENITY.name())) {
                        itemName = "Amenities";
                    }
                }
                return new CurrentMonthOtherItems(itemName, i.getAmount());
            }).toList());
        });

        if (runningInvoice != null) {
            if (runningInvoice.isDiscounted()) {
                isDiscountApplied.set(true);
                discountedInvoiceIds.add(runningInvoice.getInvoiceId());
            }
            List<InvoicesV1> oldInvoices = listInvoices.stream().filter(i -> !i.getInvoiceId().equalsIgnoreCase(runningInvoice.getInvoiceId())).toList();
            payableAmountForCurrentInvoiceRent = oldInvoices.stream().mapToDouble(i -> {
                if (i.getTotalAmount() != null) {
                    return i.getTotalAmount();
                }
                return 0.0;
            }).sum();
            currentMonthPaidRent = oldInvoices.stream().mapToDouble(i -> {
                if (i.getPaidAmount() != null) {
                    return i.getPaidAmount();
                }
                return 0.0;
            }).sum();
            double runningInvoicePaidAmount = 0.0;
            if (runningInvoice.getPaidAmount() != null) {
                runningInvoicePaidAmount = runningInvoice.getPaidAmount();
            }

            long totalNoOfDaysStayed = 0;
            long noOfDaysInCurrentMonth = Utils.findNoOfDaysInCurrentMonth(billingDates.currentBillStartDate());
            double rentPerDay = monthlyRent / noOfDaysInCurrentMonth;
            long noOfDaysStayed = Utils.findNumberOfDays(runningInvoice.getInvoiceStartDate(), leavingDate);
            double rentForRunningInvoice = rentPerDay * noOfDaysStayed;

//            List<com.smartstay.smartstay.dao.InvoiceDiscounts> listInvoiceDiscounts = invoiceDiscountService.getInvoiceDiscounts(hostelId, discountedInvoiceIds);
//            if (listInvoiceDiscounts != null) {
//                discountAmount = listInvoiceDiscounts
//                        .stream()
//                        .mapToDouble(com.smartstay.smartstay.dao.InvoiceDiscounts::getDiscountAmount)
//                        .sum();
//            }
            payableAmountForCurrentInvoiceRent = payableAmountForCurrentInvoiceRent + rentForRunningInvoice;
            currentMonthPaidRent = currentMonthPaidRent + runningInvoicePaidAmount;
            currentMonthPayableAmount = payableAmountForCurrentInvoiceRent - currentMonthPaidRent + otherItemAmount.get();
            double currentMonthTotalAmount = payableAmountForCurrentInvoiceRent + otherItemAmount.get();
            double fullRent = 0.0;
            double priceDifference = 0.0;

            List<RentBreakUp> listRentBreakup = customersBedHistoryService.getBreakupBasedOnRentHistory(customers, leavingDate, billingDates);
            if (listRentBreakup != null) {
                totalNoOfDaysStayed = listRentBreakup.stream().mapToLong(RentBreakUp::noOfDays).sum();

                if (listRentBreakup.size() > 1) {
                    RentBreakUp rbu = listRentBreakup.stream().max(Comparator.comparing(RentBreakUp::rent)).orElse(null);
                    if (rbu != null) {
                        fullRent = rbu.rent();
                    }
                } else if (!listRentBreakup.isEmpty()) {
                    fullRent = listRentBreakup.getFirst().rent();

                }
            }

            double currentMonthRentOnly = currentMonthTotalAmount - otherItemAmount.get();
            priceDifference = fullRent - currentMonthRentOnly;
            if (currentMonthPaidRent > 0) {
                if (currentMonthPaidRent >= (fullRent + otherItemAmount.get())) {

                    priceDifference = currentMonthPayableAmount * -1;
                } else if (currentMonthPaidRent <= currentMonthTotalAmount) {
                    //do nothing
//                    priceDifference = priceDifference + otherItemAmount.get();
                } else {
                    if (currentMonthPaidRent < fullRent) {
//                        double diff = (currentMonthPaidRent - otherItemAmount.get()) - currentMonthRentOnly;
//                        priceDifference = priceDifference - diff ;
                    } else {
                        double diff = (currentMonthPaidRent - otherItemAmount.get()) - currentMonthRentOnly;
                        priceDifference = priceDifference - diff;
                    }

                }
            }

//            OtherInvoicesInfo otherInvoicesInfo = getCurrentMonthOtherInvoices(customers.getHostelId(), customers.getCustomerId(), billingDates);
            return new RentInfo(Utils.roundOffWithTwoDigit(payableAmountForCurrentInvoiceRent),
                    Utils.roundOffWithTwoDigit(currentMonthPaidRent),
                    (int) totalNoOfDaysStayed,
                    Utils.roundOffWithTwoDigit(monthlyRent),
                    Utils.roundOffWithTwoDigit(currentMonthTotalAmount),
                    Utils.roundOffWithTwoDigit(currentMonthPayableAmount),
                    Utils.dateToString(currentMonthStartDate),
                    Utils.dateToString(billingDates.currentBillEndDate()),
                    runningInvoice.getInvoiceId(),
                    otherItemAmount.get(),
                    isDiscountApplied.get(),
                    discountAmount,
                    fullRent,
                    Utils.roundOffWithTwoDigit(priceDifference),
                    otherItems,
                    listRentBreakup,
                    null);

        }

        return null;

    }

    public com.smartstay.smartstay.responses.settlement.UnpaidInvoices getUnpaidInvoicesInfo(String customerId, String hostelId, Date leavingDate) {
        BillingDates billingDates = hostelService.getCurrentBillStartAndEndDates(hostelId);
        List<String> invoicesTypes = new ArrayList<>();
        invoicesTypes.add(InvoiceType.RENT.name());
        invoicesTypes.add(InvoiceType.REASSIGN_RENT.name());
        invoicesTypes.add(InvoiceType.OTHER.name());
        invoicesTypes.add(InvoiceType.EB.name());

        List<String> invoiceTypesOther = new ArrayList<>();
        invoiceTypesOther.add(InvoiceType.OTHER.name());
        invoiceTypesOther.add(InvoiceType.EB.name());

        List<InvoicesV1> listOldInvoices = invoicesV1Repository.findOldMonthPendingInvoices(customerId, billingDates.currentBillStartDate(), invoicesTypes);
        List<InvoicesV1> listCurrentMonthOtherInvoices = invoicesV1Repository.findCurrentMonthOtherInvoices(customerId, billingDates.currentBillStartDate(), invoiceTypesOther);
        if (listOldInvoices != null) {
            if (listCurrentMonthOtherInvoices != null && !listCurrentMonthOtherInvoices.isEmpty()) {
                listOldInvoices.addAll(listCurrentMonthOtherInvoices);
            }
        }
        else {
            listOldInvoices = new ArrayList<>(listCurrentMonthOtherInvoices);
        }

        double unpaidAmount = listOldInvoices.stream().mapToDouble(i -> {
            if (i.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PENDING.name())) {
                return i.getTotalAmount();
            } else if (i.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PARTIAL_PAYMENT.name())) {
                double paidAmount = 0.0;
                if (i.getPaidAmount() != null) {
                    paidAmount = i.getPaidAmount();
                }
                return i.getTotalAmount() - paidAmount;
            }
            return 0.0;
        }).sum();
        double paidAmount = listOldInvoices.stream().mapToDouble(i -> {
            if (i.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PARTIAL_PAYMENT.name())) {
                double pAmount = 0.0;
                if (i.getPaidAmount() != null) {
                    pAmount = i.getPaidAmount();
                }
                return pAmount;
            }
            return 0.0;
        }).sum();
        double totalAmount = listOldInvoices.stream().mapToDouble(InvoicesV1::getTotalAmount).sum();

        List<UnpaidInvoices> unpaidInvoices = listOldInvoices.stream().map(i -> new UnpaidInvoicesMapper().apply(i)).toList();

        return new com.smartstay.smartstay.responses.settlement.UnpaidInvoices(listOldInvoices.size(), Utils.roundOffWithTwoDigit(unpaidAmount), Utils.roundOffWithTwoDigit(totalAmount), Utils.roundOffWithTwoDigit(paidAmount), unpaidInvoices);
    }

    public com.smartstay.smartstay.responses.settlement.UnpaidInvoices getUnpaidInvoicesInfoForJoiningBased(String customerId, String hostelId, Date joiningDate, Date leavingDate) {
        BillingDates billingDates = hostelService.getJoiningBasedCurrentMonthBillingDate(joiningDate, hostelId, leavingDate);
        List<String> invoicesTypes = new ArrayList<>();
        invoicesTypes.add(InvoiceType.RENT.name());
        invoicesTypes.add(InvoiceType.REASSIGN_RENT.name());
        invoicesTypes.add(InvoiceType.OTHER.name());
        invoicesTypes.add(InvoiceType.EB.name());

        List<String> invoiceTypesOther = new ArrayList<>();
        invoiceTypesOther.add(InvoiceType.OTHER.name());
        invoiceTypesOther.add(InvoiceType.EB.name());
        List<InvoicesV1> listOldInvoices = invoicesV1Repository.findOldMonthPendingInvoices(customerId, billingDates.currentBillStartDate(), invoicesTypes);
        List<InvoicesV1> listCurrentMonthOtherInvoices = invoicesV1Repository.findCurrentMonthOtherInvoices(customerId, billingDates.currentBillStartDate(), invoiceTypesOther);
        if (listOldInvoices != null) {
            listOldInvoices.addAll(listCurrentMonthOtherInvoices);
        }
        else {
            if (listCurrentMonthOtherInvoices != null) {
                listOldInvoices = new ArrayList<>(listCurrentMonthOtherInvoices);
            }
        }
        double unpaidAmount = listOldInvoices.stream().mapToDouble(i -> {
            if (i.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PENDING.name())) {
                return i.getTotalAmount();
            } else if (i.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PARTIAL_PAYMENT.name())) {
                double paidAmount = 0.0;
                if (i.getPaidAmount() != null) {
                    paidAmount = i.getPaidAmount();
                }
                return i.getTotalAmount() - paidAmount;
            }
            return 0.0;
        }).sum();
        double paidAmount = listOldInvoices.stream().mapToDouble(i -> {
            if (i.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PARTIAL_PAYMENT.name())) {
                double pAmount = 0.0;
                if (i.getPaidAmount() != null) {
                    pAmount = i.getPaidAmount();
                }
                return pAmount;
            }
            return 0.0;
        }).sum();
        double totalAmount = listOldInvoices.stream().mapToDouble(InvoicesV1::getTotalAmount).sum();

        List<UnpaidInvoices> unpaidInvoices = listOldInvoices.stream().map(i -> new UnpaidInvoicesMapper().apply(i)).toList();

        return new com.smartstay.smartstay.responses.settlement.UnpaidInvoices(listOldInvoices.size(), Utils.roundOffWithTwoDigit(unpaidAmount), Utils.roundOffWithTwoDigit(totalAmount), Utils.roundOffWithTwoDigit(paidAmount), unpaidInvoices);
    }

    public ResponseEntity<?> editDiscount(String hostelId, String invoiceId, ApplyDiscount discount) {
        if (!authentication.isAuthenticated()) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        Users users = usersService.findUserByUserId(authentication.getName());
        if (users == null) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }

        if (!rolesService.checkPermission(users.getRoleId(), Utils.MODULE_ID_INVOICE, Utils.PERMISSION_UPDATE)) {
            return new ResponseEntity<>(Utils.ACCESS_RESTRICTED, HttpStatus.FORBIDDEN);
        }

        InvoicesV1 invoicesV1 = invoicesV1Repository.findById(invoiceId).orElse(null);
        if (invoicesV1 == null) {
            return new ResponseEntity<>(Utils.INVALID_INVOICE_ID, HttpStatus.BAD_REQUEST);
        }
        if (!invoicesV1.getHostelId().equalsIgnoreCase(hostelId)) {
            return new ResponseEntity<>(Utils.INVALID_REQUEST, HttpStatus.BAD_REQUEST);
        }
        if (!userHostelService.checkHostelAccess(users.getUserId(), hostelId)) {
            return new ResponseEntity<>(Utils.RESTRICTED_HOSTEL_ACCESS, HttpStatus.FORBIDDEN);
        }

        if (!subscriptionService.validateSubscription(hostelId)) {
            return new ResponseEntity<>(Utils.SUBSCRIPTION_EXPIRED, HttpStatus.FORBIDDEN);
        }

        if (discount == null) {
            return new ResponseEntity<>(Utils.PAYLOADS_REQUIRED, HttpStatus.BAD_REQUEST);
        }
        if (!invoicesV1.isDiscounted()) {
            return new ResponseEntity<>(Utils.DISCOUNT_NOT_APPLIED_INVOICE, HttpStatus.BAD_REQUEST);
        }
        if (discount.discountAmount() == null && discount.discountPercentage() == null) {
            return new ResponseEntity<>(Utils.DISCOUNT_AMOUNT_REQUIRED, HttpStatus.BAD_REQUEST);
        }
        if (discount.discountAmount() != null && discount.discountAmount() < 1) {
            return new ResponseEntity<>(Utils.DISCOUNT_AMOUNT_REQUIRED, HttpStatus.BAD_REQUEST);
        }

        if (discount.discountAmount() != null && discount.discountAmount() > invoicesV1.getBasePrice()) {
            return new ResponseEntity<>(Utils.DISCOUNT_AMOUNT_VALIDATION, HttpStatus.BAD_REQUEST);
        }

        InvoiceDiscountDto isDiscountApplied = invoiceDiscountService.editDiscount(hostelId, invoiceId, discount);
        if (isDiscountApplied == null) {
            return new ResponseEntity<>(Utils.TRY_AGAIN, HttpStatus.BAD_REQUEST);
        }

        if (invoicesV1.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PAID.name()) || invoicesV1.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PARTIAL_PAYMENT.name())) {
            return new ResponseEntity<>(Utils.CANNOT_APPLY_DISCOUNT_PAID_INVOICES, HttpStatus.BAD_REQUEST);
        }

        if ((invoicesV1.getTotalAmount() + isDiscountApplied.invoiceDifference()) == 0) {
            invoicesV1.setPaymentStatus(PaymentStatus.PAID.name());
        } else if (invoicesV1.getTotalAmount() + isDiscountApplied.invoiceDifference() < 0) {
            invoicesV1.setPaymentStatus(PaymentStatus.PENDING_REFUND.name());
        } else {
            invoicesV1.setPaymentStatus(PaymentStatus.PENDING.name());
        }
        invoicesV1.setTotalAmount(Utils.roundOfDouble(invoicesV1.getTotalAmount() + isDiscountApplied.invoiceDifference()));

        invoicesV1Repository.save(invoicesV1);
        paymentSummaryService.editDiscount(invoicesV1.getCustomerId(), isDiscountApplied.invoiceDifference());
        usersService.addUserLog(hostelId, invoiceId, ActivitySource.INVOICE, ActivitySourceType.EDIT_DISCOUNT, users);

        return new ResponseEntity<>(HttpStatus.OK);
    }

    @Transactional
    public ResponseEntity<?> deleteInvoice(String hostelId, String invoiceId) {
        if (!authentication.isAuthenticated()) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        Users users = usersService.findUserByUserId(authentication.getName());
        if (users == null) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        if (!rolesService.checkPermission(users.getRoleId(), Utils.MODULE_ID_INVOICE, Utils.PERMISSION_DELETE)) {
            return new ResponseEntity<>(Utils.ACCESS_RESTRICTED, HttpStatus.FORBIDDEN);
        }

        InvoicesV1 invoicesV1 = invoicesV1Repository.findById(invoiceId).orElse(null);
        if (invoicesV1 == null) {
            return new ResponseEntity<>(Utils.INVALID_INVOICE_ID, HttpStatus.BAD_REQUEST);
        }
        if (!invoicesV1.getHostelId().equalsIgnoreCase(hostelId)) {
            return new ResponseEntity<>(Utils.INVALID_REQUEST, HttpStatus.BAD_REQUEST);
        }
        if (!userHostelService.checkHostelAccess(users.getUserId(), hostelId)) {
            return new ResponseEntity<>(Utils.RESTRICTED_HOSTEL_ACCESS, HttpStatus.FORBIDDEN);
        }
        if (!subscriptionService.validateSubscription(hostelId)) {
            return new ResponseEntity<>(Utils.SUBSCRIPTION_EXPIRED, HttpStatus.FORBIDDEN);
        }

        String paymentStatus = invoicesV1.getPaymentStatus();
        boolean isPaid = PaymentStatus.PAID.name().equalsIgnoreCase(paymentStatus)
                || PaymentStatus.PARTIAL_PAYMENT.name().equalsIgnoreCase(paymentStatus)
                || (invoicesV1.getPaidAmount() != null && invoicesV1.getPaidAmount() > 0);
        if (isPaid) {
            return new ResponseEntity<>(Utils.CANNOT_DELETE_PAID_INVOICES, HttpStatus.BAD_REQUEST);
        }

        if (invoicesV1.isDiscounted() || invoiceDiscountService.isInvoiceDiscounted(hostelId, invoiceId)) {
            return new ResponseEntity<>(Utils.CANNOT_DELETE_DISCOUNTED_INVOICES, HttpStatus.BAD_REQUEST);
        }

        if (invoiceRedemptionService.isInvoiceRedeemed(hostelId, invoiceId)) {
            return new ResponseEntity<>(Utils.CANNOT_DELETE_ADJUSTED_INVOICES, HttpStatus.BAD_REQUEST);
        }

        invoicesV1Repository.delete(invoicesV1);
        paymentSummaryService.deleteInvoice(invoicesV1.getCustomerId(), invoicesV1.getTotalAmount());
        usersService.addUserLog(hostelId, invoiceId, ActivitySource.INVOICE, ActivitySourceType.DELETE, users);

        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    public ResponseEntity<?> deleteDiscount(String hostelId, String invoiceId) {
        if (!authentication.isAuthenticated()) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        Users users = usersService.findUserByUserId(authentication.getName());
        if (users == null) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }

        if (!rolesService.checkPermission(users.getRoleId(), Utils.MODULE_ID_INVOICE, Utils.PERMISSION_DELETE)) {
            return new ResponseEntity<>(Utils.ACCESS_RESTRICTED, HttpStatus.FORBIDDEN);
        }

        InvoicesV1 invoicesV1 = invoicesV1Repository.findById(invoiceId).orElse(null);
        if (invoicesV1 == null) {
            return new ResponseEntity<>(Utils.INVALID_INVOICE_ID, HttpStatus.BAD_REQUEST);
        }
        if (!invoicesV1.getHostelId().equalsIgnoreCase(hostelId)) {
            return new ResponseEntity<>(Utils.INVALID_REQUEST, HttpStatus.BAD_REQUEST);
        }
        if (!userHostelService.checkHostelAccess(users.getUserId(), hostelId)) {
            return new ResponseEntity<>(Utils.RESTRICTED_HOSTEL_ACCESS, HttpStatus.FORBIDDEN);
        }

        if (!subscriptionService.validateSubscription(hostelId)) {
            return new ResponseEntity<>(Utils.SUBSCRIPTION_EXPIRED, HttpStatus.FORBIDDEN);
        }

        if (!invoicesV1.isDiscounted()) {
            return new ResponseEntity<>(Utils.DISCOUNT_NOT_APPLIED_INVOICE, HttpStatus.BAD_REQUEST);
        }

        Double invoiceDiscountAmount = invoiceDiscountService.deleteInvoiceDiscount(hostelId, invoiceId);
        invoicesV1.setTotalAmount(invoicesV1.getTotalAmount() + invoiceDiscountAmount);
        invoicesV1.setPayableAmount(invoicesV1.getPayableAmount() + invoiceDiscountAmount);
        invoicesV1.setDiscounted(false);
        if (invoicesV1.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PAID.name())) {
            invoicesV1.setPaymentStatus(PaymentStatus.PENDING.name());
        } else if (invoicesV1.getPaymentStatus().equalsIgnoreCase(PaymentStatus.REFUNDED.name())) {
            invoicesV1.setPaymentStatus(PaymentStatus.PENDING_REFUND.name());
        }

        invoicesV1Repository.save(invoicesV1);

        paymentSummaryService.deleteDiscount(invoicesV1.getCustomerId(), invoiceDiscountAmount);
        usersService.addUserLog(hostelId, invoiceId, ActivitySource.INVOICE, ActivitySourceType.DELETE_DISCOUNT, users);


        return new ResponseEntity<>(HttpStatus.NO_CONTENT);

    }

    public List<com.smartstay.smartstay.dto.invoices.InvoiceDiscounts> getDiscountAmountForInvoice(String hostelId, List<String> discountedInvoices) {
        return invoiceDiscountService.getDiscountAmount(hostelId, discountedInvoices);
    }

    //used for both fixed postpaid and joining based.
    //multipurpose - Rename

    @Deprecated
    public InvoicesV1 createSettlementInvoiceForPostpaid(Customers customers, String hostelId, long round,
                                                         List<String> listUnpaidInvoices, List<Deductions> deductions,
                                                         double amoutToBePaidWithoutDeductions, Date leavingDate, Users users,
                                                         boolean isAdvancePaid, List<Deductions> checkInDeductions) {

        List<InvoicesV1> advanceInvoice = invoicesV1Repository.findAllAdvanceInvoices(customers.getCustomerId());

        List<InvoicesV1> listInvoices = new ArrayList<>();

        if (advanceInvoice != null) {
            List<InvoicesV1> unpaidAdvanceInvoices = advanceInvoice
                    .stream()
                    .filter(i -> i.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PARTIAL_PAYMENT.name())
                            || i.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PENDING.name()))
                    .toList();
            if (unpaidAdvanceInvoices != null) {
                listInvoices.addAll(new ArrayList<>(unpaidAdvanceInvoices));
            }
        }
//        if (!isAdvancePaid) {
//
//            if (advanceInvoice != null) {
//                listInvoices.addAll(advanceInvoice);
//            }
//        }
        if (listUnpaidInvoices != null && !listUnpaidInvoices.isEmpty()) {
            List<InvoicesV1> invoices = invoicesV1Repository.findAllById(listUnpaidInvoices);
            if (invoices != null) {
                listInvoices.addAll(invoices);
            }
        }

        List<InvoicesV1> listOtherInvoices = invoicesV1Repository.findUnpaidOtherInvoices(customers.getCustomerId());
        if (listOtherInvoices != null) {
            listInvoices.addAll(listOtherInvoices);
        }

        Set<String> invoiceTypes = new HashSet<>();
        invoiceTypes.add(InvoiceType.EB.name());

        List<InvoicesV1> ebInvoices = invoicesV1Repository
                .findAllByCustomerIdAndInvoiceTypeInAndIsCancelledFalse(customers.getCustomerId(), invoiceTypes);

        if (ebInvoices != null && !ebInvoices.isEmpty()){
            ebInvoices = ebInvoices.stream()
                    .filter(i -> i.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PARTIAL_PAYMENT.name())
                            || i.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PENDING.name()))
                    .toList();
            listInvoices.addAll(ebInvoices);
        }

        List<InvoicesV1> invoicesHasToBeCancelled = listInvoices.stream().map(i -> {
            i.setCancelled(true);
            i.setCancelledDate(leavingDate);
            return i;
        }).toList();

        List<CancelledInvoice> cancelledInvoices = cancelActiveInvoice(invoicesHasToBeCancelled);

        return createSettlementInvoice(customers, hostelId, round, listInvoices, deductions, amoutToBePaidWithoutDeductions,
                leavingDate, users, checkInDeductions, cancelledInvoices);
    }

    public InvoicesV1 createSettlementInvoiceForFixedPrepaid(Customers customers, String hostelId, double totalAmountToBePaid,
                                                             List<String> listUnpaidInvoices, List<Deductions> lisDeductions,
                                                             double amountToBePaidWithoutDeductions, Date leavingDate, Users users,
                                                             boolean isAdvancePaid, List<Deductions> checkInDeductions) {
        List<InvoicesV1> advanceInvoice = null;

        List<InvoicesV1> listInvoices = new ArrayList<>();
        if (!isAdvancePaid) {
            advanceInvoice = invoicesV1Repository.findAllAdvanceInvoices(customers.getCustomerId());
            if (advanceInvoice != null) {
                listInvoices.addAll(advanceInvoice);
            }
        }
        if (listUnpaidInvoices != null && !listUnpaidInvoices.isEmpty()) {
            List<InvoicesV1> invoices = invoicesV1Repository.findAllById(listUnpaidInvoices);
            listInvoices.addAll(invoices);
        }

        List<InvoicesV1> invoicesHasToBeCancelled = listInvoices.stream().map(i -> {
            i.setCancelled(true);
            i.setCancelledDate(leavingDate);
            return i;
        }).toList();

        List<CancelledInvoice> oldStatus = cancelActiveInvoice(invoicesHasToBeCancelled);
        return createSettlementInvoice(customers, hostelId, totalAmountToBePaid, listInvoices, lisDeductions, amountToBePaidWithoutDeductions, leavingDate, users, checkInDeductions, oldStatus);
    }

    public void modifyCurrentMonthDiscount(String customerId, String hostelId, double discountAmount, BillingDates billDate) {
        List<InvoicesV1> listCurrentMonthInvoice = invoicesV1Repository.findAllCurrentMonthInvoices(customerId, hostelId, billDate.currentBillStartDate());
        InvoicesV1 runningInvoice = invoicesV1Repository.findCurrentRunningInvoice(customerId, billDate.currentBillStartDate());
        InvoiceDiscountDto invoiceDiscountDto = invoiceDiscountService.modifyInvoiceDiscount(hostelId, runningInvoice.getInvoiceId(), discountAmount);
        if (invoiceDiscountDto != null) {
            runningInvoice.setTotalAmount(runningInvoice.getTotalAmount() + invoiceDiscountDto.invoiceDifference());
            invoicesV1Repository.save(runningInvoice);
        }
    }

    public List<String> findUnpaidCurrentMonthInvoicesIds(String hostelId, String customerId, BillingDates billDate) {
        List<InvoicesV1> listCurrentMonthInvoice = invoicesV1Repository.findAllCurrentMonthInvoices(customerId, hostelId, billDate.currentBillStartDate());
        if (listCurrentMonthInvoice != null) {
            List<String> invoicesIds = listCurrentMonthInvoice.stream().filter(i -> i.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PENDING.name()) || i.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PARTIAL_PAYMENT.name())).map(InvoicesV1::getInvoiceId).toList();
            if (invoicesIds != null) {
                return invoicesIds;
            }

            return new ArrayList<>();
        }

        return new ArrayList<>();
    }

    public ResponseEntity<?> redeeemAdvanceAmount(String hostelId, String invoiceId, com.smartstay.smartstay.payloads.invoice.InvoiceRedemption invoiceRedemption) {
        if (!authentication.isAuthenticated()) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        Users users = usersService.findUserByUserId(authentication.getName());
        if (users == null) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        if (!rolesService.checkPermission(users.getRoleId(), Utils.MODULE_ID_INVOICE, Utils.PERMISSION_UPDATE)) {
            return new ResponseEntity<>(Utils.ACCESS_RESTRICTED, HttpStatus.FORBIDDEN);
        }

        InvoicesV1 invoicesV1 = invoicesV1Repository.findById(invoiceId).orElse(null);
        if (invoicesV1 == null) {
            return new ResponseEntity<>(Utils.INVALID_INVOICE_ID, HttpStatus.BAD_REQUEST);
        }
        if (!invoicesV1.getHostelId().equalsIgnoreCase(hostelId)) {
            return new ResponseEntity<>(Utils.INVALID_REQUEST, HttpStatus.BAD_REQUEST);
        }

        if (!userHostelService.checkHostelAccess(users.getUserId(), hostelId)) {
            return new ResponseEntity<>(Utils.RESTRICTED_HOSTEL_ACCESS, HttpStatus.FORBIDDEN);
        }

        if (!subscriptionService.validateSubscription(hostelId)) {
            return new ResponseEntity<>(Utils.SUBSCRIPTION_EXPIRED, HttpStatus.FORBIDDEN);
        }
        if (invoicesV1.isCancelled()) {
            return new ResponseEntity<>(Utils.CANNOT_REDEEM_FROM_CANCELLED_INVOICES, HttpStatus.BAD_REQUEST);
        }
        if (invoicesV1.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PENDING.name())) {
            return new ResponseEntity<>(Utils.CANNOT_REDEEM_FROM_UNPAID_INVOICES, HttpStatus.BAD_REQUEST);
        }
        if (invoicesV1.getInvoiceType().equalsIgnoreCase(InvoiceType.RENT.name())) {
            return new ResponseEntity<>(Utils.CANNOT_REDEEM_RENTAL_INVOICE, HttpStatus.BAD_REQUEST);
        }
        if (invoicesV1.getInvoiceType().equalsIgnoreCase(InvoiceType.REASSIGN_RENT.name())) {
            return new ResponseEntity<>(Utils.CANNOT_REDEEM_RENTAL_INVOICE, HttpStatus.BAD_REQUEST);
        }
        if (invoicesV1.getInvoiceType().equalsIgnoreCase(InvoiceType.SETTLEMENT.name())) {
            return new ResponseEntity<>(Utils.CANNOT_REDEEM_SETTLEMENT_INVOICE, HttpStatus.BAD_REQUEST);
        }
        if (invoiceRedemption == null) {
            return new ResponseEntity<>(Utils.PAYLOADS_REQUIRED, HttpStatus.BAD_REQUEST);
        }
        double redemptionAmount1 = 0.0;


        List<RedemptionItems> listRedemptions;
        if (invoiceRedemption.listItems() != null) {
            listRedemptions = invoiceRedemption.listItems().stream().filter(i -> i.invoiceId() != null && i.amount() != null).toList();

            redemptionAmount1 = invoiceRedemption.listItems().stream().mapToDouble(i -> {
                if (i.amount() != null) {
                    return i.amount();
                }
                return 0.0;
            }).sum();
            if (redemptionAmount1 > invoicesV1.getBalanceAmount()) {
                return new ResponseEntity<>(Utils.REDEMPTION_AMOUNT_CANNOT_EXCEED_PAYABLE_AMOUNT, HttpStatus.BAD_REQUEST);
            }

        } else {
            listRedemptions = new ArrayList<>();
        }
        if (listRedemptions == null || listRedemptions.isEmpty()) {
            return new ResponseEntity<>(Utils.TARGET_INVOICE_ID_REQUIRED, HttpStatus.BAD_REQUEST);
        }

        List<String> targetInvoiceIds = listRedemptions.stream().map(RedemptionItems::invoiceId).toList();

        List<InvoicesV1> listInvoices = invoicesV1Repository.findAllById(targetInvoiceIds);

        if (listInvoices == null || listInvoices.isEmpty()) {
            return new ResponseEntity<>(Utils.INVALID_TARGET_INVOICE_ID, HttpStatus.BAD_REQUEST);
        }
        List<String> paidInvoices = listInvoices.stream().filter(i -> i.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PAID.name())).map(InvoicesV1::getInvoiceId).toList();

        List<String> cancelledInvoices = listInvoices.stream().filter(InvoicesV1::isCancelled).map(InvoicesV1::getInvoiceId).toList();
        List<String> advanceInvoice = listInvoices.stream().filter(i -> i.getInvoiceType().equalsIgnoreCase(InvoiceType.ADVANCE.name()) || i.getInvoiceType().equalsIgnoreCase(InvoiceType.BOOKING.name())).map(InvoicesV1::getInvoiceId).toList();

        if (paidInvoices != null && !paidInvoices.isEmpty()) {
            return new ResponseEntity<>(Utils.CANNOT_APPLY_FOR_PAID_INVOICES, HttpStatus.BAD_REQUEST);
        }

        if (cancelledInvoices != null && !cancelledInvoices.isEmpty()) {
            return new ResponseEntity<>(Utils.TARGET_INVOICE_CANNOT_BE_CANCELLED, HttpStatus.BAD_REQUEST);
        }

        if (invoicesV1.getInvoiceType().equalsIgnoreCase(InvoiceType.ADVANCE.name())) {
            if (advanceInvoice != null && !advanceInvoice.isEmpty()) {
                return new ResponseEntity<>(Utils.INVALID_TARGET_INVOICE_ID, HttpStatus.BAD_REQUEST);
            }
        }

        Date redeemedAt = new Date();
        if (invoiceRedemption.date() != null && !invoiceRedemption.date().trim().equalsIgnoreCase("")) {
            redeemedAt = Utils.stringToDate(invoiceRedemption.date().replaceAll("/", "-"), Utils.USER_INPUT_DATE_FORMAT);
        }
        double redemptionAmount = listRedemptions.stream().mapToDouble(RedemptionItems::amount).sum();
        AtomicBoolean isAmountExceeded = new AtomicBoolean(false);

        HashMap<String, Double> appliedInvoices = new HashMap<>();

        listInvoices.forEach(item -> {
            RedemptionItems redemptionItems = listRedemptions.stream().filter(i -> i.invoiceId().equalsIgnoreCase(item.getInvoiceId())).findFirst().orElse(null);
            if (redemptionItems != null) {
                if (redemptionItems.amount() > (item.getTotalAmount() - item.getPaidAmount())) {
                    isAmountExceeded.set(true);
                }
                if (invoicesV1.getInvoiceType().equalsIgnoreCase(InvoiceType.EB_HOLDING.name()) || invoicesV1.getInvoiceType().equalsIgnoreCase(InvoiceType.AMOUNT_HOLDING.name())) {
                    appliedInvoices.put(redemptionItems.invoiceId(), redemptionItems.amount());
                }
            }
        });

        if (isAmountExceeded.get()) {
            return new ResponseEntity<>(Utils.REDEMPTION_AMOUNT_CANNOT_EXCEED_PAYABLE_AMOUNT, HttpStatus.BAD_REQUEST);
        }


        List<com.smartstay.smartstay.dao.InvoiceRedemption> ir = invoiceRedemptionService.redeemInvoice(hostelId, invoicesV1.getInvoiceId(), listRedemptions, redeemedAt, invoiceRedemption.reason());
        if (ir != null) {
            invoicesV1.setBalanceAmount(invoicesV1.getBalanceAmount() - redemptionAmount);
            invoicesV1Repository.save(invoicesV1);

            List<InvoicesV1> listNewInvoices = listInvoices.stream().map(i -> {
                if (i.getPaidAmount() != null) {
                    com.smartstay.smartstay.dao.InvoiceRedemption invoiceRedemption1 = ir.stream().filter(i2 -> i.getInvoiceId().equalsIgnoreCase(i2.getTargetInvoiceId())).findFirst().orElse(null);
                    if (invoiceRedemption1 != null) {
                        i.setPaidAmount(i.getPaidAmount() + invoiceRedemption1.getRedemptionAmount());
                    }
                } else {
                    com.smartstay.smartstay.dao.InvoiceRedemption invoiceRedemption1 = ir.stream().filter(i2 -> i.getInvoiceId().equalsIgnoreCase(i2.getTargetInvoiceId())).findFirst().orElse(null);
                    if (invoiceRedemption1 != null) {
                        i.setPaidAmount(invoiceRedemption1.getRedemptionAmount());
                    }
                }


                if (i.getPaidAmount().equals(i.getTotalAmount())) {
                    i.setPaymentStatus(PaymentStatus.PAID.name());
                } else {
                    i.setPaymentStatus(PaymentStatus.PARTIAL_PAYMENT.name());
                }

                if (i.getInvoiceType().equalsIgnoreCase(InvoiceType.ADVANCE.name()) ||
                        i.getInvoiceType().equalsIgnoreCase(InvoiceType.ADDITIONAL_ADVANCE.name())) {
                    double deductions = customersService.getDeductionAmount(i.getCustomerId());

                    if (i.getBalanceAmount() != null) {
                        com.smartstay.smartstay.dao.InvoiceRedemption invoiceRedemption1 = ir.stream().filter(i2 -> i.getInvoiceId().equalsIgnoreCase(i2.getTargetInvoiceId())).findFirst().orElse(null);
                        if (invoiceRedemption1 != null) {
                            double amountAfterDeduction = i.getPaidAmount() - deductions;
                            if (i.getDeductions() != null) {
                                if (amountAfterDeduction > 0) {
                                    double unpaidDeductionAmount = i.getDeductions().stream().filter(i2 -> i.getPaidAmount() == null || i2.getPaidAmount() < i2.getAmount()).mapToDouble(i2 -> i2.getAmount() - i2.getPaidAmount()).sum();
                                    if (unpaidDeductionAmount > 0) {
                                        final double[] tempAmount = {unpaidDeductionAmount};
                                        List<Deductions> newDeductions = i.getDeductions().stream().map(i2 -> {
                                            if (tempAmount[0] > 0) {
                                                double balance = i2.getAmount() - i2.getPaidAmount();
                                                if (i2.getPaidAmount() < i2.getAmount()) {
                                                    if (tempAmount[0] >= balance) {
                                                        i2.setPaidAmount(i2.getAmount());
                                                        tempAmount[0] = tempAmount[0] - balance;
                                                    } else if (balance > tempAmount[0]) {
                                                        i2.setPaidAmount(i2.getPaidAmount() + tempAmount[0]);
                                                        tempAmount[0] = 0;
                                                    }
                                                }

                                            }
                                            return i2;
                                        }).toList();

                                        i.setDeductions(newDeductions);

                                        i.setBalanceAmount(amountAfterDeduction);
                                    }
                                    else {
                                        double redeemedAmount = invoiceRedemptionService.getRedeemedAmountFromINvoiceId(hostelId, i.getInvoiceId());
                                        if (i.getBalanceAmount() != null) {
                                            i.setBalanceAmount(amountAfterDeduction - redeemedAmount);
                                        } else {
                                            i.setBalanceAmount(amountAfterDeduction - redeemedAmount);
                                        }
                                    }

                                }
                                else {
                                    final double[] tempAmount = {invoiceRedemption1.getRedemptionAmount()};
                                    List<Deductions> newDeductions = i.getDeductions().stream().map(i2 -> {
                                        if (tempAmount[0] > 0) {
                                            double balance = i2.getAmount() - i2.getPaidAmount();
                                            if (i2.getPaidAmount() < i2.getAmount()) {
                                                if (tempAmount[0] >= balance) {
                                                    i2.setPaidAmount(i2.getAmount());
                                                    tempAmount[0] = tempAmount[0] - balance;
                                                } else if (balance > tempAmount[0]) {
                                                    i2.setPaidAmount(i2.getPaidAmount() + tempAmount[0]);
                                                    tempAmount[0] = 0;
                                                }
                                            }

                                        }
                                        return i2;
                                    }).toList();

                                    i.setDeductions(newDeductions);
                                }
                            }
                            else {
                                i.setBalanceAmount(invoiceRedemption1.getRedemptionAmount());
                            }

                        }
                    } else {
                        com.smartstay.smartstay.dao.InvoiceRedemption invoiceRedemption1 = ir.stream().filter(i2 -> i.getInvoiceId().equalsIgnoreCase(i2.getTargetInvoiceId())).findFirst().orElse(null);
                        if (invoiceRedemption1 != null) {
                            i.setBalanceAmount(invoiceRedemption1.getRedemptionAmount());
                        }
                    }

                }
                return i;
            }).toList();

            if (!appliedInvoices.isEmpty()) {
                tenantBankTransactionService.addRetainerTransactionForRedemption(hostelId, invoicesV1.getCustomerId(), appliedInvoices, redeemedAt);
            }


            invoicesV1Repository.saveAll(listNewInvoices);

            usersService.addUserLog(hostelId, invoicesV1.getInvoiceId(), ActivitySource.INVOICE, ActivitySourceType.REDEEMED, users);

            return new ResponseEntity<>(HttpStatus.CREATED);
        }

        return new ResponseEntity<>(Utils.TRY_AGAIN, HttpStatus.BAD_REQUEST);
    }

    public ResponseEntity<?> initializeRedemption(String hostelId, String advanceInvoiceId) {
        if (!authentication.isAuthenticated()) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        Users users = usersService.findUserByUserId(authentication.getName());
        if (users == null) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        if (!rolesService.checkPermission(users.getRoleId(), Utils.MODULE_ID_INVOICE, Utils.PERMISSION_READ)) {
            return new ResponseEntity<>(Utils.ACCESS_RESTRICTED, HttpStatus.FORBIDDEN);
        }

        InvoicesV1 advanceInvoices = invoicesV1Repository.findById(advanceInvoiceId).orElse(null);
        if (advanceInvoices == null) {
            return new ResponseEntity<>(Utils.INVALID_INVOICE_ID, HttpStatus.BAD_REQUEST);
        }
        if (!advanceInvoices.getHostelId().equalsIgnoreCase(hostelId)) {
            return new ResponseEntity<>(Utils.INVALID_REQUEST, HttpStatus.BAD_REQUEST);
        }

        if (!userHostelService.checkHostelAccess(users.getUserId(), hostelId)) {
            return new ResponseEntity<>(Utils.RESTRICTED_HOSTEL_ACCESS, HttpStatus.FORBIDDEN);
        }

        String customerId = advanceInvoices.getCustomerId();

        List<String> invoiceTypes = new ArrayList<>();
        invoiceTypes.add(InvoiceType.AMOUNT_HOLDING.name());
        invoiceTypes.add(InvoiceType.EB_HOLDING.name());
        invoiceTypes.add(InvoiceType.BOOKING.name());
        invoiceTypes.add(InvoiceType.ADVANCE.name());
        invoiceTypes.add(InvoiceType.ADDITIONAL_ADVANCE.name());
        List<InvoicesV1> listRetainerInvoices = invoicesV1Repository.findRetainerInvoicesByCustomerId(hostelId, customerId, invoiceTypes);
        RetainerSummary retainerSummary = null;
        if (listRetainerInvoices != null) {
            double totalRetainerAmount = listRetainerInvoices
                    .stream()
                    .mapToDouble(i -> {
                        if (i.getTotalAmount() != null) {
                            return i.getTotalAmount();
                        }
                        return 0.0;
                    })
                    .sum();
            double totalEbAmount = listRetainerInvoices
                    .stream()
                    .filter(i -> i.getInvoiceType().equalsIgnoreCase(InvoiceType.EB_HOLDING.name()))
                    .mapToDouble(i -> {
                        if (i.getBalanceAmount() != null) {
                            return i.getBalanceAmount();
                        }
                        return 0.0;
                    })
                    .sum();
            double totalAdvanceAmount = listRetainerInvoices
                    .stream()
                    .filter(i -> i.getInvoiceType().equalsIgnoreCase(InvoiceType.ADVANCE.name()))
                    .mapToDouble(i -> {
                        if (i.getBalanceAmount() != null) {
                            return i.getBalanceAmount();
                        }
                        return 0.0;
                    })
                    .sum();
            double totalBookingAmount = listRetainerInvoices
                    .stream()
                    .filter(i -> i.getInvoiceType().equalsIgnoreCase(InvoiceType.BOOKING.name()))
                    .mapToDouble(i -> {
                        if (i.getBalanceAmount() != null) {
                            return i.getBalanceAmount();
                        }
                        return 0.0;
                    })
                    .sum();
            double totalRentAmount = listRetainerInvoices
                    .stream()
                    .filter(i -> i.getInvoiceType().equalsIgnoreCase(InvoiceType.AMOUNT_HOLDING.name()))
                    .mapToDouble(i -> {
                        if (i.getBalanceAmount() != null) {
                            return i.getBalanceAmount();
                        }
                        return 0.0;
                    })
                    .sum();

            retainerSummary = new RetainerSummary(totalRetainerAmount,
                    totalBookingAmount,
                    totalAdvanceAmount,
                    totalEbAmount,
                    totalRentAmount,
                    0.0);
        }
        List<InvoicesV1> listPendingInvoices = invoicesV1Repository.findPendingByHostelIdAndCustomerId(hostelId, customerId);
        List<InvoicesV1> invoiceItemsToShow = listPendingInvoices;
        List<TransactionV1> listTransactions;
        List<BankingV2> listBanks;
        if (listPendingInvoices != null) {
            List<String> invoiceIds = listPendingInvoices.stream().map(InvoicesV1::getInvoiceId).toList();

            listTransactions = transactionService.findLatestTransactionsByInvoiceIds(hostelId, invoiceIds);
            if (listTransactions != null) {
                Set<String> bankIds = listTransactions.stream().map(TransactionV1::getBankId).collect(Collectors.toSet());
                if (bankIds != null) {
                    listBanks = bankingService.findAllBanksById(bankIds);
                } else {
                    listBanks = new ArrayList<>();
                }
            } else {
                listBanks = new ArrayList<>();
            }
        } else {
            listBanks = new ArrayList<>();
            listTransactions = new ArrayList<>();
        }
        if (advanceInvoices.getInvoiceType().equalsIgnoreCase(InvoiceType.ADVANCE.name())) {
            invoiceItemsToShow = listPendingInvoices
                    .stream()
                    .filter(i -> !i.getInvoiceType().equalsIgnoreCase(InvoiceType.ADVANCE.name())
                            && !i.getInvoiceType().equalsIgnoreCase(InvoiceType.ADDITIONAL_ADVANCE.name()))
                    .toList();
        }

        String bedName = null;
        String floorName = null;
        String roomName = null;
        boolean status = true;
        String redemptionStatus = null;
        String message = "Can be redeemed";

        if (advanceInvoices.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PENDING.name())) {
            status = false;
            message = "Cannot redeem this invoice";
        } else if (advanceInvoices.getBalanceAmount() <= 0) {
            status = false;
            message = "Insufficient balance amount to redeem";
        } else if (invoiceItemsToShow.isEmpty()) {
            status = false;
            message = "No invoices available for redemption";
        }

        if (advanceInvoices.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PAID.name()) || advanceInvoices.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PARTIAL_PAYMENT.name())) {
            if (advanceInvoices.getPaidAmount() != null) {
                if (advanceInvoices.getBalanceAmount() != null) {
                    double deduction = 0.0;
                    if (advanceInvoices.getDeductionAmount() != null) {
                        deduction = advanceInvoices.getDeductionAmount();
                    }
                    double totalAmount = advanceInvoices.getPaidAmount() - deduction;
                    if (advanceInvoices.getBalanceAmount() == totalAmount) {
                        redemptionStatus = "Available";
                    }
                    else if (advanceInvoices.getBalanceAmount() > 0 && advanceInvoices.getBalanceAmount() < totalAmount) {
                        redemptionStatus = "Partially redeemed";
                    }
                    else {
                        redemptionStatus = "Redeemed";
                    }
                }
            }
        }
        AdvanceInfo advanceInfo = new AdvanceInfo(advanceInvoices.getTotalAmount(), advanceInvoices.getBalanceAmount(), Utils.dateToString(advanceInvoices.getInvoiceStartDate()), advanceInvoices.getInvoiceType(), advanceInvoices.getInvoiceId(), advanceInvoices.getInvoiceNumber(), status, message, advanceInvoices.getPaymentStatus(), redemptionStatus);

        BookingsV1 bookingsV1 = bookingsService.getBookingsByCustomerId(advanceInvoices.getCustomerId());
        BedDetails bedDetails = null;
        if (bookingsV1 != null) {
            bedDetails = bedService.getBedDetails(bookingsV1.getBedId());
        }
        if (bedDetails != null) {
            bedName = bedDetails.getBedName();
            floorName = bedDetails.getFloorName();
            roomName = bedDetails.getRoomName();
        }
        Customers customers = customersService.getCustomerInformation(advanceInvoices.getCustomerId());
        com.smartstay.smartstay.responses.bookings.CustomerInfo customerInfo = null;
        if (customers != null) {
            customerInfo = new com.smartstay.smartstay.responses.bookings.CustomerInfo(customers.getCustomerId(), NameUtils.getFullName(customers.getFirstName(), customers.getLastName()), CustomerUtils.getProfilePic(customers), NameUtils.getInitials(customers.getFirstName(), customers.getLastName()), customers.getFirstName(), customers.getLastName(), floorName, bedName, roomName);
        }

        List<InitializeInvoiceItems> listInvoiceItems = invoiceItemsToShow.stream().map(i -> new InitializeRedemptionMapper(listTransactions, listBanks).apply(i)).toList();

        InitializeRedemption initializeRedemption = new InitializeRedemption(advanceInfo, retainerSummary, customerInfo, listInvoiceItems);

        return new ResponseEntity<>(initializeRedemption, HttpStatus.OK);
    }

    public ResponseEntity<?> getAvailableInvoicesToApply(String hostelId, String invoiceId, String type) {
        if (!authentication.isAuthenticated()) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        Users users = usersService.findUserByUserId(authentication.getName());
        if (users == null) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        if (!rolesService.checkPermission(users.getRoleId(), Utils.MODULE_ID_INVOICE, Utils.PERMISSION_READ)) {
            return new ResponseEntity<>(Utils.ACCESS_RESTRICTED, HttpStatus.FORBIDDEN);
        }

        List<String> invoiceTypes = new ArrayList<>();


        InvoicesV1 invoicesV1 = invoicesV1Repository.findById(invoiceId).orElse(null);
        if (invoicesV1 == null) {
            return new ResponseEntity<>(Utils.INVALID_INVOICE_ID, HttpStatus.BAD_REQUEST);
        }
        if (!invoicesV1.getHostelId().equalsIgnoreCase(hostelId)) {
            return new ResponseEntity<>(Utils.INVALID_REQUEST, HttpStatus.BAD_REQUEST);
        }
        if (!userHostelService.checkHostelAccess(users.getUserId(), hostelId)) {
            return new ResponseEntity<>(Utils.RESTRICTED_HOSTEL_ACCESS, HttpStatus.FORBIDDEN);
        }

        if (invoicesV1.getInvoiceType().equalsIgnoreCase(InvoiceType.RENT.name()) || invoicesV1.getInvoiceType().equalsIgnoreCase(InvoiceType.REASSIGN_RENT.name())) {
            invoiceTypes.add(InvoiceType.BOOKING.name());
        }

        double pendingAmount = 0.0;
        if (invoicesV1.getPaidAmount() != null) {
            pendingAmount = Math.round((invoicesV1.getTotalAmount() - invoicesV1.getPaidAmount()) * 100.0) / 100.0;
        }

        SelectedInvoiceInfo selectedInvoiceInfo = new SelectedInvoiceInfo(invoicesV1.getInvoiceId(), invoicesV1.getInvoiceNumber(), invoicesV1.getPaidAmount(), pendingAmount, invoicesV1.getTotalAmount(), invoicesV1.getPaymentStatus(), invoicesV1.getInvoiceType(), Utils.dateToString(invoicesV1.getInvoiceStartDate()), Utils.dateToString(invoicesV1.getInvoiceDueDate()));
        com.smartstay.smartstay.responses.InvoiceRedemption.CustomerInfo customerInfo = null;
        Customers customers = customersService.getCustomerInformation(invoicesV1.getCustomerId());
        //for bed details
        if (customers != null) {
            BookingsV1 bookingsV1 = bookingsService.getBookingsByCustomerId(customers.getCustomerId());
            if (bookingsV1 != null) {
                BedDetails bedDetails = bedService.getBedDetails(bookingsV1.getBedId());
                if (bedDetails != null) {
                    customerInfo = new com.smartstay.smartstay.responses.InvoiceRedemption.CustomerInfo(customers.getFirstName(), customers.getLastName(), NameUtils.getFullName(customers.getFirstName(), customers.getLastName()), NameUtils.getInitials(customers.getFirstName(), customers.getLastName()), CustomerUtils.getProfilePic(customers), bedDetails.getBedName(), bedDetails.getRoomName(), bedDetails.getFloorName());
                }
            }
        }
        com.smartstay.smartstay.responses.InvoiceRedemption.InvoiceInfo invoiceInfoList = null;
        List<com.smartstay.smartstay.responses.InvoiceRedemption.InvoiceInfo> invoiceInfoListArray = null;
        if (type != null && type.trim().equalsIgnoreCase("Credit")) {
            InvoicesV1 bookingInvoice = invoicesV1Repository.findBookingInvoice(hostelId, invoicesV1.getCustomerId());
            if (bookingInvoice != null) {
                String redemptionStatus = null;
                if (bookingInvoice.getTotalAmount() != null) {
                    if (bookingInvoice.getBalanceAmount() != null) {
                        double totalAmount = bookingInvoice.getTotalAmount();
                        if (totalAmount == bookingInvoice.getBalanceAmount()) {
                            redemptionStatus = "Available";
                        }
                        else if (bookingInvoice.getBalanceAmount() < totalAmount && bookingInvoice.getBalanceAmount() > 0) {
                            redemptionStatus = "Partially Redeemed";
                        }
                        else {
                            redemptionStatus = "Redemmed";
                        }
                    }
                }
                invoiceInfoList = new com.smartstay.smartstay.responses.InvoiceRedemption.InvoiceInfo(bookingInvoice.getInvoiceId(), bookingInvoice.getInvoiceNumber(), bookingInvoice.getInvoiceType(), bookingInvoice.getTotalAmount(), bookingInvoice.getPaidAmount(), bookingInvoice.getBalanceAmount() != null ? Math.round(bookingInvoice.getBalanceAmount() * 100.0) / 100.0 : null, Utils.dateToString(bookingInvoice.getInvoiceStartDate()), Utils.dateToString(bookingInvoice.getInvoiceDueDate()), redemptionStatus);

                AvailableInvoices availableInvoices = new AvailableInvoices(customerInfo, invoiceInfoList, null, selectedInvoiceInfo);

                return new ResponseEntity<>(availableInvoices, HttpStatus.OK);

            }
        } else {
            List<InvoicesV1> advanceInvoice = invoicesV1Repository.findAllAdvanceInvoices(invoicesV1.getCustomerId());
            InvoicesV1 existingAdvance = null;
            if (advanceInvoice != null) {
                invoiceInfoListArray = advanceInvoice
                        .stream()
                        .filter(i -> i.getInvoiceId().equalsIgnoreCase(invoiceId))
                        .map(i -> {
                            String redemptionStatus = null;
                            if (i.getTotalAmount() != null) {
                                if (i.getBalanceAmount() != null) {
                                    double totalAmount = i.getTotalAmount();
                                    if (totalAmount == i.getBalanceAmount()) {
                                        redemptionStatus = "Available";
                                    }
                                    else if (i.getBalanceAmount() < totalAmount && i.getBalanceAmount() > 0) {
                                        redemptionStatus = "Partially Redeemed";
                                    }
                                    else {
                                        redemptionStatus = "Redemmed";
                                    }
                                }
                            }
                            return new com.smartstay.smartstay.responses.InvoiceRedemption.InvoiceInfo(i.getInvoiceId(), i.getInvoiceNumber(), i.getInvoiceType(), i.getTotalAmount(), i.getPaidAmount(), i.getBalanceAmount() != null ? Utils.roundOfDouble(i.getBalanceAmount()) : null, Utils.dateToString(i.getInvoiceStartDate()), Utils.dateToString(i.getInvoiceDueDate()), redemptionStatus);
                        })
                        .toList();
                existingAdvance = advanceInvoice
                        .stream()
                        .filter(i -> i.getInvoiceType().equalsIgnoreCase(InvoiceType.ADVANCE.name()))
                        .findFirst()
                        .orElse(null);

                if (existingAdvance != null &&  !existingAdvance.getInvoiceId().equalsIgnoreCase(invoiceId)) {
                    String redemptionStatus = null;
                    if (existingAdvance.getTotalAmount() != null) {
                        if (existingAdvance.getBalanceAmount() != null) {
                            double totalAmount = existingAdvance.getTotalAmount();
                            if (totalAmount == existingAdvance.getBalanceAmount()) {
                                redemptionStatus = "Available";
                            }
                            else if (existingAdvance.getBalanceAmount() < totalAmount && existingAdvance.getBalanceAmount() > 0) {
                                redemptionStatus = "Partially Redeemed";
                            }
                            else {
                                redemptionStatus = "Redemmed";
                            }
                        }
                    }
                    invoiceInfoList = new com.smartstay.smartstay.responses.InvoiceRedemption.InvoiceInfo(existingAdvance.getInvoiceId(), existingAdvance.getInvoiceNumber(), existingAdvance.getInvoiceType(), existingAdvance.getTotalAmount(), existingAdvance.getPaidAmount(), existingAdvance.getBalanceAmount() != null ? Utils.roundOfDouble(existingAdvance.getBalanceAmount()): null, Utils.dateToString(existingAdvance.getInvoiceStartDate()), Utils.dateToString(existingAdvance.getInvoiceDueDate()), redemptionStatus);
                }

                AvailableInvoices availableInvoices = new AvailableInvoices(customerInfo, invoiceInfoList, invoiceInfoListArray, selectedInvoiceInfo);

                return new ResponseEntity<>(availableInvoices, HttpStatus.OK);
            } else {
                InvoicesV1 bookingInvoice = invoicesV1Repository.findBookingInvoice(hostelId, invoicesV1.getCustomerId());
                if (bookingInvoice != null) {
                    String redemptionStatus = null;
                    if (bookingInvoice.getTotalAmount() != null) {
                        if (bookingInvoice.getBalanceAmount() != null) {
                            double totalAmount = bookingInvoice.getTotalAmount();
                            if (totalAmount == bookingInvoice.getBalanceAmount()) {
                                redemptionStatus = "Available";
                            }
                            else if (bookingInvoice.getBalanceAmount() < totalAmount && bookingInvoice.getBalanceAmount() > 0) {
                                redemptionStatus = "Partially Redeemed";
                            }
                            else {
                                redemptionStatus = "Redemmed";
                            }
                        }
                    }
                    invoiceInfoList = new com.smartstay.smartstay.responses.InvoiceRedemption.InvoiceInfo(bookingInvoice.getInvoiceId(), bookingInvoice.getInvoiceNumber(), bookingInvoice.getInvoiceType(), bookingInvoice.getTotalAmount(), bookingInvoice.getPaidAmount(), bookingInvoice.getBalanceAmount() != null ? Math.round(bookingInvoice.getBalanceAmount() * 100.0) / 100.0 : null, Utils.dateToString(bookingInvoice.getInvoiceStartDate()), Utils.dateToString(bookingInvoice.getInvoiceDueDate()), redemptionStatus);

                    AvailableInvoices availableInvoices = new AvailableInvoices(customerInfo, invoiceInfoList, null, selectedInvoiceInfo);

                    return new ResponseEntity<>(availableInvoices, HttpStatus.OK);

                }
            }

        }


        return new ResponseEntity<>(Utils.NO_BOOKING_INFORMATION_FOUND, HttpStatus.BAD_REQUEST);


    }

    public AdvanceItems getRedeemedListFromAdvance(String hostelId, String customerId) {
        InvoicesV1 advanceInvoice = invoicesV1Repository.findAdvanceInvoiceByCustomerId(customerId);
        if (advanceInvoice == null) {
            return new AdvanceItems("Refundable Advance", InvoiceType.ADVANCE.name(), 0.0, 0.0, 0.0, "NA", null);
        }
        if (advanceInvoice.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PENDING.name())) {
            return new AdvanceItems("Refundable Advance", InvoiceType.ADVANCE.name(), 0.0, 0.0, 0.0, advanceInvoice.getInvoiceNumber(), null);
        }

        Double paidAmount = 0.0;
        Double availableAmount = 0.0;
        if (advanceInvoice.getPaidAmount() != null) {
            paidAmount = advanceInvoice.getPaidAmount();
        }
        if (availableAmount != null) {
            availableAmount = advanceInvoice.getBalanceAmount();
        }

        List<RedeemedInfo> listRedeemedInfo = invoiceRedemptionService.findRedeemedItemsFromAdvance(hostelId, advanceInvoice.getInvoiceId());

        return new AdvanceItems("Refundable Advance", advanceInvoice.getInvoiceType(), availableAmount, paidAmount - availableAmount, paidAmount, advanceInvoice.getInvoiceNumber(), listRedeemedInfo);
    }

    public List<AdvanceItems> getRedeemedListFromOtherAdvance(String hostelId, String customerId) {
        List<InvoicesV1> advanceInvoice = invoicesV1Repository.findAdditionalAdvanceInvoiceByCustomerId(customerId);
        if (advanceInvoice == null) {
            return new ArrayList<>();
        }

        List<String> advanceIds = advanceInvoice
                .stream()
                .map(InvoicesV1::getInvoiceId)
                .toList();

        Double paidAmount = advanceInvoice
                .stream()
                .mapToDouble(i -> {
                    if (i.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PAID.name()) || i.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PARTIAL_PAYMENT.name())) {
                        if (i.getPaidAmount() != null) {
                            return i.getPaidAmount();
                        }
                    }
                    return 0.0;
                })
                .sum();
        Double availableAmount = advanceInvoice
                .stream()
                .mapToDouble(i -> {
                    if (i.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PAID.name()) || i.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PARTIAL_PAYMENT.name())) {
                        if (i.getBalanceAmount() != null && i.getBalanceAmount() > 0) {
                            return i.getBalanceAmount();
                        }
                    }
                    return 0.0;
                })
                .sum();;
//        if (advanceInvoice.getPaidAmount() != null) {
//            paidAmount = advanceInvoice.getPaidAmount();
//        }
//        if (availableAmount != null) {
//            availableAmount = advanceInvoice.getBalanceAmount();
//        }

        List<RedeemedInfo> listRedeemedInfo = invoiceRedemptionService.findRedeemedItemsFromAdvance(hostelId, advanceIds);
        List<AdvanceItems> listAdvanceItems = advanceInvoice
                .stream()
                .map(i -> {
                    List<RedeemedInfo> redeemedInfos = listRedeemedInfo
                            .stream()
                            .filter(i2 -> i2.invoiceId().equalsIgnoreCase(i.getInvoiceId()))
                            .toList();
                    return new AdvanceItems("Refundable Advance", i.getInvoiceType(), availableAmount, paidAmount - availableAmount, paidAmount, i.getInvoiceNumber(), redeemedInfos);
                })
                .toList();

        return listAdvanceItems;
    }

    public AdvanceItems getRedeemedListFromBookings(String hostelId, String customerId) {
        InvoicesV1 advanceInvoice = invoicesV1Repository.findBookingInvoice(hostelId, customerId);
        if (advanceInvoice == null) {
            return new AdvanceItems("Refundable Bookings", null, 0.0, 0.0, 0.0, "NA", null);
        }
        if (advanceInvoice.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PENDING.name())) {
            return new AdvanceItems("Refundable Bookings", advanceInvoice.getInvoiceType(), 0.0, 0.0, 0.0, advanceInvoice.getInvoiceNumber(), null);
        }

        Double paidAmount = 0.0;
        Double availableAmount = 0.0;
        if (advanceInvoice.getPaidAmount() != null) {
            paidAmount = advanceInvoice.getPaidAmount();
        }
        if (availableAmount != null) {
            availableAmount = advanceInvoice.getBalanceAmount();
        }

        List<RedeemedInfo> listRedeemedInfo = invoiceRedemptionService.findRedeemedItemsFromAdvance(hostelId, advanceInvoice.getInvoiceId());

        return new AdvanceItems("Refundable Bookings",advanceInvoice.getInvoiceType(), availableAmount, paidAmount - availableAmount, paidAmount, advanceInvoice.getInvoiceNumber(), listRedeemedInfo);
    }

    public ResponseEntity<?> getAdvanceInvoicesForRedemption(String hostelId, String name, String period, List<String> type, String status, String startDate, String endDate, String floor, String room, Integer minAmount, Integer maxAmount, int page, int size) {
        if (!authentication.isAuthenticated()) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        Users users = usersService.findUserByUserId(authentication.getName());
        if (users == null) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        if (!rolesService.checkPermission(users.getRoleId(), Utils.MODULE_ID_INVOICE, Utils.PERMISSION_READ)) {
            return new ResponseEntity<>(Utils.ACCESS_RESTRICTED, HttpStatus.FORBIDDEN);
        }

        if (!userHostelService.checkHostelAccess(users.getUserId(), hostelId)) {
            return new ResponseEntity<>(Utils.RESTRICTED_HOSTEL_ACCESS, HttpStatus.FORBIDDEN);
        }


        return getBookingResponse(hostelId, name, period, type, status, startDate, endDate, floor, room, minAmount, maxAmount, page, size);
    }


    private ResponseEntity<?> getBookingResponse(String hostelId, String name, String period, List<String> type, String status, String startDate, String endDate, String floor, String room, Integer minAmount, Integer maxAmount, int page, int size) {
        List<BookingsV1> listAllCheckedInCustomers = new ArrayList<>();
        List<Floors> listFloor = floorsService.findByHostelId(hostelId);
        List<Rooms> roomsList = roomsService.findByHostelId(hostelId);
        List<Beds> listBeds = bedService.findByHostelId(hostelId);
        List<BedDetails> listBedDetails;
        if (!listBeds.isEmpty()) {
            List<Integer> bedIds = listBeds.stream().map(Beds::getBedId).toList();
            listBedDetails = bedService.getBedDetails(bedIds);
        } else {
            listBedDetails = new ArrayList<>();
        }

        Integer minBalance = null;
        Integer maxBalance = null;

        if (minAmount != null && minAmount > 0) {
            minBalance = minAmount;
        }
        if (maxAmount != null && maxAmount > 0) {
            maxBalance = maxAmount;
        }

        Date dStartDate = null;
        Date dEndDate = null;

        if (period != null && !period.isEmpty()) {
            if (period.equalsIgnoreCase("TODAY")) {
                dStartDate = new Date();
                dEndDate = new Date();
            }
            else if (period.equalsIgnoreCase("THIS_WEEK")) {
                dStartDate = Utils.getStartOfCurrentWeek();
                dEndDate = new Date();
            }
            else if (period.equalsIgnoreCase("THIS_MONTH")) {
                BillingDates billingDates = hostelService.getCurrentBillStartAndEndDates(hostelId);
                if (billingDates != null) {
                    dStartDate = billingDates.currentBillStartDate();
                    dEndDate = billingDates.currentBillEndDate();
                }
            }
        }

        if (startDate != null && !startDate.isEmpty()) {
            dStartDate = Utils.stringToDate(startDate.replaceAll("/", "-"), Utils.USER_INPUT_DATE_FORMAT);
        }
        if (endDate != null && !endDate.isEmpty()) {
            dEndDate = Utils.stringToDate(endDate.replaceAll("/", "-"), Utils.USER_INPUT_DATE_FORMAT);
        }


        List<BookingsFilterOptions.FilterItems> floorsFilterItem = new ArrayList<>();
        List<BookingsFilterOptions.RoomsItem> roomsFilterItem = new ArrayList<>();
        if (!listFloor.isEmpty()) {
            floorsFilterItem = listFloor.stream().map(i -> new BookingsFilterOptions.FilterItems(i.getFloorName(), String.valueOf(i.getFloorId()))).toList();
        }

        if (!roomsList.isEmpty()) {
            roomsFilterItem = roomsList.stream().map(i -> new BookingsFilterOptions.RoomsItem(i.getRoomName(), String.valueOf(i.getRoomId()), String.valueOf(i.getFloorId()))).toList();
        }

        List<BookingsFilterOptions.FilterItems> invoiceTypesFilterOptions = new ArrayList<>();
        invoiceTypesFilterOptions.add(new BookingsFilterOptions.FilterItems("Rent", InvoiceType.AMOUNT_HOLDING.name()));
        invoiceTypesFilterOptions.add(new BookingsFilterOptions.FilterItems("EB", InvoiceType.EB_HOLDING.name()));
        invoiceTypesFilterOptions.add(new BookingsFilterOptions.FilterItems("Booking", InvoiceType.BOOKING.name()));
        invoiceTypesFilterOptions.add(new BookingsFilterOptions.FilterItems("Advance", InvoiceType.ADVANCE.name()));
        invoiceTypesFilterOptions.add(new BookingsFilterOptions.FilterItems("Additional Advance", InvoiceType.ADDITIONAL_ADVANCE.name()));

        List<BookingsFilterOptions.FilterItems> invoiceStatusFilterOptions = new ArrayList<>();
        invoiceStatusFilterOptions.add(new BookingsFilterOptions.FilterItems("Available", "AVAILABLE"));
        invoiceStatusFilterOptions.add(new BookingsFilterOptions.FilterItems("Partially Adjusted", "PARTIALLY_REDEEMED"));
        invoiceStatusFilterOptions.add(new BookingsFilterOptions.FilterItems("Fully Adjusted", "FULLY_REDEEMED"));

        List<BookingsFilterOptions.FilterItems> listPeriods = new ArrayList<>();
        listPeriods.add(new BookingsFilterOptions.FilterItems("Today", "TODAY"));
        listPeriods.add(new BookingsFilterOptions.FilterItems("This Week", "THIS_WEEK"));
        listPeriods.add(new BookingsFilterOptions.FilterItems("This Month", "THIS_MONTH"));

        BookingsFilterOptions bookingsFilterOptions = new BookingsFilterOptions(floorsFilterItem, roomsFilterItem, invoiceTypesFilterOptions, invoiceStatusFilterOptions, listPeriods);

        if (room != null && !room.trim().equalsIgnoreCase("")) {
            int roomId = Integer.parseInt(room);
            listAllCheckedInCustomers = bookingsService.getAllCheckedInCustomer(hostelId, roomId);
        } else if (floor != null && !floor.trim().equalsIgnoreCase("")) {
            int floorId = Integer.parseInt(floor);

            listAllCheckedInCustomers = bookingsService.getAllCheckedInCustomersByHostelIdAndFloorId(hostelId, floorId);
        } else {
            listAllCheckedInCustomers = bookingsService.getAllCheckedInCustomer(hostelId);
        }


        if (listAllCheckedInCustomers != null && !listAllCheckedInCustomers.isEmpty()) {
            List<String> listCustomerIds = listAllCheckedInCustomers.stream().map(BookingsV1::getCustomerId).toList();

            List<Customers> listCustomers = customersService.getCustomerDetails(listCustomerIds, name);

            List<String> filteredIds = listCustomers.stream().map(Customers::getCustomerId).toList();

            List<String> invoiceTypes = null;
            if (type != null && !type.isEmpty()) {
                invoiceTypes = type
                        .stream()
                        .toList();
            } else {
                invoiceTypes = new ArrayList<>();
                invoiceTypes.add(InvoiceType.BOOKING.name());
                invoiceTypes.add(InvoiceType.ADVANCE.name());
                invoiceTypes.add(InvoiceType.AMOUNT_HOLDING.name());
                invoiceTypes.add(InvoiceType.EB_HOLDING.name());
                invoiceTypes.add(InvoiceType.ADDITIONAL_ADVANCE.name());
            }


            int totalAdvanceInvoice = 0;
            int currentPage = 1;
            int noOfItemsPerPage = 10;
            int totalPages = 1;


            List<InvoicesV1> listInvoices = invoicesV1Repository.findPaidAdvanceInvoicesForRedemption(hostelId, filteredIds, invoiceTypes, status, dStartDate, dEndDate, minBalance, maxBalance);
            List<InvoicesV1> secondaryInvoices = null;
            Double totalRetainerAmount = 0.0;
            Double totalAdvanceAmount = 0.0;
            Double totalBookingAmount = 0.0;
            Double totalRentAmount = 0.0;
            Double totalEbAmount = 0.0;
            Double totalOtherAmount = 0.0;

            totalRetainerAmount = listInvoices
                    .stream()
                    .mapToDouble(i -> {
                        if (i.getBalanceAmount() != null) {
                            return i.getBalanceAmount();
                        }
                        return 0.0;
                    })
                    .sum();

            totalAdvanceAmount = listInvoices
                    .stream()
                    .filter(i -> i.getInvoiceType().equalsIgnoreCase(InvoiceType.ADVANCE.name()))
                    .mapToDouble(i -> {
                        if (i.getBalanceAmount() != null) {
                            return i.getBalanceAmount();
                        }
                        return 0.0;
                    })
                    .sum();
            totalBookingAmount = listInvoices
                    .stream()
                    .filter(i -> i.getInvoiceType().equalsIgnoreCase(InvoiceType.BOOKING.name()))
                    .mapToDouble(i -> {
                        if (i.getBalanceAmount() != null) {
                            return i.getBalanceAmount();
                        }
                        return 0.0;
                    })
                    .sum();

            totalRentAmount = listInvoices
                    .stream()
                    .filter(i -> i.getInvoiceType().equalsIgnoreCase(InvoiceType.AMOUNT_HOLDING.name()))
                    .mapToDouble(i -> {
                        if (i.getBalanceAmount() != null) {
                            return i.getBalanceAmount();
                        }
                        return 0.0;
                    })
                    .sum();
            totalEbAmount = listInvoices
                    .stream()
                    .filter(i -> i.getInvoiceType().equalsIgnoreCase(InvoiceType.EB_HOLDING.name()))
                    .mapToDouble(i -> {
                        if (i.getBalanceAmount() != null) {
                            return i.getBalanceAmount();
                        }
                        return 0.0;
                    })
                    .sum();

            RetainerSummary retainerSummary = new RetainerSummary(Utils.roundOffWithTwoDigit(totalRetainerAmount),
                    Utils.roundOffWithTwoDigit(totalBookingAmount),
                    Utils.roundOffWithTwoDigit(totalAdvanceAmount),
                    Utils.roundOffWithTwoDigit(totalEbAmount),
                    Utils.roundOffWithTwoDigit(totalRentAmount),
                    0.0);

            if (authentication.getSource().equalsIgnoreCase("Web")) {
                Pageable pageableRequest = PageRequest.of(page - 1, size);
                Page<InvoicesV1> pagebleAdvances = invoicesV1Repository.findPaidAdvanceInvoicesForRedemption(hostelId, filteredIds, invoiceTypes, dStartDate, dEndDate, status, minBalance, maxBalance, pageableRequest);
                secondaryInvoices = pagebleAdvances.stream().toList();

                currentPage = pagebleAdvances.getPageable().getPageNumber() + 1;
                totalPages = pagebleAdvances.getTotalPages();
                noOfItemsPerPage = pagebleAdvances.getSize();

                totalAdvanceInvoice = listInvoices.size();

                List<ColumnFilters> listColumns = tableColumnService.getBookingsColumns(hostelId, FilterOptionsModule.MODULE_BOOKINGS.name());
                List<ColumnFilters> activeColumns = listColumns.stream().filter(ColumnFilters::isSelected).sorted(Comparator.comparingInt(ColumnFilters::getOrder)).toList();
                List<String> tableColumns = activeColumns.stream().map(ColumnFilters::getFieldName).toList();


                List<BookingsV1> finalListAllCheckedInCustomers = listAllCheckedInCustomers;
                List<BedDetails> finalListBedDetails = listBedDetails;
                List<List<Object>> listBookingInvoices = secondaryInvoices.stream().map(i -> new BookingsTableMapper(tableColumns, listCustomers, finalListAllCheckedInCustomers, finalListBedDetails).apply(i)).toList();

                BookingsWebResponse bookingsWebResponse = new BookingsWebResponse(totalAdvanceInvoice, currentPage, totalPages, noOfItemsPerPage, retainerSummary, bookingsFilterOptions, tableColumns, listColumns, listBookingInvoices);

                return new ResponseEntity<>(bookingsWebResponse, HttpStatus.OK);
            } else {
                noOfItemsPerPage = size <= 0 ? 10 : size;
                currentPage = page <= 0 ? 1 : page;
                totalPages = (int) Math.ceil((double) listInvoices.size() / noOfItemsPerPage);

                long offset = (long) (currentPage - 1) * noOfItemsPerPage;
                int fromIndex = (int) Math.min(offset, listInvoices.size());
                int toIndex = (int) Math.min(offset + noOfItemsPerPage, listInvoices.size());
                secondaryInvoices = new ArrayList<>(listInvoices.subList(fromIndex, toIndex));

                List<String> customerIds = listInvoices.stream().map(InvoicesV1::getCustomerId).distinct().toList();
                List<BookingsV1> listBookings = bookingsService.getBookings(hostelId, customerIds);
                List<InvoicesV1> listInvoiceList = invoicesV1Repository.findUnpaidInvoicesByCustomerIds(listCustomerIds);
                List<String> invoiceIds = listInvoices
                        .stream()
                        .map(InvoicesV1::getInvoiceId)
                        .toList();
                List<TransactionV1> latestTransactions = transactionService.getLatestTransactions(hostelId, invoiceIds);
                List<BankingV2> listBanks;
                if (latestTransactions != null) {
                    Set<String> bankIds = latestTransactions
                            .stream()
                            .map(TransactionV1::getBankId)
                            .collect(Collectors.toSet());
                    listBanks = bankingService.findAllBanksById(bankIds);
                } else {
                    listBanks = new ArrayList<>();
                }
                List<AdvanceListItems> advanceListItems = secondaryInvoices.stream().map(i -> new AdvanceInvoicesMapper(listBookings, listBedDetails, listCustomers, listInvoiceList, latestTransactions, listBanks).apply(i)).toList();

                AdvanceList advanceList = new AdvanceList(listInvoices.size(),
                        currentPage,
                        totalPages,
                        noOfItemsPerPage,
                        bookingsFilterOptions,
                        retainerSummary,
                        advanceListItems);

                return new ResponseEntity<>(advanceList, HttpStatus.OK);
            }


        }


        return new ResponseEntity<>(Utils.NO_BOOKINGS_FOUND, HttpStatus.OK);
    }


    public double getAdvanceAmountFromBookingInvoice(String hostelId, String invoiceId) {
        return invoiceRedemptionService.getAdvanceAmountFromBookingInvoice(hostelId, invoiceId);
    }

    public double getAdvanceAmountFromBookingInvoice(String hostelId, List<String> invoiceIds) {
        return invoiceRedemptionService.getAdvanceAmountFromBookingInvoice(hostelId, invoiceIds);
    }

    public List<InvoicesV1> findUnpaidInvoices(String customerId) {
        List<InvoicesV1> unpaidInvoices = invoicesV1Repository.findUnpaidInvoices(customerId);
        if (unpaidInvoices == null) {
            return new ArrayList<>();
        }
        return unpaidInvoices;
    }

    public List<String> getInvoiceNumbersBySearchKeyword(String hostelId, String keyword, List<String> invoiceType, List<String> customerIds) {
        List<InvoicesV1> listInvoices = invoicesV1Repository.findByHostelIdAndInvoiceNumberContainingIgnoreCaseAndInvoiceTypeIn(hostelId, keyword, invoiceType, customerIds);
        if (listInvoices == null) {
            return new ArrayList<>();
        }
        return listInvoices.stream().map(InvoicesV1::getInvoiceId).toList();
    }

    public ResponseEntity<?> getBasicList(String hostelId, List<String> cusIds, String startDate, String endDate, List<String> types, List<String> createdBy, List<String> invoiceModes, String searchKey, List<String> paymentStatus) {
        if (!authentication.isAuthenticated()) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        Users users = usersService.findUserByUserId(authentication.getName());
        if (users == null) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        if (!rolesService.checkPermission(users.getRoleId(), Utils.MODULE_ID_INVOICE, Utils.PERMISSION_READ)) {
            return new ResponseEntity<>(Utils.ACCESS_RESTRICTED, HttpStatus.FORBIDDEN);
        }
        if (!userHostelService.checkHostelAccess(users.getUserId(), hostelId)) {
            return new ResponseEntity<>(Utils.RESTRICTED_HOSTEL_ACCESS, HttpStatus.FORBIDDEN);
        }
        Date dStartDate = null;
        Date dEndDate = null;
        if (startDate != null) {
            dStartDate = Utils.stringToDate(startDate.replaceAll("/", "-"), Utils.USER_INPUT_DATE_FORMAT);
        }
        if (endDate != null) {
            dEndDate = Utils.stringToDate(endDate.replaceAll("/", "-"), Utils.USER_INPUT_DATE_FORMAT);
        }
        List<String> invoiceTypes = null;
        if (types != null) {
            invoiceTypes = types;
        } else {
            invoiceTypes = new ArrayList<>();
            invoiceTypes.add(InvoiceType.RENT.name());
            invoiceTypes.add(InvoiceType.SETTLEMENT.name());
            invoiceTypes.add(InvoiceType.ADVANCE.name());
            invoiceTypes.add(InvoiceType.REASSIGN_RENT.name());
            invoiceTypes.add(InvoiceType.ADDITIONAL_ADVANCE.name());
            invoiceTypes.add(InvoiceType.OTHER.name());
            invoiceTypes.add(InvoiceType.EB.name());
        }

        List<String> createdByUsers = null;
        if (createdBy != null && !createdBy.isEmpty()) {
            createdByUsers = createdBy;
        }

        List<String> modes = null;
        if (invoiceModes != null && !invoiceModes.isEmpty()) {
            modes = invoiceModes;
        }
        List<String> pStatus = null;
        if (paymentStatus != null && !paymentStatus.isEmpty()) {
            pStatus = paymentStatus;
        }

        List<String> userIds = null;
        if (searchKey != null && !searchKey.trim().equalsIgnoreCase("")) {
            List<Customers> listCustomers = customersService.searchCustomerByHostelName(hostelId, searchKey.trim());
            userIds = listCustomers.stream().map(Customers::getCustomerId).toList();
        }

        if (userIds == null) {
            if (cusIds != null) {
                userIds = cusIds;
            }
        }

        List<UserHostel> listAdminUsers = userHostelService.findAllByHostelId(hostelId);
        List<String> adminIds = listAdminUsers.stream().map(UserHostel::getUserId).toList();
        List<Users> adminUsers = usersService.findAllUsersFromUserId(adminIds);

        List<CreatedBy> listCreatedBy = adminUsers.stream().map(i -> {
            StringBuilder fullName = new StringBuilder();
            if (i.getFirstName() != null) {
                fullName.append(i.getFirstName());
            }
            if (i.getLastName() != null && i.getLastName().trim().equalsIgnoreCase("")) {
                fullName.append(" ");
                fullName.append(i.getLastName());
            }
            return new CreatedBy(fullName.toString(), i.getUserId());
        }).toList();

        List<InvoicesV1> listAllInvoice = invoicesV1Repository.findAllInvoicesByHostelIdForBasicList(hostelId, dStartDate, dEndDate, invoiceTypes, createdByUsers, modes, pStatus, userIds);
        if (listAllInvoice != null && !listAllInvoice.isEmpty()) {
            List<String> customerIds = listAllInvoice.stream().map(InvoicesV1::getCustomerId).toList();
            List<Customers> listCustomers = customersService.getCustomerDetails(customerIds);
            List<InvoiceBasicList> invoiceBasicLists = listAllInvoice.stream().map(i -> new InvoiceBasicMapper(listCustomers).apply(i)).toList();

            return new ResponseEntity<>(invoiceBasicLists, HttpStatus.OK);
        }

        return new ResponseEntity<>(Collections.emptyList(), HttpStatus.OK);

    }


    public void createNewInvoiceForCurrentMonth(String customerId, Double rentAmount, String hostelId, BillingDates currentMonthBillingDates, String customerMobile, String customerMailId) {
        if (authentication.isAuthenticated()) {
            StringBuilder invoiceNumber = new StringBuilder();
            BillTemplates templates = templateService.getBillTemplate(hostelId, InvoiceType.RENT.name());
            InvoicesV1 existingV1 = null;

            double gstAmount = 0;
            double gstPercentile = 0;
            double baseAmount = 0;
            double cgst = 0;
            double sgst = 0;

            if (templates != null) {

                if (templates.gstPercentile() != null) {
                    gstPercentile = templates.gstPercentile();
                    cgst = templates.gstPercentile() / 2;
                    sgst = templates.gstPercentile() / 2;
                    baseAmount = rentAmount / (1 + (templates.gstPercentile() / 100));
                    gstAmount = rentAmount - baseAmount;
                    if (baseAmount == 0) {
                        baseAmount = rentAmount;
                    }
                }

                invoiceNumber.append(templates.prefix());
                invoiceNumber.append("-");
                invoiceNumber.append(templates.suffix());
                existingV1 = invoicesV1Repository.findLatestInvoiceByPrefix(templates.prefix(), hostelId);
            }
            InvoicesV1 invoicesV1 = new InvoicesV1();
            if (existingV1 != null) {
                invoiceNumber = new StringBuilder();
                invoiceNumber.append(templates.prefix());

                String[] suffix = existingV1.getInvoiceNumber().split("-");
                if (suffix.length > 1) {
                    invoiceNumber.append("-");
                    int suff = Integer.parseInt(suffix[1]) + 1;
                    invoiceNumber.append(String.format("%03d", suff));
                } else {
                    invoiceNumber.append("-00");
                    invoiceNumber.append("1");

                }
            }

//            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(Utils.USER_INPUT_DATE_FORMAT);
//            Date joiningDate1 = Utils.stringToDate(joiningDate.replace("/", "-"), Utils.USER_INPUT_DATE_FORMAT);
            Date dueDate = Utils.addDaysToDate(currentMonthBillingDates.currentBillStartDate(), currentMonthBillingDates.dueDays() - 1);
            Date endDate = currentMonthBillingDates.currentBillEndDate();

            invoicesV1.setTotalAmount(rentAmount);
            invoicesV1.setBasePrice(baseAmount);
            invoicesV1.setSubTotal(rentAmount);
            invoicesV1.setDeductionAmount(0.0);
            invoicesV1.setDeductions(null);
            invoicesV1.setBalanceAmount(0.0);
            invoicesV1.setInvoiceType(InvoiceType.RENT.name());
            invoicesV1.setCustomerId(customerId);
            invoicesV1.setInvoiceNumber(invoiceNumber.toString());
            invoicesV1.setPaidAmount(0.0);
            invoicesV1.setPaymentStatus(PaymentStatus.PENDING.name());
            invoicesV1.setCreatedBy(authentication.getName());
            invoicesV1.setGst(gstAmount);
            invoicesV1.setCgst(cgst);
            invoicesV1.setSgst(sgst);
            invoicesV1.setGstPercentile(gstPercentile);
            invoicesV1.setInvoiceDueDate(Utils.convertToTimeStamp(dueDate));
            invoicesV1.setCustomerMobile(customerMobile);
            invoicesV1.setCustomerMailId(customerMailId);
            invoicesV1.setCreatedAt(new Date());
            invoicesV1.setInvoiceDate(currentMonthBillingDates.currentBillStartDate());
            invoicesV1.setInvoiceStartDate(currentMonthBillingDates.currentBillStartDate());
            invoicesV1.setInvoiceEndDate(Utils.convertToTimeStamp(endDate));
            invoicesV1.setInvoiceGeneratedDate(new Date());
            invoicesV1.setInvoiceMode(InvoiceMode.AUTOMATIC.name());
            invoicesV1.setCancelled(false);
            invoicesV1.setHostelId(hostelId);


            List<InvoiceItems> listInvoiceItems = new ArrayList<>();

            InvoiceItems invoiceItems = new InvoiceItems();
            invoiceItems.setInvoice(invoicesV1);
            invoiceItems.setInvoiceItem(com.smartstay.smartstay.ennum.InvoiceItems.RENT.name());

            invoiceItems.setAmount(rentAmount);
            listInvoiceItems.add(invoiceItems);

            invoicesV1.setInvoiceItems(listInvoiceItems);

            invoicesV1Repository.save(invoicesV1);

            PaymentSummary summary = new PaymentSummary(hostelId, customerId, invoiceNumber.toString(), rentAmount, customerMailId, customerMobile, "Active");
            paymentSummaryService.addInvoice(summary);
        }
    }

    public ResponseEntity<?> initializeRecordPayment(String hostelId, String invoiceId) {
        if (!authentication.isAuthenticated()) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        Users users = usersService.findUserByUserId(authentication.getName());
        if (users == null) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        if (!rolesService.checkPermission(users.getRoleId(), Utils.MODULE_ID_INVOICE, Utils.PERMISSION_READ)) {
            return new ResponseEntity<>(Utils.ACCESS_RESTRICTED, HttpStatus.FORBIDDEN);
        }

        InvoicesV1 invoicesV1 = invoicesV1Repository.findById(invoiceId).orElse(null);
        if (invoicesV1 == null) {
            return new ResponseEntity<>(Utils.INVALID_INVOICE_ID, HttpStatus.BAD_REQUEST);
        }

        if (!hostelId.equalsIgnoreCase(invoicesV1.getHostelId())) {
            return new ResponseEntity<>(Utils.INVALID_REQUEST, HttpStatus.BAD_REQUEST);
        }

        if (!userHostelService.checkHostelAccess(users.getUserId(), hostelId)) {
            return new ResponseEntity<>(Utils.RESTRICTED_HOSTEL_ACCESS, HttpStatus.FORBIDDEN);
        }
        if (invoicesV1.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PAID.name())) {
            return new ResponseEntity<>(Utils.INVOICE_ALREADY_PAID, HttpStatus.BAD_REQUEST);
        }
        Integer bedId = 0;
        Double paidAmount = 0.0;
        Double pendingAmount = 0.0;
        Double totalAmount = 0.0;
        if (invoicesV1.getTotalAmount() != null) {
            totalAmount = invoicesV1.getTotalAmount();
        }
        if (invoicesV1.getPaidAmount() != null) {
            paidAmount = invoicesV1.getPaidAmount();
        }
        pendingAmount = totalAmount - paidAmount;
        BookingsV1 bookingsV1 = bookingsService.getBookingsByCustomerId(invoicesV1.getCustomerId());
        if (bookingsV1 != null) {
            bedId = bookingsV1.getBedId();
        }
        CustomerDetails customerInfo = customersService.getCustomerInformationForRecordPayment(invoicesV1.getCustomerId());
        StayInfo stayInfo = bedService.getBedInformationGeneral(bedId);
        List<BankInfoRecordPayments> bankInfo = bankingServiceV2.getBankForReceivingPayments(invoicesV1.getHostelId());
        RecordPayment recordPayment = new RecordPayment(invoicesV1.getInvoiceId(),
                invoicesV1.getHostelId(),
                invoicesV1.getInvoiceNumber(),
                Utils.roundOffWithTwoDigit(pendingAmount),
                Utils.roundOffWithTwoDigit(paidAmount),
                Utils.roundOffWithTwoDigit(totalAmount),
                customerInfo,
                stayInfo,
                bankInfo,
                null);

        return new ResponseEntity<>(recordPayment, HttpStatus.OK);
    }

    public ResponseEntity<?> initializeInvoiceDiscounts(String hostelId, String invoiceId) {
        if (!authentication.isAuthenticated()) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        Users users = usersService.findUserByUserId(authentication.getName());
        if (users == null) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        if (!rolesService.checkPermission(users.getRoleId(), Utils.MODULE_ID_INVOICE, Utils.PERMISSION_READ)) {
            return new ResponseEntity<>(Utils.ACCESS_RESTRICTED, HttpStatus.FORBIDDEN);
        }

        InvoicesV1 invoicesV1 = invoicesV1Repository.findById(invoiceId).orElse(null);
        if (invoicesV1 == null) {
            return new ResponseEntity<>(Utils.INVALID_INVOICE_ID, HttpStatus.BAD_REQUEST);
        }

        if (!hostelId.equalsIgnoreCase(invoicesV1.getHostelId())) {
            return new ResponseEntity<>(Utils.INVALID_REQUEST, HttpStatus.BAD_REQUEST);
        }

        if (!userHostelService.checkHostelAccess(users.getUserId(), hostelId)) {
            return new ResponseEntity<>(Utils.RESTRICTED_HOSTEL_ACCESS, HttpStatus.FORBIDDEN);
        }
        if (invoicesV1.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PAID.name())) {
            return new ResponseEntity<>(Utils.INVOICE_ALREADY_PAID, HttpStatus.BAD_REQUEST);
        }
        Double invoiceAMount = 0.0;
        Double paidAmount = 0.0;

        String invoiceDate = Utils.dateToString(invoicesV1.getInvoiceStartDate());
        if (invoicesV1.getInvoiceDate() != null) {
            invoiceDate = Utils.dateToString(invoicesV1.getInvoiceDate());
        }

        if (invoicesV1.getPaidAmount() != null) {
            paidAmount = invoicesV1.getPaidAmount();
        }
        if (invoicesV1.getBasePrice() != null) {
            invoiceAMount = invoicesV1.getBasePrice();
        }
        long overdueDays = Utils.findNumberOfDays(invoicesV1.getInvoiceDueDate(), new Date()) - 1;
        if (overdueDays < 0) {
            overdueDays = overdueDays * -1;
        }

        Double discountedAmount = 0.0;
        com.smartstay.smartstay.dto.invoices.InvoiceDiscounts invoiceDiscounts = invoiceDiscountService.getInvoiceDiscounts(hostelId, invoiceId);
        if (invoiceDiscounts != null) {
            discountedAmount = invoiceDiscounts.discountAmount();
        }

        InvoiceDiscount invoiceDiscount = null;
        com.smartstay.smartstay.responses.discount.InvoiceInfo invoiceInfo = new com.smartstay.smartstay.responses.discount.InvoiceInfo(invoicesV1.getInvoiceId(),
                invoicesV1.getInvoiceNumber(),
                invoiceDate,
                invoiceAMount,
                paidAmount,
                discountedAmount,
                Utils.dateToString(invoicesV1.getInvoiceDueDate()),
                String.valueOf(overdueDays));
        com.smartstay.smartstay.responses.discount.CustomerInfo customerInfo = customersService.getCustomerInfoForDiscount(invoicesV1.getCustomerId());
        BedDetails bedDetails = null;
        BookingsV1 bookingsV1 = bookingsService.getBookingsByCustomerId(invoicesV1.getCustomerId());
        if (bookingsV1 != null) {
            bedDetails = bedService.getBedDetails(bookingsV1.getBedId());
        }
        com.smartstay.smartstay.responses.discount.StayInfo stayInfo = null;
        if (bedDetails != null) {
            stayInfo = new com.smartstay.smartstay.responses.discount.StayInfo(bedDetails.getBedName(),
                    bedDetails.getFloorName(), bedDetails.getRoomName());
        }

        invoiceDiscount = new InvoiceDiscount(invoicesV1.getHostelId(), invoiceInfo, customerInfo, stayInfo);
        return new ResponseEntity<>(invoiceDiscount, HttpStatus.OK);
    }

    public Page<InvoicesV1> getInvoicesForReport(String hostelId, Date startDate, Date endDate, String search,
                                                 List<String> paymentStatus, List<String> invoiceModes, List<String> invoiceTypes,
                                                 List<String> createdBy, Double minPaidAmount, Double maxPaidAmount,
                                                 Double minOutstandingAmount, Double maxOutstandingAmount,
                                                 Pageable pageableRequest) {

        List<String> types = null;
        if (invoiceTypes != null) {
            types = invoiceTypes;
        } else {
            types = new ArrayList<>();
            invoiceTypes.add(InvoiceType.RENT.name());
            invoiceTypes.add(InvoiceType.ADVANCE.name());
            invoiceTypes.add(InvoiceType.REASSIGN_RENT.name());
            invoiceTypes.add(InvoiceType.BOOKING.name());
            invoiceTypes.add(InvoiceType.ADDITIONAL_ADVANCE.name());
        }

        List<String> customerIds = null;
        if (search != null && !search.trim().isEmpty()) {
            List<Customers> customers = customersService.searchCustomerByHostelName(hostelId, search);
            if (customers != null && !customers.isEmpty()) {
                customerIds = customers.stream().map(Customers::getCustomerId).collect(Collectors.toList());
            } else {
                customerIds = new ArrayList<>();
            }

        }

        return invoicesV1Repository.findAllInvoicesByHostelIdForHostelId(hostelId, startDate, endDate, customerIds, types,
                createdBy, invoiceModes, paymentStatus, minPaidAmount, maxPaidAmount, minOutstandingAmount, maxOutstandingAmount,
                pageableRequest);

    }

    public ResponseEntity<?> getRetainerInvoicesBasicList(String hostelId, int page, int size, String searchKey, String period, String floor, String room, String minimumAmount, String maxAmount, String startDate, String endDate) {
        if (!authentication.isAuthenticated()) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        Users users = usersService.findUserByUserId(authentication.getName());
        if (users == null) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        if (!rolesService.checkPermission(users.getRoleId(), Utils.MODULE_ID_INVOICE, Utils.PERMISSION_READ)) {
            return new ResponseEntity<>(Utils.ACCESS_RESTRICTED, HttpStatus.FORBIDDEN);
        }

        if (!userHostelService.checkHostelAccess(users.getUserId(), hostelId)) {
            return new ResponseEntity<>(Utils.RESTRICTED_HOSTEL_ACCESS, HttpStatus.FORBIDDEN);
        }

        List<String> invoiceTypes = new ArrayList<>();
        invoiceTypes.add(InvoiceType.EB_HOLDING.name());
        invoiceTypes.add(InvoiceType.AMOUNT_HOLDING.name());
        invoiceTypes.add(InvoiceType.ADDITIONAL_ADVANCE.name());
        invoiceTypes.add(InvoiceType.ADVANCE.name());

        List<String> customerIds = null;
        Date dStartDate = null;
        Date dEndDate = null;

        if (searchKey != null) {
            List<Customers> listCustomers = customersService.searchCustomerByHostelName(hostelId, searchKey);
            if (listCustomers != null) {
                customerIds = listCustomers
                        .stream()
                        .map(Customers::getCustomerId)
                        .toList();
            }
        }

        if (customerIds != null && customerIds.isEmpty()) {
            customerIds = null;
        }

        Pageable pageable = PageRequest.of(page - 1, size);


        Page<InvoicesV1> retainerLists = invoicesV1Repository.findRetainerBasicList(hostelId, customerIds, searchKey, invoiceTypes, dStartDate, dEndDate, null, pageable);
        if (retainerLists != null) {
            List<InvoicesV1> listAllInvoice = retainerLists.getContent();
            List<String> cIds = listAllInvoice.stream().map(InvoicesV1::getCustomerId).toList();
            List<Customers> listCustomers = customersService.getCustomerDetails(cIds);
            List<InvoiceBasicList> invoiceBasicLists = listAllInvoice.stream().map(i -> new InvoiceBasicMapper(listCustomers).apply(i)).toList();

            return new ResponseEntity<>(invoiceBasicLists, HttpStatus.OK);
        }

        return new ResponseEntity<>(Collections.emptyList(), HttpStatus.OK);
    }

    public List<InvoicesV1> findOldRentalInvoices(String customerId, Date currentMonthStartDate) {
        List<InvoicesV1> listOldInvoices = invoicesV1Repository.findOldMonthInvoices(customerId, currentMonthStartDate);
        if (listOldInvoices == null) {
            return new ArrayList<>();
        }

        return listOldInvoices;
    }

    public ResponseEntity<?> addManualInvoice(String hostelId, String customerId, ManualInvoiceNew manualInvoiceBody) {
        if (!authentication.isAuthenticated()) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        Users users = usersService.findUserByUserId(authentication.getName());
        if (users == null) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        Customers customers = customersService.getCustomerInformation(customerId);
        if (customers == null) {
            return new ResponseEntity<>(Utils.INVALID_CUSTOMER_ID, HttpStatus.BAD_REQUEST);
        }
        HostelV1 hostelV1 = hostelService.getHostelInfo(hostelId);
        if (!hostelV1.getHostelId().equalsIgnoreCase(customers.getHostelId())) {
            return new ResponseEntity<>(Utils.INVALID_REQUEST, HttpStatus.BAD_REQUEST);
        }
        if (!userHostelService.checkHostelAccess(users.getUserId(), hostelId)) {
            return new ResponseEntity<>(Utils.RESTRICTED_HOSTEL_ACCESS, HttpStatus.BAD_REQUEST);
        }
        if (!rolesService.checkPermission(users.getRoleId(), Utils.MODULE_ID_INVOICE, Utils.PERMISSION_WRITE)) {
            return new ResponseEntity<>(Utils.ACCESS_RESTRICTED, HttpStatus.FORBIDDEN);
        }
        if (!subscriptionService.validateSubscription(hostelId)) {
            return new ResponseEntity<>(Utils.SUBSCRIPTION_EXPIRED, HttpStatus.FORBIDDEN);
        }
        if (customers.getCurrentStatus().equalsIgnoreCase(CustomerStatus.BOOKED.name())) {
            return new ResponseEntity<>(Utils.CANNOT_CREATE_INVOICE_BOOKIED_CUSTOMER, HttpStatus.BAD_REQUEST);
        }
        if (customers.getCurrentStatus().equalsIgnoreCase(CustomerStatus.DRAFT.name())) {
            return new ResponseEntity<>(Utils.CANNOT_CREATE_INVOICE_DRAFTED_CUSTOMER, HttpStatus.BAD_REQUEST);
        }
        if (customers.getCurrentStatus().equalsIgnoreCase(CustomerStatus.SETTLEMENT_GENERATED.name())) {
            return new ResponseEntity<>(Utils.CANNOT_CREATE_INVOICE_SETTLEMENT_CUSTOMERS, HttpStatus.BAD_REQUEST);
        }
        if (customers.getCurrentStatus().equalsIgnoreCase(CustomerStatus.VACATED.name())) {
            return new ResponseEntity<>(Utils.CANNOT_CREATE_INVOICE_VACATED_CUSTOMERS, HttpStatus.BAD_REQUEST);
        }
        if (customers.getCurrentStatus().equalsIgnoreCase(CustomerStatus.CANCELLED_BOOKING.name())) {
            return new ResponseEntity<>(Utils.CANNOT_CREATE_CANCELLED_BOOKING_CUSTOMERS, HttpStatus.BAD_REQUEST);
        }
        if (customers.getCurrentStatus().equalsIgnoreCase(CustomerStatus.DELETED.name())) {
            return new ResponseEntity<>(Utils.CANNOT_CREATE_DELETED_CUSTOMERS, HttpStatus.BAD_REQUEST);
        }
        if (manualInvoiceBody == null) {
            return new ResponseEntity<>(Utils.PAYLOADS_REQUIRED, HttpStatus.BAD_REQUEST);
        }
        if (manualInvoiceBody.invoiceItems() == null) {
            return new ResponseEntity<>(Utils.REQUIRED_INVOICE_ITEMS, HttpStatus.BAD_REQUEST);
        }
        BookingsV1 bookingsV1 = bookingsService.getBookingsByCustomerId(customerId);
        if (bookingsV1 == null) {
            return new ResponseEntity<>(Utils.INVALID_CUSTOMER_ID, HttpStatus.BAD_REQUEST);
        }
        String paymentStatus = PaymentStatus.PENDING.name();
        Date invoiceDate = new Date();
        if (manualInvoiceBody.invoiceDate() != null && !manualInvoiceBody.invoiceDate().trim().isEmpty()) {
            invoiceDate = Utils.stringToDate(manualInvoiceBody.invoiceDate().replaceAll("/", "-"), Utils.USER_INPUT_DATE_FORMAT);
        }

        if (Utils.compareWithTwoDates(invoiceDate, bookingsV1.getJoiningDate()) < 0) {
            return new ResponseEntity<>(Utils.MANUAL_INVOICE_CANNOT_CREATE_BEFORE_CHECKIN, HttpStatus.BAD_REQUEST);
        }
        if (Utils.compareWithTwoDates(invoiceDate, new Date()) > 0) {
            return new ResponseEntity<>(Utils.FUTURE_DATES_NOT_ALLOWED, HttpStatus.BAD_REQUEST);
        }
        BillingDates billingDates = hostelService.getBillingRuleOnDate(hostelId, invoiceDate);
        Date dueDate = Utils.addDaysToDate(invoiceDate, billingDates.dueDays() - 1);
        ItemResponse rentalInvoice = manualInvoiceBody.invoiceItems()
                .stream()
                .filter(i -> i.invoiceItem().equalsIgnoreCase(InvoiceType.RENT.name()))
                .findFirst()
                .orElse(null);
        ItemResponse advanceInvoice = manualInvoiceBody.invoiceItems()
                .stream()
                .filter(i -> i.invoiceItem().equalsIgnoreCase(InvoiceType.ADDITIONAL_ADVANCE.name()))
                .findFirst()
                .orElse(null);
        ItemResponse ebInvoice = manualInvoiceBody.invoiceItems()
                .stream()
                .filter(i -> i.invoiceItem().equalsIgnoreCase(InvoiceType.EB.name()))
                .findFirst()
                .orElse(null);

        if (rentalInvoice != null) {
            if (billingDates != null) {
                if (billingDates.billingModel().equalsIgnoreCase(BillingModel.POSTPAID.name())) {
                    if (Utils.compareWithTwoDates(billingDates.currentBillStartDate(), invoiceDate) <= 0) {
                        return new ResponseEntity<>(Utils.CANNOT_CREATE_CURRENT_MONTH_POSTPAID_INVOICE, HttpStatus.BAD_REQUEST);
                    }
                }
            }
        }
        String invoiceNumber = null;
        if (manualInvoiceBody.invoiceNumber() != null && !manualInvoiceBody.invoiceNumber().isEmpty()) {
            if (invoicesV1Repository.findByInvoiceNumberAndHostelId(manualInvoiceBody.invoiceNumber(), customers.getHostelId()) != null) {
                return new ResponseEntity<>(Utils.INVOICE_NUMBER_ALREADY_REGISTERED, HttpStatus.BAD_REQUEST);
            } else {
                invoiceNumber = manualInvoiceBody.invoiceNumber();
            }
        }

        String invoiceType = null;

        if (rentalInvoice != null && advanceInvoice != null) {
            return new ResponseEntity<>(Utils.CANNOT_CREATE_ADVANCE_RENTAL_TOGETHER, HttpStatus.BAD_REQUEST);
        }
        if (rentalInvoice != null) {
            if (billingDates.billingModel().equalsIgnoreCase(BillingModel.POSTPAID.name())) {
                BillingDates currentMonthBillingDates = hostelService.getBillingRuleOnDate(hostelId, new Date());
                if (currentMonthBillingDates != null) {
                    if (Utils.compareWithTwoDates(invoiceDate, currentMonthBillingDates.currentBillStartDate()) >= 0) {
                        return new ResponseEntity<>(Utils.CANNOT_CREATE_CURRENT_MONTH_INVOICE_POSTPAID, HttpStatus.BAD_REQUEST);
                    }
                }

            }
            List<InvoicesV1> rentalInvoices = invoicesV1Repository.findInvoiceByCustomerIdAndDate(customerId, billingDates.currentBillStartDate(), billingDates.currentBillEndDate());
            if (rentalInvoices != null && !rentalInvoices.isEmpty()) {
                return new ResponseEntity<>(Utils.INVOICE_ALREADY_PRESENT, HttpStatus.BAD_REQUEST);
            }
            invoiceType = InvoiceType.RENT.name();
            paymentStatus = PaymentStatus.PAID.name();
        } else if (advanceInvoice != null) {
            invoiceType = InvoiceType.ADDITIONAL_ADVANCE.name();
        } else if (ebInvoice != null) {
            invoiceType = InvoiceType.EB.name();
        }
        else {
            invoiceType = InvoiceType.OTHER.name();
        }

        if (manualInvoiceBody.invoiceNumber() == null || manualInvoiceBody.invoiceNumber().isEmpty()) {
            String invType = invoiceType;
            if (invoiceType.equalsIgnoreCase(InvoiceType.OTHER.name()) || invoiceType.equalsIgnoreCase(InvoiceType.EB.name())) {
                invType = InvoiceType.RENT.name();
            }
            invoiceNumber = generateInvoiceNumber(hostelId, invType);
        }

        boolean isDiscounted = false;
        Double discountAmount = 0.0;
        Double discountPercentage = 0.0;

        Double invoiceAmount = 0.0;
        if (manualInvoiceBody.invoiceItems() != null && !manualInvoiceBody.invoiceItems().isEmpty()) {
            invoiceAmount = manualInvoiceBody.invoiceItems()
                    .stream()
                    .mapToDouble(i -> {
                        if (i.amount() == null) {
                            return 0.0;
                        }
                        return i.amount();
                    })
                    .sum();
        }
        if (invoiceAmount > 0) {
            if (isDiscounted) {
                if (discountAmount > invoiceAmount) {
                    return new ResponseEntity<>(Utils.DISCOUNT_AMOUNT_VALIDATION, HttpStatus.BAD_REQUEST);
                }

            }
        }

        if (manualInvoiceBody.isDiscounted() != null) {
            isDiscounted = manualInvoiceBody.isDiscounted();
//            if (manualInvoiceBody.discountAmount() == null) {
//                return new ResponseEntity<>(Utils.DISCOUNT_AMOUNT_REQUIRED, HttpStatus.BAD_REQUEST);
//            }
            if (isDiscounted) {
                if (manualInvoiceBody.discountAmount() != null && manualInvoiceBody.discountAmount() > 0) {
                    discountAmount = manualInvoiceBody.discountAmount();
                    discountPercentage = (discountAmount/invoiceAmount) * 100;
                }
                else if (manualInvoiceBody.discountPercentage() != null && manualInvoiceBody.discountPercentage() > 0) {
                    discountPercentage = manualInvoiceBody.discountPercentage();
                    discountAmount = (discountPercentage/100) * invoiceAmount;
                }

                if (Objects.equals(discountAmount, invoiceAmount)) {
                    paymentStatus = PaymentStatus.PAID.name();
                }
            }

        }

        Double totalAmt = invoiceAmount;
        InvoicesV1 invoicesV1 = new InvoicesV1();
        invoicesV1.setCustomerId(customerId);
        invoicesV1.setHostelId(hostelId);
        invoicesV1.setInvoiceNumber(invoiceNumber);
        invoicesV1.setCustomerMobile(customers.getMobile());
        invoicesV1.setCustomerMailId(customers.getEmailId());
        invoicesV1.setInvoiceType(invoiceType);
        invoicesV1.setBasePrice(invoiceAmount);
        invoicesV1.setTotalAmount(Utils.roundOfDouble(totalAmt));
        invoicesV1.setInvoiceAmount(Utils.roundOffWithTwoDigit(totalAmt));
        invoicesV1.setPayableAmount(Utils.roundOfDouble(totalAmt));
        invoicesV1.setPaidAmount(0.0);
        invoicesV1.setBalanceAmount(0.0);
        invoicesV1.setSubTotal(invoiceAmount);
        invoicesV1.setGst(0.0);
        invoicesV1.setCgst(0.0);
        invoicesV1.setSgst(0.0);
        invoicesV1.setGstPercentile(0.0);
        invoicesV1.setPaymentStatus(paymentStatus);
        invoicesV1.setDeductionAmount(0.0);
        invoicesV1.setOthersDescription(null);
        invoicesV1.setInvoiceMode(InvoiceMode.MANUAL.name());
        invoicesV1.setCancelled(false);
        invoicesV1.setDiscounted(isDiscounted);
        invoicesV1.setCancelledInvoices(null);
        invoicesV1.setNewCancelledInvoices(null);
        invoicesV1.setDeductions(null);
        invoicesV1.setInvoiceUrl(null);
        invoicesV1.setCreatedBy(authentication.getName());
        invoicesV1.setUpdatedBy(authentication.getName());
        invoicesV1.setInvoiceGeneratedDate(invoiceDate);
        invoicesV1.setCancelledDate(null);
        invoicesV1.setInvoiceDueDate(Utils.convertToTimeStamp(dueDate));
        invoicesV1.setInvoiceDate(Utils.convertToTimeStamp(invoiceDate));
        invoicesV1.setInvoiceStartDate(Utils.convertToTimeStamp(invoiceDate));
        invoicesV1.setInvoiceEndDate(Utils.convertToTimeStamp(billingDates.currentBillEndDate()));
        invoicesV1.setCreatedAt(new Date());
        invoicesV1.setUpdatedAt(new Date());

        List<InvoiceItems> invoiceItems = manualInvoiceBody
                .invoiceItems()
                .stream()
                .map(i -> {
                    InvoiceItems invItm = new InvoiceItems();
                    invItm.setAmount(Utils.roundOffWithTwoDigit(i.amount()));
                    invItm.setInvoice(invoicesV1);
                    if (i.invoiceItem().equalsIgnoreCase(com.smartstay.smartstay.ennum.InvoiceItems.RENT.name())) {
                        invItm.setInvoiceItem(com.smartstay.smartstay.ennum.InvoiceItems.RENT.name());
                    } else if (i.invoiceItem().equalsIgnoreCase(com.smartstay.smartstay.ennum.InvoiceItems.ADVANCE.name())) {
                        invItm.setInvoiceItem(com.smartstay.smartstay.ennum.InvoiceItems.ADVANCE.name());
                    } else if (i.invoiceItem().equalsIgnoreCase(com.smartstay.smartstay.ennum.InvoiceItems.MAINTENANCE.name())) {
                        invItm.setInvoiceItem(com.smartstay.smartstay.ennum.InvoiceItems.MAINTENANCE.name());
                    }
                    else if (i.invoiceItem().equalsIgnoreCase(com.smartstay.smartstay.ennum.InvoiceItems.EB.name())) {
                        invItm.setInvoiceItem(com.smartstay.smartstay.ennum.InvoiceItems.EB.name());
                    }
                    else {
                        invItm.setInvoiceItem(com.smartstay.smartstay.ennum.InvoiceItems.OTHERS.name());
                        invItm.setOtherItem(i.invoiceItem());
                    }

                    return invItm;
                })
                .toList();
        invoicesV1.setInvoiceItems(invoiceItems);

        InvoicesV1 inv1 = invoicesV1Repository.save(invoicesV1);
        if (invoiceType.equalsIgnoreCase(InvoiceType.ADDITIONAL_ADVANCE.name())) {
            Advance advance = customers.getAdvance();
            if (advance == null) {
                advance = new Advance();
            }
            double existingAmount = advance.getAdvanceAmount();
            advance.setAdvanceAmount(existingAmount + invoiceAmount);
            customersService.updateAdvanceAmount(customers, advance);
        }
        if (isDiscounted && discountAmount > 0) {
            invoiceDiscountService.applyDiscountDirectly(hostelId, inv1.getInvoiceId(), customerId, discountAmount, null, invoiceAmount, discountPercentage);
        }
        invoiceNotesService.addNotesForManualInvoice(hostelId, customerId, inv1.getInvoiceId(), manualInvoiceBody.notes());
        customerNotificationService.addManualBillNotification(hostelId, customers, inv1.getInvoiceId(), inv1.getInvoiceType(), invoiceAmount, users);
        usersService.addUserLog(hostelV1.getHostelId(), inv1.getInvoiceId(), ActivitySource.INVOICE, ActivitySourceType.MANUAL_BILL, users);
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

    public ReportsDto getCurrentMonthInvoiceDetailsForReports(String hostelId, Date startDate, Date endDate) {

        List<String> invoiceTypes = new ArrayList<>();
        invoiceTypes.add(InvoiceType.RENT.name());
        invoiceTypes.add(InvoiceType.ADVANCE.name());
        invoiceTypes.add(InvoiceType.REASSIGN_RENT.name());
        invoiceTypes.add(InvoiceType.BOOKING.name());
        invoiceTypes.add(InvoiceType.ADDITIONAL_ADVANCE.name());
        invoiceTypes.add(InvoiceType.EB.name());
        invoiceTypes.add(InvoiceType.OTHER.name());

        List<InvoicesV1> listInvoices = invoicesV1Repository.findByHostelIdAndInvoiceTypeInAndDate(hostelId, invoiceTypes, startDate, endDate);

        if (listInvoices != null) {
            ReportsDto reportsDto = null;
            double paidAmount = 0.0;
            double totalAmount = 0.0;
            double outstandingAmount = 0.0;

            totalAmount = listInvoices
                    .stream()
                    .mapToDouble(i -> {
                        if (i.getTotalAmount() != null) {
                            return i.getTotalAmount();
                        }
                        return 0.0;
                    })
                    .sum();
            paidAmount = listInvoices
                    .stream()
                    .mapToDouble(i -> {
                        if (i.getPaidAmount() != null) {
                            return i.getPaidAmount();
                        }
                        return 0.0;
                    })
                    .sum();
            outstandingAmount = listInvoices
                    .stream()
                    .mapToDouble(i -> {
                        double pAmount = 0.0;
                        double tAmount = 0.0;
                        if (i.getPaidAmount() != null) {
                            pAmount = i.getPaidAmount();
                        }
                        if (i.getTotalAmount() != null) {
                            tAmount = i.getTotalAmount();
                        }
                        return tAmount - pAmount;
                    })
                    .sum();

            return new ReportsDto(Utils.roundOffWithTwoDigit(paidAmount),
                    Utils.roundOffWithTwoDigit(outstandingAmount),
                    Utils.roundOffWithTwoDigit(totalAmount),
                    listInvoices.size());
        }
        return null;

    }

    public List<String> findInvoicesByInvoiceIdAndTypes(String hostelId, List<String> invoiceId, List<String> invoiceTypeArr) {
        List<InvoicesV1> listInvoices = invoicesV1Repository.findByInvoiceIdAndInvoiceType(hostelId, invoiceId, invoiceTypeArr);
        if (listInvoices != null) {
            return listInvoices
                    .stream()
                    .map(InvoicesV1::getInvoiceId)
                    .toList();
        }
        return null;
    }

    public AdditionalAdvances getAdditionalAdvances(String hostelId, String customerId) {
        List<InvoicesV1> additionalInvoices = invoicesV1Repository.findAdditionalAdvanceInvoiceByCustomerId(customerId);
        AdditionalAdvances additionalAdvances = null;
        if (additionalInvoices != null && !additionalInvoices.isEmpty()) {
            double totalAdvanceAmount = additionalInvoices
                    .stream()
                    .mapToDouble(i -> {
                        if (i.getPaidAmount() != null) {
                            return i.getPaidAmount();
                        }
                        return 0.0;
                    })
                    .sum();
            double paidAmount = additionalInvoices
                    .stream()
                    .filter(i -> i.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PAID.name()) || i.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PARTIAL_PAYMENT.name()))
                    .mapToDouble(i -> {
                        if (i.getPaidAmount() != null) {
                            return i.getPaidAmount();
                        }
                        return 0.0;
                    })
                    .sum();
            double balanceAmount = additionalInvoices
                    .stream()
                    .filter(i -> i.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PAID.name()) || i.getPaymentStatus().equalsIgnoreCase(PaymentStatus.PARTIAL_PAYMENT.name()))
                    .mapToDouble(i -> {
                        if (i.getBalanceAmount() != null) {
                            return i.getBalanceAmount();
                        }
                        return 0.0;
                    })
                    .sum();
            List<AdditionalAdvanceItems> additionalAdvanceItems = additionalInvoices
                    .stream()
                    .map(i -> {
                        double invoiceBalance = 0.0;
                        double pAmount = 0.0;
                        if (i.getBalanceAmount() != null) {
                            invoiceBalance = i.getBalanceAmount();
                        }
                        if (i.getPaidAmount() != null) {
                            pAmount = i.getPaidAmount();
                        }
                        return new com.smartstay.smartstay.responses.customer.AdditionalAdvanceItems(i.getInvoiceNumber(), i.getInvoiceId(), Utils.roundOffWithTwoDigit(i.getTotalAmount()), Utils.roundOffWithTwoDigit(pAmount), Utils.roundOffWithTwoDigit(invoiceBalance));
                    })
                    .toList();
            additionalAdvances = new AdditionalAdvances(Utils.roundOffWithTwoDigit(totalAdvanceAmount), Utils.roundOffWithTwoDigit(paidAmount), Utils.roundOffWithTwoDigit(balanceAmount), additionalInvoices.size(), additionalAdvanceItems);
        }

        return additionalAdvances;
    }

    public OtherInvoicesInfo getCurrentMonthOtherInvoices(String hostelId, String customerId, BillingDates currentMonthBillingDates) {
        List<InvoicesV1> listInvoices = invoicesV1Repository.findOtherInvoicesBasedOnDate(customerId, currentMonthBillingDates.currentBillStartDate(), currentMonthBillingDates.currentBillEndDate());
        if (listInvoices != null && !listInvoices.isEmpty()) {
            OtherInvoicesInfo otherInvoicesInfo = null;
            double totalInvoiceAmount = listInvoices
                    .stream()
                    .mapToDouble(i -> {
                        if (i.getTotalAmount() != null) {
                            return i.getTotalAmount();
                        }
                        return 0.0;
                    })
                    .sum();
            double paidAmount = listInvoices
                    .stream()
                    .mapToDouble(i -> {
                        if (i.getPaidAmount() != null) {
                            return i.getPaidAmount();
                        }
                        return 0.0;
                    })
                    .sum();
            double pendingAmount = totalInvoiceAmount - paidAmount;
            List<OtherInvoices> listInvoicesItems = listInvoices
                    .stream()
                    .map(i -> {
                        double invoiceAmount = 0.0;
                        double pAmount = 0.0;
                        if (i.getTotalAmount() != null) {
                            invoiceAmount = i.getTotalAmount();
                        }
                        if (i.getPaidAmount() != null) {
                            pAmount = i.getPaidAmount();
                        }
                        double invoicePending = invoiceAmount - pAmount;
                        String notes = null;
                        String invoiceDate = null;
                        if (i.getInvoiceDate() != null) {
                            invoiceDate = Utils.dateToString(i.getInvoiceDate());
                        }
                        else {
                            invoiceDate = Utils.dateToString(i.getInvoiceStartDate());
                        }
                        List<InvoiceDescription> descriptions = new ArrayList<>();
                        if (i.getInvoiceItems() != null) {
                            descriptions = i.getInvoiceItems()
                                    .stream()
                                    .map(i2 -> new InvoiceDescription(i2.getOtherItem(), Utils.roundOfDouble(i2.getAmount())))
                                    .toList();
                        }
                        return new OtherInvoices(i.getInvoiceNumber(),
                                invoiceDate,
                                i.getInvoiceId(),
                                invoiceAmount, pAmount, invoicePending, descriptions);
                    })
                    .toList();

            otherInvoicesInfo = new OtherInvoicesInfo(Utils.roundOffWithTwoDigit(totalInvoiceAmount),
                    Utils.roundOffWithTwoDigit(paidAmount),
                    Utils.roundOffWithTwoDigit(pendingAmount),
                    listInvoices.size(),
                    listInvoicesItems);

            return otherInvoicesInfo;
        }
        return new OtherInvoicesInfo(0.0, 0.0, 0.0, 0, null);
    }

    public ResponseEntity<?> getRecurringInvoicesForReview(String hostelId) {
        if (!authentication.isAuthenticated()) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        Users users = usersService.findUserByUserId(authentication.getName());
        if (users == null) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        if (!rolesService.checkPermission(users.getRoleId(), Utils.MODULE_ID_INVOICE, Utils.PERMISSION_READ)) {
            return new ResponseEntity<>(Utils.ACCESS_RESTRICTED, HttpStatus.FORBIDDEN);
        }
        HostelV1 hostelV1 = hostelService.getHostelInfo(hostelId);
        if (hostelV1 == null) {
            return new ResponseEntity<>(Utils.INVALID_HOSTEL_ID, HttpStatus.BAD_REQUEST);
        }
        if (!userHostelService.checkHostelAccess(users.getUserId(), hostelId)) {
            return new ResponseEntity<>(Utils.RESTRICTED_HOSTEL_ACCESS, HttpStatus.FORBIDDEN);
        }

        String invoiceDate = null;
        List<InvoiceDrafts> listDraftedInvoices = invoiceDraftsService.getAvailableInvoice(hostelId);
        if (!listDraftedInvoices.isEmpty()) {
            invoiceDate = Utils.dateToString(listDraftedInvoices.get(0).getInvoiceDate());
        }
        List<String> customerIds = listDraftedInvoices
                .stream()
                .map(InvoiceDrafts::getCustomerId)
                .toList();
        List<Customers> listCustomers = customersService.getCustomerDetails(customerIds);
        List<BookingsV1> listBookings;
        List<BedDetails> listBedDetails;
        if (listCustomers != null) {
            listBookings = bookingsService.getBookings(hostelId, customerIds);
            if (listBookings != null) {
                List<Integer> bedIds = listBookings
                        .stream()
                        .map(BookingsV1::getBedId)
                        .toList();
                listBedDetails = bedService.getBedDetails(bedIds);
            } else {
                listBedDetails = new ArrayList<>();
            }
        } else {
            listBookings = new ArrayList<>();
            listBedDetails = new ArrayList<>();
        }

        BillingDates billingDates = hostelService.getBillingRuleOnDate(hostelId, new Date());
        List<com.smartstay.smartstay.responses.invoiceDraft.InvoiceInfo> listInvoiceInfo = listDraftedInvoices
                .stream()
                .map(i -> new DraftListMapper(listBedDetails, listCustomers, listBookings).apply(i))
                .toList();

        DraftInvoiceList draftInvoiceList = new DraftInvoiceList(hostelId,
                Utils.dateToString(billingDates.currentBillStartDate()),
                Utils.dateToString(billingDates.currentBillEndDate()),
                invoiceDate,
                listDraftedInvoices.size(),
                listInvoiceInfo);

        return new ResponseEntity<>(draftInvoiceList, HttpStatus.OK);
    }

    public ResponseEntity<?> removeInvoiceItemFromDraft(String hostelId, Long invoiceId, Long itemId) {
        if (!authentication.isAuthenticated()) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        Users users = usersService.findUserByUserId(authentication.getName());
        if (users == null) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        if (!rolesService.checkPermission(users.getRoleId(), Utils.MODULE_ID_INVOICE, Utils.PERMISSION_DELETE)) {
            return new ResponseEntity<>(Utils.ACCESS_RESTRICTED, HttpStatus.FORBIDDEN);
        }
        HostelV1 hostelV1 = hostelService.getHostelInfo(hostelId);
        if (hostelV1 == null) {
            return new ResponseEntity<>(Utils.INVALID_HOSTEL_ID, HttpStatus.BAD_REQUEST);
        }
        if (!userHostelService.checkHostelAccess(users.getUserId(), hostelId)) {
            return new ResponseEntity<>(Utils.RESTRICTED_HOSTEL_ACCESS, HttpStatus.FORBIDDEN);
        }

        return invoiceDraftsService.deleteItemFromDraftInvoice(invoiceId, itemId);
    }

    public ResponseEntity<?> updateInvoiceItems(String hostelId, Long invoiceId, Long itemId, UpdateDraft updateDraft) {
        if (!authentication.isAuthenticated()) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        Users users = usersService.findUserByUserId(authentication.getName());
        if (users == null) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        if (!rolesService.checkPermission(users.getRoleId(), Utils.MODULE_ID_INVOICE, Utils.PERMISSION_UPDATE)) {
            return new ResponseEntity<>(Utils.ACCESS_RESTRICTED, HttpStatus.FORBIDDEN);
        }
        HostelV1 hostelV1 = hostelService.getHostelInfo(hostelId);
        if (hostelV1 == null) {
            return new ResponseEntity<>(Utils.INVALID_HOSTEL_ID, HttpStatus.BAD_REQUEST);
        }
        if (!userHostelService.checkHostelAccess(users.getUserId(), hostelId)) {
            return new ResponseEntity<>(Utils.RESTRICTED_HOSTEL_ACCESS, HttpStatus.FORBIDDEN);
        }
        if (updateDraft == null) {
            return new ResponseEntity<>(Utils.PAYLOADS_REQUIRED, HttpStatus.BAD_REQUEST);
        }
        boolean validPayload = false;
        if (updateDraft.name() != null && !updateDraft.name().isEmpty()) {
            validPayload = true;
        }
        if (updateDraft.draftAmount() != null && updateDraft.draftAmount()>= 0) {
            validPayload = true;
        }
        if (!validPayload) {
            return new ResponseEntity<>(Utils.PAYLOADS_REQUIRED, HttpStatus.BAD_REQUEST);
        }
        if (updateDraft.name() != null) {
            if (updateDraft.name().equalsIgnoreCase(com.smartstay.smartstay.ennum.InvoiceItems.RENT.name())) {
                if (updateDraft.draftAmount() <= 0) {
                    return new ResponseEntity<>(Utils.RENT_AMOUNT_REQUIRED, HttpStatus.BAD_REQUEST);
                }
            }
        }

        return invoiceDraftsService.updateDraftAmount(invoiceId, itemId, updateDraft);

    }

    public ResponseEntity<?> addInvoiceItems(String hostelId, Long invoiceId, List<AddDraftItems> draftItems) {
        if (!authentication.isAuthenticated()) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        Users users = usersService.findUserByUserId(authentication.getName());
        if (users == null) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        if (!rolesService.checkPermission(users.getRoleId(), Utils.MODULE_ID_INVOICE, Utils.PERMISSION_UPDATE)) {
            return new ResponseEntity<>(Utils.ACCESS_RESTRICTED, HttpStatus.FORBIDDEN);
        }
        HostelV1 hostelV1 = hostelService.getHostelInfo(hostelId);
        if (hostelV1 == null) {
            return new ResponseEntity<>(Utils.INVALID_HOSTEL_ID, HttpStatus.BAD_REQUEST);
        }
        if (!userHostelService.checkHostelAccess(users.getUserId(), hostelId)) {
            return new ResponseEntity<>(Utils.RESTRICTED_HOSTEL_ACCESS, HttpStatus.FORBIDDEN);
        }

        if (draftItems == null) {
            return new ResponseEntity<>(Utils.PAYLOADS_REQUIRED, HttpStatus.BAD_REQUEST);
        }

        AtomicBoolean isValidAmount = new AtomicBoolean(true);

        draftItems.forEach(item -> {
            if (item.amount() == null) {
                isValidAmount.set(false);
            }
            if (item.amount() <= 0) {
                isValidAmount.set(false);
            }
        });

        if (!isValidAmount.get()) {
            return new ResponseEntity<>(Utils.INVALID_AMOUNT_PASSED, HttpStatus.BAD_REQUEST);
        }

        return invoiceDraftsService.addNewItemToDraft(invoiceId, draftItems);
    }

    public ResponseEntity<?> generateRecurringManullyAfterReview(String hostelId, List<Long> invoiceIds) {
        if (!authentication.isAuthenticated()) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        Users users = usersService.findUserByUserId(authentication.getName());
        if (users == null) {
            return new ResponseEntity<>(Utils.UN_AUTHORIZED, HttpStatus.UNAUTHORIZED);
        }
        if (!rolesService.checkPermission(users.getRoleId(), Utils.MODULE_ID_INVOICE, Utils.PERMISSION_WRITE)) {
            return new ResponseEntity<>(Utils.ACCESS_RESTRICTED, HttpStatus.FORBIDDEN);
        }
        HostelV1 hostelV1 = hostelService.getHostelInfo(hostelId);
        if (hostelV1 == null) {
            return new ResponseEntity<>(Utils.INVALID_HOSTEL_ID, HttpStatus.BAD_REQUEST);
        }
        if (!userHostelService.checkHostelAccess(users.getUserId(), hostelId)) {
            return new ResponseEntity<>(Utils.RESTRICTED_HOSTEL_ACCESS, HttpStatus.FORBIDDEN);
        }
        List<InvoiceDrafts> listInvoiceDrafts = new ArrayList<>();
        if (invoiceIds == null) {
            listInvoiceDrafts = invoiceDraftsService.getAvailableInvoice(hostelId);
        }
        else if (invoiceIds.isEmpty()) {
            listInvoiceDrafts = invoiceDraftsService.getAvailableInvoice(hostelId);
        }
        else {
            listInvoiceDrafts = invoiceDraftsService.getAllDraftedInvoices(hostelId, invoiceIds);
        }
        if (listInvoiceDrafts.isEmpty()) {
            return new ResponseEntity<>(Utils.NO_RECORDS_FOUND, HttpStatus.BAD_REQUEST);
        }

        List<Long> invoicesIdsToDelete = new ArrayList<>();
        listInvoiceDrafts.forEach(item -> {
            invoicesIdsToDelete.add(item.getDraftId());
            InvoicesV1 invoicesV1 = new InvoicesV1();
            invoicesV1.setCustomerId(item.getCustomerId());
            invoicesV1.setHostelId(item.getHostelId());
            invoicesV1.setInvoiceNumber(generateInvoiceNumber(hostelId, InvoiceType.RENT.name()));
            invoicesV1.setCustomerMobile(item.getCustomerMobile());
            invoicesV1.setCustomerMailId(item.getCustomerMailId());
            invoicesV1.setInvoiceType(InvoiceType.RENT.name());
            invoicesV1.setBasePrice(item.getBasePrice());
            invoicesV1.setTotalAmount(item.getTotalAmount());
            invoicesV1.setPaidAmount(0.0);
            invoicesV1.setBalanceAmount(item.getBalanceAmount());
            invoicesV1.setSubTotal(item.getSubTotal());
            invoicesV1.setGst(item.getGst());
            invoicesV1.setCgst(item.getCgst());
            invoicesV1.setSgst(item.getSgst());
            invoicesV1.setGstPercentile(item.getGstPercentile());
            invoicesV1.setPaymentStatus(PaymentStatus.PENDING.name());
            invoicesV1.setDeductions(null);
            invoicesV1.setDeductionAmount(item.getDeductionAmount());
            invoicesV1.setOthersDescription(item.getOthersDescription());
            invoicesV1.setInvoiceMode(InvoiceMode.RECURRING.name());
            invoicesV1.setCancelled(false);
            invoicesV1.setDiscounted(false);
            invoicesV1.setCancelledInvoices(null);
            invoicesV1.setNewCancelledInvoices(null);
            invoicesV1.setCreatedBy(authentication.getName());
            invoicesV1.setInvoiceGeneratedDate(new Date());
            invoicesV1.setCancelledDate(null);
            invoicesV1.setInvoiceDueDate(item.getInvoiceDueDate());
            invoicesV1.setInvoiceDate(item.getInvoiceDate());
            invoicesV1.setInvoiceStartDate(item.getInvoiceStartDate());
            invoicesV1.setInvoiceEndDate(item.getInvoiceEndDate());
            invoicesV1.setCreatedAt(new Date());

            List<InvoiceItems> invoiceItems = item.getListItems()
                    .stream()
                    .map(i -> {
                       InvoiceItems i2 = new InvoiceItems();
                       i2.setAmount(i.getAmount());
                       if (i.getInvoiceItem().equalsIgnoreCase(com.smartstay.smartstay.ennum.InvoiceItems.OTHERS.name())) {
                           i2.setInvoiceItem(com.smartstay.smartstay.ennum.InvoiceItems.OTHERS.name());
                           i2.setOtherItem(i.getOtherItem());
                       } else {
                           i2.setInvoiceItem(i.getInvoiceItem());
                       }
                       i2.setInvoice(invoicesV1);

                       return i2;
                    })
                    .toList();
            invoicesV1.setInvoiceItems(invoiceItems);

            invoicesV1Repository.save(invoicesV1);
        });

        invoiceDraftsService.deleteGeneratedInvoices(hostelId, invoicesIdsToDelete);

        return new ResponseEntity<>(HttpStatus.OK);
    }

    /**
     * Billing cycle whose invoice is re-priced at the new rent after a back-dated bed change
     * (FIXED_DATE hostels only):
     * - PREPAID  -> the current cycle
     * - POSTPAID -> the last billed cycle (the one before the current cycle)
     *
     * @return null when nothing has to be re-priced, i.e. the change date is inside or after that
     * cycle (the invoice covering the change date is split instead) or the hostel is joining-date based.
     */
    public BillingDates findCycleToRepriceForBedChange(String hostelId, Date changeDate, BillingDates billingDates) {
        if (billingDates == null || billingDates.currentBillStartDate() == null
                || !BillingType.FIXED_DATE.name().equalsIgnoreCase(billingDates.typeOfBilling())) {
            return null;
        }
        BillingDates repriceCycle = billingDates;
        if (BillingModel.POSTPAID.name().equalsIgnoreCase(billingDates.billingModel())) {
            Date lastDayOfPreviousCycle = Utils.addDaysToDate(billingDates.currentBillStartDate(), -1);
            repriceCycle = hostelService.getBillingRuleOnDate(hostelId, lastDayOfPreviousCycle);
        }
        if (repriceCycle == null || repriceCycle.currentBillStartDate() == null
                || Utils.compareWithTwoDates(changeDate, repriceCycle.currentBillStartDate()) >= 0) {
            return null;
        }
        return repriceCycle;
    }

    /**
     * Validates the rent invoices against a bed change date.
     * - the invoice covering the change date is split, so it may exist (paid or not)
     * - an unpaid (PENDING) invoice of the re-price cycle is allowed, it is updated to the new rent
     * - any other rent invoice after the change date's billing cycle blocks the change
     *
     * @return error message, or null when the bed can be changed
     */
    public String validateRentInvoicesForBedChange(Customers customers, Date changeDate, BillingDates billingDates, BillingDates repriceCycle) {
        if (billingDates == null || billingDates.currentBillStartDate() == null) {
            return null;
        }
        BillingDates changeCycle = findBillingCycleForReassign(customers, changeDate, billingDates);

        List<InvoicesV1> laterInvoices = findActiveRentInvoices(customers.getCustomerId())
                .stream()
                .filter(i -> i.getInvoiceStartDate() != null)
                .filter(i -> Utils.compareWithTwoDates(i.getInvoiceStartDate(), changeCycle.currentBillEndDate()) > 0)
                .toList();

        for (InvoicesV1 invoice : laterInvoices) {
            boolean inRepriceCycle = repriceCycle != null
                    && Utils.compareWithTwoDates(invoice.getInvoiceStartDate(), repriceCycle.currentBillStartDate()) >= 0
                    && Utils.compareWithTwoDates(invoice.getInvoiceStartDate(), repriceCycle.currentBillEndDate()) <= 0;
            if (!inRepriceCycle) {
                return Utils.DELETE_RENT_INVOICES_AFTER_DATE + Utils.dateToString(changeCycle.currentBillEndDate()) + " before changing the bed";
            }
            if (!PaymentStatus.PENDING.name().equalsIgnoreCase(invoice.getPaymentStatus())) {
                return Utils.CANNOT_CHANGE_BED_PAID_INVOICE_EXISTS;
            }
        }
        return null;
    }

    public void checkAndUpdateCurrentMonthInvoice(String customerId, String hostelId, Double rentAmount, BillingDates billingDates) {
        if (billingDates == null || billingDates.currentBillStartDate() == null || rentAmount == null) {
            return;
        }
        Date startDate = billingDates.currentBillStartDate();
        Date endDate = billingDates.currentBillEndDate();
        double newRent = Utils.roundOfDouble(rentAmount);

        InvoicesV1 currentInvoice = invoicesV1Repository.findCurrentRunningInvoice(customerId, startDate);

        if (currentInvoice == null) {
            Customers customers = customersService.getCustomerInformation(customerId);
            if (customers == null) {
                return;
            }
            InvoicesV1 invoicesV1 = new InvoicesV1();
            invoicesV1.setSubTotal(newRent);
            invoicesV1.setDeductionAmount(0.0);
            invoicesV1.setBasePrice(newRent);
            invoicesV1.setTotalAmount(newRent);
            invoicesV1.setPayableAmount(Utils.roundOffWithTwoDigit(newRent));
            invoicesV1.setInvoiceAmount(newRent);
            invoicesV1.setInvoiceStartDate(startDate);
            invoicesV1.setInvoiceEndDate(endDate);
            invoicesV1.setInvoiceDate(startDate);
            invoicesV1.setInvoiceType(InvoiceType.RENT.name());
            invoicesV1.setCustomerId(customerId);
            invoicesV1.setCustomerMobile(customers.getMobile());
            invoicesV1.setCustomerMailId(customers.getEmailId());
            invoicesV1.setInvoiceNumber(generateInvoiceNumber(hostelId, InvoiceType.RENT.name()));
            invoicesV1.setPaymentStatus(PaymentStatus.PENDING.name());
            invoicesV1.setPaidAmount(0.0);
            invoicesV1.setCreatedBy(authentication.getName());
            if (billingDates.dueDate() != null) {
                invoicesV1.setInvoiceDueDate(billingDates.dueDate());
            } else if (billingDates.dueDays() != null) {
                invoicesV1.setInvoiceDueDate(Utils.addDaysToDate(startDate, billingDates.dueDays() - 1));
            }
            invoicesV1.setGst(0.0);
            invoicesV1.setCgst(0.0);
            invoicesV1.setSgst(0.0);
            invoicesV1.setGstPercentile(0.0);
            invoicesV1.setCreatedAt(Utils.convertToTimeStamp(new Date()));
            invoicesV1.setInvoiceGeneratedDate(Utils.convertToTimeStamp(startDate));
            invoicesV1.setCancelled(false);
            invoicesV1.setInvoiceMode(InvoiceMode.AUTOMATIC.name());
            invoicesV1.setHostelId(hostelId);

            InvoiceItems invoiceItems = new InvoiceItems();
            invoiceItems.setInvoiceItem(com.smartstay.smartstay.ennum.InvoiceItems.RENT.name());
            invoiceItems.setAmount(newRent);
            invoiceItems.setInvoice(invoicesV1);

            List<InvoiceItems> listInvoiceItems = new ArrayList<>();
            listInvoiceItems.add(invoiceItems);
            invoicesV1.setInvoiceItems(listInvoiceItems);

            invoicesV1Repository.save(invoicesV1);
            return;
        }

        List<InvoiceItems> items = currentInvoice.getInvoiceItems();
        if (items == null) {
            items = new ArrayList<>();
            currentInvoice.setInvoiceItems(items);
        }
        InvoiceItems rentItem = items.stream()
                .filter(item -> com.smartstay.smartstay.ennum.InvoiceItems.RENT.name().equalsIgnoreCase(item.getInvoiceItem()))
                .findFirst()
                .orElse(null);
        double oldRent = rentItem != null && rentItem.getAmount() != null ? rentItem.getAmount() : 0.0;
        if (rentItem == null) {
            rentItem = new InvoiceItems();
            rentItem.setInvoiceItem(com.smartstay.smartstay.ennum.InvoiceItems.RENT.name());
            rentItem.setInvoice(currentInvoice);
            items.add(rentItem);
        }
        rentItem.setAmount(newRent);

        double difference = newRent - oldRent;
        double basePrice = (currentInvoice.getBasePrice() != null ? currentInvoice.getBasePrice() : 0.0) + difference;
        double subTotal = (currentInvoice.getSubTotal() != null ? currentInvoice.getSubTotal() : 0.0) + difference;
        double totalAmount = (currentInvoice.getTotalAmount() != null ? currentInvoice.getTotalAmount() : 0.0) + difference;

        currentInvoice.setBasePrice(Utils.roundOfDouble(basePrice));
        currentInvoice.setSubTotal(Utils.roundOfDouble(subTotal));
        currentInvoice.setTotalAmount(Utils.roundOfDouble(totalAmount));
        currentInvoice.setInvoiceAmount(Utils.roundOfDouble(totalAmount));
        currentInvoice.setPayableAmount(Utils.roundOffWithTwoDigit(totalAmount));

        double paidAmount = currentInvoice.getPaidAmount() != null ? currentInvoice.getPaidAmount() : 0.0;
        if (paidAmount <= 0) {
            currentInvoice.setPaymentStatus(PaymentStatus.PENDING.name());
        } else if (paidAmount >= totalAmount) {
            currentInvoice.setPaymentStatus(PaymentStatus.PAID.name());
        } else {
            currentInvoice.setPaymentStatus(PaymentStatus.PARTIAL_PAYMENT.name());
        }

        invoicesV1Repository.save(currentInvoice);
    }

    public List<InvoicesV1> findConsolidatedInvoicesByFilters(String hostelId, Set<String> customerIds,
                                                              List<String> paymentStatus, List<String> invoiceModes,
                                                              List<String> invoiceTypes, List<String> createdBy,
                                                              Date startDate, Date endDate, Double minPaidAmount,
                                                              Double maxPaidAmount, Double minOutstandingAmount,
                                                              Double maxOutstandingAmount) {
        return invoicesV1Repository
                .findConsolidatedInvoicesByFilters(hostelId, customerIds, paymentStatus,
                invoiceModes, invoiceTypes, createdBy, startDate, endDate, minPaidAmount,
                maxPaidAmount, minOutstandingAmount, maxOutstandingAmount);
    }
}
