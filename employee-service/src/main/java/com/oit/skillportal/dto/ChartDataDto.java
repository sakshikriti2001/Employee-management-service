package com.oit.skillportal.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class ChartDataDto {

	 private Long deployable;
	 private Long ga;
	 private Long oh;
	 private Long projectBench;
	 private Long percentageOfAllocation;
}
