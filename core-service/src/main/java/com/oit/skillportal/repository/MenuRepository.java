package com.oit.skillportal.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.oit.skillportal.entity.Menu;

@Repository
public interface MenuRepository extends JpaRepository<Menu,Long> 
{
	
	
}