package com.example.demo.Repository;

import com.example.demo.Model.HeadDpt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface HeadDptRepository extends JpaRepository<HeadDpt,Long> {
    Optional<HeadDpt> findByEmail(String email);
}
