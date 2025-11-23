package com.oit.skillportal.repository;

import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;


import com.oit.skillportal.entity.PerformanceRatingRemark;
import com.oit.skillportal.entity.ResourceAllocation;

@Repository
public interface PerformanceRatingRemarkRepository extends JpaRepository<PerformanceRatingRemark,Long> {


	 @Query(value="select r FROM PerformanceRatingRemark r where r.resourceAllocation.id =?1 and  r.remarkGivenOn between  ?2 and ?3")
	 PerformanceRatingRemark getPerformanceHistory(Long iD ,Date startDate,Date endDate);
     


}



