package com.oit.skillportal.entity;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Embeddable;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Embeddable
@AllArgsConstructor
@NoArgsConstructor
public  class EmployeeCompetencyId implements Serializable{

	private static final long serialVersionUID = 1L;
	 

	@Column(name = "employee_id")
    private String employeeId;
	@Column(name = "competency_id")
    private Long competencyId;
    
   
    
	
}
