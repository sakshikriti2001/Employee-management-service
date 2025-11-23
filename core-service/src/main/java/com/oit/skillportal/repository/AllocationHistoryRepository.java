package com.oit.skillportal.repository;

import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.oit.skillportal.entity.AllocationHistory;


@Repository
public interface AllocationHistoryRepository  extends JpaRepository<AllocationHistory,Long>{
	
	List<AllocationHistory>   findAllByEmployeeId(String employeeId);
	
	
	
	
    AllocationHistory findFirstByEmployeeId(String employeeId);
    
    
	
   AllocationHistory findByEmployeeIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(String id,Date startDate,Date endDate);
	
   AllocationHistory findByEmployeeIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(String id,String startDate,String endDate);
	

    AllocationHistory findFirstByEmployeeIdOrderByCreatedOnDesc(String id);
    

}
