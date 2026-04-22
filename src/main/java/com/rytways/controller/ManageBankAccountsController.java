package com.rytways.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.ManageBankAccountsEntity;
import com.rytways.repository.ManageBankAccountsRepo;
import com.rytways.service.ManageBankAccountsService;

@RestController
@RequestMapping("/bankaccounts/")
public class ManageBankAccountsController {

	
	
	@Autowired 
	
	ManageBankAccountsRepo manageBankAccountsRepo;
	@Autowired
	ManageBankAccountsService manageBankAccountsservice;
	
	
	
	 @GetMapping("getAll")
	    public ResponseEntity<?> getAllBankAccounts() {
	        return new ResponseEntity<>(manageBankAccountsservice.getallbankaccounts(), HttpStatus.OK);
	    }
	 
	 
	 @PostMapping("create")
	 public ResponseEntity<ManageBankAccountsEntity> create(@RequestBody ManageBankAccountsEntity bankaccount) {
	        return new ResponseEntity<>(manageBankAccountsservice.createBankAccounts(bankaccount), HttpStatus.OK);

	 }
	 @DeleteMapping("delete/{id}")
	 public void delete(@PathVariable long id) {
//	        return new ResponseEntity<>(manageBankAccountsservice.deleteBankaccount(id), HttpStatus.OK);
		 
		 manageBankAccountsservice.deleteBankaccount(id);
	 }
	 
	 @PostMapping("search")
	 public ResponseEntity<?> search(@RequestBody ManageBankAccountsEntity filter) {
	     return new ResponseEntity<>(manageBankAccountsservice.searchBankAccounts(filter), HttpStatus.OK);
	 }

	
}
