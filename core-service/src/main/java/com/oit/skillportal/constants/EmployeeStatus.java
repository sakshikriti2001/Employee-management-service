package com.oit.skillportal.constants;

import com.fasterxml.jackson.annotation.JsonValue;
import com.oit.skillportal.enums.BaseEnum;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
public enum EmployeeStatus implements BaseEnum {

	ACTIVE("0", "Active"),
	INACTIVE("1", "InActive"),
	ONNOTICE("2", "OnNotice"),
	SABBATICAL("3", "Sabbatical");

	@Setter
	private String typeName;

	@Setter
	private String displayName;

	@Override
	@JsonValue
	public int getOrdinal() {
		return ordinal();
	}
}
