package com.oit.skillportal.entity;

import javax.persistence.*;
import com.oit.skillportal.enums.CommonStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class EmployeeCompetencyAttribute {

	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Id
	private Long id;
	
	@Column(name = "employee_competency_id")
    private Long  employeeCompetency;
	
	@Column(name = "competency_attribute_id")
	private Long competencyAttributeId;
	
	
	private String name;
		
	private Long maxScore;
	
	private CommonStatus status=CommonStatus.ACTIVE;
	
	
	
//	@ManyToOne
//	@PrimaryKeyJoinColumns(value = {
//			@PrimaryKeyJoinColumn(name = "employee_id", referencedColumnName = "employee_id"),
//		    @PrimaryKeyJoinColumn(name = "competency_id", referencedColumnName = "competency_id")	
//			
//	})
//	private EmployeeCompetency employeeCompetency;
	
	
	
//	@OneToOne(cascade = CascadeType.ALL)
//	@JoinColumn(name="competency_attribute_id", referencedColumnName = "id")
//	private CompetencyAttribute competencyAttribute;
//	
	
	

}
