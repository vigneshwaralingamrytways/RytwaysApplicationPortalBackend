package com.rytways.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import lombok.Data;

@Entity
@Data
public class EmployeeRole {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	long empRoleId;
	String empRoleName;	
	String empRoleDesc;
}
