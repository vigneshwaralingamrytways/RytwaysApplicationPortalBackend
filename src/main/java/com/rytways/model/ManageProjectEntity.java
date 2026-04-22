package com.rytways.model;

import java.time.LocalDate;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.OneToOne;

import org.hibernate.annotations.GenericGenerator;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.Data;

@Data
@Entity
public class ManageProjectEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
	private Long projectId;
	private String projectName;
	private String projectDescription;
	private Double projectValue;
	private LocalDate projectStartDate;
	private LocalDate projectEndDate;
	private Double invoicedAmount;
	private LocalDate projectEnquiryDate;
	private LocalDate renewalDate;

	@Column(name = "customer_id")
	private Long customerId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "customer_id", insertable = false, updatable = false)
	private ManageCustomerEntity customer;

	@Column(name = "status_id")
	private Long statusId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "status_id", insertable = false, updatable = false)

	private StatusMaster status;
	@Column(name = "project_category_id")
	private Long projectCategoryId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "project_category_id", insertable = false, updatable = false)
	private ProjectCatagoryEntity projectCategory;

	@Column(name = "project_type_id")
	private Long projectTypeId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "project_type_id", insertable = false, updatable = false)
	private ProjectTypeEntity projectType;

	@Column(name = "invoice_header_id")
	private Long invoiceHeaderId;

	@OneToOne(fetch = FetchType.EAGER)
	@JsonIgnore
	@JoinColumn(name = "invoice_header_id", nullable = true, unique = true, insertable = false, updatable = false)
	private InvoiceHeaderEntity invoiceHeader;

	@Lob
	@Column(columnDefinition = "LONGTEXT")
	private String scopeOfWork;

	private String paymentTerms;
	private String notes;
	private String quatationReferenceNo;
	private String taxesAndDuties;
	private String orders;
	private String cancellation;

//	
}
