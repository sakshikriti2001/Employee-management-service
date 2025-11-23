package com.oit.skillportal.repository;


import com.oit.skillportal.entity.ProjectRole;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProjectRoleRepository extends JpaRepository<ProjectRole, Integer> {

	List<ProjectRole> findAllByOrderByName();
}
