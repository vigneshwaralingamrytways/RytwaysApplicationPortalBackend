package com.rytways.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.ProjectBillEntity;
import com.rytways.service.ProjectBillService;

@RestController
@RequestMapping("/projectBill/")
public class ProjectBillController {

	@Autowired
	ProjectBillService projectBillService;

	@GetMapping("getBill/{projectId}")
	public List<Map<String, Object>> getAllBill(@PathVariable Long projectId) {

		return projectBillService.getByProjectBillId(projectId);
	}

	@PostMapping("createBill")
	public ProjectBillEntity createBill(@RequestBody ProjectBillEntity project) {
		return projectBillService.createBill(project);
	}

}
