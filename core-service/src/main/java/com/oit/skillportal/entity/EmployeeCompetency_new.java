package com.oit.skillportal.entity;

import java.util.Date;
import javax.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.oit.skillportal.constants.CompetencySet;
import com.oit.skillportal.constants.CompetencyType;
import com.oit.skillportal.enums.CommonStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Data
@Table
public class EmployeeCompetency_new {

	
	
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Id
	private Long id;
	
	private String name;
	
	@Column(name = "employee_id")
    private String employeeId;

	@Column(name = "competency_id")
    private Long competencyId;
    
	@Enumerated(EnumType.STRING)
    private CommonStatus status=CommonStatus.ACTIVE;

    @CreationTimestamp
	@Column(updatable = false)
	private Date createdOn ;
	
	
	@UpdateTimestamp 
	private Date updatedOn ;
    
	private Long Experience_Years;
	
	private Long Experience_Months;
	
	@Enumerated(EnumType.STRING)
	private CompetencySet competencySet;
	
	@Enumerated(EnumType.STRING)
	private CompetencyType competencyType;
	
	private String catagory;
	
	private String subskill;
	
	
}
