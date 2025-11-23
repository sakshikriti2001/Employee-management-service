package com.oit.skillportal.entity;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.Data;

@Data
@Entity
@Table
public class Country {

	
	@GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
	private long id;
	
	private String country;
	
	}
