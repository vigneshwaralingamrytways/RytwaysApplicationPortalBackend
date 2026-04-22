package com.rytways.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.AssignSalaryStructureEntity;
import com.rytways.model.EmployeeSalaryDefineEntity;
import com.rytways.model.ManageEmployeeEntity;
import com.rytways.repository.AssignSalaryStructureRepo;
import com.rytways.repository.EmployeeSalaryDefineRepo;
import com.rytways.repository.ManageEmployeeRepo;

@Service
public class AssignSalaryStructureService {
	@Autowired
	AssignSalaryStructureRepo repo;
	@Autowired
	ManageEmployeeRepo employeeRepo;
	@Autowired
	EmployeeSalaryDefineRepo salaryDefineRepo;

	public List<AssignSalaryStructureEntity> getall() {
		return repo.findAll();
	}

	public List<AssignSalaryStructureEntity> create(List<AssignSalaryStructureEntity> entities) {

		if (entities == null || entities.isEmpty()) {
			throw new RuntimeException("Salary data is empty");
		}

		Long employeeId = entities.get(0).getEmployeeId();
		Long newRoleId = entities.get(0).getEmpRoleId();

		ManageEmployeeEntity emp = employeeRepo.findById(employeeId)
				.orElseThrow(() -> new RuntimeException("Employee not found with id " + employeeId));

//		if (emp.isAssignedSalary()) {
//			boolean roleChnged = !emp.getEmpRoleId().equals(newRoleId);
//			if (!roleChnged) {
//				throw new RuntimeException("Salary already assigned. Use Salary Update.");
//			} else {
//				emp.setEmployeeId(newRoleId);
//				emp.setAssignedSalary(true);
//			}
//
//		} else {
//			emp.setEmpRoleId(newRoleId);
//			emp.setAssignedSalary(true);
//
//		}
//	    for (AssignSalaryStructureEntity entity : entities) {
//
//	        boolean exists = repo.existsByEmployeeIdAndSalaryDefineId(
//	            entity.getEmployeeId(),
//	            entity.getSalaryDefineId()
//	        );
//
//	        if (exists) {
//	            throw new RuntimeException(
//	                "Salary component already assigned. Use Salary Update."
//	            );
//	        }
//	    }
		if (emp.isAssignedSalary()) {
			throw new RuntimeException("Salary already assigned. Use Salary Update.");
		}

		emp.setEmpRoleId(newRoleId);
		emp.setAssignedSalary(true);
		
		 LocalDate assignDate = entities.get(0).getSalaryDate();
		    if (assignDate == null) {
//		        throw new RuntimeException("Salary date is needed");
		    	assignDate=LocalDate.now();
		    }

		for (AssignSalaryStructureEntity e : entities) {
//			e.setHistoryComponentValue(0.0);
//			e.setSalaryDate(null);
			
			EmployeeSalaryDefineEntity define = salaryDefineRepo.findById(e.getSalaryDefineId())
				    .orElseThrow(() -> new RuntimeException(
				        "SalaryDefine not found: " + e.getSalaryDefineId()
				    ));

				Double definedValue = define.getComponentValue();
	
			 
			Double assignedValue=e.getCurrentComponentValue();
			
			if(assignedValue==null||definedValue.equals(assignedValue)) {
				 e.setCurrentComponentValue(definedValue);
				 e.setHistoryComponentValue(0.0);
			}
			else{
				e.setHistoryComponentValue(definedValue);
				e.setCurrentComponentValue(assignedValue);
			}
			 e.setSalaryDate(assignDate);
			
		}

		List<AssignSalaryStructureEntity> saved = repo.saveAll(entities);

//		if (!emp.isAssignedSalary()) {
//			emp.setAssignedSalary(true);
//
//		}
		employeeRepo.save(emp);
		return saved;
	}

//	public AssignSalaryStructureEntity updateSalary(Long id, Double Newsalary,int year,int month) {
//
//		AssignSalaryStructureEntity sal = repo.findById(id)
//				.orElseThrow(() -> new RuntimeException("Assign Salary not found with id: " + id));
//
//		sal.setHistoryComponentValue(sal.getCurrentComponentValue() == null ? 0 : sal.getCurrentComponentValue());
//		sal.setCurrentComponentValue(Newsalary);
//
//		sal.setSalaryDate(LocalDate.of(year,month,1));
//		return repo.save(sal);
//	}

	public void delete(Long id) {

		AssignSalaryStructureEntity sal = repo.findById(id)
				.orElseThrow(() -> new RuntimeException("Assign Salary not found with id: " + id));

		repo.delete(sal);
	}

}
