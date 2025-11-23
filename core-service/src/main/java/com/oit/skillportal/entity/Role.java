package com.oit.skillportal.entity;

import java.util.Date;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;

import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.oit.skillportal.enums.CommonStatus;

@Builder
//@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Role {

	
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Id
	private Long id;
	//role name SuperAdmin,admin,manager etc
	@NonNull
	private String name;
	
	private String description;
	
	@ManyToMany(fetch= FetchType.EAGER,cascade=CascadeType.PERSIST)
	@JoinTable(name="role_menu",
			uniqueConstraints = {@UniqueConstraint(columnNames={"role_id", "menu_id"})},
			joinColumns = {@JoinColumn(name = "role_id",referencedColumnName = "id")},
			 inverseJoinColumns = {@JoinColumn(name = "menu_id",referencedColumnName = "id")})
	   
	@JsonIgnore
	private List<Menu> menus;
  
	
	private CommonStatus status=CommonStatus.ACTIVE;
	
	@CreationTimestamp
	@Column(updatable = false)
	private Date createdOn ;
	
	
	@UpdateTimestamp 
	private Date updatedOn ;
}