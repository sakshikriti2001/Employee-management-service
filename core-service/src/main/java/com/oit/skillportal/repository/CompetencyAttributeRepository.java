package com.oit.skillportal.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.oit.skillportal.entity.Competency;
import com.oit.skillportal.entity.CompetencyAttribute;

public interface CompetencyAttributeRepository  extends JpaRepository<CompetencyAttribute,Long>{

List<CompetencyAttribute> findAllByCompetency(Competency competency);

Optional<CompetencyAttribute> findFirstByNameAndCompetency(String name,Competency competency);

@Query(value="select distinct  c.name from competency_attribute c",nativeQuery = true)
List<String> getAllNames();



}
