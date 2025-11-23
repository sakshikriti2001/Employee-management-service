package com.oit.skillportal.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.oit.skillportal.entity.User;

@Repository
public interface UserRepository extends JpaRepository<User,Long>{
	
	@Query("Select u from User u where u.employee.id = :employeeId")
	public User findByEmployee(String employeeId);
	
	
	 
	  

}
