package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.ManageSupplierEntity;
import com.rytways.repository.ManageSupplierRepo;

@Service
public class ManageSupplierService {

	
	@Autowired 
	ManageSupplierRepo repo;
	
	
	public List<ManageSupplierEntity> getall() {
		return repo.findAll();
	}
	
	public ManageSupplierEntity cretae(ManageSupplierEntity supplier) {
		return repo.save(supplier);
	}
	 

	public void delete(long id) {
		repo.deleteById(id);
	}
	
	
	
	
	
	
}
