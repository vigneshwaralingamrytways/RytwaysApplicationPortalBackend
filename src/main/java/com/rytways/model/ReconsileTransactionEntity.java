package com.rytways.model;

import javax.persistence.Column;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

public class ReconsileTransactionEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long reconsileTransactionId;

	private Long referenceId;
	private String referenceType;

	@Column(name = "reference_id")
	private Long referenceIda;
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "reference_id", insertable = false, updatable = false)
	private BankTransactionDetailsEntity transaction;

}
