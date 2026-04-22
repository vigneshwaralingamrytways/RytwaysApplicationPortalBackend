package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.BankTransactionDetailsEntity;
import com.rytways.service.BankTransactionDetailsService;

@RestController
@RequestMapping("/bankTransactionDetails")
public class BankTarnsactionDetailsController {

	@Autowired
	BankTransactionDetailsService bankTarnsactionDetailsService;
	
	@GetMapping("/getAllTransaction")
	public List<BankTransactionDetailsEntity> getAllTransaction() {
		return bankTarnsactionDetailsService.getAllTransaction();
	}
}
