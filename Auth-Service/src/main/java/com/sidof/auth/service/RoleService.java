package com.sidof.auth.service;

import com.sidof.auth.model.Role;
import com.sidof.auth.repo.RoleRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * <blockquote><pre>
 * Author   : @Dountio
 * LinkedIn : @SidofDountio
 * GitHub   : @SidofDountio
 * Version  : V1.0
 * Email    : sidofdountio406@gmail.com
 * Since    : 12/7/25
 * </blockquote></pre>
 */


@Service
public class RoleService {
    @Autowired
    private RoleRepository roleRepository;

    public Role getRoleByName(String name) {
        return roleRepository.findByName(name).orElseThrow(() -> new EntityNotFoundException("Role with name [" + name + "] does not exist"));
    }

    public Role saveNewRole(String name) {
        if (roleRepository.findByName(name).isPresent()) {
            throw new IllegalStateException("Role exist with that name :" + name);
        }
        Role newRole = new Role();
        newRole.setName(name);
        return roleRepository.save(newRole);
    }
}
