package com.oit.skillportal.repository;

import com.oit.skillportal.entity.Domains;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DomainsRepository extends JpaRepository<Domains,Integer> {
}
