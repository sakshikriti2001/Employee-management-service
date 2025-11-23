package com.oit.skillportal.entity;

import lombok.Data;

import javax.persistence.*;

@Data
@Entity
@Table
public class Organization {


    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    private long id;
    private String name;
}
