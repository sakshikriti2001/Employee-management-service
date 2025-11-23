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
public enum AllocationType implements BaseEnum {
	BILLABLE("Billable"), NONBILLABLE("Non Billable");
	
	@Setter
    private String typeName;
   
   @Override
   @JsonValue
    public int getOrdinal() {
        return ordinal();
    }
}
