package com.oit.skillportal.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeRequestDto {
    private Integer pageNo = 0;
    private Integer pageSize = 10;
    private boolean includeActive = true;
    private boolean includeInactive = false;
    private boolean includeOnNotice = true;
    private boolean includeSabbatical = false;
    private String searchKeyWords = "";
    private boolean employeeId = true;
    private boolean firstName = true;
    private boolean lastName = true;
    private boolean designation = true;
    private boolean reportingTo = true;
    private boolean primarySkill = true;
    private boolean departmentName = false;
    private boolean education = false;
    private boolean officeLocation = false;
    private boolean projects = false;
}
