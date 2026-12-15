package com.demo.springJwt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.demo.springJwt.model.MessageContact;

public interface MessageContactRepository extends JpaRepository<MessageContact, Long> {
    List<MessageContact> findAllByOrderByRecuLeDesc();
}
