package com.oit.skillportal.entity;

import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToMany;
import javax.persistence.Table;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.oit.skillportal.enums.CommonStatus;

import lombok.*;

//@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table


public class Menu {

	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Id
	private Long id;
	
	@Column(unique = true,nullable = false)
	private String name;
	
	
	private String description;
	
	
	@Enumerated(EnumType.STRING)
	private CommonStatus status;
	
	@ManyToMany(cascade = CascadeType.PERSIST,mappedBy = "menus",fetch = FetchType.LAZY)
    @JsonIgnore
	private transient List<Role> roles ;
	
}
