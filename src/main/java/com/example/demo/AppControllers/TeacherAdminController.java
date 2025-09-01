package com.example.demo.AppControllers;

import com.example.demo.Model.HeadDpt;
import com.example.demo.Model.Teacher;
import com.example.demo.Repository.TeacherRepository;
import com.example.demo.Repository.HeadDptRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/main")
public class TeacherAdminController {
    private final TeacherRepository teacherRepository;
    private final HeadDptRepository dptRepository;

    public TeacherAdminController(TeacherRepository teacherRepository, HeadDptRepository dptRepository) {
        this.teacherRepository = teacherRepository;
        this.dptRepository = dptRepository;
    }
    //check admin profile
    @GetMapping("/headDpt")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> adminView(@AuthenticationPrincipal UserDetails principal){
        if (principal==null){
            return ResponseEntity.badRequest().body("User not authenticated");
        }
        HeadDpt headDpt=dptRepository.findByEmail(principal.getUsername()).orElseThrow(()->new RuntimeException());
        return ResponseEntity.ok(headDpt);
    }
    //check teacher profile
    @GetMapping("/teacher/profile")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public ResponseEntity<?> teacherProfile(@AuthenticationPrincipal UserDetails principal){
        if (principal==null){
            return ResponseEntity.badRequest().body("Teacher not found");
        }
        Teacher teacher = teacherRepository.findByEmail(principal.getUsername()).orElseThrow(()->new RuntimeException());
        return ResponseEntity.ok(teacher);
    }
    //update teacher information
    @PutMapping("/teacher/update/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> teacherUpdateInfo(@PathVariable Long id,@RequestBody Teacher teacherUpdate){
        Optional<Teacher> updatedTech=teacherRepository.findById(id);
        if (updatedTech.isEmpty()){
            return ResponseEntity.badRequest().body("Teacher not found");
        }
        Teacher teacher=updatedTech.get();
        teacher.setFirstName(teacherUpdate.getFirstName());
        teacher.setLastName(teacherUpdate.getLastName());
        teacher.setGender(teacherUpdate.getGender());
        teacher.setSubject(teacherUpdate.getSubject());
        teacher.setEmail(teacherUpdate.getEmail());
        teacherRepository.save(teacher);
        return ResponseEntity.ok(teacher);
    }
    //update headDpt info
    @PutMapping("/head/update/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> teacherHeadDptInfo(@PathVariable Long id,@RequestBody HeadDpt headDptUpdate){
        Optional<HeadDpt> updateHead=dptRepository.findById(id);
        if (updateHead.isEmpty()){
            return ResponseEntity.badRequest().body("Teacher not found");
        }
        HeadDpt headDpt=updateHead.get();
        headDpt.setFirstName(headDptUpdate.getFirstName());
        headDpt.setLastName(headDptUpdate.getLastName());
        headDpt.setGender(headDptUpdate.getGender());
        headDpt.setEmail(headDptUpdate.getEmail());
        dptRepository.save(headDpt);
        return ResponseEntity.ok(headDpt);
    }
    //delete teacher info
    @PostMapping("/teacher/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteTeacher(@PathVariable Long id){
        if (!teacherRepository.existsById(id)){
            return ResponseEntity.badRequest().body("Teacher not exist");
        }
        teacherRepository.deleteById(id);
        return ResponseEntity.ok("Student deleted successful");
    }
    //delete admin info
    @PostMapping("/head/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteHeadDpt(@PathVariable Long id){
        if (!dptRepository.existsById(id)){
            return ResponseEntity.badRequest().body("head of department not exist");
        }
        dptRepository.deleteById(id);
        return ResponseEntity.ok("Student deleted successful");
    }
}
