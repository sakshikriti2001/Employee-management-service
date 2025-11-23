package com.oit.skillportal.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.oit.skillportal.entity.EmployeeCompetencyAttribute;

@Repository
public interface EmployeeCompetencyAttributeRepository extends JpaRepository<EmployeeCompetencyAttribute, Long>{

	List<EmployeeCompetencyAttribute> findAllByEmployeeCompetency(Long id);

	@Query(value="delete from employee_competency_attribute e where e.employee_competency_id = :cid",nativeQuery = true)
	void deleteAllByEmployeeCompetency(@Param("cid") Long id);

	
	boolean existsByEmployeeCompetency(Long id);

}
