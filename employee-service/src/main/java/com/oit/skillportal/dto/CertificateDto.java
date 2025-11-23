package com.oit.skillportal.dto;

import java.util.Date;
import javax.validation.constraints.PastOrPresent;
import javax.validation.constraints.Size;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class CertificateDto {
	
	private Long id;
	
	@Size(max = 100, message = "more than 100 chars")
	private String certificateName;
	
	@PastOrPresent
	private Date certificateDate;
	
	@Size(max = 100, message = "more than 100 chars")
	private String organizationName;
	
	private String uploadFile;
	
	//true means : certificate never expires
	private boolean doesNotExpire;
	//if validity =false
	private Date  endDate;
	@Size(max = 10, message = "more than 10 chars")
	private String grade;
    private String status;
}
