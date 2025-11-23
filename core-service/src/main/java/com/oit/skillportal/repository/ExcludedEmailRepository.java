package com.oit.skillportal.repository;


import com.oit.skillportal.entity.ExcludedEmailForResume;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ExcludedEmailRepository extends JpaRepository<ExcludedEmailForResume, Long> {
    boolean existsByEmail(String email);
    int deleteByEmailIgnoreCase(String email);
}