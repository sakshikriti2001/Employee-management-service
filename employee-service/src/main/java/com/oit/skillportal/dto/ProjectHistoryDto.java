package com.oit.skillportal.dto;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class ProjectHistoryDto {

	private Long id;
	private String projectName;
	private String projectId;
	private String primarySkill;
	/** client name**/
	private String accountName;
	private String accountId;
	@JsonFormat(locale = "en", timezone = "GMT+5:30", pattern = "yyyy-MM-dd")
	private Date actualStartDate;
	@JsonFormat(locale = "en", timezone = "GMT+5:30", pattern = "yyyy-MM-dd")
	private Date actualEndDate;
	private String role;
	private Long percentOfAllocation;
	
	private String allocationType;
	private String subAllocationType;
	
}
