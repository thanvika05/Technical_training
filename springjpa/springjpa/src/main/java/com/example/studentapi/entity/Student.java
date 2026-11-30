package com.example.studentapi.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "students", uniqueConstraints = {
		@UniqueConstraint(name = "uk_students_email", columnNames = "email")
})
public class Student {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String name;

	@Column(nullable = false)
	private String email;

	@Column(nullable = false)
	private String department;

	@Column(name = "academic_year", nullable = false)
	private Integer year;

	@Column(name = "phone_number", nullable = false)
	private String phoneNumber;

	protected Student() {
	}

	public Student(String name, String email, String department, Integer year, String phoneNumber) {
		this.name = name;
		this.email = email;
		this.department = department;
		this.year = year;
		this.phoneNumber = phoneNumber;
	}

	public Long getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public String getEmail() {
		return email;
	}

	public String getDepartment() {
		return department;
	}

	public Integer getYear() {
		return year;
	}

	public String getPhoneNumber() {
		return phoneNumber;
	}

	public void update(String name, String email, String department, Integer year, String phoneNumber) {
		this.name = name;
		this.email = email;
		this.department = department;
		this.year = year;
		this.phoneNumber = phoneNumber;
	}
}
