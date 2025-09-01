package com.example.demo.Model;

import com.fasterxml.jackson.annotation.JsonCreator;
import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "students")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    @Column(nullable = false,name = "firstName")
    private String firstName;
    @Column(nullable = false,name = "lastName")
    private String lastName;
    @Column(nullable = false,name = "course")
    private String course;
    @Column(nullable = false,name = "password")
    private String password;
    @Column(nullable = false,unique = true,name = "email")
    private String email;
    @Enumerated(EnumType.STRING)
    private Gender gender;
    //each student will have one role
    @OneToOne
    @JoinColumn(name = "user-id",referencedColumnName = "id")
    private User user;

}
