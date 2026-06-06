package com.gnr.openai.service;

import java.io.ObjectInputFilter.Status;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.gnr.openai.entity.HelpDeskStatus;
import com.gnr.openai.entity.HelpDeskTicket;
import com.gnr.openai.model.TicketRequest;
import com.gnr.openai.repository.HelpDeskTicketRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HelpDeskTicketService {
    private final HelpDeskTicketRepository helpDeskTicketRepository;

    public HelpDeskTicket createTicket(TicketRequest trackRequest, String username) {
        HelpDeskTicket helpDeskTicket = HelpDeskTicket.builder()
                .issue(trackRequest.issue())
                .username(username)
                .status(HelpDeskStatus.OPEN)
                .createDate(LocalDateTime.now())
                .eta(LocalDateTime.now().plusDays(7))
                .build();
        return helpDeskTicketRepository.save(helpDeskTicket);
    }

    public List<HelpDeskTicket> getHelpDeskTickets(String username) {
        return helpDeskTicketRepository.findByUsername(username);
    }
}
