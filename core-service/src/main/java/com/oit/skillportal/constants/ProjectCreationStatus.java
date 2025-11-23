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
public enum ProjectCreationStatus implements BaseEnum {

	
	CREATED("Created"),
	INPROGRESS("In Progress"),
	CLOSED("Closed"),
	CANCELLED("Cancelled"),
	HOLD("On Hold");

	
	@Setter
    private String typeName;
   
   @Override
 @JsonValue
    public int getOrdinal() {
        return ordinal();
    }
}



