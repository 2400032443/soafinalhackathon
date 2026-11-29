package com.healthcare.eureka.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.healthcare.eureka.entity.Bill;

public interface BillRepository extends JpaRepository<Bill, Long> {

}