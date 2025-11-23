package com.oit.skillportal.entity;

import java.util.Date;

import com.oit.skillportal.constants.ProjectBillableStatus;
import com.oit.skillportal.constants.ProjectCreationStatus;
import com.oit.skillportal.constants.ProjectType;
import com.oit.skillportal.enums.CommonStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Data
@Entity

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table
public class Project {



	@Id
	@Column(name = "id")
	private String projectId;

	@Column(nullable = false)
	private String shortName;

	@Column(nullable = false)
	private String longName;

	
	private String projectManagerId;

//	@JsonFormat(pattern = "dd-mm-yyyy")
	private Date plannedStartDate;

//	@JsonFormat(pattern = "dd-mm-yyyy")
	private Date plannedEndDate;

//	@JsonFormat(pattern = "dd-mm-yyyy")
	private Date actualStartDate;

//	@JsonFormat(pattern = "dd-mm-yyyy")
	private Date actualEndDate;

	@Enumerated(EnumType.STRING)
	private ProjectType projectType;

	@JoinColumn(name = "account_id", referencedColumnName = "id")
	@ManyToOne
	private Account account;

	private String organizationName;
	private String technologyStack;
	private String domain;
	private String projectCategory;

	private Long assignedEmployee = Long.valueOf(0);

	private String remark;

	private String pricingModel;

	//@Enumerated(EnumType.STRING)
	//private CommonStatus status = CommonStatus.ACTIVE;
	
	@Enumerated(EnumType.ORDINAL)
	private ProjectCreationStatus status = ProjectCreationStatus.CREATED;

	@Enumerated(EnumType.STRING)
	private ProjectBillableStatus bstatus;
	
	private String projectStatus;

	private String referenceLink;

	@CreationTimestamp
	@Column(updatable = false)
	private Date createdOn;

	@UpdateTimestamp
	private Date updatedOn;

}
