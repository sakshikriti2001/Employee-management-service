package com.oit.skillportal.constants;

import java.util.stream.Stream;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
public enum ProjectBillableStatus {

	BILLABLE("BILLABLE"), NONBILLABLE("NON BILLABLE");

	private String code;

	private ProjectBillableStatus(String code) {
		this.code = code;
	}

	@JsonCreator
	public static ProjectBillableStatus decode(final String code) {
		return Stream.of(ProjectBillableStatus.values()).filter(targetEnum -> targetEnum.code.equals(code)).findFirst()
				.orElse(null);
	}

	@JsonValue
	public String getCode() {
		return code;
	}

	@Setter
	private String typeName;

}