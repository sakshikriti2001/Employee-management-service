package com.oit.skillportal.entity;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.oit.skillportal.enums.CommonStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
@Entity
@Table
public class AllocationHistory {

	
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Id
	private Long id;
	
	@Column(nullable = false)
	String employeeId;
	
	private Long deployable;
	private Long ga;
	private Long oh;
	
	@Column(nullable = false)
	private Date effectiveDate;
	
	
	private Date startDate;
	
	
	private Date endDate;
	

	
	
	@CreationTimestamp
	@Column(updatable = false)
	private Date createdOn ;
	
	
	@UpdateTimestamp 
	private Date updatedOn ;
}
