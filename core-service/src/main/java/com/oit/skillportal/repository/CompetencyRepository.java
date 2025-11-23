package com.oit.skillportal.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.oit.skillportal.entity.Competency;
import com.oit.skillportal.enums.CommonStatus;


@Repository
public interface CompetencyRepository extends JpaRepository<Competency,Long> {
	
	
	Optional<Competency> findByName(String name);
	
	boolean  existsByName(String name);
	
	List<Competency> findAllByStatus(CommonStatus status);
	
	
	List<Competency> findAllByStatusOrderByCreatedOnDesc(CommonStatus status);

    @Query(value="select distinct  c.name  from competency c",nativeQuery = true)
	List<String> getAllNames();
    
   
}
