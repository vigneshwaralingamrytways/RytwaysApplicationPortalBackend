package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.ManageCustomerEntity;
import com.rytways.repository.ManageCustomerRepo;

@Service
public class ManageCustomerService {

    @Autowired
    private ManageCustomerRepo manageCustomerRepo;

    public ManageCustomerEntity createCustomer(ManageCustomerEntity customer) {
        return manageCustomerRepo.save(customer);
    }

    public List<ManageCustomerEntity> getAllCustomers() {
        return manageCustomerRepo.findAll();
    }

   

    public void deleteCustomer(Long id) {
    	manageCustomerRepo.deleteById(id);
    }
}