package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.rytways.model.ManageHsnCodeEntity;
import com.rytways.service.ManageHsnCodeService;

@RestController
@RequestMapping("/hsnCode")
public class ManageHsnCodeController {

	@Autowired
	private ManageHsnCodeService manageHsnCodeService;

	@GetMapping("/getAllHsnCode")
	public List<ManageHsnCodeEntity> getAllHsnCode() {
		return manageHsnCodeService.getAllHsnCode();
	}

	@PostMapping("/createHsnCode")
	public ManageHsnCodeEntity createHsnCode(@RequestBody ManageHsnCodeEntity hsnCode) {
		return manageHsnCodeService.createHsnCode(hsnCode);
	}

	@DeleteMapping("/delete/{hsnCodeId}")
	public String deleteHsnCode(@PathVariable Long hsnCodeId) {
		return manageHsnCodeService.deleteHsnCode(hsnCodeId);
	}
}
