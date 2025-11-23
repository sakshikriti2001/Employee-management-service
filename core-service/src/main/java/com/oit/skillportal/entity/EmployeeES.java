package com.oit.skillportal.entity;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import javax.persistence.Table;

import org.hibernate.annotations.CreationTimestamp;

import com.oit.skillportal.constants.EmployeeStatus;
import com.oit.skillportal.enums.CommonStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
//@Table(name = "employee_es", uniqueConstraints = {@UniqueConstraint(columnNames = {"email"})})
@Table(name = "employee_es")
//@Document(indexName = ESIndices.SKILL_PORTAL_EMPLOYEE_INDEX)
public class EmployeeES implements Serializable {

    @Id
    private String id;

    private String name;

    private String email;

    private String education;

    private String phone_no;

    private String designation;

    private String reporting_to;

    private String department_name;

    private Integer expAsOfInYears;

    private Integer expAsOfInMonths;

    private String date_of_join;

    private String date_of_exit;

    private String start_date;

    private String resource_type;

    private String office_location;

    private String roleId = "6";

    private String uploadPicture;

    private String uploadResume;

    private String primarySkill;

    private String secondarySkill;

    private String projects;

    private String percentOfAllocation;

    private Long totalPercentageOfAllocation;

    private Double billablePercentage;

    private String experience;

    private String statusName;

    @Enumerated(EnumType.ORDINAL)
    private EmployeeStatus status=EmployeeStatus.ACTIVE;

    private CommonStatus dbStatus=CommonStatus.ACTIVE;

    @CreationTimestamp
    @Column(updatable = false)
    private Date createdOn ;
    
    private String visaCountry;
    
    private String visaType;
    
    private String certificates;
    
    private String lastUpdated;
    private String present_address_city;

    private String permanent_address_city;
    private String present_address_state;

    private String permanent_address_state;
    private Date lastResumeReminderSentDate;
    //if the follow-up cycle is ongoing (true = continue reminders).
    private Boolean resumeReminderActive = false;

    private String department_head;
}
