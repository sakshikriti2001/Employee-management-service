package com.oit.skillportal.entity;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

@Data
@Entity
@Table
public class Notification {
	
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Id
	private Long id;
	private String notificaitonChannel;
	
	//need to define notification types? welcome,password reset, approval,login-logout ,reminder etc
	private String notificationType;
	
	@Temporal(TemporalType.TIMESTAMP)
	@JsonFormat(pattern = "dd-mmm-yyyy HH:mm:ss", timezone = "GMT+5:30")
	private Date lastnotficaitonSend;
	
	@Column(nullable = false)
	private String recipientEmailId;
	
	
	@CreationTimestamp
	@Column(updatable = false)
	private Date createdOn ;
	
	
	@UpdateTimestamp 
	private Date updatedOn ;
}
