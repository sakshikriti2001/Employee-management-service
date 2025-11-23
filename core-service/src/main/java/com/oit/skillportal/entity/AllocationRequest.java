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

import com.fasterxml.jackson.annotation.JsonFormat;
import com.oit.skillportal.constants.AllocationType;
import com.oit.skillportal.constants.SubAllocationType;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import com.oit.skillportal.constants.AllocationRequestStatus;

@Data
@Entity 
@Table
@AllArgsConstructor
@NoArgsConstructor
public class AllocationRequest  {

	

	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Id
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "employee_id", referencedColumnName = "id")
	private Employee employee;
	
	

	@JoinColumn(name = "project_name", referencedColumnName = "shortName")
	@ManyToOne(fetch = FetchType.LAZY)
	private Project project;

	@Enumerated(EnumType.STRING)
	private AllocationType allocationType;

	@Enumerated(EnumType.STRING)
	private SubAllocationType subAllocationType;

	@JsonFormat(pattern = "dd-mm-yyyy")
	private Date allocationStartDate;

	@JsonFormat(pattern = "dd-mm-yyyy")
	private Date allocationEndDate;

	@Column(nullable = false)
	private Long percentageOfAllocation;

	private String billrate;

	@Column(nullable = false)
	private String projectRole;

	@Enumerated(EnumType.STRING)
	private AllocationRequestStatus status;

	private String currency;

	private String remark;

	private Long availableTimeHrs;

	@CreationTimestamp
	@Column(updatable = false)
	private Date createdOn;

}
