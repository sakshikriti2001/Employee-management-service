package com.oit.skillportal.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.oit.skillportal.entity.Competency_new;
import com.oit.skillportal.enums.CommonStatus;


@Repository
public interface Competency_newRepository extends JpaRepository<Competency_new,Long> {
	
	
	Optional<Competency_new> findByName(String name);
	
	boolean  existsByNameAndStatus(String name,CommonStatus status);
	
	List<Competency_new> findAllByStatus(CommonStatus status);
	
	
	List<Competency_new> findAllByStatusOrderByCreatedOnDesc(CommonStatus status);

    @Query(value="select distinct  c.name  from competency_new c",nativeQuery = true)
	List<String> getAllNames();
    
   
}
