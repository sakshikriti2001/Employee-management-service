package com.oit.skillportal.repository;

import com.oit.skillportal.entity.AuthUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface AuthUserRepository extends JpaRepository<AuthUser, Long> {

}
