package com.oit.skillportal.constants;


import com.fasterxml.jackson.annotation.JsonValue;
import com.oit.skillportal.enums.BaseEnum;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
@AllArgsConstructor
@NoArgsConstructor
@Getter
public enum SubAllocationType implements BaseEnum  {
	
	
	BILLABLE("Billable"), BLOCKED ("Blocked"),PROJECTBENCH("Project Bench"),GA("GA"),OH("OH"),PROPOSED("Proposed"),CENTRALBENCH("Central Bench");
	
	@Setter
    private String typeName;
   
   @Override
   @JsonValue
    public int getOrdinal() {
        return ordinal();
    }
   }
