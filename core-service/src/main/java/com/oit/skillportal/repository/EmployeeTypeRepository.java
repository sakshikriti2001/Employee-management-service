package com.oit.skillportal.repository;

import com.oit.skillportal.entity.Department;
import com.oit.skillportal.entity.Designation;
import com.oit.skillportal.entity.EmployeeType;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EmployeeTypeRepository extends JpaRepository<EmployeeType,Long> {
	
	
	
	
}
