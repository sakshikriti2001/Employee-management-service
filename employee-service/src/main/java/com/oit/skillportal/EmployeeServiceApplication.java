package com.oit.skillportal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import com.oit.skillportal.repository.RoleRepository;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * @author OPTLPTP431
 *
 */
@EnableScheduling
@SpringBootApplication
public class EmployeeServiceApplication  {
	@Autowired
	private RoleRepository roleRepository;

	public static void main(String[] args) {
		SpringApplication.run(EmployeeServiceApplication.class, args);
	}

	}

	
	

