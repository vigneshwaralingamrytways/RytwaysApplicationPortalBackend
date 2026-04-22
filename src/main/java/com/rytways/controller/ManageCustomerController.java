package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.rytways.model.ManageCustomerEntity;
import com.rytways.service.ManageCustomerService;

@RestController
@RequestMapping("/customer")
public class ManageCustomerController {

	@Autowired
	private ManageCustomerService service;

	@PostMapping("/create")
	public ResponseEntity<ManageCustomerEntity> createCustomer(@RequestBody ManageCustomerEntity customer) {
		return new ResponseEntity<>(service.createCustomer(customer), HttpStatus.OK);
	}

	@GetMapping("/getall")
	public ResponseEntity<List<ManageCustomerEntity>> getAllCustomers() {
		return new ResponseEntity<>(service.getAllCustomers(), HttpStatus.OK);
	}

	@DeleteMapping("/delete/{id}")
	public void deleteCustomer(@PathVariable Long id) {
		service.deleteCustomer(id);

	}
}
