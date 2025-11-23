package com.oit.skillportal.entity;

import java.util.Date;
import javax.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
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
public class EmployeeCompetency {

	
	
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Id
	private Long id;
	
	private String name;
	
	@Column(name = "employee_id")
    private String employeeId;

	@Column(name = "competency_id")
    private Long competencyId;
    
     
    private CommonStatus status=CommonStatus.ACTIVE;
    
    private Long score;
   // private List<EmployeeCompetencyAttribute> attributes=new ArrayList<>();
    
    
    
    @CreationTimestamp
	@Column(updatable = false)
	private Date createdOn ;
	
	
	@UpdateTimestamp 
	private Date updatedOn ;
    
   // private Long score;
	
	
}
