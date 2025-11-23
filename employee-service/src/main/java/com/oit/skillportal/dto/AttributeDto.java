package com.oit.skillportal.dto;


import javax.validation.constraints.Max;
import javax.validation.constraints.Min;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
  
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttributeDto {
	private Long id;
	private String name;
	
	private Long attributeId;
	
	
	 @Min(value = 1)
	 @Max(value = 5)
	 private Long maxScore;
   
    
}
