package com.oit.skillportal.entity;

import java.util.Date;


import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.oit.skillportal.constants.BoolEnum;
import com.oit.skillportal.constants.*;
import com.oit.skillportal.enums.CommonStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table
@Builder


public class User {
    
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Id
	private Long id;
	
	@JoinColumn(name = "employee_id",referencedColumnName = "id")
	@OneToOne
	private Employee employee;
	
	@Column(unique = true,nullable = false)
	private String email;
	
	@Column(nullable = true)
	private String passwordhash;
	
	@Temporal(TemporalType.TIMESTAMP)
	@JsonFormat(pattern = "dd-mmm-yyyy HH:mm:ss", timezone = "GMT+5:30")
	private Date lastloginon;
	
	private BoolEnum ispasswordreset;
	
	private String welcometoken;
	
	@Temporal(TemporalType.TIMESTAMP)
	private Date tokenexpireson;
	
	@Temporal(TemporalType.TIMESTAMP)
	private Date tokenusedon;
	
	@Enumerated(EnumType.STRING)
	private CommonStatus status;

	
	@CreationTimestamp
	@Column(updatable = false)
	private Date createdOn ;
	
	
	@UpdateTimestamp 
	private Date updatedOn ;
	
	private boolean isActive=true;
}
