package com.oit.skillportal.dto;

import java.util.Date;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.oit.skillportal.constants.EmployeeStatus;
import com.oit.skillportal.entity.AllocationHistory;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class VisaDetailsDto {

	private Long id;
	private String visaCountry;
    private String visaType;
    private Date expiryDate;
}
