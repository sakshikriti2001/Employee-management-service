package com.oit.skillportal.repository;

import com.oit.skillportal.entity.Employee;
import com.oit.skillportal.entity.EmployeeES;
import com.oit.skillportal.enums.CommonStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmployeeESRepository extends JpaRepository<EmployeeES, String> {

	@Query("SELECT e FROM EmployeeES e WHERE e.dbStatus=:dbStatus AND e.email!='abc@inadev.com' ORDER By e.createdOn DESC")
    Page<EmployeeES> findAllEmployeePaginated(@Param("dbStatus") CommonStatus dbStatus, Pageable pageable);

    @Query("SELECT e From EmployeeES e WHERE e.dbStatus=:dbStatus AND ( e.status='0' OR e.status='2' OR e.status='3' ) AND e.email!='abc@inadev.com' ORDER By e.createdOn DESC ")
    Page<EmployeeES> findActiveEmployeePaginated(@Param("dbStatus") CommonStatus dbStatus, Pageable pageable);

    @Query("SELECT e FROM EmployeeES e WHERE e.dbStatus=0 AND e.email!='abc@inadev.com' AND (" +
            "e.id like %?1% " +
            "OR e.name like %?2% " +
            "OR e.designation like %?3% " +
            "OR e.primarySkill like %?4% " +
            "OR e.department_name like %?5% " +
            "OR e.education like %?6% " +
            "OR e.office_location like %?7% " +
            "OR e.projects like %?8% " +
            "OR e.statusName like %?9% " +
            "OR e.visaCountry like %?10% " +
            "OR e.visaType like %?11% " +
            "OR e.secondarySkill like %?12% " +
            "OR e.certificates like %?13% " +
            "OR e.lastUpdated like %?14% " +
            "OR e.present_address_city like %?15% "+
            "OR e.permanent_address_city like %?16% "+
            "OR e.department_head like %?17% "+
            ") ORDER By e.createdOn DESC")
    Page<EmployeeES> searchAllEmployeesPaginated(
            String idKeyWord,
            String nameKeyWord,
            String designationKeyWord,
            String primarySkillKeyWord,
            String department_nameKeyWord,
            String educationKeyWord,
            String office_locationKeyWord,
            String projectsKeyWord,
            String statusKeyWord,
            String visaCountryKeyWord,
            String visaTypeKeyWord,
            String secondarySkillKeyWord,
            String certificationKeyWord,
            String lastUpdatedKeyWord,
            String presentCityKeyWord,
            String permanentCityKeyWord,
            String department_head,
            Pageable pageable
    );

    @Query("SELECT e FROM EmployeeES e WHERE e.dbStatus=0 AND ( e.status='0' OR e.status='2' OR e.status='3' ) AND e.email!='abc@inadev.com' AND (" +
            "e.id like %?1% " +
            "OR e.name like %?2% " +
            "OR e.designation like %?3% " +
            "OR e.primarySkill like %?4% " +
            "OR e.department_name like %?5% " +
            "OR e.education like %?6% " +
            "OR e.office_location like %?7% " +
            "OR e.projects like %?8% " +
            "OR e.statusName like %?9% " +
            "OR e.visaCountry like %?10% " +
            "OR e.visaType like %?11% " +
            "OR e.secondarySkill like %?12% " +
            "OR e.certificates like %?13% " +
            "OR e.lastUpdated like %?14% " +
            "OR e.present_address_city like %?15% "+
            "OR e.permanent_address_city like %?16% "+
            "OR e.department_head like %?17% "+
            ") ORDER By e.createdOn DESC")
    Page<EmployeeES> searchActiveEmployeesPaginated(
            String idKeyWord,
            String nameKeyWord,
            String designationKeyWord,
            String primarySkillKeyWord,
            String department_nameKeyWord,
            String educationKeyWord,
            String office_locationKeyWord,
            String projectsKeyWord,
            String statusKeyWord,
            String visaCountryKeyWord,
            String visaTypeKeyWord,
            String secondarySkillKeyWord,
            String certificationKeyWord,
            String lastUpdatedKeyWord,
            String presentCityKeyWord,
            String permanentCityKeyWord,
            String department_head,
            Pageable pageable
    );

    @Query("SELECT e FROM EmployeeES e WHERE e.dbStatus=:dbStatus ORDER By e.createdOn DESC")
    List<EmployeeES> findAllEmployee(@Param("dbStatus") CommonStatus dbStatus);

    @Query("SELECT e From EmployeeES e WHERE e.dbStatus=:dbStatus AND ( e.status='0' OR e.status='2' OR e.status='3' ) ORDER By e.createdOn DESC")
    List<EmployeeES> findAllActiveEmployee(@Param("dbStatus") CommonStatus dbStatus);

}
