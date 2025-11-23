package com.oit.skillportal.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.oit.skillportal.constants.CompetencySet;
import com.oit.skillportal.entity.EmployeeCompetency_new;

@Repository
public interface EmployeeCompetency_NewRepository extends JpaRepository<EmployeeCompetency_new, Long>{
	
	List<EmployeeCompetency_new> findAllByEmployeeIdOrderByCreatedOnAsc(String employeeId);

	
	List<EmployeeCompetency_new> findAllByEmployeeIdOrderByCreatedOnDesc(String employeeId);

	List<EmployeeCompetency_new> findByEmployeeId(String employeeId);
	
    void deleteAllByEmployeeId(String employeeId);


	boolean existsByIdAndEmployeeId(Long id, String employeeId);
	
	boolean existsByNameAndCatagoryAndEmployeeId(String name, String catagory, String employeeId);
	
	boolean existsByCompetencySetAndEmployeeId(CompetencySet competencySet, String employeeId);

	@Query("select count(e) from EmployeeCompetency_new e where e.employeeId=?1 and e.competencySet=?2")
	long countByEmployeeIdAndCompetencySet(String employeeId,CompetencySet competencySet);

	EmployeeCompetency_new findByIdAndEmployeeId(Long id, String employeeId);
		
	//EmployeeCompetency_new findFirstByEmployeeIdByOrderByScoreDesc(String employeeId);
	
	//EmployeeCompetency_new findTopByEmployeeIdOrderByScoreDesc(String employeeId);
	
	
}
