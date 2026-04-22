package com.rytways.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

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

import com.rytways.model.ManageProjectEntity;
import com.rytways.model.PaymentDetailsEntity;
import com.rytways.service.ManageProjectService;

@RestController
@RequestMapping("/manageProject")
public class ManageProjectController {

	@Autowired
	private ManageProjectService service;

	@GetMapping("/getall")
	public List<ManageProjectEntity> getAll() {
		return service.getall();
	}

	@PostMapping("/create")
	public ManageProjectEntity create(@RequestBody ManageProjectEntity project) {

		return service.create(project);
	}

//	@PutMapping("/renewalProject")
//	public ManageProjectEntity renewalPayment(@RequestBody ManageProjectEntity manageProject) {
//		return service.renewalProjectAmc(manageProject.getProjectId(), manageProject.getProjectStartDate(), manageProject.getRenewalDate(), manageProject.getProjectEndDate(), manageProject.getProjectValue());
//	}
	@PutMapping("/newBill/{projectId}/{invoiceHeaderId}/{utilizedAmount}")
	public PaymentDetailsEntity bill(@PathVariable Long projectId, @PathVariable Long invoiceHeaderId,
			@PathVariable BigDecimal utilizedAmount) {
		return service.createBill(projectId, invoiceHeaderId, utilizedAmount);
	}

	@GetMapping("/getBill/{projectId}")
	public List<Map<String, Object>> getBill(@PathVariable Long projectId) {
		return service.getBill(projectId);
	}

	@DeleteMapping("/delete/{id}")
	public void delete(@PathVariable Long id) {
		service.delete(id);
	}

	@PutMapping("/update/{id}")
	public ManageProjectEntity update(@PathVariable Long id, @RequestBody ManageProjectEntity project) {
		return service.update(id, project);
	}

	@PostMapping("/addScopeOfWork/{projectId}/{scopeOfWork}")
	public ManageProjectEntity addScopeOfWork(@PathVariable Long projectId, @PathVariable String scopeOfWork) {

		return service.addScopeOfWork(projectId, scopeOfWork);
	}

	@PostMapping("/addPaymentTermsNotes/{projectId}/{paymentTerms}/{notes}")
	public ManageProjectEntity addPaymentTerms(@PathVariable Long projectId, @PathVariable String paymentTerms,@PathVariable String notes) {
		service.addNotes(projectId, notes);
		return service.addPaymentTerms(projectId, paymentTerms);
	}

//	@PostMapping("/addNotes/{projectId}/{notes}")
//	public ManageProjectEntity addNotes(@PathVariable Long projectId, @PathVariable String notes) {
//		return service.addNotes(projectId, notes);
//	}

	@GetMapping("/printProposal/{projectId}")
	public ResponseEntity<byte[]> printProposal(@PathVariable Long projectId) {
		return service.generateProposalPdf(projectId);
	}

}
