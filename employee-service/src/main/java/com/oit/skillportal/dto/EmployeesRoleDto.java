package com.oit.skillportal.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class EmployeesRoleDto {
	
	
	private String employeeId;
	private String firstName;
	private String lastName;
	

}
