package com.crewmeister.cmcodingchallenge.validations;

import java.time.LocalDate;

import com.crewmeister.cmcodingchallenge.constants.Constants;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class SupportedDateValidator implements ConstraintValidator<ValidSupportedDate, LocalDate> {

	@Override
	public boolean isValid(LocalDate date, ConstraintValidatorContext context) {
		LocalDate today = LocalDate.now(Constants.BUSINESS_ZONE);
		if(date == null) {
			return true;
		}

        if (date.isBefore(Constants.MIN_SUPPORTED_DATE)) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                    "Date must be on or after 1999-01-01"
            ).addConstraintViolation();
            return false;
        }

        if (date.isAfter(today)) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                    "Date cannot be in the future"
            ).addConstraintViolation();
            return false;
        }

        return true;
	}

}
