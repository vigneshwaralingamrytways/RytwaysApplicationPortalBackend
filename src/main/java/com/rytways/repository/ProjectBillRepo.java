package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.ProjectBillEntity;

@Repository
public interface ProjectBillRepo extends JpaRepository<ProjectBillEntity, Long> {

	List<ProjectBillEntity> findByProjectId(Long projectId);
}
