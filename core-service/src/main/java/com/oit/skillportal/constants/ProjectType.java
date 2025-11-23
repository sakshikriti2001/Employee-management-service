package com.oit.skillportal.constants;



import java.util.stream.Stream;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
public enum ProjectType  {
	
	INTERNAL("INTERNAL"),
	EXTERNAL("EXTERNAL");
	
	
private String code;
    
    private ProjectType(String code) {
        this.code=code;
    }
    
    @JsonCreator
    public static ProjectType decode(final String code) {
        return Stream.of(ProjectType.values()).filter(targetEnum -> targetEnum.code.equals(code)).findFirst().orElse(null);
    }
    
    @JsonValue
    public String getCode() {
        return code;
    }


	

	

	@Setter
	    private String typeName;
	
}

