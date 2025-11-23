package com.oit.skillportal.entity;


import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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
import javax.persistence.ManyToMany;
import javax.persistence.OneToMany;
import javax.persistence.Table;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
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
public class Competency {

	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Id
	private Long id;
	
	@OneToMany(mappedBy = "competency",fetch = FetchType.LAZY,cascade = CascadeType.ALL,  orphanRemoval = true)
	private List<CompetencyAttribute> attribute=new ArrayList<>();
	 
	
	@Column(unique = true,nullable = false)
	private String name;
	
	//private String description;
	
	@Enumerated(EnumType.STRING)
	private CommonStatus status=CommonStatus.ACTIVE;
	
//	@JsonIgnoreProperties(value = "employees")
//	@ManyToMany(fetch= FetchType.LAZY,cascade=CascadeType.ALL,mappedBy = "competencies")
//    private List<Employee> employees=new ArrayList<>();
//	
//	
	
	@CreationTimestamp
	@Column(updatable = false)
	private Date createdOn ;
	
	
	@UpdateTimestamp 
	private Date updatedOn ;
}
