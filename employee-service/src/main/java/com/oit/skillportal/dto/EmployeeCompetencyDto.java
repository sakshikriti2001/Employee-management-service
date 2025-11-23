package com.oit.skillportal.dto;

import java.util.ArrayList;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class EmployeeCompetencyDto {
	
     private Long id;
     
     private Long empComId;
	
	private String name;
	
	
	private List<AttributeDto> attributes=new ArrayList<>();

}
