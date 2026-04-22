package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.InvoiceDetailsEntity;

@Repository
public interface InvoiceDetailsRepo extends JpaRepository<InvoiceDetailsEntity, Long> {

//	List<InvoiceDetailsEntity> findByInvoiceHeaderId(Long id);
	List<InvoiceDetailsEntity> findByInvoiceHeader_InvoiceHeaderId(Long invoiceHeaderId);

}
