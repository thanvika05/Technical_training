package com.example.studentapi.service;

import com.example.studentapi.dto.StudentRequest;
import com.example.studentapi.dto.StudentResponse;
import com.example.studentapi.entity.Student;
import com.example.studentapi.exception.DuplicateEmailException;
import com.example.studentapi.exception.StudentNotFoundException;
import com.example.studentapi.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class StudentServiceImpl implements StudentService {

	private final StudentRepository studentRepository;

	public StudentServiceImpl(StudentRepository studentRepository) {
		this.studentRepository = studentRepository;
	}

	@Override
	public StudentResponse createStudent(StudentRequest request) {
		String email = normalizeEmail(request.email());
		if (studentRepository.existsByEmailIgnoreCase(email)) {
			throw new DuplicateEmailException(email);
		}

		Student student = new Student(
				request.name().trim(), email, request.department().trim(),
				request.year(), request.phoneNumber().trim());
		return toResponse(studentRepository.save(student));
	}

	@Override
	@Transactional(readOnly = true)
	public List<StudentResponse> getAllStudents() {
		return studentRepository.findAll().stream()
				.map(this::toResponse)
				.toList();
	}

	@Override
	@Transactional(readOnly = true)
	public StudentResponse getStudentById(Long id) {
		return toResponse(findStudent(id));
	}

	@Override
	public StudentResponse updateStudent(Long id, StudentRequest request) {
		Student student = findStudent(id);
		String email = normalizeEmail(request.email());
		if (studentRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
			throw new DuplicateEmailException(email);
		}

		student.update(
				request.name().trim(), email, request.department().trim(),
				request.year(), request.phoneNumber().trim());
		return toResponse(studentRepository.save(student));
	}

	@Override
	public void deleteStudent(Long id) {
		studentRepository.delete(findStudent(id));
	}

	private Student findStudent(Long id) {
		return studentRepository.findById(id).orElseThrow(() -> new StudentNotFoundException(id));
	}

	private String normalizeEmail(String email) {
		return email.trim().toLowerCase(Locale.ROOT);
	}

	private StudentResponse toResponse(Student student) {
		return new StudentResponse(
				student.getId(), student.getName(), student.getEmail(), student.getDepartment(),
				student.getYear(), student.getPhoneNumber());
	}
}
