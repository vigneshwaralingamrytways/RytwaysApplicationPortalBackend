package com.rytways.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Transient;

import lombok.Data;

@Data
@Entity
public class CompanyBankAccountsEntity extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long companyBankAccountId;
	// company or vender name
//	@ManyToOne
//	@JoinColumn(name = "reference_id")
//	private CompanyEntity company;

//	@Transient
//	private Long customerId;
	@ManyToOne
	@JoinColumn(name = "reference_id")
	private ManageCustomerEntity customer;

	private String bankName;
	private String accountNo;
	private String ifscCode;
	private String address;
	private String contactPerson;
	private String emailId;
	// company or vendar
	private String referenceType;

}
