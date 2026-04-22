package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.MakeRequestEntity;
import com.rytways.model.StatusMaster;
import com.rytways.repository.MakeRequestRepo;
import com.rytways.repository.StatusMasterRepo;

@Service
public class MakeRequetService {

	@Autowired
	MakeRequestRepo repo;
	@Autowired
	StatusMasterRepo statusRepo;

	public List<MakeRequestEntity> getall() {
		return repo.findAll();
	}

	public MakeRequestEntity create(MakeRequestEntity request) {
		if ("leave".equalsIgnoreCase(request.getRequestType())) {
			if (request.getFromDate() == null || request.getToDate() == null) {
				throw new RuntimeException("FromDate and ToDate required for leave");
			}
		}

		StatusMaster requestedStatus = statusRepo.findByStatusName("Requested");
		request.setStatus(requestedStatus);

		return repo.save(request);
	}

	public MakeRequestEntity update(long id, MakeRequestEntity req) {
		MakeRequestEntity existing = repo.findById(id).orElseThrow(() -> new RuntimeException("Request not found"));

		existing.setRequestDate(req.getRequestDate());
		existing.setRequestType(req.getRequestType());
		existing.setFromDate(req.getFromDate());
		existing.setToDate(req.getToDate());
		existing.setPurpuse(req.getPurpuse());
		existing.setRequestDesc(req.getRequestDesc());
		existing.setToPerson(req.getToPerson());

		return repo.save(existing);
	}

	public void delete(long id) {
		repo.deleteById(id);
	}

	public List<MakeRequestEntity> getPendingRequests() {
		return repo.findByStatus_StatusName("Requested");
	}

	public MakeRequestEntity updateStatus(
	        long id,
	        String statusName,
	        String approveRemarks) {

	    MakeRequestEntity request = repo.findById(id)
	            .orElseThrow(() -> new RuntimeException("Request not found"));

	    StatusMaster status = statusRepo.findByStatusName(statusName);

	    request.setStatus(status);
	    request.setApproveRemarks(approveRemarks);

	    return repo.save(request);
	}


	public List<StatusMaster> loadStatus() {
		
		return statusRepo.findRequestedStatuses();
	}

}
