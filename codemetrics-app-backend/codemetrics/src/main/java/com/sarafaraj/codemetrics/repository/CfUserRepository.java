package com.sarafaraj.codemetrics.repository;

import com.sarafaraj.codemetrics.model.CfUser;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CfUserRepository extends JpaRepository<CfUser, String> {
    
} 
