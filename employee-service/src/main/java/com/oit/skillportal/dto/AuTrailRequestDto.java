package com.oit.skillportal.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.PastOrPresent;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AuTrailRequestDto {
    @NotEmpty
    private String type;

//    private String auEmployeeId = null;
//
//    @PastOrPresent
//    @JsonFormat(pattern = "yyyy-MM-dd")
//    private Data fromDate = null;
//
//    @PastOrPresent
//    @JsonFormat(pattern = "yyyy-MM-dd")
//    private Data toDate = null;
}
