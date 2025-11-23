package com.oit.skillportal.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.oit.skillportal.entity.EmployeeCertificate;
import com.oit.skillportal.entity.VisaDetails;

@Repository
public interface CertificateRepository extends JpaRepository<EmployeeCertificate,Long>{

	@Query(value = "select * FROM employee_certificate where employee_id = ?1", nativeQuery = true)
	List<EmployeeCertificate> findByEmpId(String id);
	  
 //  List<EmployeeCertificate> findByEmployee(Employee employee);
	 

}
