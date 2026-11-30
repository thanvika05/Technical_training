package com.example.studentapi.dto;

public record StudentResponse(
		Long id,
		String name,
		String email,
		String department,
		Integer year,
		String phoneNumber
) {
}
