package com.oit.skillportal.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.oit.skillportal.entity.VisaDetails;

@Repository
public interface VisaDetailsRepository extends JpaRepository<VisaDetails,Long>{

	@Query(value = "select * FROM visa_details where employee_id = ?1", nativeQuery = true)
	List<VisaDetails> findByEmpId(String id);
	

}
