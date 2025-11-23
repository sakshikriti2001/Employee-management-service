package com.oit.skillportal.entity;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@AllArgsConstructor
@NoArgsConstructor
@Data
@Entity
@Table
public class EmployeeType {

	
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    private long id;

    /**
     * 
     */
    private String organizationName;
    private String type;
}
