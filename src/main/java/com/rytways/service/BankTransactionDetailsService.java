package com.rytways.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.BankTransactionDetailsEntity;
import com.rytways.model.BankTransactionReferenceEntity;
import com.rytways.repository.BankTransactionDetailsRepo;

@Service
public class BankTransactionDetailsService {

	@Autowired
	BankTransactionDetailsRepo bankTarnsactionDetailsRepo;

  

	public List<BankTransactionDetailsEntity> getAllTransaction() {
		return bankTarnsactionDetailsRepo.findAll();
	}

	public BankTransactionDetailsEntity saveTransactionWithReferences(BankTransactionDetailsEntity transaction,
			List<Long> referenceIds, String referenceType) {

		List<BankTransactionReferenceEntity> references = new ArrayList<>();

		for (Long refId : referenceIds) {
			BankTransactionReferenceEntity ref = new BankTransactionReferenceEntity();
			ref.setReferenceId(refId);
			ref.setReferenceType(referenceType);
			ref.setBankTransaction(transaction);
			references.add(ref);
		}

		transaction.setReferences(references);

		return bankTarnsactionDetailsRepo.save(transaction);
	}

}
