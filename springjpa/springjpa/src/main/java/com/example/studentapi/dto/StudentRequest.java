package com.example.studentapi.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record StudentRequest(
		@NotBlank(message = "Name is required")
		@Size(max = 100, message = "Name must be at most 100 characters")
		String name,

		@NotBlank(message = "Email is required")
		@Email(message = "Email must be a valid email address")
		@Size(max = 254, message = "Email must be at most 254 characters")
		String email,

		@NotBlank(message = "Department is required")
		@Size(max = 100, message = "Department must be at most 100 characters")
		String department,

		@NotNull(message = "Year is required")
		@Min(value = 1, message = "Year must be between 1 and 6")
		@Max(value = 6, message = "Year must be between 1 and 6")
		Integer year,

		@NotBlank(message = "Phone number is required")
		@Pattern(regexp = "^\\+?[0-9]{7,15}$",
				message = "Phone number must contain 7 to 15 digits and may start with +")
		String phoneNumber
) {
}
