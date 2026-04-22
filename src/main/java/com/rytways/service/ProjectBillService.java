package com.rytways.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.ManageProjectEntity;
import com.rytways.model.PaymentDetailsEntity;
import com.rytways.model.ProjectBillEntity;
import com.rytways.repository.InvoiceHeaderRepo;
import com.rytways.repository.ManageProjectRepo;
import com.rytways.repository.PaymentDetailsRepo;
import com.rytways.repository.ProjectBillRepo;

@Service

public class ProjectBillService {

	@Autowired
	ProjectBillRepo projectBillRepo;
	@Autowired
	InvoiceHeaderRepo invoiceHeaderRepo;
	@Autowired
	ManageProjectRepo manageProjectRepo;
	@Autowired
	PaymentDetailsRepo paymentDetailsRepo;

	public List<ProjectBillEntity> getAllProjectBill() {
		return projectBillRepo.findAll();

	}

	public List<Map<String, Object>> getByProjectBillId(Long projectId) {

		ManageProjectEntity project = manageProjectRepo.findById(projectId)
				.orElseThrow(() -> new RuntimeException(" cant find the project with this id:" + projectId));

		List<ProjectBillEntity> AllProjectBill = projectBillRepo.findByProjectId(projectId);

//		List billForProject = new ArrayList<>();
		List<Map<String, Object>> billForProject = new ArrayList<>();
		for (ProjectBillEntity bill : AllProjectBill) {
			Map<String, Object> map = new HashMap<>();
			map.put("invoiceHeader", bill.getInvoiceHeaderEntity());
			map.put("bill", bill);
			map.put("PaymentDetails",
					paymentDetailsRepo.findByInvoiceHeader_InvoiceHeaderId(bill.getInvoiceHeaderId()));
			billForProject.add(map);
		}

		return billForProject;
	}

	public ProjectBillEntity createBill(ProjectBillEntity projectBill) {
		PaymentDetailsEntity payment = paymentDetailsRepo
				.findByInvoiceHeader_InvoiceHeaderId(projectBill.getInvoiceHeaderId());
//				.orElseThrow(() -> new RuntimeException(
//						"Payment details not found for Invoice ID: " + projectBill.getInvoiceHeaderId()));

		BigDecimal grossAmount = payment.getGrossAmount() != null ? payment.getGrossAmount() : BigDecimal.ZERO;
		BigDecimal oldUtlizedMount = payment.getUtilizedAmount() != null ? payment.getUtilizedAmount()
				: BigDecimal.ZERO;
		BigDecimal newUtilizedInput = projectBill.getUtilizedAmount() != null ? projectBill.getUtilizedAmount()
				: BigDecimal.ZERO;

		BigDecimal updatedTotalUtilized = oldUtlizedMount.add(newUtilizedInput);

		if (updatedTotalUtilized.compareTo(grossAmount) > 0) {
			throw new RuntimeException("utilizedamouint cant be more than invoiceamount");
		}

		payment.setUtilizedAmount(updatedTotalUtilized);
		paymentDetailsRepo.save(payment);
		return projectBillRepo.save(projectBill);
	}

}
