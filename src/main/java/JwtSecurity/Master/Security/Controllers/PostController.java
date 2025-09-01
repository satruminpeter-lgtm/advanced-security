package JwtSecurity.Master.Security.Controllers;

import JwtSecurity.Master.Security.Model.Students;
import JwtSecurity.Master.Security.Model.User;
import JwtSecurity.Master.Security.Repositories.StudentRepository;
import JwtSecurity.Master.Security.Repositories.UserRepository;
import JwtSecurity.Master.Security.Service.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class PostController {
    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private JwtService jwtService;
    @Autowired
    private UserDetailsService userDetailsService;



    //register user
    @PostMapping("/register/user")
    public ResponseEntity<?> registerUser(@RequestBody User user){
        if (userRepository.findByUsername(user.getUsername()).isPresent()){
            return ResponseEntity.badRequest().body("username already exist");
        }
        user.setPassword(new BCryptPasswordEncoder().encode(user.getPassword()));
        userRepository.save(user);
        return ResponseEntity.ok("User registered successfully");
    }
    //login endpoint - Jwt token
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User user) {
        try {
            // 1. Authenticate the username & password
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(user.getUsername(), user.getPassword())
            );

            // 2. Load user details from database
            UserDetails userDetails = userDetailsService.loadUserByUsername(user.getUsername());

            // 3. Generate token - make sure JwtService has a method that accepts UserDetails
            String jwt = jwtService.generateToken(userDetails.getUsername());

            // 4. Return token in response
            return ResponseEntity.ok(Map.of("token", jwt));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid username or password");
        }
    }
    //admin-only: get all users
    @GetMapping("/admin/users")
    @PreAuthorize("hasRole('ADMIN')")
    public List<User> getAllUser(){
        return userRepository.findAll();
    }

    //admin-only: get list all student
    @GetMapping("/admin/students")
    @PreAuthorize("hasRole('ADMIN')")
    public List<Students> getAllStedentAdmin(){
        return studentRepository.findAll();
    }
    //admin or user: get students
    @GetMapping("/user/students")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public List<Students> getStudentsForUser(){
        return studentRepository.findAll();
    }
    //user or admin add student
    @PostMapping("/add/students")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<?> addStudent(@RequestBody Students students){
        students.setPassword(new BCryptPasswordEncoder().encode(students.getPassword()));
        studentRepository.save(students);
        return ResponseEntity.ok("Student added successfull");
    }
}
