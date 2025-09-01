package com.example.demo.Service;

import com.example.demo.Model.Role;
import com.example.demo.Repository.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {
    @Autowired
    private RoleRepository roleRepository;
    @Override
    public void run(String... args) throws Exception {
        createRoleIfNotExist("ROLE_ADMIN");
        createRoleIfNotExist("ROLE_TEACHER");
        createRoleIfNotExist("ROLE_STUDENT");

    }

    private void createRoleIfNotExist(String roleName) {
        roleRepository.findByName(roleName).orElseGet(()->{
            Role role=Role.builder().name(roleName).build();
            return roleRepository.save(role);
        });
    }
}
