package com.oit.skillportal.repository;

import com.oit.skillportal.entity.TechnologyStack;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TechnologyStackRepository extends JpaRepository<TechnologyStack,Integer> {
}
