package com.rytways.model;

import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class PaymentDetailsEntity extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long paymentDetailsId;

	private BigDecimal grossAmount;
	private BigDecimal cgst;
	private BigDecimal sgst;
	private BigDecimal igst;
	private BigDecimal totalGst;
	private BigDecimal netTotal;
	private BigDecimal balanceAmount;
	private BigDecimal advance;
	private BigDecimal utilizedAmount;

	private String typeofPaymentDetails;

	@Column(name = "invoice_header_id", insertable = false, updatable = false)
	private Long invoiceHeaderId;

	@OneToOne(fetch = FetchType.EAGER)
	@JsonIgnore
	@JoinColumn(name = "invoice_header_id", unique = true, nullable = false)
	private InvoiceHeaderEntity invoiceHeader;

}
