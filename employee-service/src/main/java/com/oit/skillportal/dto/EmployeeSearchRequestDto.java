package com.oit.skillportal.dto;



import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class EmployeeSearchRequestDto {

	
	    private String firstName;
	    private String lastName;
	    private String employeeId;
	    private String email;
	    
	    private String projectName;
	    private String skillSet;
	    private String attribute;
}
