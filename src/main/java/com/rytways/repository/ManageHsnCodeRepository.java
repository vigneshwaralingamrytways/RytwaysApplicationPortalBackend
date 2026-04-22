package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.ManageHsnCodeEntity;

@Repository
public interface ManageHsnCodeRepository extends JpaRepository<ManageHsnCodeEntity, Long> {
}
