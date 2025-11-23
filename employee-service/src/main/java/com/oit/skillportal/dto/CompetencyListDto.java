package com.oit.skillportal.dto;



import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class CompetencyListDto {
	
        private Long id;  
	
		private String name;
}
