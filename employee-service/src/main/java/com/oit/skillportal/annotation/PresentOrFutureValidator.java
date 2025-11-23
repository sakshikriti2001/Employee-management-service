package com.oit.skillportal.annotation;


import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
public class PresentOrFutureValidator
implements ConstraintValidator<PresentOrFuture, Date> {
	
@Override
public final void initialize(final PresentOrFuture annotation) {
	
	//to do
}




public final boolean isValid(final Date value,
    final ConstraintValidatorContext context) {

	Date currentDate = new Date();
   
    LocalDate input = value.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

	LocalDate today = currentDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

 
	
    return  input.isEqual(today) || input.isAfter(today); 
}
}
