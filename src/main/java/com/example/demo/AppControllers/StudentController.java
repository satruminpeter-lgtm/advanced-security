package com.example.demo.AppControllers;

import com.example.demo.Model.Student;
import com.example.demo.Model.User;
import com.example.demo.Repository.StudentRepository;
import com.example.demo.Repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import javax.swing.text.html.Option;
import java.util.Optional;

@RestController
@RequestMapping("/student")
public class StudentController {
    private final UserRepository userRepository;
    private final StudentRepository studentRepository;

    public StudentController(UserRepository userRepository, StudentRepository studentRepository) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
    }

    @GetMapping("/view/profile")
    @PreAuthorize("hasAnyRole('STUDENT','ADMIN')")
    public ResponseEntity<?> studentInfo(@AuthenticationPrincipal UserDetails principal){
        if(principal==null){
            return ResponseEntity.status(402).body("Not Authenticated");
        }
        //fetch student information
        Student student=studentRepository.findByEmail(principal.getUsername()).orElseThrow(()->new RuntimeException("Student not found"));
        return ResponseEntity.ok(student);

    }
    //view student inform via user service
//    @GetMapping("/view/profile")
//    @PreAuthorize("hasAnyRole('STUDENT','ADMIN','TEACHER')")
//    public ResponseEntity<?> viewProfile(@AuthenticationPrincipal UserDetails principal) {
//        if (principal == null) {
//            return ResponseEntity.status(401).body("Not Authenticated");
//        }
//
//        String email = principal.getUsername();
//
//        // decide which type of user this is
//        if (principal.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_STUDENT"))) {
//            return ResponseEntity.ok(userService.getStudentProfile(email));
//        } else if (principal.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_TEACHER"))) {
//            return ResponseEntity.ok(userService.getTeacherProfile(email));
//        } else if (principal.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
//            return ResponseEntity.ok(userService.getAdminProfile(email));
//        }
//
//        return ResponseEntity.badRequest().body("Unsupported role");
//    }

    //update student info direct to the repository
    @PutMapping("/update/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public ResponseEntity<?> updateStudent(@PathVariable Long id,@RequestBody Student updatedStudent){
        Optional<Student> studentOpt=studentRepository.findById(id);
        if (studentOpt.isEmpty()){
            return ResponseEntity.badRequest().body("Student not found");
        }
        Student student=studentOpt.get();
        student.setFirstName(updatedStudent.getFirstName());
        student.setLastName(updatedStudent.getLastName());
        student.setEmail(updatedStudent.getEmail());
        student.setCourse(updatedStudent.getCourse());
        student.setGender(updatedStudent.getGender());

        studentRepository.save(student);
        return ResponseEntity.ok(student);

    }
    //update student info via user service
//    @PutMapping("/update/{id}")
//    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
//    public ResponseEntity<?> updateStudent(@PathVariable Long id, @RequestBody Student updatedStudent) {
//        try {
//            Student student = userService.updateStudent(id, updatedStudent);
//            return ResponseEntity.ok(student);
//        } catch (IllegalStateException e) {
//            return ResponseEntity.badRequest().body(e.getMessage());
//        }
//    }

    //delete student direcct via controller
    @PostMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteStudent(@PathVariable Long id){
        if (!studentRepository.existsById(id)){
            return ResponseEntity.badRequest().body("Student not found");
        }
        studentRepository.deleteById(id);
        return ResponseEntity.ok("student deleted");
    }
    //Delete student via user service class

//    @DeleteMapping("/delete/{id}")  // better to use DELETE instead of POST
//    @PreAuthorize("hasRole('ADMIN')")
//    public ResponseEntity<?> deleteStudent(@PathVariable Long id){
//        try {
//            userService.deleteStudent(id);
//            return ResponseEntity.ok("Student deleted successfully");
//        } catch (IllegalStateException e) {
//            return ResponseEntity.badRequest().body(e.getMessage());
//        }
//    }


}
