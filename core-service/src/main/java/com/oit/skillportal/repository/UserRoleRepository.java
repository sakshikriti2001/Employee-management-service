package com.oit.skillportal.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.oit.skillportal.entity.UserRole;

public interface UserRoleRepository extends JpaRepository<UserRole,Long>{
	
	
	
	@Query("Select u from UserRole u where u.user.id = :id")
	public UserRole findByUser(Long id);

}
