package com.oit.skillportal.dto;


import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.oit.skillportal.constants.EmployeeStatus;
import com.oit.skillportal.entity.AllocationHistory;

import javax.validation.constraints.*;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class EmployeeDto {

	    @NotEmpty
	    @Size(max = 10, message = "more than 10 chars")
	    private String employeeId;
	  
	    @NotEmpty
	    @Size(max = 30, message = "more than 30 chars")
	    private String firstName;
	    
	    @Size(max = 30, message = "more than 30 chars")
	    private String middleName;
	    
	    @NotEmpty
	    @Size(max = 30, message = "more than 30 chars")
	    private String lastName;
	    
  
	    @NotEmpty
	    private String designation;
	    
	    @NotEmpty
	    @Email(message = "Please enter a valid e-mail address")
	    private String email;

	    private String phoneNumber;
	    
	    
	    private String permanentAddress;
	   
	    private String localAddress;
	   
	    @NotEmpty
	    private String education;

	
	    @NotEmpty
	    private String reportingTo;
	 
	    @NotEmpty
	    private String departmentName;

	    @PositiveOrZero
		private int expAtJoiningYears;
	    @PositiveOrZero
		private int expAtjoiningMonths;
	    
		
		private int expAsOfInYears;
		private int expAsOfInMonths;
		
	    private String reportingManager;

		@NotEmpty
	    private String resourceType;
		
		@NotEmpty
	    private String officeLocation;
	    
		@NotNull
		@PastOrPresent
		@JsonFormat(pattern = "yyyy-MM-dd")
	    private Date dateOfJoin;

	    private Date dateOfExit;
	    
	    @NotNull
	    private EmployeeStatus status;
	    
	     private ChartDataDto chartData;
	   
	    @Min(value = 1)
	    @Max(value = 10)
	    private Long roleId;

	    private String uploadPicture;

	    private String uploadResume;
	 
	    private String profilePictureURL;

	    @Max(value = 100)
	    private Long deployable;
	    
	    private Boolean resumeUploaded;

	@JsonFormat(pattern = "yyyy-MM-dd")
	private LocalDateTime updateDate;

	private Long percentageOfAllocation;

	    private int completedProjects;
	    private int onGoingProjects;
	    private int noOfFutureAllocations;
	    private Map<String,String> primarySkill;
	    
	    private String remark;
	    
	    private String remarkMadeBy;
	    
	    private String remarkDesignation;
	    
	    
	    List<RemarkDto> remarksTrail =new ArrayList<>();
	    
	    private List<EmployeeCompetencyDto> competencies=new ArrayList<>();
	    private List<EmployeeCompetency_NewDto> competenciesNew=new ArrayList<>();
	    private List<CertificateDto> certificates=new ArrayList<>();
	    private List<PresentAllocationDto>  presentAllocation=new ArrayList<>();
	    private List<ProjectHistoryDto>  projectHistory =new ArrayList<>();
	    private List<ProjectHistoryDto>  futureAllocation =new ArrayList<>();
	    private List<AllocationHistory> allocationHistory =new ArrayList<>();
	    private List<VisaDetailsDto> visas = new ArrayList<>();

		//Audit Trail
	    private String auEmployeeId = null;
	    
	    private Map<String,String> secondarySkill;
	    
	    private Date lastUpdated;
	private String present_address_city;

	private String permanent_address_city;
	private String present_address_state;

	private String permanent_address_state;

	private LocalDateTime lastResumeReminderSentDate;
	//if the follow-up cycle is ongoing (true = continue reminders).
	private Boolean resumeReminderActive = false;

	private String department_head;


}
