package com.oit.skillportal.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeResponseDto {
    private String firstName;
    private String lastName;
    private Map<String,String> primarySkill;
    private String employeeId;


    private String email;
    private Date dateOfJoin;
    private String officeLocation;
    private String designation;
    private String departmentName;
    private String education;
    private String reportingTo;
    private String status;
    private Long TotalPercentAllocation;
    private List<PresentAllocationDto> BillableAllocation;

    private String experience;


    private Map<String,String> projectList;
}
