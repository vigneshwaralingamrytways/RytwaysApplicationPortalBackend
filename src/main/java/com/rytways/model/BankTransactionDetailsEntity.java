package com.rytways.model;

import java.time.LocalDate;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;

import lombok.Data;

@Data
@Entity

public class BankTransactionDetailsEntity extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)

	private Long transactionId;
	private LocalDate transactionDate;
	private Double amount;
	private Double balanceAmount;
	private String transactionType;
	private String transactionParty;
	private String tarnsactionDescription;
	private String bank;
	private String accountNo;

	@Column(name = "status_id")
	private Long statusId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "status_id", insertable = false, updatable = false)
	private StatusMaster status;
	@OneToMany(mappedBy = "bankTransaction", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
	private List<BankTransactionReferenceEntity> references;

//
//	private Long referenceId;
//	private String referenceType;

}
