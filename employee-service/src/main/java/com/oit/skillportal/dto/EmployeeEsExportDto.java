package com.oit.skillportal.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeEsExportDto {
    private Integer inactiveEmployee;
    private Boolean isEmployeeId;
    private Boolean isName;
    private Boolean isDesignation;
    private Boolean isReportingTo;
    private Boolean isPrimarySkill;
    private Boolean isDepartmentName;
    private Boolean isEducation;
    private Boolean isOfficeLocation;
    private Boolean isProject;
    private Boolean isDtOfJoining;
    private Boolean isEmail;
    private Boolean isExpInYears;
    private Boolean isExpInMonths;
    private Boolean isBillablePercentage;
    private Boolean isStatus;
    private Boolean isVisaCountry;
    private Boolean isVisaType;
	private Boolean isSecondarySkill;
    private Boolean isCertification;
    private Boolean isLastUpdated;
    private Boolean isPresentCity;
    private Boolean isPermanentCity;
    private Boolean isDepartmentHead;
}
