package com.hoang.hncstore_backend.iam.repository;

import com.hoang.hncstore_backend.iam.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
}
