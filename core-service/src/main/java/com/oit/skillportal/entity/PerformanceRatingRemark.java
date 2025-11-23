package com.oit.skillportal.entity;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

@Data
@Entity
@Table
public class PerformanceRatingRemark {
	
	
	
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Id
	private Long id;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "resource_allocation_id", referencedColumnName = "id")
	private ResourceAllocation resourceAllocation;
	
	
	
	private String performanceRemark; 
	private Long rating;
	
	private Date remarkGivenOn;
	
	private String createdBy;
	
	private String designation;
	
	
	
	@CreationTimestamp
	@Column(updatable = false)
	private Date createdOn ;
	
	
	@UpdateTimestamp 
	private Date updatedOn ;

}
