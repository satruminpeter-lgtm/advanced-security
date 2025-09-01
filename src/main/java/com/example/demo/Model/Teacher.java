package com.example.demo.Model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "facilitators")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Teacher {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    @Column(nullable = false,name = "firstName")
    private String firstName;
    @Column(nullable = false,name = "lastName")
    private String lastName;
    @Column(nullable = false,unique = true, name = "email")
    private String email;
    @Column(nullable = false,name = "password")
    private String password;
    @Enumerated(EnumType.STRING)
    private Gender gender;
    @Column(nullable = false,name = "course")
    private String subject;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id",referencedColumnName = "id")
    private User user;
}
