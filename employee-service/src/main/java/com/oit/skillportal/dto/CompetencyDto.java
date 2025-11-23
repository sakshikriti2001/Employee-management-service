package com.oit.skillportal.dto;


import java.util.List;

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
public class CompetencyDto {
	
	
	private Long id;  
	
	@NotNull
    @Size(max = 20, message = "more than 20 chars")
	private String name;
	@NotNull
	private String attributesString;
	
    private List<CompetencyAttributeDto> attribute;

	private String auEmployeeId;
    
}
