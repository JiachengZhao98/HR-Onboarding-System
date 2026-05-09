package com.beaconfire.hronboardingsystemauth.repository;

import com.beaconfire.hronboardingsystemauth.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
    Role findByRoleName(String roleName);
    List<Role> findRolesByRoleId(Long roleId);
}
