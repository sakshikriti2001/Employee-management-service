package com.oit.skillportal.entity;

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

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.oit.skillportal.enums.CommonStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

import javax.persistence.CascadeType;
@Data
@Entity
@Table
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CompetencyAttribute {

	
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Id
	private Long id;
	
	@Column(nullable = false)
	private String name;
	
	//private String description;
	
   
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	 @JoinColumn(name = "competency_id")
	@JsonProperty(access = JsonProperty.Access.WRITE_ONLY) 
    private Competency competency;
	
	
  
	
	@Enumerated(EnumType.STRING)
	private CommonStatus status=CommonStatus.ACTIVE;
}
