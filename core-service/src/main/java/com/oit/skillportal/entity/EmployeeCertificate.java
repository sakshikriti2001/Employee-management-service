package com.oit.skillportal.entity;

import java.util.Date;


import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import javax.persistence.ManyToOne;
import javax.persistence.Table;
import com.fasterxml.jackson.annotation.JsonFormat;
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
public class EmployeeCertificate {

	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Id
	private Long id;
		
	@Column(nullable = false)
	private String certificateName;
	
	private Date certificateDate;
	
	@Column( nullable = false)
	private String organizationName;
	
	@Column( nullable = false)
	private String grade;
	
	private boolean doesNotExpire=false;
	
	private String uploadFile;
	
	private Date endDate;
	
	@Enumerated(EnumType.STRING)
	private CommonStatus status=CommonStatus.ACTIVE;
	

}
