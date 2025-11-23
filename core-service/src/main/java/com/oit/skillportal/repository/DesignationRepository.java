package com.oit.skillportal.repository;

import com.oit.skillportal.entity.Designation;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DesignationRepository extends JpaRepository<Designation, Integer> {
	
	List <Designation> findAllByOrderByName();
	
}