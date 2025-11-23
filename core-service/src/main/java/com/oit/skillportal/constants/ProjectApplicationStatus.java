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
public enum ProjectApplicationStatus implements BaseEnum{

	WAITINGAPPROVAL("Waiting Approval"),
	APPROVED("Approved"),
	RESUBMITTED("Resubmit"),
	REJECTED("Rejected");
	
	
	   @Setter
	    private String typeName;
	   
	   @Override
	 @JsonValue
	    public int getOrdinal() {
	        return ordinal();
	    }
}