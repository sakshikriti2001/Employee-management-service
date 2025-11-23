package com.oit.skillportal.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


import java.util.List;

import com.oit.skillportal.entity.EmployeeType;

@Builder
@Data 
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Getter
public class EmployeeDataDto {

    List<String> employeeTypes;
    List<Long> allocationValues;
    List<String> departments;
    List<String> educations;
    List<String> locations;
    List<String> designations;
    List<RoleDto> roles;
    List<EmployeeStatusDto> status;
}