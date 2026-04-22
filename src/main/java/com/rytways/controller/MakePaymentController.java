package com.rytways.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.MakePaymentEntity;
import com.rytways.service.MakePaymentService;

@RequestMapping("/makePayment")
@RestController
public class MakePaymentController {

	@Autowired
	private MakePaymentService service;

	@GetMapping("/summary/{type}")
	public ResponseEntity<Map<String, BigDecimal>> getSummary(@PathVariable String type) {
		return ResponseEntity.ok(service.getAllReceivableDetails(type));

	}

	@GetMapping("/getAll")
	public List<MakePaymentEntity> getall() {
		return service.getall();
	}

	@GetMapping("/getAll/{paymentType}")
	public List<MakePaymentEntity> getallBytype(@PathVariable String paymentType) {
		return service.getAllByType(paymentType);
	}

	@GetMapping("/getAll/{referenceId}/{paymentType}")
	public List<MakePaymentEntity> getallPayment(@PathVariable Long referenceId, @PathVariable String paymentType) {
		return service.getAllPayment(referenceId, paymentType);
	}

//	@GetMapping("/byExpense/getall/{expenseId}")
//	public List<MakePaymentEntity> byExpenseGetall(@PathVariable long expenseId) {
//		return service.getallByexpense(expenseId);
//	}

	@PostMapping("/create")
	public MakePaymentEntity create(@RequestBody MakePaymentEntity makePayment) {

		return service.create(makePayment);
	}

	@PutMapping("/update/{id}")
	public MakePaymentEntity UpdatePayment(@PathVariable Long id, @RequestBody MakePaymentEntity NewPayment) {
		return service.updatePayment(id, NewPayment);
	}

//	@DeleteMapping("deleteExpense/{id}")
//	public String deleteExpensePayment(@PathVariable Long id) {
//		return service.delete(id);
//	}

	@DeleteMapping("/delete/{id}")
	public String deletePayment(@PathVariable Long id) {
		return service.deletePayment(id);
	}
}
