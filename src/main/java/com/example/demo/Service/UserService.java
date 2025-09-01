package com.example.demo.Service;

import com.example.demo.Model.*;
import com.example.demo.Repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.Set;

@Service
public class UserService {
    private final UserRepository users;
    private final StudentRepository students;
    private final TeacherRepository teacherRepository;
    private final RoleRepository roles;
    private final PasswordEncoder encoder;
    private final HeadDptRepository dptRepository;


    public UserService(UserRepository userRepository, StudentRepository studentRepository, RoleRepository roleRepository, UserRepository users, StudentRepository students,
                       TeacherRepository teacherRepository, RoleRepository roles, PasswordEncoder encoder, HeadDptRepository dptRepository) {
        this.users = users;
        this.students = students;
        this.teacherRepository = teacherRepository;
        this.roles = roles;
        this.encoder = encoder;
        this.dptRepository = dptRepository;
    }
    //create admin
    public String createHeadDpt(String email, String firstName, String lastName,
                                String rawPassword, String department, String gender){
        if(users.existsByEmail(email))throw new IllegalStateException("User already registered");
        Role teacherRole=roles.findByName("ROLE_ADMIN").orElseThrow(()->new IllegalStateException("missing role Teacher"));

        User user=User.builder()
                .email(email)
                .password(encoder.encode(rawPassword))
                .enabled(true)
                .roles(Set.of(teacherRole))
                .build();
        user=users.save(user);

        HeadDpt fali=HeadDpt.builder()
                .firstName(firstName)
                .lastName(lastName)
                .department(department)
                .email(email) // ✅ missing before
                .password(encoder.encode(rawPassword)) // ✅ missing before
                .gender(Gender.fromString(gender))
                .user(user)
                .build();
        fali=dptRepository.save(fali);

        return "Head of Department "+department+ " " +firstName+" "+lastName+"Registered successfully";
    }
    //create teachers
    public String createTeachers(String email, String firstName, String lastName,
                                 String rawPassword, String subject, String gender){
        if(users.existsByEmail(email))throw new IllegalStateException("User already registered");
        Role teacherRole=roles.findByName("ROLE_TEACHER").orElseThrow(()->new IllegalStateException("missing role Teacher"));

        User user=User.builder()
                .email(email)
                .password(encoder.encode(rawPassword))
                .enabled(true)
                .roles(Set.of(teacherRole))
                .build();
        user=users.save(user);

        Teacher fali= Teacher.builder()
                .firstName(firstName)
                .lastName(lastName)
                .subject(subject)
                .email(email) // ✅ missing before
                .password(encoder.encode(rawPassword)) // ✅ missing before
                .gender(Gender.fromString(gender))
                .user(user)
                .build();
        fali=teacherRepository.save(fali);

        return "Teacher " +firstName+" "+lastName+"Registered successfully";
    }
    //create student
    public  String createStudent(String email,String firstName,String lastName,String password,String course,String gender){
        if(users.existsByEmail(email))throw new IllegalStateException("User already registered");
        Role studentRole=roles.findByName("ROLE_STUDENT").orElseThrow(()->new IllegalStateException("missing role student"));

        String temp = generateTempPassword();
        User user=User.builder()
                .email(email)
                .password(encoder.encode(temp))
                .enabled(true)
                .roles(Set.of(studentRole))
                .build();
        user=users.save(user);

        Student std=Student.builder()
                .firstName(firstName)
                .lastName(lastName)
                .course(course)
                .email(email) // ✅ missing before
                .password(encoder.encode(password))// ✅ missing before
                .gender(Gender.fromString(gender))
                .user(user)
                .build();
        std=students.save(std);

        return "Student " +firstName+" "+lastName+"Registered successfully";
    }
    public void ChangePassword(User user, String newRawPassword){
        user.setPassword(encoder.encode(newRawPassword));
        users.save(user);
    }
    public boolean passwordMatches(User user,String raw){
        return encoder.matches(raw,user.getPassword());
    }
    //generate temporary password
    private static String generateTempPassword(){
        byte[] bt=new byte[12];
        new SecureRandom().nextBytes(bt);
        return Base64.getEncoder().withoutPadding().encodeToString(bt);
    }
    //Read profile info of user via
    public Student getStudentProfile(String email) {
        return students.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Student not found"));
    }

    public Teacher getTeacherProfile(String email) {
        return teacherRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Teacher not found"));
    }

    public HeadDpt getAdminProfile(String email) {
        return dptRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Admin not found"));
    }

//
//    //update information
//
//    public Student updateStudent(Long id, Student updatedStudent) {
//        Student student = studentRepository.findById(id)
//                .orElseThrow(() -> new IllegalStateException("Student not found"));
//
//        student.setFirstName(updatedStudent.getFirstName());
//        student.setLastName(updatedStudent.getLastName());
//        student.setCourse(updatedStudent.getCourse());
//        student.setGender(updatedStudent.getGender());
//
//        // if email was updated, also update User entity
//        if (!student.getEmail().equals(updatedStudent.getEmail())) {
//            student.setEmail(updatedStudent.getEmail());
//            student.getUser().setEmail(updatedStudent.getEmail());
//            userRepository.save(student.getUser());
//        }
//
//        return studentRepository.save(student);
//    }
//    //delete info
//    public void deleteStudent(Long id) {
//        Student student = studentRepository.findById(id)
//                .orElseThrow(() -> new IllegalStateException("Student not found"));
//
//        // remove linked user first
//        if (student.getUser() != null) {
//            userRepository.delete(student.getUser());
//        }
//
//        studentRepository.delete(student);
//    }



}
