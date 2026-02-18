package com.demo.springJwt.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.demo.springJwt.model.Newsletter;

@Repository
public interface NewsletterRepository extends JpaRepository<Newsletter, Long> {
 
}
