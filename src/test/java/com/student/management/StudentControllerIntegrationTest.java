package com.student.management;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.student.management.repository.CourseRepository;
import com.student.management.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
@ActiveProfiles("test")
class StudentControllerIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private CourseRepository courseRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        studentRepository.deleteAll();
        courseRepository.deleteAll();
    }

    @Test
    void fullCrudAndValidationFlow() throws Exception {
        // 1. Create Course (201 Created)
        mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "BCA",
                                  "name": "Bachelor of Computer Applications",
                                  "durationMonths": 36
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("BCA"));

        // 2. Create Student (201 Created)
        String createResponse = mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "rollNumber": "BCA-101",
                                  "name": "Rahul Verma",
                                  "email": "rahul@example.com",
                                  "phone": "9876543210",
                                  "marks": 85,
                                  "courseCode": "BCA"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rollNumber").value("BCA-101"))
                .andExpect(jsonPath("$.courseCode").value("BCA"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        // Extract generated student ID safely without relying on Jackson package versions
        long studentId = Long.parseLong(createResponse.replaceAll(".*\"id\"\\s*:\\s*(\\d+).*", "$1"));

        // 3. Duplicate email -> 409 Conflict
        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "rollNumber": "BCA-102",
                                  "name": "Duplicate",
                                  "email": "rahul@example.com",
                                  "phone": "9876543211",
                                  "marks": 75,
                                  "courseCode": "BCA"
                                }
                                """))
                .andExpect(status().isConflict());

        // 4. Invalid request -> 400 Bad Request with fieldErrors
        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "rollNumber": "",
                                  "name": "A",
                                  "email": "not-an-email",
                                  "marks": 150,
                                  "courseCode": "BCA"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.marks").exists());

        // 5. GET by ID & Roll Number & Filter
        mockMvc.perform(get("/api/students/" + studentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Rahul Verma"));

        mockMvc.perform(get("/api/students/roll/BCA-101"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("rahul@example.com"));

        mockMvc.perform(get("/api/students").param("course", "BCA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        // 6. PUT full update
        mockMvc.perform(put("/api/students/" + studentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "rollNumber": "BCA-101",
                                  "name": "Rahul K Verma",
                                  "email": "rahul@example.com",
                                  "phone": "9876543210",
                                  "marks": 88,
                                  "courseCode": "BCA"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Rahul K Verma"))
                .andExpect(jsonPath("$.marks").value(88));

        // 7. PATCH partial marks update
        mockMvc.perform(patch("/api/students/" + studentId + "/marks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "marks": 94 }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.marks").value(94));

        // 8. Top scorers & Stats
        mockMvc.perform(get("/api/students/top").param("minMarks", "90"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(get("/api/students/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalStudents").value(1))
                .andExpect(jsonPath("$.highestMarks").value(94))
                .andExpect(jsonPath("$.studentsByCourse.BCA").value(1));

        // 9. Pagination
        mockMvc.perform(get("/api/students/page")
                        .param("page", "0")
                        .param("size", "5")
                        .param("sortBy", "marks")
                        .param("dir", "desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1));

        // 10. DELETE & 404 verification
        mockMvc.perform(delete("/api/students/" + studentId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/students/" + studentId))
                .andExpect(status().isNotFound());
    }
}
