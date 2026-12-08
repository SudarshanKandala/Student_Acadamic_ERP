
package com.academic.erp.config;

import com.academic.erp.entity.CourseEntity;
import com.academic.erp.entity.EnrollmentEntity;
import com.academic.erp.entity.FacultyEntity;
import com.academic.erp.entity.GradeEntity;
import com.academic.erp.entity.StudentEntity;

import com.academic.erp.repository.CourseRepository;
import com.academic.erp.repository.EnrollmentRepository;
import com.academic.erp.repository.FacultyRepository;
import com.academic.erp.repository.GradeRepository;
import com.academic.erp.repository.StudentRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Component
public class DemoDataInitializer implements CommandLineRunner {

    private final FacultyRepository facultyRepository;
    private final CourseRepository courseRepository;
    private final StudentRepository studentRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final GradeRepository gradeRepository;
    private final PasswordEncoder passwordEncoder;

    public DemoDataInitializer(
            FacultyRepository facultyRepository,
            CourseRepository courseRepository,
            StudentRepository studentRepository,
            EnrollmentRepository enrollmentRepository,
            GradeRepository gradeRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.facultyRepository = facultyRepository;
        this.courseRepository = courseRepository;
        this.studentRepository = studentRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.gradeRepository = gradeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {

        /*
         * 1. Find existing faculty records.
         *
         * IMPORTANT:
         * Never overwrite an existing faculty email.
         * Google OAuth authorization uses the email stored in MySQL.
         */

        FacultyEntity facultyOne =
                facultyRepository.findByEmployeeIdIgnoreCase("FAC1001")
                        .orElseGet(() -> facultyRepository.save(
                                new FacultyEntity(
                                        "FAC1001",
                                        "Dr. Ananya Rao",
                                        "myselfsudarshan123@gmail.com",
                                        passwordEncoder.encode("Faculty@123")
                                )
                        ));

        FacultyEntity facultyTwo =
                facultyRepository.findByEmployeeIdIgnoreCase("FAC1002")
                        .orElseGet(() -> facultyRepository.save(
                                new FacultyEntity(
                                        "FAC1002",
                                        "Prof. Rahul Mehta",
                                        "kandalasudai@gmail.com",
                                        passwordEncoder.encode("Faculty@123")
                                )
                        ));

        /*
         * 2. Find or create courses.
         */

        CourseEntity distributedSystems = getOrCreateCourse(
                "CSE301",
                "Distributed Systems",
                4,
                "Systems",
                "CS-204"
        );

        CourseEntity databaseSystems = getOrCreateCourse(
                "CSE302",
                "Advanced Database Systems",
                3,
                "Data Engineering",
                "CS-105"
        );

        CourseEntity operatingSystems = getOrCreateCourse(
                "CSE303",
                "Advanced Operating Systems",
                4,
                "Systems",
                "CS-208"
        );

        CourseEntity machineLearning = getOrCreateCourse(
                "CSE401",
                "Machine Learning",
                4,
                "Artificial Intelligence",
                "AI-301"
        );

        CourseEntity computerNetworks = getOrCreateCourse(
                "CSE402",
                "Computer Networks",
                3,
                "Systems",
                "CS-110"
        );

        /*
         * 3. Assign courses to faculty.
         *
         * FAC1001:
         * CSE301, CSE302, CSE303
         *
         * FAC1002:
         * CSE302, CSE401, CSE402
         *
         * CSE302 is a co-taught course.
         */

        distributedSystems.addFaculty(facultyOne);
        databaseSystems.addFaculty(facultyOne);
        operatingSystems.addFaculty(facultyOne);

        databaseSystems.addFaculty(facultyTwo);
        machineLearning.addFaculty(facultyTwo);
        computerNetworks.addFaculty(facultyTwo);

        courseRepository.saveAll(List.of(
                distributedSystems,
                databaseSystems,
                operatingSystems,
                machineLearning,
                computerNetworks
        ));

        /*
         * 4. Find or create students.
         */

        List<StudentEntity> students = List.of(

                getOrCreateStudent(
                        "IMT23CSE001",
                        "Aarav Sharma",
                        "aarav.sharma@student.edu"
                ),

                getOrCreateStudent(
                        "IMT23CSE002",
                        "Diya Patel",
                        "diya.patel@student.edu"
                ),

                getOrCreateStudent(
                        "IMT23CSE003",
                        "Ishaan Verma",
                        "ishaan.verma@student.edu"
                ),

                getOrCreateStudent(
                        "IMT23CSE004",
                        "Meera Nair",
                        "meera.nair@student.edu"
                ),

                getOrCreateStudent(
                        "IMT23CSE005",
                        "Kabir Reddy",
                        "kabir.reddy@student.edu"
                ),

                getOrCreateStudent(
                        "IMT23CSE006",
                        "Sana Khan",
                        "sana.khan@student.edu"
                ),

                getOrCreateStudent(
                        "IMT23CSE007",
                        "Vihaan Iyer",
                        "vihaan.iyer@student.edu"
                ),

                getOrCreateStudent(
                        "IMT23CSE008",
                        "Anaya Gupta",
                        "anaya.gupta@student.edu"
                )
        );

        /*
         * 5. Create student-course enrolments.
         *
         * Existing enrolments are preserved.
         * Duplicate enrolments are not inserted.
         */

        for (int i = 0; i < students.size(); i++) {

            StudentEntity student = students.get(i);

            ensureEnrollment(distributedSystems, student);
            ensureEnrollment(databaseSystems, student);

            if (i < 6) {
                ensureEnrollment(operatingSystems, student);
            }

            if (i >= 2) {
                ensureEnrollment(machineLearning, student);
            }

            if (i % 2 == 0) {
                ensureEnrollment(computerNetworks, student);
            }
        }

        /*
         * 6. Insert one initial grade if it does not exist.
         * Existing grades are never overwritten.
         */

        EnrollmentEntity initialEnrollment =
                enrollmentRepository.findByCourse_IdAndStudent_Id(
                        distributedSystems.getId(),
                        students.get(0).getId()
                ).orElseThrow();

        if (gradeRepository.findByEnrollment_Id(initialEnrollment.getId()).isEmpty()) {

            gradeRepository.save(
                    new GradeEntity(
                            initialEnrollment,
                            new BigDecimal("88.50"),
                            facultyOne
                    )
            );
        }
    }

    private CourseEntity getOrCreateCourse(
            String code,
            String title,
            int credits,
            String specialization,
            String room
    ) {
        return courseRepository.findByCourseCodeIgnoreCase(code)
                .orElseGet(() -> courseRepository.save(
                        new CourseEntity(
                                code,
                                title,
                                credits,
                                specialization,
                                room
                        )
                ));
    }

    private StudentEntity getOrCreateStudent(
            String rollNumber,
            String name,
            String email
    ) {
        return studentRepository.findByRollNumberIgnoreCase(rollNumber)
                .orElseGet(() -> studentRepository.save(
                        new StudentEntity(
                                rollNumber,
                                name,
                                email
                        )
                ));
    }

    private void ensureEnrollment(
            CourseEntity course,
            StudentEntity student
    ) {
        if (enrollmentRepository.findByCourse_IdAndStudent_Id(
                course.getId(),
                student.getId()
        ).isEmpty()) {

            enrollmentRepository.save(
                    new EnrollmentEntity(course, student)
            );
        }
    }
}
