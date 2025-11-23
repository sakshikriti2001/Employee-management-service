package com.oit.skillportal.dto;

import java.util.ArrayList;
import java.util.List;

import javax.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class EmployeeCompetency_NewDto {
	
     private Long id;
     
     private Long empComId;
	
	 private String name;
	 
	 @NotNull
	 private Long experienceYears;
	 
	 
	 private Long experienceMonths;
	 
	 
	 private String competencyType;
	 
	 @NotNull
	 private String competencySet;
	 
	 
	 private String catagory;
		
	 private String subskill;
	
	

}
