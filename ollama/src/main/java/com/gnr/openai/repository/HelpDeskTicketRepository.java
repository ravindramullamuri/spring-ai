package com.gnr.openai.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gnr.openai.entity.HelpDeskTicket;
import java.util.List;

public interface HelpDeskTicketRepository extends JpaRepository<HelpDeskTicket, Long> {
    List<HelpDeskTicket> findByUsername(String username);
}
