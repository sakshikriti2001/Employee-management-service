package com.oit.skillportal.constants;

import com.fasterxml.jackson.annotation.JsonValue;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;


@AllArgsConstructor
@Getter
public enum BoolEnum {
	 IS_FALSE(false),
	    IS_TRUE(true);

	    @Setter
	    private boolean is;

	  

	   
	    
	    
}
