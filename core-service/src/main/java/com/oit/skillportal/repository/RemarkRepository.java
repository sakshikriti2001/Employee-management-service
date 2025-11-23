package com.oit.skillportal.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.oit.skillportal.constants.RemarkType;
import com.oit.skillportal.entity.Remark;

public interface RemarkRepository extends JpaRepository<Remark, Long> {

	
	
	 List<Remark> findAllByReferenceIdAndRemarkTypeOrderByCreatedOnDesc(Long referenceId,RemarkType remarkType) ;
	
	 List<Remark> findAllByReferenceEntityAndRemarkTypeOrderByCreatedOnDesc(String referenceEntity,RemarkType remarkType) ;
	
}