package com.rytways.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.model.MakePaymentEntity;

@Repository
public interface MakePaymentRepo extends JpaRepository<MakePaymentEntity, Long> {
//	List<MakePaymentEntity> findByExpenseId(long expenseId);
//	List<MakePaymentEntity> findByReferenceIdAndPaymentType(Long refrenceId, String paymentType);
	List<MakePaymentEntity> findByPaymentType(String type);

//	List<MakePaymentEntity> findByInvoiceHeaderIdAndPaymentType(Long headerId, String paymentType);

	List<MakePaymentEntity> findByReferenceIdAndPaymentType(Long headerId, String paymentType);

//	void deleteByReferenceIdAndPaymentType(Long referenceId, String paymentType);

//	MakePaymentEntity findByReferenceId(Long refrenceId);

//	void deleteByReferenceId(Long referenceId);

	@Query("SELECT SUM(m.tds) FROM MakePaymentEntity m JOIN InvoiceHeaderEntity i ON m.referenceId = i.invoiceHeaderId WHERE i.typeOfInvoiceHeader = :type")
	BigDecimal getTotalTdsByType(@Param("type") String type);

	@Query("SELECT SUM(m.paidAmount) FROM MakePaymentEntity m JOIN InvoiceHeaderEntity i ON m.referenceId = i.invoiceHeaderId WHERE i.typeOfInvoiceHeader = :type")
	BigDecimal getTotalPaidAmountByType(@Param("type") String type);

	@Query("SELECT SUM(m.balanceAmount) FROM MakePaymentEntity m JOIN InvoiceHeaderEntity i ON m.referenceId = i.invoiceHeaderId  WHERE i.typeOfInvoiceHeader = :type")
	BigDecimal getTotalBalanceByType(@Param("type") String type);
}
