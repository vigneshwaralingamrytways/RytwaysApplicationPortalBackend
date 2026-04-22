package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.rytways.model.ManageBankAccountsEntity;
import com.rytways.repository.ManageBankAccountsRepo;
import com.rytways.specifications.BankAccountSpec;

@Service


public class ManageBankAccountsService {

	
	
	@Autowired 
	ManageBankAccountsRepo manageBankAccountsRepo;
	
	public List<ManageBankAccountsEntity> getallbankaccounts() {
		return manageBankAccountsRepo.findAll();
	}
	
	
	public ManageBankAccountsEntity createBankAccounts(ManageBankAccountsEntity bankaccount) {
		
	return 	manageBankAccountsRepo.save(bankaccount);	
		
	}
	
	public void deleteBankaccount(long id) {
		manageBankAccountsRepo.deleteById(id);
	}
	
	
	public List<ManageBankAccountsEntity> searchBankAccounts(ManageBankAccountsEntity filter) {

	    Specification<ManageBankAccountsEntity> spec = Specification.where(
	            BankAccountSpec.bankNameLike(filter.getBankName()))
	            .and(BankAccountSpec.accountNoLike(filter.getAccountNo()));
	            

	    return manageBankAccountsRepo.findAll(spec);
	}

}
