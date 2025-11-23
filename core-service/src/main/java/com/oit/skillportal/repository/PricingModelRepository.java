package com.oit.skillportal.repository;

import com.oit.skillportal.entity.PricingModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PricingModelRepository extends JpaRepository<PricingModel,Integer> {
}
