package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.ManageProjectEntity;

@Repository
public interface ManageProjectRepo extends JpaRepository<ManageProjectEntity, Long> {

	ManageProjectEntity findTopByQuatationReferenceNoStartingWithOrderByQuatationReferenceNoDesc(String prefix);

}
