package com.oit.skillportal.constants;

import java.util.stream.Stream;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
public enum AllocationRequestStatus {
	APPROVED("Approved"), PENDING("Pending"), REJECTED("Rejected"), CANCELLED("Cancelled"),
	CONFLICT("Conflict");

	
	private String code;

	private AllocationRequestStatus(String code) {
		this.code = code;
	}

	@JsonCreator
	public static AllocationRequestStatus decode(final String code) {
		return Stream.of(AllocationRequestStatus.values()).filter(targetEnum -> targetEnum.code.equals(code)).findFirst()
				.orElse(null);
	}
	
	

	@JsonValue
	public String getCode() {
		return code;
	}

	
	
	
	@Setter
	private String typeName;

	   @JsonValue
	    public int getOrdinal() {
	        return ordinal();
	    }


}
