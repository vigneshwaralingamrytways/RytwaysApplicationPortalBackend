package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.ManageHsnCodeEntity;
import com.rytways.repository.ManageHsnCodeRepository;

@Service
public class ManageHsnCodeService {

	@Autowired
	private ManageHsnCodeRepository manageHsnCodeRepository;

	public ManageHsnCodeEntity createHsnCode(ManageHsnCodeEntity hsnCode) {
		return manageHsnCodeRepository.save(hsnCode);
	}

	public List<ManageHsnCodeEntity> getAllHsnCode() {
		return manageHsnCodeRepository.findAll();
	}

	public String deleteHsnCode(Long hsnCodeId) {
		manageHsnCodeRepository.deleteById(hsnCodeId);
		return "HSN Code is deleted id: " + hsnCodeId;
	}
}
