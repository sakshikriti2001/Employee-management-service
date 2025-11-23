package com.oit.skillportal.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotNull;

@AllArgsConstructor
@Data
public class UploadResumeDto {
    @NotNull(message = "Employee id must not be null!")
    private String employeeId;
    private MultipartFile file;
}
