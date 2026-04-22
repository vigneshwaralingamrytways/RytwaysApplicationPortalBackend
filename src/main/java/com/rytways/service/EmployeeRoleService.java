package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.rytways.model.EmployeeRole;
import com.rytways.repository.EmployeeRoleRepo;
import com.rytways.specifications.EmployeeRoleSpec;

@Service
public class EmployeeRoleService {

	
	@Autowired
	EmployeeRoleRepo employeeRmleRepo;
	
	
	
	public List<EmployeeRole> getall() {
		return employeeRmleRepo.findAll();
	}
	
	public EmployeeRole create(EmployeeRole role) {
		return employeeRmleRepo.save(role);
	}
	
	public void delete(long id) {
		employeeRmleRepo.deleteById(id);
	}
	
	public List<EmployeeRole> searchEmployeeRole(EmployeeRole filter) {

	    Specification<EmployeeRole> spec = Specification.where(
	            EmployeeRoleSpec.roleNameLike(filter.getEmpRoleName()));
	            

	    return employeeRmleRepo.findAll(spec);
	}

}
