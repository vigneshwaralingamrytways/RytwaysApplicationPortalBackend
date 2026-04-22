package com.rytways.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.MarkAttendenceEntity;

@Repository
public interface MarkAttendenceRepo extends JpaRepository<MarkAttendenceEntity, Long> {

	List<MarkAttendenceEntity> findByEmployee_EmployeeIdAndMarkAttendanceDateBetween(Long employeeId,
			LocalDate startDate, LocalDate endDate);

}
