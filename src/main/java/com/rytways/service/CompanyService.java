package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.CompanyEntity;
import com.rytways.repository.CompanyRepo;

@Service
public class CompanyService {

	@Autowired
	CompanyRepo companyRepo;

	
	public List<CompanyEntity> getAllCOmpany() {
		 return companyRepo.findAll();
	 }
}
