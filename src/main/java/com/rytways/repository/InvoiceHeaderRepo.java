package com.rytways.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.model.InvoiceHeaderEntity;

@Repository
public interface InvoiceHeaderRepo extends JpaRepository<InvoiceHeaderEntity, Long> {
	boolean existsByInvoiceNo(String invoiceNo);

	List<InvoiceHeaderEntity> findByTypeOfInvoiceHeader(String typeOfInvoiceHeader);

	@Query("SELECT SUM(p.netTotal) FROM InvoiceHeaderEntity i JOIN i.paymentDetails p WHERE i.typeOfInvoiceHeader = :type")
	BigDecimal getTotalByInvoiceType(@Param("type") String type);

//	List<InvoiceHeaderEntity> findByTypeOfInvoiceDetails(String typeOfInvoiceDetails);
}
