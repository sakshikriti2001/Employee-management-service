package com.oit.skillportal.repository;

import com.oit.skillportal.constants.AllocationStatus;
import com.oit.skillportal.constants.SubAllocationType;
import com.oit.skillportal.entity.Employee;
import com.oit.skillportal.entity.Project;
import com.oit.skillportal.entity.ResourceAllocation;

import java.util.Date;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ResourceAllocationRepository extends JpaRepository<ResourceAllocation, Integer> {

	ResourceAllocation findFirstById(Long id);
	
	List<ResourceAllocation> findAllByOrderByCreatedOnDesc();
	
	ResourceAllocation findFirstBySubAllocationTypeOrderByCreatedOnDesc(SubAllocationType subAllocationType);
	
	boolean existsByEmployeeAndSubAllocationType(Employee employee,SubAllocationType subAllocationType); 

	@Query(nativeQuery = true, value="SELECT * FROM resource_allocation  WHERE (allocation_start_date  between ?1 and ?2) OR (allocation_end_date BETWEEN ?1 AND ?2) order by created_on desc " )
	List<ResourceAllocation> getAllocationDataBetween( Date startDate,  Date endDate);
	
	ResourceAllocation findByEmployeeAndSubAllocationType(Employee empoyee,SubAllocationType type);
	
	ResourceAllocation findFirstByEmployeeAndSubAllocationType(Employee employeeId,SubAllocationType type);
	
	List<ResourceAllocation> findAllByEmployeeAndSubAllocationTypeAndAllocationEndDate(Employee employee,SubAllocationType type,Date date);
	List<ResourceAllocation> findByEmployeeAndSubAllocationTypeNotInAndAllocationEndDateAfterOrderByCreatedOnDesc(Employee employeeId, List<SubAllocationType> types,Date today);
	
	ResourceAllocation findFirstByEmployeeAndSubAllocationTypeOrderByCreatedOnDesc(Employee employee,SubAllocationType subAllocationType);
	
	
	@Query(value="select r FROM ResourceAllocation r where r.employee.employeeId=?1 and r.subAllocationType = ('BILLABLE') and r.allocationStartDate<= ?2 and allocationEndDate>= ?2 order by createdOn desc")
    List<ResourceAllocation> getBillableSubAllocationByEmpid(String empID,Date currentDate);
	
	List<ResourceAllocation> findByEmployeeAndAllocationStatusInOrderByCreatedOnDesc(Employee employee,
			List<AllocationStatus> types);

	List<ResourceAllocation> findByEmployeeAndAllocationEndDateAfterAndAllocationStatusInOrderByCreatedOnDesc(
			Employee employee, Date currentDate, List<AllocationStatus> statuslist);

	List<ResourceAllocation> findByEmployeeAndAllocationEndDateBeforeAndAllocationStatusNotInOrderByCreatedOnDesc(
			Employee employee, Date currentDate, List<AllocationStatus> statuslist);
  
	//get present allocations of employee allocationstartDate before today : 
	List<ResourceAllocation> findByEmployeeAndAllocationStartDateLessThanEqualAndAllocationStatusInOrderByCreatedOnDesc(
			Employee employee, Date currentDate, List<AllocationStatus> statuslist);

	
	//** present allocations list: without type
	List<ResourceAllocation> findByEmployeeAndAllocationStartDateLessThanEqualOrderByCreatedOnDesc(Employee employee,
			Date currentDate);
   
	//** future allocations 
	List<ResourceAllocation> findByEmployeeAndAllocationStartDateAfterOrderByCreatedOnDesc(Employee employee,
			Date currentDate);
	
	/** to get project history of employee : completed allocations. */
	List<ResourceAllocation> findByEmployeeAndAllocationEndDateBeforeOrderByCreatedOnDesc(Employee employee,Date today );

	/** to get project history of employee : completed allocations. with types */ 
	List<ResourceAllocation> findByEmployeeAndAllocationEndDateBeforeOrAllocationStatusInOrderByCreatedOnDesc(
			Employee employee, Date currentDate, List<AllocationStatus> statuslist);

	List<ResourceAllocation> findByEmployeeAndAllocationStartDateLessThanEqualAndAllocationEndDateGreaterThanEqualOrderByCreatedOnDesc(
			Employee employee, Date currentDate, Date currentDate2);

	
	 int countByEmployeeAndSubAllocationType(Employee employee,SubAllocationType type);
	
	 int countByEmployeeAndSubAllocationTypeAndAllocationStartDate(Employee employee,SubAllocationType type,Date today);
	 
	 ResourceAllocation findByEmployeeAndProjectAndAllocationStatusAndAllocationStartDateLessThanEqualAndAllocationEndDateGreaterThanEqual(Employee employee,Project project,AllocationStatus status,Date date1,Date date2);
	 
	 
	 List<ResourceAllocation> findByEmployeeAndAllocationStatusAndSubAllocationTypeNotInAndAllocationStartDateLessThanEqualAndAllocationEndDateGreaterThanEqual(Employee employee,AllocationStatus status,List<SubAllocationType> type,Date date1,Date date2);
	 
	 
	 
	 
	     List<ResourceAllocation> findBySubAllocationTypeAndEmployeeAndPercentageOfAllocationNotAndAllocationStartDateLessThanEqualAndAllocationEndDateGreaterThanEqual(SubAllocationType project,Employee employee,Long p,Date startDate,Date endDate);
		List<ResourceAllocation> findByEmployeeAndSubAllocationTypeAndAllocationStartDateLessThanEqualAndAllocationEndDateGreaterThanEqual(Employee employee,SubAllocationType project,Date startDate,Date endDate);
		List<ResourceAllocation> findByEmployeeAndSubAllocationTypeNotInAndAllocationStartDateLessThanEqualAndAllocationEndDateGreaterThanEqual(Employee employee,List<SubAllocationType> project,Date startDate,Date endDate);
	
		
		@Query(nativeQuery = true, value="SELECT * FROM resource_allocation  WHERE allocation_start_date <=?2 and allocation_end_date >=?3 and employee_id=?1 order by created_on desc " )
		List<ResourceAllocation> findTest(String employee,Date date,Date date2);
}
