package com.oit.skillportal.dto;

import java.util.Date;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class PresentAllocationDto {
	
	
	private Long id;
	private String projectName;
	private String projectId;
	
	private Map<String,String>  primarySkills;
	
	private String accountName;
	private String accountId;
	@JsonFormat(locale = "en", timezone = "GMT+5:30", pattern = "yyyy-MM-dd")
	private Date startDate;
	@JsonFormat(locale = "en", timezone = "GMT+5:30", pattern = "yyyy-MM-dd")
	private Date endDate;
	private String role;
	private Long percentOfAllocation;
	private String allocationType;
	private String subAllocationType;
	
	

}
