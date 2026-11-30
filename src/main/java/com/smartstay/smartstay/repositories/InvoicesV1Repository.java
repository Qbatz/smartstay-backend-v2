package com.smartstay.smartstay.repositories;

import com.smartstay.smartstay.dao.InvoicesV1;
import com.smartstay.smartstay.dto.invoices.InvoiceCustomer;
import com.smartstay.smartstay.ennum.InvoiceType;
import com.smartstay.smartstay.responses.invoices.InvoiceSummary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Repository
public interface InvoicesV1Repository extends JpaRepository<InvoicesV1, String> {
    @Query("""
    SELECT i FROM InvoicesV1 i WHERE hostelId=:hostelId
    AND (:startDate IS NULL OR i.invoiceStartDate >= :startDate)
    AND (:endDate IS NULL OR i.invoiceEndDate <= :endDate)
    AND i.invoiceType in (:types) AND (:createdBy IS NULL OR i.createdBy in (:createdBy))
    AND (:mode IS NULL OR i.invoiceMode in (:mode))
    AND (:paymentStatus IS NULL OR i.paymentStatus in (:paymentStatus)) 
    AND ((:userId IS NOT NULL AND i.customerId IN (:userId)) OR :userId IS NULL AND (:searchKey IS NULL OR :searchKey IS NOT NULL AND LOWER(i.invoiceNumber) LIKE LOWER(CONCAT('%', :searchKey, '%')))) 
    ORDER BY i.invoiceStartDate DESC
    """)
    List<InvoicesV1> findAllInvoicesByHostelIdForInvoice(@Param("hostelId") String hostelId, @Param("startDate") Date startDate, @Param("endDate") Date endDate, @Param("types") List<String> types, @Param("createdBy") List<String> createdBy, @Param("mode") List<String> mode, @Param("paymentStatus") List<String> paymentStatus, @Param("userId") List<String> userId, @Param("searchKey") String searchKey);

    @Query("""
    SELECT i FROM InvoicesV1 i WHERE hostelId=:hostelId
    AND (:startDate IS NULL OR i.invoiceStartDate >= :startDate)
    AND (:endDate IS NULL OR i.invoiceEndDate <= :endDate)
    AND i.invoiceType in (:types) AND (:createdBy IS NULL OR i.createdBy in (:createdBy))
    AND (:mode IS NULL OR i.invoiceMode in (:mode))
    AND (:paymentStatus IS NULL OR i.paymentStatus in (:paymentStatus))
    AND (:userId IS NULL OR i.customerId IN (:userId)) ORDER BY i.invoiceStartDate DESC
    """)
    List<InvoicesV1> findAllInvoicesByHostelIdForBasicList(@Param("hostelId") String hostelId, @Param("startDate") Date startDate, @Param("endDate") Date endDate, @Param("types") List<String> types, @Param("createdBy") List<String> createdBy, @Param("mode") List<String> mode, @Param("paymentStatus") List<String> paymentStatus, @Param("userId") List<String> userId);

    @Query(value = """
            SELECT i FROM InvoicesV1 i WHERE hostelId=:hostelId
            AND (:startDate IS NULL OR DATE(i.invoiceStartDate) >= DATE(:startDate))
            AND (:endDate IS NULL OR DATE(i.invoiceEndDate) <= DATE(:endDate))
            AND (:types IS NULL OR i.invoiceType in (:types)) AND (:createdBy IS NULL OR i.createdBy in (:createdBy))
            AND (:mode IS NULL OR i.invoiceMode in (:mode))
            AND (:paymentStatus IS NULL OR i.paymentStatus in (:paymentStatus)) 
            AND ((:userId IS NOT NULL AND i.customerId IN (:userId)) OR :userId IS NULL AND (:searchKey IS NULL OR :searchKey IS NOT NULL AND LOWER(i.invoiceNumber) LIKE LOWER(CONCAT('%', :searchKey, '%')))) 
            ORDER BY i.invoiceStartDate DESC
            """, countQuery = """
                SELECT COUNT(DISTINCT i.invoiceId) FROM InvoicesV1 i WHERE hostelId=:hostelId
            AND (:startDate IS NULL OR DATE(i.invoiceStartDate) >= DATE(:startDate))
            AND (:endDate IS NULL OR DATE(i.invoiceEndDate) <= DATE(:endDate))
            AND (:types IS NULL OR i.invoiceType in (:types)) AND (:createdBy IS NULL OR i.createdBy in (:createdBy))
            AND (:mode IS NULL OR i.invoiceMode in (:mode))
            AND (:paymentStatus IS NULL OR i.paymentStatus in (:paymentStatus)) 
            AND ((:userId IS NOT NULL AND i.customerId IN (:userId)) OR :userId IS NULL AND (:searchKey IS NULL OR :searchKey IS NOT NULL AND LOWER(i.invoiceNumber) LIKE LOWER(CONCAT('%', :searchKey, '%')))) 
            AND (:userId IS NULL OR i.customerId IN (:userId)) ORDER BY i.invoiceStartDate DESC
            """)
    Page<InvoicesV1> findAllInvoicesByHostelId(@Param("hostelId") String hostelId, @Param("startDate") Date startDate, @Param("endDate") Date endDate, @Param("types") List<String> types, @Param("createdBy") List<String> createdBy, @Param("mode") List<String> mode, @Param("paymentStatus") List<String> paymentStatus, @Param("userId") List<String> userId, @Param("searchKey") String searchKey, Pageable pageable);

    @Query("""
            SELECT i FROM InvoicesV1 i WHERE hostelId=:hostelId
            AND (:startDate IS NULL OR DATE(i.invoiceStartDate) >= DATE(:startDate))
            AND (:endDate IS NULL OR DATE(i.invoiceEndDate) <= DATE(:endDate))
            AND (:types IS NULL OR i.invoiceType in (:types)) AND (:createdBy IS NULL OR i.createdBy in (:createdBy))
            AND (:mode IS NULL OR i.invoiceMode in (:mode))
            AND (:paymentStatus IS NULL OR i.paymentStatus in (:paymentStatus) AND (:isCancelled IS NULL OR i.isCancelled=:isCancelled)) 
            AND ((:userId IS NOT NULL AND i.customerId IN (:userId)) OR :userId IS NULL AND (:searchKey IS NULL OR :searchKey IS NOT NULL AND LOWER(i.invoiceNumber) LIKE LOWER(CONCAT('%', :searchKey, '%')))) 
            ORDER BY i.invoiceStartDate DESC
            """)
    List<InvoicesV1> findAllInvoicesByHostelId(@Param("hostelId") String hostelId,@Param("startDate") Date startDate, @Param("endDate") Date endDate, @Param("types") List<String> types, @Param("createdBy") List<String> createdBy, @Param("mode") List<String> mode, @Param("paymentStatus") List<String> paymentStatus, @Param("userId") List<String> userId, @Param("searchKey") String searchKey, @Param("isCancelled") Boolean isCancelled);

    @Query(value = """
            SELECT i FROM InvoicesV1 i WHERE hostelId=:hostelId
            AND (:endDate IS NULL OR DATE(i.invoiceStartDate) <= DATE(:endDate))
            AND (:startDate IS NULL OR DATE(i.invoiceStartDate) >= DATE(:startDate))
            AND (:customerIds IS NULL OR i.customerId IN (:customerIds))
            AND i.invoiceType in (:types) AND (:createdBy IS NULL OR i.createdBy in (:createdBy))
            AND (:mode IS NULL OR i.invoiceMode in (:mode))
            AND (:paymentStatus IS NULL OR i.paymentStatus in (:paymentStatus))
            AND (:minPaidAmount IS NULL OR i.paidAmount >= :minPaidAmount)
            AND (:maxPaidAmount IS NULL OR i.paidAmount <= :maxPaidAmount)
            AND (:minOutstandingAmount IS NULL OR (i.totalAmount - i.paidAmount) >= :minOutstandingAmount)
            AND (:maxOutstandingAmount IS NULL OR (i.totalAmount - i.paidAmount) <= :maxOutstandingAmount)
            ORDER BY i.invoiceStartDate DESC
            """, countQuery = """
            SELECT COUNT(DISTINCT i.invoiceId) FROM InvoicesV1 i WHERE hostelId=:hostelId
            AND (:endDate IS NULL OR DATE(i.invoiceStartDate) <= DATE(:endDate))
            AND (:startDate IS NULL OR DATE(i.invoiceStartDate) >= DATE(:startDate))
            AND (:customerIds IS NULL OR i.customerId IN (:customerIds))
            AND i.invoiceType in (:types) AND (:createdBy IS NULL OR i.createdBy in (:createdBy))
            AND (:mode IS NULL OR i.invoiceMode in (:mode))
            AND (:paymentStatus IS NULL OR i.paymentStatus in (:paymentStatus))
            AND (:minPaidAmount IS NULL OR i.paidAmount >= :minPaidAmount)
            AND (:maxPaidAmount IS NULL OR i.paidAmount <= :maxPaidAmount)
            AND (:minOutstandingAmount IS NULL OR (i.totalAmount - i.paidAmount) >= :minOutstandingAmount)
            AND (:maxOutstandingAmount IS NULL OR (i.totalAmount - i.paidAmount) <= :maxOutstandingAmount)
            ORDER BY i.invoiceStartDate DESC
            """)
    Page<InvoicesV1> findAllInvoicesByHostelIdForHostelId(@Param("hostelId") String hostelId, @Param("startDate") Date startDate, @Param("endDate") Date endDate, @Param("customerIds") List<String> customerIds, @Param("types") List<String> types, @Param("createdBy") List<String> createdBy, @Param("mode") List<String> mode, @Param("paymentStatus") List<String> paymentStatus, Double minPaidAmount, Double maxPaidAmount, Double minOutstandingAmount, Double maxOutstandingAmount, Pageable pageable);
    @Query(value = """
                SELECT * FROM invoicesv1
                WHERE hostel_id=:hostelId AND invoice_number LIKE CONCAT(:prefix, '%')
                ORDER BY CAST(SUBSTRING(invoice_number, LENGTH(:prefix) + 2) AS UNSIGNED) DESC
                LIMIT 1
            """, nativeQuery = true)
    InvoicesV1 findLatestInvoiceByPrefix(@Param("prefix") String prefix, @Param("hostelId") String hostelId);

    @Query(value = "SELECT * FROM invoicesv1 WHERE customer_id = :customerId ORDER BY invoice_start_date DESC LIMIT 1", nativeQuery = true)
    InvoicesV1 findLatestInvoiceByCustomerId(@Param("customerId") String customerId);

    @Query(value = "SELECT * FROM invoicesv1 WHERE customer_id = :customerId and (invoice_type='RENT' OR invoice_type='REASSIGN_RENT') ORDER BY invoice_start_date DESC LIMIT 1", nativeQuery = true)
    InvoicesV1 findLatestRentInvoiceByCustomerId(@Param("customerId") String customerId);

    @Query(value = """
            SELECT * FROM invoicesv1 WHERE customer_id = :customerId and invoice_type in ('RENT', 'REASSIGN_RENT') ORDER BY invoice_start_date
            """, nativeQuery = true)
    List<InvoicesV1> findAllRentInvoicesByCustomerId(@Param("customerId") String customerId);

    InvoicesV1 findByCustomerIdAndHostelIdAndInvoiceType(String customerId, String hostelId, String invoiceType);

    @Query("""
            SELECT i FROM InvoicesV1 i WHERE i.hostelId=:hostelId AND i.customerId=:customerId AND 
            i.invoiceType IN (:invoiceTypes)
            """)
    List<InvoicesV1> findByCustomerIdAndHostelIdAndInvoiceType(String customerId, String hostelId, List<String> invoiceTypes);

    List<InvoicesV1> findByHostelIdAndCustomerIdAndPaymentStatusNotIgnoreCaseAndIsCancelledFalse(String hostelId, String customerId, String paymentStatus);

    @Query(value = """
            SELECT * FROM invoicesv1 invc 
            WHERE invc.customer_id = :customerId 
              AND invc.invoice_type = 'RENT' 
              AND DATE(invc.invoice_end_date) >= DATE(:startDate) 
              AND DATE(invc.invoice_start_date) <= DATE(:endDate) 
              AND is_cancelled = false
            """, nativeQuery = true)
    List<InvoicesV1> findInvoiceByCustomerIdAndDate(@Param("customerId") String customerId, @Param("startDate") Date startDate, @Param("endDate") Date endDate);

    InvoicesV1 findByInvoiceNumberAndHostelId(String invoiceNumber, String hostelId);

    List<InvoicesV1> findByCustomerIdOrderByInvoiceStartDateDesc(String customerId);
    @Query("""
            SELECT i FROM InvoicesV1 i WHERE i.customerId=:customerId AND i.invoiceType IN (:invoiceTypes) 
            ORDER BY i.invoiceStartDate DESC
            """)
    List<InvoicesV1> findNonRetainerInvoiceByCustomerId(String customerId, List<String> invoiceTypes);

    @Query(value = """
            SELECT
                i.invoice_number AS invoiceNumber,
                i.total_amount AS totalAmount,
                DATE_FORMAT(i.invoice_start_date, '%d/%m/%Y') AS invoiceStartDate,
                i.invoice_type AS invoiceType
            FROM invoicesv1 i
            WHERE i.hostel_id = :hostelId
            AND i.invoice_id IN (:invoiceId)
            """, nativeQuery = true)
    List<InvoiceSummary> findInvoiceSummariesByHostelId(@Param("hostelId") String hostelId, @Param("invoiceId") List<String> invoiceId);

    List<InvoicesV1> findByCustomerIdAndInvoiceType(String customerId, String type);

    List<InvoicesV1> findByCustomerIdAndInvoiceTypeIn(String customerId, List<String> types);

    @Query("""
            SELECT i FROM InvoicesV1 i WHERE i.customerId=:customerId AND i.invoiceType='OTHER' AND 
            DATE(i.invoiceStartDate) <= DATE(:endDate) AND DATE(i.invoiceEndDate) >= DATE(:startDate) AND i.isCancelled=false
            """)
    List<InvoicesV1> findOtherInvoicesBasedOnDate(String customerId, Date startDate, Date endDate);

    @Query("""
            SELECT inv.customerId, inv.invoiceId FROM InvoicesV1 inv where (inv.paidAmount IS NULL OR inv.paidAmount<inv.totalAmount)
             and inv.invoiceDueDate<DATE(:todaysDate) and inv.customerId in (:customerIds) and inv.invoiceType IN ('RENT','REASSIGN_RENT', 'ADVANCE', 'ADDITIONAL_ADVANCE')
            """)
    List<InvoiceCustomer> findByCustomerIdAndBedIdsForDue(List<String> customerIds, Date todaysDate);

    @Query("""
            SELECT inv FROM InvoicesV1 inv where inv.hostelId=:hostelId AND inv.invoiceType='RENT' AND inv.paymentStatus in
            ('PARTIAL_PAYMENT', 'PENDING')
            """)
    List<InvoicesV1> findPendingInvoices(String hostelId);

    @Query(value = """
            SELECT * FROM invoicesv1 invc WHERE invc.customer_id=:customerId and DATE(invc.invoice_start_date) >= DATE(:startDate) AND invoice_type in ('RENT', 'REASSIGN_RENT') ORDER BY invc.invoice_start_date DESC LIMIT 1;
            """, nativeQuery = true)
    InvoicesV1 findCurrentRunningInvoice(@Param("customerId") String customerId, @Param("startDate") Date startDate);

    @Query(value = """
            SELECT * FROM `invoicesv1` WHERE customer_id=:customerId AND hostel_id=:hostelId AND DATE(invoice_start_date) < DATE(:startDate)
            AND payment_status in ('PENDING', 'PARTIAL_PAYMENT') AND (invoice_type='RENT' OR invoice_type='REASSIGN_RENT')
            """, nativeQuery = true)
    List<InvoicesV1> findOldRentalPendingInvoicesExcludeCurrentMonth(@Param("customerId") String customerId, @Param("hostelId") String hostelId, @Param("startDate") Date startDate);

    @Query(value = """
            SELECT * FROM invoicesv1 WHERE customer_id=:customerId AND hostel_id=:hostelId AND DATE(invoice_start_date) >= DATE(:startDate)
             AND  (invoice_type='RENT' OR invoice_type='REASSIGN_RENT') AND is_cancelled=false
            """, nativeQuery = true)
    List<InvoicesV1> findAllCurrentMonthInvoices(@Param("customerId") String customerId,
                                                 @Param("hostelId") String hostelId,
                                                 @Param("startDate") Date startDate
    );

    @Query("""
            SELECT i FROM InvoicesV1 i WHERE i.hostelId=:hostelId AND i.customerId=:customerId AND 
            i.invoiceType IN ('RENT', 'REASSIGN_RENT', 'ADDITIONAL_ADVANCE', 'OTHER') AND DATE(i.invoiceStartDate) <= DATE(:currentMonthStartDate)
            """)
    List<InvoicesV1> findAllInvoicesExceptCurrentMonth(String customerId, String hostelId, Date currentMonthStartDate);

    @Query("""
            SELECT i FROM InvoicesV1 i WHERE i.hostelId=:hostelId AND i.customerId=:customerId AND 
            i.invoiceType IN ('ADDITIONAL_ADVANCE', 'OTHER') AND DATE(i.invoiceStartDate) >= DATE(:currentMonthStartDate)
            """)
    List<InvoicesV1> findCurrentMonthOtherInvoices(String customerId, String hostelId, Date currentMonthStartDate);
    @Query(value = """
            SELECT * FROM invoicesv1 WHERE customer_id=:customerId AND hostel_id=:hostelId AND DATE(invoice_start_date) <= DATE(:startDate)
             AND  (invoice_type='RENT' OR invoice_type='REASSIGN_RENT')
            """, nativeQuery = true)
    List<InvoicesV1> findAllInvoicesFromDate(@Param("customerId") String customerId, @Param("hostelId") String hostelId, @Param("startDate") Date startDate);

    List<InvoicesV1> findByInvoiceIdIn(List<String> invoiceId);

    @Query(value = """
            SELECT * FROM invoicesv1 WHERE customer_id=:customerId AND hostel_id=:hostelId AND DATE(invoice_start_date) < DATE(:currentMonthStartDate) AND  (invoice_type='RENT' OR invoice_type='REASSIGN_RENT')
            """, nativeQuery = true)
    List<InvoicesV1> findAllRentalInvoicesExceptCurrentMonth(String customerId, String hostelId, Date currentMonthStartDate);

    @Query(value = """
            SELECT * FROM invoicesv1 i WHERE (i.customer_id, i.invoice_start_date) IN (SELECT customer_id, MAX(invoice_start_date)
                    FROM invoicesv1 WHERE customer_id IN :customerIds GROUP BY customer_id)
            """, nativeQuery = true)
    List<InvoicesV1> findLatestInvoicesByCustomerIds(@Param("customerIds") List<String> customerIds);

    @Query("""
            SELECT inv FROM InvoicesV1 inv WHERE inv.invoiceType='BOOKING' AND inv.isCancelled=true
            """)
    List<InvoicesV1> findAllBookingInvoices();

    @Query("""
            SELECT inv FROM InvoicesV1 inv WHERE inv.hostelId=:hostelId AND inv.customerId=:customerId AND 
            inv.invoiceType in ('BOOKING', 'ADVANCE') AND inv.paymentStatus IN ('PAID', 'PARTIAL_PAYMENT') AND 
            inv.isCancelled=false AND inv.balanceAmount > 0
            """)
    List<InvoicesV1> findAllAdvanceInvoices(String hostelId, String customerId);

    @Query("SELECT COUNT(i) FROM InvoicesV1 i WHERE i.hostelId = :hostelId")
    int countByHostelId(@Param("hostelId") String hostelId);

    @Query("SELECT COALESCE(SUM(i.totalAmount), 0) FROM InvoicesV1 i WHERE i.hostelId = :hostelId")
    Double sumTotalAmountByHostelId(@Param("hostelId") String hostelId);

    @Query("SELECT COUNT(i) FROM InvoicesV1 i WHERE i.hostelId = :hostelId AND DATE(i.invoiceStartDate) >= DATE(:startDate) AND DATE(i.invoiceStartDate) <= DATE(:endDate)")
    int countByHostelIdAndDateRange(@Param("hostelId") String hostelId, @Param("startDate") Date startDate, @Param("endDate") Date endDate);

    @Query("SELECT COALESCE(SUM(i.totalAmount), 0) FROM InvoicesV1 i WHERE i.hostelId = :hostelId AND i.invoiceType != :invoiceType AND DATE(i.invoiceStartDate) >= DATE(:startDate) AND DATE(i.invoiceStartDate) <= DATE(:endDate) AND i.isCancelled=false")
    Double sumTotalAmountByHostelIdAndDateRangeExcludingSettlement(@Param("hostelId") String hostelId, @Param("invoiceType") String invoiceType, @Param("startDate") Date startDate, @Param("endDate") Date endDate);

    @Query("SELECT COALESCE(SUM(i.paidAmount), 0) FROM InvoicesV1 i WHERE i.hostelId = :hostelId AND i.invoiceType != :invoiceType AND DATE(i.invoiceStartDate) >= DATE(:startDate) AND DATE(i.invoiceStartDate) <= DATE(:endDate)")
    Double sumPaidAmountByHostelIdAndDateRangeExcludingSettlement(@Param("hostelId") String hostelId, @Param("invoiceType") String invoiceType, @Param("startDate") Date startDate, @Param("endDate") Date endDate);

    @Query("""
            SELECT i FROM InvoicesV1 i
            WHERE i.hostelId = :hostelId
            AND i.invoiceType != 'SETTLEMENT'
            AND (:startDate IS NULL OR DATE(i.invoiceStartDate) >= DATE(:startDate))
            AND (:customerIds IS NULL OR i.customerId IN :customerIds)
            AND (:endDate IS NULL OR DATE(i.invoiceStartDate) <= DATE(:endDate))
            AND (:paymentStatus IS NULL OR i.paymentStatus in (:paymentStatus))
            AND (:invoiceModes IS NULL OR i.invoiceMode IN :invoiceModes)
            AND (:invoiceTypes IS NULL OR i.invoiceType IN :invoiceTypes)
            AND (:createdBy IS NULL OR i.createdBy IN :createdBy)
            AND (:minPaidAmount IS NULL OR i.paidAmount >= :minPaidAmount)
            AND (:maxPaidAmount IS NULL OR i.paidAmount <= :maxPaidAmount)
            AND (:minOutstandingAmount IS NULL OR (i.totalAmount - i.paidAmount) >= :minOutstandingAmount)
            AND (:maxOutstandingAmount IS NULL OR (i.totalAmount - i.paidAmount) <= :maxOutstandingAmount)
            ORDER BY i.invoiceStartDate DESC
            """)
    List<InvoicesV1> findInvoicesByFilters(@Param("hostelId") String hostelId,
                                           @Param("startDate") Date startDate,
                                           @Param("endDate") Date endDate,
                                           @Param("customerIds") List<String> customerId,
                                           @Param("paymentStatus") List<String> paymentStatus,
                                           @Param("invoiceModes") List<String> invoiceModes,
                                           @Param("invoiceTypes") List<String> invoiceTypes,
                                           @Param("createdBy") List<String> createdBy,
                                           @Param("minPaidAmount") Double minPaidAmount,
                                           @Param("maxPaidAmount") Double maxPaidAmount,
                                           @Param("minOutstandingAmount") Double minOutstandingAmount,
                                           @Param("maxOutstandingAmount") Double maxOutstandingAmount
    );

    @Query(value = """
            SELECT DISTINCT created_by
            FROM invoicesv1
            WHERE hostel_id = :hostelId
            AND invoice_type != 'SETTLEMENT'
            """, nativeQuery = true)
    List<String> findDistinctCreatedBy(@Param("hostelId") String hostelId);

    @Query("""
            SELECT inv FROM InvoicesV1 inv WHERE inv.invoiceType='SETTLEMENT' AND inv.hostelId=:hostelId AND
            DATE(inv.invoiceStartDate) >=DATE(:startDate) AND DATE(inv.invoiceEndDate)<=DATE(:endDate)
            """)
    List<InvoicesV1> findSettlementByHostelIdAndStartDateAndEndDate(String hostelId, Date startDate, Date endDate);

    @Query("""
            SELECT inv FROM InvoicesV1 inv WHERE inv.hostelId=:hostelId AND
            DATE(inv.invoiceStartDate) >=DATE(:startDate) AND DATE(inv.invoiceEndDate)<=DATE(:endDate) AND
            inv.invoiceType IN (:invoiceTypes) AND inv.isCancelled = false
            """)
    List<InvoicesV1> findInvoiceByHostelIdAndStartDateAndEndDate(String hostelId, Date startDate, Date endDate, List<String> invoiceTypes);

    @Query(value = """
            SELECT * FROM invoicesv1 where invoice_type='BOOKING' and paid_amount>total_amount;
            """, nativeQuery = true)
    List<InvoicesV1> findBookingAmountGreaterThanPaidAmount();

    @Query("SELECT i.invoiceId FROM InvoicesV1 i WHERE i.hostelId = :hostelId AND i.invoiceType IN :invoiceTypes")
    List<String> findInvoiceIdsByHostelIdAndTypeIn(@Param("hostelId") String hostelId, @Param("invoiceTypes") List<String> invoiceTypes);

    @Query("""
            SELECT invc FROM InvoicesV1 invc WHERE invc.invoiceType='BOOKING' AND invc.paymentStatus='CANCELLED'
            """)
    List<InvoicesV1> findBookingInvoiceWithCancelledPayment();

    @Query("""
            SELECT inv FROM InvoicesV1 inv WHERE inv.invoiceType='BOOKING' AND inv.paymentStatus='CANCELLED'
            """)
    List<InvoicesV1> findCancelledBooking();

    @Query("""
            SELECT i FROM InvoicesV1 i WHERE i.invoiceType = 'BOOKING' AND i.paymentStatus='PAID' AND i.isCancelled=false AND 
            i.hostelId=:hostelId AND i.customerId=:customerId
             """)
    InvoicesV1 findBookingInvoice(String hostelId, String customerId);

    @Query("""
            SELECT COUNT(i) as totalInvoiceGenerated, SUM(i.totalAmount) as totalInvoiced, SUM(i.paidAmount) as totalPaid
            FROM InvoicesV1 i
            WHERE i.hostelId = :hostelId AND i.isCancelled = false
            AND (:startDate IS NULL OR DATE(i.invoiceStartDate) >= DATE(:startDate))
            AND (:endDate IS NULL OR DATE(i.invoiceStartDate) <= DATE(:endDate)) 
            AND i.invoiceType in ('RENT', 'REASSIGN_RENT', 'OTHER', 'EB')
            """)
    Map<String, Object> getBillingSummary(@Param("hostelId") String hostelId, @Param("startDate") Date startDate, @Param("endDate") Date endDate);

    @Query(value = """
            SELECT i.invoice_id as invoiceId, i.invoice_number as invoiceNumber, CONCAT(cus.first_name, ' ', cus.last_name) as customerName, i.total_amount as totalAmount, i.paid_amount as paidAmount, i.invoice_due_date as dueDate, i.payment_status as status
            FROM invoicesv1 i
            LEFT JOIN customers cus ON i.customer_id = cus.customer_id
            WHERE i.hostel_id = :hostelId AND i.payment_status IN ('PENDING', 'PARTIAL_PAYMENT') AND i.is_cancelled = false
            ORDER BY i.invoice_due_date ASC
            """, nativeQuery = true)
    List<java.util.Map<String, Object>> findOverdueInvoices(@Param("hostelId") String hostelId, org.springframework.data.domain.Pageable pageable);

    @Query("""
            SELECT i
            FROM InvoicesV1 i
            WHERE i.hostelId = :hostelId
            AND i.paymentStatus IN ('PENDING', 'PARTIAL_PAYMENT')
            AND i.isCancelled = false
            AND i.invoiceDueDate < :today
            ORDER BY i.invoiceDueDate ASC
            """)
    List<InvoicesV1> findTopOverdueInvoices(@Param("hostelId") String hostelId, @Param("today") Date today, Pageable pageable);

    @Query("""
            SELECT SUM(i.paidAmount)
            FROM InvoicesV1 i
            WHERE i.hostelId = :hostelId AND i.isCancelled = false
            AND (:startDate IS NULL OR DATE(i.invoiceStartDate) >= DATE(:startDate))
            AND (:endDate IS NULL OR DATE(i.invoiceStartDate) <= DATE(:endDate))
            """)
    Double getTotalPaidAmount(@Param("hostelId") String hostelId, @Param("startDate") java.util.Date startDate, @Param("endDate") java.util.Date endDate);

    @Query("""
            SELECT inv FROM InvoicesV1 inv WHERE (inv.invoiceType='RENT' OR inv.invoiceType='REASSIGN_RENT') 
            AND (inv.paymentStatus='PENDING' OR inv.paymentStatus='PARTIAL_PAYMENT') AND inv.isCancelled=false 
            AND DATE(inv.invoiceDueDate) > DATE(:todaysDate)
            """)
    List<InvoicesV1> findInvoicesHavingDueDate(Date todaysDate);

    @Query("""
            SELECT SUM(i.totalAmount)
            FROM InvoicesV1 i
            WHERE i.hostelId = :hostelId AND i.invoiceType = 'ADVANCE' AND i.isCancelled = false
            """)
    Double getTotalAdvanceAmount(@Param("hostelId") String hostelId);

    @Query("""
            SELECT SUM(i.balanceAmount)
            FROM InvoicesV1 i
            WHERE i.hostelId = :hostelId AND i.invoiceType = 'ADVANCE' AND i.isCancelled = false
            AND i.paymentStatus IN ('PAID', 'PARTIAL_PAYMENT')
            """)
    Double getAdvanceHoldingAmount(@Param("hostelId") String hostelId);

    @Query("""
            SELECT SUM(i.paidAmount)
            FROM InvoicesV1 i
            WHERE i.hostelId = :hostelId AND i.isCancelled = false
            AND (:startDate IS NULL OR DATE(i.invoiceStartDate) >= DATE(:startDate))
            AND (:endDate IS NULL OR DATE(i.invoiceStartDate) <= DATE(:endDate))
            AND i.paymentStatus IN ('PAID', 'PARTIAL_PAYMENT')
            """)
    Double getTotalPaidAmountIncludePartial(@Param("hostelId") String hostelId, @Param("startDate") java.util.Date startDate, @Param("endDate") java.util.Date endDate);

    @Query("""
            SELECT SUM(i.paidAmount)
            FROM InvoicesV1 i
            WHERE i.hostelId = :hostelId AND i.invoiceType = 'SETTLEMENT' AND i.paymentStatus in ('REFUNDED', 'PARTIAL_REFUND') AND i.isCancelled = false
            AND (:startDate IS NULL OR DATE(i.invoiceStartDate) >= DATE(:startDate))
            AND (:endDate IS NULL OR DATE(i.invoiceStartDate) <= DATE(:endDate))
            """)
    Double getRefundedAmount(@Param("hostelId") String hostelId, @Param("startDate") Date startDate, @Param("endDate") Date endDate);

    @Query("SELECT i FROM InvoicesV1 i WHERE i.customerId = :customerId AND i.invoiceType IN :invoiceTypes")
    List<InvoicesV1> findInvoicesByCustomerIdAndTypeIn(@Param("customerId") String customerId, @Param("invoiceTypes") List<String> invoiceTypes);

    @Query("SELECT i FROM InvoicesV1 i WHERE i.customerId = :customerId AND i.invoiceType IN :invoiceTypes AND DATE(i.invoiceStartDate) >= DATE(:startDate) AND DATE(i.invoiceEndDate) <= DATE(:endDate)")
    List<InvoicesV1> findInvoicesByCustomerIdAndTypeInAndDate(@Param("customerId") String customerId, @Param("invoiceTypes") List<String> invoiceTypes, @Param("startDate") Date startDate, @Param("endDate") Date endDate);


    @Query("SELECT i FROM InvoicesV1 i WHERE i.customerId = :customerId AND i.invoiceType IN :invoiceTypes AND DATE(i.invoiceStartDate) < DATE(:startDate)")
    List<InvoicesV1> findInvoicesByCustomerIdAndTypeInAndDate1(@Param("customerId") String customerId, @Param("invoiceTypes") List<String> invoiceTypes, @Param("startDate") Date startDate);

    @Query("""
            SELECT i FROM InvoicesV1 i WHERE i.customerId = :customerId AND i.invoiceType IN :invoiceTypes AND DATE(i.invoiceStartDate) < DATE(:currentMonth) 
            AND i.isCancelled=false AND i.paymentStatus != 'PAID'
            """)
    List<InvoicesV1> findOldMonthPendingInvoices(String customerId, Date currentMonth, List<String> invoiceTypes);

    @Query("""
            SELECT i FROM InvoicesV1 i WHERE i.customerId =:customerId AND i.invoiceType IN :invoiceTypes 
            AND i.paymentStatus IN ('PENDING', 'PARTIAL_PAYMENT') 
            AND i.isCancelled=false AND DATE(i.invoiceStartDate) >= DATE(:currentMonth)
            """)
    List<InvoicesV1> findCurrentMonthOtherInvoices(String customerId, Date currentMonth, List<String> invoiceTypes);

    @Query("""
            SELECT i FROM InvoicesV1 i WHERE i.customerId = :customerId AND i.invoiceType='ADVANCE'
            """)
    InvoicesV1 findAdvanceInvoiceByCustomerId(String customerId);

    @Query("""
            SELECT i FROM InvoicesV1 i WHERE i.customerId = :customerId AND i.invoiceType='ADDITIONAL_ADVANCE'
            """)
    List<InvoicesV1> findAdditionalAdvanceInvoiceByCustomerId(String customerId);

    @Query("""
            SELECT i FROM InvoicesV1 i WHERE i.customerId = :customerId AND i.invoiceType IN ('ADDITIONAL_ADVANCE', 'ADVANCE')
            """)
    List<InvoicesV1> findAllAdvanceInvoices(String customerId);
    @Query("""
            SELECT i FROM InvoicesV1 i WHERE i.customerId=:customerId AND i.invoiceType='OTHER' AND i.isCancelled=false
            """)
    List<InvoicesV1> findUnpaidOtherInvoices(String customerId);

    List<InvoicesV1> findAllByCustomerIdAndInvoiceTypeInAndIsCancelledFalse(String customerId, Set<String> invoiceTypes);

    @Query("""
            SELECT i FROM InvoicesV1 i WHERE i.hostelId=:hostelId AND i.customerId=:customerId AND i.invoiceType IN (:invoiceTypes) 
            AND i.isCancelled=false AND i.balanceAmount > 0
            """)
    List<InvoicesV1> findRetainerInvoicesByCustomerId(String hostelId, String customerId, List<String> invoiceTypes);

    @Query("""
            SELECT i FROM InvoicesV1 i WHERE i.hostelId=:hostelId AND i.invoiceType IN (:invoiceTypes) 
            AND i.isCancelled=false AND i.balanceAmount > 0
            """)
    List<InvoicesV1> findRetainerInvoicesByHostelId(String hostelId, List<String> invoiceTypes);
    @Query(value = """
            SELECT i FROM InvoicesV1 i, BookingsV1 b, Rooms r  WHERE i.customerId = b.customerId AND r.roomId = b.roomId AND 
            i.hostelId=:hostelId AND 
            i.customerId IN (:customerIds) AND i.invoiceType IN (:invoiceTypes) AND 
            i.paymentStatus in ('PAID', 'PARTIAL_PAYMENT') AND i.isCancelled=false AND 
            (:startDate IS NULL OR DATE(i.invoiceStartDate) >= DATE(:startDate)) AND 
            (:endDate IS NULL OR DATE(i.invoiceStartDate) <= DATE(:endDate)) AND 
            (:minAmount IS NULL OR i.balanceAmount >= :minAmount) AND 
            (:maxAmount IS NULL OR i.balanceAmount <= :maxAmount) AND 
            (:status IS NULL OR (:status = 'AVAILABLE' AND i.balanceAmount=(i.totalAmount - COALESCE(i.deductionAmount, 0)))
            OR (:status = 'PARTIALLY_REDEEMED' AND i.balanceAmount > 0 AND i.balanceAmount < (i.totalAmount - COALESCE(i.deductionAmount, 0))) 
            OR (:status = 'FULLY_REDEEMED' AND i.balanceAmount = 0)
            ) 
            ORDER BY b.floorId ASC, r.roomId ASC
            """)
    List<InvoicesV1> findPaidAdvanceInvoicesForRedemption(String hostelId, List<String> customerIds, List<String> invoiceTypes, String status, Date startDate, Date endDate, Integer minAmount, Integer maxAmount);

    @Query(value = """
            SELECT i FROM InvoicesV1 i, BookingsV1 b, Rooms r, Beds bed, Floors f  WHERE b.customerId = i.customerId AND 
            bed.bedId = b.bedId AND r.roomId = b.roomId AND f.floorId = b.floorId AND 
            i.hostelId=:hostelId AND 
            i.customerId IN (:customerIds) AND i.invoiceType IN (:invoiceTypes) AND 
            i.paymentStatus in ('PAID', 'PARTIAL_PAYMENT') AND i.isCancelled=false AND 
            (:startDate IS NULL OR DATE(i.invoiceStartDate) >= DATE(:startDate)) AND 
            (:endDate IS NULL OR DATE(i.invoiceStartDate) <= DATE(:endDate)) AND 
            (:status IS NULL OR (:status = 'AVAILABLE' AND i.balanceAmount=(i.totalAmount - COALESCE(i.deductionAmount, 0)))
            OR (:status = 'PARTIALLY_REDEEMED' AND i.balanceAmount > 0 AND i.balanceAmount < (i.totalAmount - COALESCE(i.deductionAmount, 0))) 
            OR (:status = 'FULLY_REDEEMED' AND i.balanceAmount = 0)
            ) AND 
            (:minAmount IS NULL OR i.balanceAmount >= :minAmount) AND 
            (:maxAmount IS NULL OR i.balanceAmount <= :maxAmount)
            ORDER BY f.floorId ASC, r.roomId ASC, bed.bedId ASC
            """, countQuery = """
            SELECT COUNT(DISTINCT i.invoiceId) FROM InvoicesV1 i WHERE 
            i.hostelId=:hostelId AND 
            i.customerId IN (:customerIds) AND i.invoiceType IN (:invoiceTypes) AND 
            i.paymentStatus in ('PAID', 'PARTIAL_PAYMENT') AND i.isCancelled=false AND 
            (:startDate IS NULL OR DATE(i.invoiceStartDate) >= DATE(:startDate)) AND 
            (:endDate IS NULL OR DATE(i.invoiceStartDate) <= DATE(:endDate)) AND 
            (:status IS NULL OR (:status = 'AVAILABLE' AND i.balanceAmount=(i.totalAmount - COALESCE(i.deductionAmount, 0)))
            OR (:status = 'PARTIALLY_REDEEMED' AND i.balanceAmount > 0 AND i.balanceAmount < (i.totalAmount - COALESCE(i.deductionAmount, 0))) 
            OR (:status = 'FULLY_REDEEMED' AND i.balanceAmount = 0)
            ) AND 
            (:minAmount IS NULL OR i.balanceAmount >= :minAmount) AND 
            (:maxAmount IS NULL OR i.balanceAmount <= :maxAmount) 
            """)
    Page<InvoicesV1> findPaidAdvanceInvoicesForRedemption(String hostelId, List<String> customerIds, List<String> invoiceTypes,  Date startDate, Date endDate, String status, Integer minAmount, Integer maxAmount, Pageable pageable);

    @Query("""
            SELECT i FROM InvoicesV1 i WHERE i.hostelId=:hostelId AND i.customerId=:customerId AND 
            i.isCancelled=false AND i.paymentStatus IN ('PENDING', 'PARTIAL_PAYMENT') AND 
            i.invoiceType IN ('RENT', 'REASSIGN_RENT', 'ADVANCE', 'ADDITIONAL_ADVANCE', 'OTHER')
            """)
    List<InvoicesV1> findPendingByHostelIdAndCustomerId(String hostelId, String customerId);

    @Query("""
            SELECT i FROM InvoicesV1 i
            WHERE i.customerId = :customerId
                AND i.invoiceType IN ('RENT', 'REASSIGN_RENT', 'ADVANCE', 'OTHER', 'ADDITIONAL_ADVANCE', 'EB')
                AND i.paymentStatus IN ('PENDING', 'PARTIAL_PAYMENT')
                AND i.isCancelled = false
            """)
    List<InvoicesV1> findUnpaidInvoices(String customerId);

    @Query("""
                SELECT i
                FROM InvoicesV1 i
                WHERE i.hostelId = :hostelId
                  AND (LOWER(i.invoiceNumber) LIKE LOWER(CONCAT('%', :invoiceNumber, '%')) 
                  OR (:customerIds IS NULL OR i.customerId IN :customerIds)) 
                  AND (:invoiceType IS NULL OR i.invoiceType IN :invoiceType)
            """)
    List<InvoicesV1> findByHostelIdAndInvoiceNumberContainingIgnoreCaseAndInvoiceTypeIn(String hostelId, String invoiceNumber, List<String> invoiceType, List<String> customerIds);

    @Query("""
            SELECT i
            FROM InvoicesV1 i
            WHERE i.customerId IN :customerIds
              AND i.invoiceType IN ('RENT', 'REASSIGN_RENT', 'ADVANCE')
              AND i.paymentStatus IN ('PENDING', 'PARTIAL_PAYMENT')
              AND i.isCancelled = false
            """)
    List<InvoicesV1> findUnpaidInvoicesByCustomerIds(@Param("customerIds") List<String> customerIds);


    @Query("""
            SELECT i
            FROM InvoicesV1 i
            WHERE i.hostelId = :hostelId
              AND i.customerId IN :customerIds
              AND (i.paymentStatus IS NULL OR i.paymentStatus <> :paidStatus)
              AND i.isCancelled = false
            ORDER BY i.invoiceDate DESC
            """)
    List<InvoicesV1> findOutstandingInvoicesByCustomerIds(@Param("hostelId") String hostelId,
                                                          @Param("customerIds") List<String> customerIds,
                                                          @Param("paidStatus") String paidStatus);

    @Query("""
            SELECT i FROM InvoicesV1 i WHERE i.hostelId=:hostelId AND i.invoiceType IN ('AMOUNT_HOLDING', 'EB_HOLDING') 
            ORDER BY i.createdAt DESC LIMIT 1
            """)
    InvoicesV1 findByAdvanceHoldingByHostelId(String hostelId);

    @Query("""
            SELECT i FROM InvoicesV1 i WHERE i.invoiceType='BOOKING' AND i.paymentStatus='CANCELLED' AND i.isCancelled=FALSE
            """)
    List<InvoicesV1> findCancelledInvoices();
    @Query("""
            SELECT i FROM InvoicesV1 i WHERE i.isCancelled=TRUE
            """)
    List<InvoicesV1> findAllCancelledInvoice();
    @Query("""
            SELECT i FROM InvoicesV1 i WHERE i.invoiceType='SETTLEMENT'
            """)
    List<InvoicesV1> findAllSettlementInvoices();
    @Query("""
            SELECT i FROM InvoicesV1 i WHERE i.customerId=:customerId AND i.invoiceType IN (:invoiceTypes) 
            AND i.balanceAmount > 0 AND i.isCancelled=false
            """)
    List<InvoicesV1> findRetainersByCustomerIdAndInvoiceTypes(String customerId, List<String> invoiceTypes);

    @Query(value = """
            SELECT i FROM InvoicesV1 i WHERE hostelId=:hostelId 
            AND (:startDate IS NULL OR DATE(i.invoiceStartDate) >= DATE(:startDate)) 
            AND (:endDate IS NULL OR DATE(i.invoiceEndDate) <= DATE(:endDate)) 
            AND (:types IS NULL OR i.invoiceType in (:types)) AND (:createdBy IS NULL OR i.createdBy in (:createdBy)) 
            AND ((:userId IS NOT NULL AND i.customerId IN (:userId)) OR :userId IS NULL AND (:searchKey IS NULL OR :searchKey IS NOT NULL AND LOWER(i.invoiceNumber) LIKE LOWER(CONCAT('%', :searchKey, '%')))) 
            ORDER BY i.invoiceStartDate DESC
            """, countQuery = """
            SELECT i FROM InvoicesV1 i WHERE hostelId=:hostelId 
            AND (:startDate IS NULL OR DATE(i.invoiceStartDate) >= DATE(:startDate)) 
            AND (:endDate IS NULL OR DATE(i.invoiceEndDate) <= DATE(:endDate)) 
            AND (:types IS NULL OR i.invoiceType in (:types)) AND (:createdBy IS NULL OR i.createdBy in (:createdBy)) 
            AND ((:userId IS NOT NULL AND i.customerId IN (:userId)) OR :userId IS NULL AND (:searchKey IS NULL OR :searchKey IS NOT NULL AND LOWER(i.invoiceNumber) LIKE LOWER(CONCAT('%', :searchKey, '%')))) 
            ORDER BY i.invoiceStartDate DESC
            """)
    Page<InvoicesV1> findRetainerBasicList(String hostelId, List<String> userId, String searchKey, List<String> types, Date startDate, Date endDate, List<String> createdBy, Pageable pageable);

    /**
     * this is for updating joining date for postpaid hostels
     * @param customerId
     * @param currentMonthStartDate
     * @return
     */
    @Query("""
            SELECT i FROM InvoicesV1 i WHERE i.customerId=:customerId 
            AND i.invoiceType IN ('RENT', 'REASSIGN_RENT') 
            AND DATE(i.invoiceStartDate) <= DATE(:currentMonthStartDate) 
            """)
    List<InvoicesV1> findOldMonthInvoices(String customerId, Date currentMonthStartDate);

    @Query("""
            SELECT i FROM InvoicesV1 i WHERE i.hostelId=:hostelId AND i.invoiceType IN (:invoiceTypes) AND
            DATE(i.invoiceStartDate) <= DATE(:endDate) AND DATE(i.invoiceEndDate) >= DATE(:startDate) AND isCancelled=false
            """)
    List<InvoicesV1> findByHostelIdAndInvoiceTypeInAndDate(String hostelId, List<String> invoiceTypes, Date startDate, Date endDate);
    @Query("""
            SELECT i FROM InvoicesV1 i WHERE i.hostelId=:hostelId AND (:invoiceIds IS NULL OR i.invoiceId IN :invoiceIds) 
            AND (:invoiceType IS NULL OR i.invoiceType IN :invoiceType)
            """)
    List<InvoicesV1> findByInvoiceIdAndInvoiceType(String hostelId, List<String> invoiceIds, List<String> invoiceType);

    @Query("""
            SELECT i FROM InvoicesV1 i WHERE i.customerId=:customerId AND i.invoiceType IN ('ADVANCE', 'ADDITIONAL_ADVANCE') 
            AND i.invoiceId IN (:invoiceIds)
            """)
    List<InvoicesV1> findAdvanceInvoicesByInvoiceList(String customerId, List<String> invoiceIds);

    @Query("""
            SELECT i FROM InvoicesV1 i WHERE i.hostelId=:hostelId AND i.invoiceMode='RECURRING'
            """)
    List<InvoicesV1> findRecurringInvoices(String hostelId);

    @Query("""
            SELECT i FROM InvoicesV1 i
            WHERE i.hostelId = :hostelId
            AND i.invoiceType != 'SETTLEMENT'
            AND (:customerIds IS NULL OR i.customerId IN :customerIds)
            AND (:paymentStatus IS NULL OR i.paymentStatus in (:paymentStatus))
            AND (:invoiceModes IS NULL OR i.invoiceMode IN :invoiceModes)
            AND (:invoiceTypes IS NULL OR i.invoiceType IN :invoiceTypes)
            AND (:createdBy IS NULL OR i.createdBy IN :createdBy)
            AND (:startDate IS NULL OR DATE(i.invoiceStartDate) >= DATE(:startDate))
            AND (:endDate IS NULL OR DATE(i.invoiceStartDate) <= DATE(:endDate))
            AND (:minPaidAmount IS NULL OR i.paidAmount >= :minPaidAmount)
            AND (:maxPaidAmount IS NULL OR i.paidAmount <= :maxPaidAmount)
            AND (:minOutstandingAmount IS NULL OR (i.totalAmount - i.paidAmount) >= :minOutstandingAmount)
            AND (:maxOutstandingAmount IS NULL OR (i.totalAmount - i.paidAmount) <= :maxOutstandingAmount)
            ORDER BY i.invoiceStartDate DESC
            """)
    List<InvoicesV1> findConsolidatedInvoicesByFilters(@Param("hostelId") String hostelId,
                                                       @Param("customerIds") Set<String> customerIds,
                                                       @Param("paymentStatus") List<String> paymentStatus,
                                                       @Param("invoiceModes") List<String> invoiceModes,
                                                       @Param("invoiceTypes") List<String> invoiceTypes,
                                                       @Param("createdBy") List<String> createdBy,
                                                       @Param("startDate") Date startDate,
                                                       @Param("endDate") Date endDate,
                                                       @Param("minPaidAmount") Double minPaidAmount,
                                                       @Param("maxPaidAmount") Double maxPaidAmount,
                                                       @Param("minOutstandingAmount") Double minOutstandingAmount,
                                                       @Param("maxOutstandingAmount") Double maxOutstandingAmount);
}