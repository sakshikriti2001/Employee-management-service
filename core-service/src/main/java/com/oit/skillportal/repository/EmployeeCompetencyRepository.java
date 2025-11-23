package com.oit.skillportal.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.oit.skillportal.entity.EmployeeCompetency;

@Repository
public interface EmployeeCompetencyRepository extends JpaRepository<EmployeeCompetency, Long>{
	
	List<EmployeeCompetency> findAllByEmployeeIdOrderByCreatedOnAsc(String employeeId);

	
	List<EmployeeCompetency> findAllByEmployeeIdOrderByCreatedOnDesc(String employeeId);

	
    void deleteAllByEmployeeId(String employeeId);


	boolean existsByNameAndEmployeeId(String name, String employeeId);


	EmployeeCompetency findByNameAndEmployeeId(String name, String employeeId);
		
	//EmployeeCompetency findFirstByEmployeeIdByOrderByScoreDesc(String employeeId);
	
	EmployeeCompetency findTopByEmployeeIdOrderByScoreDesc(String employeeId);
	
	
}
