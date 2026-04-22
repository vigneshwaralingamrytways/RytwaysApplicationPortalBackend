package com.rytways.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import lombok.Data;

@Entity
@Data
public class ManageBankAccountsEntity  extends BaseEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	long bankId;
	
	String bankName;
	String accountNo;
	String branch;
	String ifscCode;
	BigDecimal currentBalance;
	LocalDate updatedDate;
	long status;
	}
