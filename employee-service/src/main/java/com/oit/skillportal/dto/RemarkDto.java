package com.oit.skillportal.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class RemarkDto {

	
	private Long remarkId;
	private String remarkText;
	private String remarkMadeBy;
	private String remarksDesignation;
	private String remarkDate;
	private String remarkTime;
}