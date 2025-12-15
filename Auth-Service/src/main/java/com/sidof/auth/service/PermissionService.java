package com.sidof.auth.service;

import com.sidof.auth.model.Permission;
import com.sidof.auth.repo.PermissionRepository;
import lombok.RequiredArgsConstructor;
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
@RequiredArgsConstructor
public class PermissionService {

    private final PermissionRepository permissionRepository;

    public Permission createPermission(String name) {
        if (permissionRepository.findByName(name).isPresent()) {
            throw new IllegalStateException("Permission already exists: " + name);
        }

        Permission p = new Permission();
        p.setName(name.toUpperCase());
        return permissionRepository.save(p);
    }
}
