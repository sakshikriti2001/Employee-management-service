package com.oit.skillportal.entity;

import java.util.Date;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;
import javax.persistence.Table;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.format.annotation.DateTimeFormat;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.oit.skillportal.constants.AllocationRequestStatus;
import com.oit.skillportal.constants.AllocationStatus;
import com.oit.skillportal.constants.AllocationType;
import com.oit.skillportal.constants.SubAllocationType;
import com.oit.skillportal.enums.CommonStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
@Entity
@Table
public class ResourceAllocation {
	
	
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Id
	private Long id;
	
	@OneToOne(cascade = CascadeType.ALL,  fetch = FetchType.LAZY)
	@JoinColumn(name = "employee_id",referencedColumnName = "id")
    private Employee employee;
	
	@OneToOne(cascade = CascadeType.ALL,  fetch = FetchType.LAZY)
	@JoinColumn(name = "allocation_request_id", referencedColumnName = "id")
    private AllocationRequest allocationRequest;
	
	@OneToOne(cascade = CascadeType.ALL,  fetch = FetchType.LAZY )
	@JoinColumn(name = "project_id", referencedColumnName = "id")
    private Project project;
	
	@Enumerated(EnumType.STRING)
	private AllocationType allocationType;
	
	@Enumerated(EnumType.STRING)
	private SubAllocationType subAllocationType;
	
	
	@Column(nullable = false)
	private Date allocationStartDate;
	
	@Column(nullable = false)
	private Date allocationEndDate;
	
	@Column(nullable = false)
	private Long percentageOfAllocation;
	
	private Long remainingHrsAvailable;
	
	@Column
	private String billrate;
	
	@Column
	private String projectRole;
	
	private String is_active="Y";
	
	@Enumerated(EnumType.STRING)
	private AllocationRequestStatus status;
	
	@Enumerated(EnumType.STRING)
	private AllocationStatus allocationStatus=AllocationStatus.ACTIVE;
	
	@CreationTimestamp
	@Column(updatable = false)
	private Date createdOn ;
	
	
	@UpdateTimestamp 
	private Date updatedOn ;
}
