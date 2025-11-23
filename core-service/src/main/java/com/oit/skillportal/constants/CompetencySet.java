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
public enum CompetencySet implements BaseEnum {
	PRIMARY("Primary"), SECONDARY("Secondary");
	
	@Setter
    private String setName;
   
   @Override
   @JsonValue
    public int getOrdinal() {
        return ordinal();
    }
}
