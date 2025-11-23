package com.oit.skillportal.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeAllocationDataDto {

	private String employeeName;

	private String employeeId;

	private String reportingToId;

	private String reportingToName;

	private Long allocatedTimeHrs;

	private Long percentageOfAllocation;

	private Long availableTimeHrs;

	private Long deployable;
	private Long oh;
	private Long ga;

}
