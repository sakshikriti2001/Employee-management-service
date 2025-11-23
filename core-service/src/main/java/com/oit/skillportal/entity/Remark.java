package com.oit.skillportal.entity;

import java.util.Date;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.oit.skillportal.constants.RemarkType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@Entity
@Table
@AllArgsConstructor
@NoArgsConstructor
public class Remark {

	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Id
	@Column(name = "id")
    private Long remarkId;
	//menu name 
	@Enumerated(EnumType.STRING)
	private RemarkType remarkType;
	private String remarkText;
    //person name and ID 
	private String remarkMadeBy;
	//person designation or role.
	private String remarksDesignation;
	
	private Long referenceId;
	private String referenceEntity;
	private String remarkDate;
	private String remarkTime;
	
	@CreationTimestamp
	@Column(updatable = false)
	private Date createdOn ;
	
	
	@UpdateTimestamp 
	private Date updatedOn ;
	
}