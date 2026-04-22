package com.rytways.repository;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.ManageBankAccountsEntity;
import com.rytways.model.StatusMaster;

@Repository
public interface ManageBankAccountsRepo  extends JpaRepository<ManageBankAccountsEntity,Long>{

	
	List<ManageBankAccountsEntity> findAll(Specification<ManageBankAccountsEntity> spec);
	
}
