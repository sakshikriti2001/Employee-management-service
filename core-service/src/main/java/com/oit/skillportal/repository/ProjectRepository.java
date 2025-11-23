package com.oit.skillportal.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.oit.skillportal.entity.Account;
import com.oit.skillportal.entity.Project;
import com.oit.skillportal.enums.CommonStatus;

@Repository
public interface ProjectRepository extends JpaRepository<Project, String>, JpaSpecificationExecutor<Project> {

	List<Project> findAllByOrderByProjectIdDesc();

	List<Project> findProjectByStatus(CommonStatus status);

	Project findProjectByProjectIdAndStatus(String projectId, CommonStatus status);
	Project findProjectByProjectId(String projectId);

	Optional<Project> findByProjectId(String projectId);

	Project findFirstByProjectId(String projectId);

	List<Project> findAllByOrderByCreatedOnDesc();

	Project findTopByOrderByProjectIdDesc();

	boolean existsByShortName(String shortName);
	
	Project findFirstByShortName(String shortName);
	
	boolean existsByProjectId(String projectId);
	
	//List<Project> findAllByAccount(String account);
	
	
	@Query("Select p from Project p where p.account.accountId = :accountId")
	List<Project> findAllByAccount(@Param("accountId") String accountId);
   
	
     Project findByShortName(String name);
	Project findByLongName(String name);
	
	

}

