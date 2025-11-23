package com.oit.skillportal.entity;


import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.persistence.*;
import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.Table;

import org.hibernate.annotations.*;
import com.oit.skillportal.constants.EmployeeStatus;
import com.oit.skillportal.enums.CommonStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@FilterDef(name="activeEmpFilter",
		parameters = @ParamDef(name="status", type = "com.oit.skillportal.constants.EmployeeStatus"),
		defaultCondition = "status = :status"
)


@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table
@Filter(name = "activeEmpFilter")
public class Employee {

	@Id
	@Column(name = "id")
	private String employeeId;

	@Column(nullable = false)
	private String firstName;
	
	@Column(nullable = true)
	private String middleName;
	
	@Column(nullable = false)
	private String lastName;
	
	@Column(unique = true,nullable = false)
	private String email;
	
	@Column(nullable = false)
	private String education;

	private Date dateOfBirth;
	
	@Column(nullable = true)
	private String phoneNumber;
	
	
	@Column(nullable = true)
	private String localAddress;
	
	@Column(nullable = true)
	private String permanentAddress;
	
	
	@Column(nullable = false)
	private String designation;
	
	@Column(nullable = false)
	private String reportingTo;
	
	@Column(nullable = false)
	private String departmentName;
	
	@Column(nullable = false)
	private int expAsOfInYears;
	
	@Column(nullable = false)
	private int expAsOfInMonths;
	
	@Column(nullable = false)
	private int expAtJoiningYears;
	@Column(nullable = false)
	private int expAtjoiningMonths;
	
	
	@Column(nullable = false)
	private Date dateOfJoin;
	
	
	@Column(nullable = true)
	private Date dateOfExit;
	
	@Column(nullable = false)
	private String resourceType;
	
	

	@Column(nullable = false)
	private long roleId;
	

	
	@Column(nullable = false)
	private String officeLocation;
	
	@Column(nullable = false)
	private String uploadPicture;
	
	@Column(nullable = false)
	private String uploadResume;
	
	
	@Column(nullable = false)
	private Long deployable;

	private Long ga;

	private Long oh;

	private Date effectiveDate;
	
	private Long completedProjects=Long.valueOf(0);
	private Long onGoingProjects=Long.valueOf(0);;
	
	@Formula("100-deployable")
	private Long percentAllocation;
	
	@Formula("deployable*8/100")
	private Long availableTimeHrs;
	
	
	@Formula("8-(deployable*8/100)")
    private Long allocatedTimeHrs;
	
	
	@Enumerated(EnumType.ORDINAL)
	private EmployeeStatus status=EmployeeStatus.ACTIVE;
	 
	private CommonStatus dbStatus=CommonStatus.ACTIVE;

	//certifications set
	
	@OneToMany(targetEntity =EmployeeCertificate.class,
			 
		 	   cascade  = CascadeType.ALL,orphanRemoval = true,
		       fetch = FetchType.LAZY)
	@JoinColumn( name = "employee_id", referencedColumnName = "id")
	private List<EmployeeCertificate> certificates=new ArrayList<>() ;
	
	
	private String remark;
	
	private Boolean resumeUploaded;

	
	
	@CreationTimestamp
	@Column(updatable = false)
	private Date createdOn ;

	// We are not using @UpdateTimestamp directly to allow conditional updates to the 'updatedOn' field.
	// This is a temporary solution using @PreUpdate and a transient flag (skipUpdatedOn),
	// which can be improved or refactored in the future as needed.

//	@UpdateTimestamp
	private Date updatedOn ;

	@Transient
	private boolean skipUpdatedOn = false;

	@PreUpdate
	public void preUpdate() {
		System.out.println("PreUpdate called. skipUpdatedOn = " + skipUpdatedOn);
		if (!skipUpdatedOn) {
			this.updatedOn = new Date();
		}
	}
	
    private LocalDateTime updateDate; //resumeUpdatedDate

	@OneToMany(
		targetEntity = EmployeeCompetency_new.class,
		cascade = CascadeType.ALL,
		fetch = FetchType.EAGER
	)
	@JoinColumn( name = "employee_id", referencedColumnName = "id")
	private List<EmployeeCompetency_new> primarySkill = new ArrayList<>();
	
	@OneToMany(targetEntity =VisaDetails.class,
			 
		 	   cascade  = CascadeType.ALL,orphanRemoval = true,
		       fetch = FetchType.LAZY)
	@JoinColumn( name = "employee_id", referencedColumnName = "id")
	private List<VisaDetails> visaDetails=new ArrayList<>() ;

	private String present_address_city;

	private String permanent_address_city;

	private String present_address_state;

	private String permanent_address_state;

	private LocalDateTime lastResumeReminderSentDate;


	//if the follow-up cycle is ongoing (true = continue reminders).
	private Boolean resumeReminderActive = false;

	private String department_head;
}
