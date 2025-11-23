package com.oit.skillportal.repository;

import com.oit.skillportal.dto.EmployeeRequestDto;
import com.oit.skillportal.dto.EmployeeResponseDto;

import java.util.List;

public interface CustomEmployeeRepository {
    List<EmployeeResponseDto> getAllEmployees(EmployeeRequestDto employeeRequestDto);
    List<EmployeeResponseDto> searchEmployeeContainsKeyWords(EmployeeRequestDto employeeRequestDto);
}
