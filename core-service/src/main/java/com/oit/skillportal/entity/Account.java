package com.oit.skillportal.entity;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.*;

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
public class Account implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 2728528310673758160L;

	@Id
	@Column(name = "id")
	private String accountId;

	@Column(unique = true, nullable = false)
	private String name;

	private String inadevAccountManager;

	private String country;

	@Enumerated(EnumType.STRING)
	private CommonStatus status = CommonStatus.ACTIVE;
	
	private String domain;
	
	private String address;
	
	private String contactName;
	
	
	private String contactEmail;
	
	
	private String contactPhoneNumber;
	
	private String uploadDocument;
	

	@CreationTimestamp
	@Column(updatable = false)
	private Date createdOn;

	@UpdateTimestamp
	private Date updatedOn;

}
