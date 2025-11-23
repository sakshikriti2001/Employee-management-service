package com.oit.skillportal.repository;


import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.oit.skillportal.constants.EmployeeStatus;
import com.oit.skillportal.entity.Employee;
import com.oit.skillportal.enums.CommonStatus;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee,String>,JpaSpecificationExecutor<Employee> {
	
	
	 
	 boolean existsByEmail(String email);
  
	 
	 boolean existsByEmployeeId(String id);
	 
	 
	 
	 @Query("SELECT e FROM Employee e WHERE e.status IN (ACTIVE,RESIGNED)")  
	 List<Employee> findAllByStatus();
	 
    
	 List<Employee> findAllByDbStatusOrderByCreatedOnDesc(CommonStatus status);
    
	 @Query("SELECT e FROM Employee e WHERE e.roleId IN (:roles) and status=:status")
	 List<Employee> findAllByRoleNameAndStatusOrderByCreatedOnDesc(@Param("roles") List<Long> role,@Param("status") EmployeeStatus status);

	 @Query("SELECT e FROM Employee e WHERE e.dbStatus=:dbStatus ORDER By e.createdOn DESC")
	 Page<Employee> findAllEmployeePaginated(@Param("dbStatus") CommonStatus dbStatus, Pageable pageable);

	 @Query("SELECT e From Employee e WHERE e.dbStatus=:dbStatus AND ( e.status='0' OR e.status='2' ) ORDER By e.createdOn DESC ")
	 Page<Employee> findActiveEmployeePaginated(CommonStatus dbStatus, Pageable pageable);

	 @Query("SELECT e FROM Employee e WHERE e.status = ?1 AND (" +
			 "e.firstName like %?2% " +
			 "OR e.lastName like %?2% " +
			 "OR e.designation like %?2% " +
			 //"OR e.primarySkill like %?2% " +
			 "OR e.departmentName like %?2% " +
			 "OR e.education like %?2% " +
			 "OR e.employeeId like %?2% " +
			 "OR e.email like %?2% " +
			 "OR e.officeLocation like %?2% " +
			 ") " +
			 "ORDER By e.createdOn DESC")
	 Page<Employee> searchEmployees(EmployeeStatus status, String keyword, Pageable pageable);

	@Query(value = "SELECT e.id AS id,e.email AS employeeEmail,m.email AS managerEmail FROM employee e LEFT JOIN employee m ON m.id = e.reporting_to WHERE e.id = :employeeId", nativeQuery = true)
	Map<String, Object> findEmployeeAndManagerEmail(@Param("employeeId") String employeeId);

}
