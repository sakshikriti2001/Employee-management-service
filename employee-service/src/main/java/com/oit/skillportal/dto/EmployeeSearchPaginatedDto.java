package com.oit.skillportal.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeSearchPaginatedDto {
    private Integer offset;
    private Integer pageSize;
    private String keyWord;
}
