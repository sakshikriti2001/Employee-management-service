package com.oit.skillportal.repository;

import com.oit.skillportal.entity.AuditTrail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuditTrailRepository extends JpaRepository<AuditTrail, Long> {

    @Query("select distinct au.transactionId from AuditTrail au where au.apiCalled = ?1")
    List<String> findDistinctByTransactionId(String apiName);
    List<AuditTrail> findByTransactionId(String transactionId);
}