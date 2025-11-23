package com.oit.skillportal.dto;



import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data  
public class Competency_newDto {
	
	
	private Long id;  
	
	@NotNull
    @Size(max = 100, message = "more than 1000 chars")
	private String name;
	@NotNull
	private String competencyType;

	private String auEmployeeId;
	@NotNull
	private String catagory;
	
	private String status;
    
}
