package com.example.demo.AppControllers;
import com.example.demo.DTO.*;
import com.example.demo.Model.User;
import com.example.demo.Repository.UserRepository;
import com.example.demo.Service.EmailService;
import com.example.demo.Service.JwtService;
import com.example.demo.Service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.RememberMeServices;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;
    private final UserService userService;
    private final EmailService emailService;
    private final RememberMeServices meServices;
    private final UserRepository userRepository;
    private final AuthenticationManager authManager;

    public AuthController(JwtService jwtService,UserDetailsService userDetailsService, UserService userService, EmailService emailService, RememberMeServices meServices, UserRepository userRepository, AuthenticationManager authManager) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
        this.userService = userService;
        this.emailService = emailService;
        this.meServices = meServices;
        this.userRepository = userRepository;
        this.authManager = authManager;
    }
    //login request
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody loginRequest req,
                                   HttpServletRequest httpReq,
                                   HttpServletResponse httpRes ){
        Authentication authentication =authManager.authenticate(new UsernamePasswordAuthenticationToken(req.getEmail(),req.getPassword()));
        //create jwt
        String token=jwtService.generateToken(req.getEmail());
        long expire=jwtService.extractExpiration(token).getTime()-System.currentTimeMillis();
        if(req.isRememberMe()){
            meServices.loginSuccess(httpReq,httpRes,authentication);
        }
        return ResponseEntity.ok(new JwtResponse(token,expire));
    }
    //===whoAM
    @GetMapping("/me")
    public ResponseEntity<?> me(@AuthenticationPrincipal UserDetails principal){
        if(principal==null) return ResponseEntity.status(401).build();
        return ResponseEntity.ok(principal);
    }
    //===admin registration
    @PostMapping("/register/admin")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> registerHeadDpt(@Valid @RequestBody HeadDptRequest request){
        userService.createHeadDpt(
                request.getEmail(),
                request.getFirstName(),
                request.getLastName(),
                request.getPassword(),
                request.getDepartment(),
                request.getGender()
        );
        return ResponseEntity.ok("Head of Dpt registered successfully");
    }
    //===Admin register facilitators===
    @PostMapping("/register/teacher")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> registerTeacher(@Valid @RequestBody TeacherRegisterRequest request){
        userService.createTeachers(
                request.getEmail(),
                request.getFirstName(),
                request.getLastName(),
                request.getPassword(),
                request.getSubject(),
                request.getGender()
        );

        return ResponseEntity.ok("Teacher registered successfully");
    }
    //===Student register
    @PostMapping("/register/student")
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public ResponseEntity<?> registerStudent(@Valid @RequestBody StudentRegisterRequest request){
        String tempPass=userService.createStudent(
                request.getEmail(),
                request.getFirstName(),
                request.getLastName(),
                request.getPassword(),
                request.getCourse(),
                request.getGender()
        );
        //Email credential to student
        emailService.send(
                request.getEmail(),
                "Your student account",
                """
                Hello %s,

                Your account has been created.
                Username: %s
                Temporary Password: %s

                Please log in and change your password.

                Regards,
                School System
                """.formatted(request.getFirstName(), request.getEmail(), tempPass)
        );
        return ResponseEntity.ok("Student created and credentials emailed");
    }
    //change password
    @PostMapping("/change/password")
    public ResponseEntity<?> changePassword(@AuthenticationPrincipal UserDetails principal, @Valid @RequestBody ChangePasswordRequest request){
        if (principal==null) return ResponseEntity.status(401).body("Not Authenticed");
        User user=userRepository.findByEmail(principal.getUsername()) .orElseThrow(()->new UsernameNotFoundException("User not found"));
        //verify old password
        if (!new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder().matches(request.getOldPassword(), user.getPassword())){
            return ResponseEntity.badRequest().body("old password is incorrect");
        }
        userService.ChangePassword(user,request.getNewPassword());
        return ResponseEntity.ok("Password changed");
    }

}
