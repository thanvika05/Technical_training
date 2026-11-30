package com.example.studentapi.service;

import com.example.studentapi.dto.StudentRequest;
import com.example.studentapi.dto.StudentResponse;

import java.util.List;

public interface StudentService {

	StudentResponse createStudent(StudentRequest request);

	List<StudentResponse> getAllStudents();

	StudentResponse getStudentById(Long id);

	StudentResponse updateStudent(Long id, StudentRequest request);

	void deleteStudent(Long id);
}
