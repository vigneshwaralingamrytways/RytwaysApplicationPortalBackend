package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.CustomerDeliveryAddress;

@Repository
public interface CustomerDeliveryAddressRepo extends JpaRepository<CustomerDeliveryAddress, Long>{

	List<CustomerDeliveryAddress> findByCustomerId(Long customerId);

}
