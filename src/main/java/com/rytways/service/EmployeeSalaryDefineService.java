package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.EmployeeSalaryDefineEntity;
import com.rytways.repository.EmployeeSalaryDefineRepo;

@Service
public class EmployeeSalaryDefineService {

	
	@Autowired
	EmployeeSalaryDefineRepo repo;
	
	
	public List<EmployeeSalaryDefineEntity> getall() {
		return repo.findAll();
	}
	
	
	public EmployeeSalaryDefineEntity create(EmployeeSalaryDefineEntity salaryDefine ) {
		
		return repo.save(salaryDefine);
	}
	
	
	
	
	public void delete(long id) {
		repo.deleteById(id);
	}
	
}
