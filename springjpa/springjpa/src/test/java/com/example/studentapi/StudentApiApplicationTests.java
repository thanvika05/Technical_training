package com.example.studentapi;

import com.example.studentapi.entity.Student;
import com.example.studentapi.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class StudentApiApplicationTests {

	private static final String BASIC_AUTH_HEADER = "Basic " + Base64.getEncoder()
			.encodeToString("student:change-me".getBytes(StandardCharsets.UTF_8));

	private static final String VALID_STUDENT = """
			{
			  "name": "Asha Sharma",
			  "email": "asha@example.com",
			  "department": "Computer Science",
			  "year": 2,
			  "phoneNumber": "+919876543210"
			}
			""";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private StudentRepository studentRepository;

	@BeforeEach
	void clearStudents() {
		studentRepository.deleteAll();
	}

	@Test
	void createAndReadStudent() throws Exception {
		mockMvc.perform(authenticated(post("/api/students")
						.contentType(MediaType.APPLICATION_JSON)
						.content(VALID_STUDENT)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id", notNullValue()))
				.andExpect(jsonPath("$.email").value("asha@example.com"));

		mockMvc.perform(authenticated(get("/api/students")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].name").value("Asha Sharma"));
	}

	@Test
	void requiresValidBasicAuthentication() throws Exception {
		mockMvc.perform(get("/api/students"))
				.andExpect(status().isUnauthorized());

		mockMvc.perform(authenticated(get("/api/students")))
				.andExpect(status().isOk());
	}

	@Test
	void updateAndDeleteStudent() throws Exception {
		Student student = studentRepository.save(new Student(
				"Asha Sharma", "asha@example.com", "Computer Science", 2, "+919876543210"));
		String updatedStudent = """
				{
				  "name": "Asha S",
				  "email": "asha@example.com",
				  "department": "Engineering",
				  "year": 3,
				  "phoneNumber": "+919876543210"
				}
				""";

		mockMvc.perform(authenticated(put("/api/students/{id}", student.getId())
						.contentType(MediaType.APPLICATION_JSON)
						.content(updatedStudent)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Asha S"))
				.andExpect(jsonPath("$.year").value(3));

		mockMvc.perform(authenticated(delete("/api/students/{id}", student.getId())))
				.andExpect(status().isNoContent());
		mockMvc.perform(authenticated(get("/api/students/{id}", student.getId())))
				.andExpect(status().isNotFound());
	}

	@Test
	void rejectsInvalidEmailAndDuplicateEmail() throws Exception {
		String invalidEmail = VALID_STUDENT.replace("asha@example.com", "not-an-email");
		mockMvc.perform(authenticated(post("/api/students")
						.contentType(MediaType.APPLICATION_JSON)
						.content(invalidEmail)))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.validationErrors.email").value("Email must be a valid email address"));

		mockMvc.perform(authenticated(post("/api/students")
						.contentType(MediaType.APPLICATION_JSON)
						.content(VALID_STUDENT)))
				.andExpect(status().isCreated());

		String duplicateEmail = VALID_STUDENT.replace("asha@example.com", "ASHA@example.com");
		mockMvc.perform(authenticated(post("/api/students")
						.contentType(MediaType.APPLICATION_JSON)
						.content(duplicateEmail)))
				.andExpect(status().isConflict());
	}

	@Test
	void returnsNotFoundAndBadRequestForInvalidStudentIds() throws Exception {
		mockMvc.perform(authenticated(get("/api/students/{id}", Long.MAX_VALUE)))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.message").value("Student with id " + Long.MAX_VALUE + " was not found"));

		mockMvc.perform(authenticated(get("/api/students/not-a-number")))
				.andExpect(status().isBadRequest());
	}

	private MockHttpServletRequestBuilder authenticated(MockHttpServletRequestBuilder request) {
		return request.header("Authorization", BASIC_AUTH_HEADER);
	}
}
