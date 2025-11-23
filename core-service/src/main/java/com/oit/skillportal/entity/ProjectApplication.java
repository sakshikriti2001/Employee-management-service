package com.oit.skillportal.entity;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.oit.skillportal.constants.ProjectApplicationStatus;
import com.oit.skillportal.constants.ProjectBillableStatus;
import com.oit.skillportal.constants.ProjectType;
import com.oit.skillportal.enums.CommonStatus;

import lombok.Data;

@Data
@Entity
@Table
public class ProjectApplication {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Long id;

	@Column(unique = true, nullable = false)
	private String shortName;

	@Column(nullable = false)
	private String longName;

	// private String description;

	// private Employee projectManagerId;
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

	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "account_id", referencedColumnName = "id")
	private Account account;

	private String organizationName;
	private String technologyStack;
	private String domain;
	private String projectCategory;

	private Long assignedEmployee = Long.valueOf(0);

	private String remark;

	private String pricingModel;

	@Enumerated(EnumType.ORDINAL)
	private ProjectApplicationStatus status = ProjectApplicationStatus.WAITINGAPPROVAL;

	@Enumerated(EnumType.STRING)
	private ProjectBillableStatus bstatus;

	
	private String referenceLink;

	@CreationTimestamp
	@Column(updatable = false)
	private Date createdOn;

	@UpdateTimestamp
	private Date updatedOn;


}