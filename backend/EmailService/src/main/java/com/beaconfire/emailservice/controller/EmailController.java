package com.beaconfire.emailservice.controller;

import com.beaconfire.emailservice.dto.request.SentRegisterTokenRequest;
import com.beaconfire.emailservice.security.JwtUtil;
import com.beaconfire.emailservice.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.mail.MessagingException;
import javax.validation.Valid;

@RestController
@RequestMapping("email")
public class EmailController {

    private JwtUtil jwtUtil;
    private EmailService emailService;

    @Autowired
    public void setProps(JwtUtil jwtUtil, EmailService emailService) {
        this.jwtUtil = jwtUtil;
        this.emailService = emailService;
    }

    @PostMapping("/send-registration")
    @PreAuthorize("hasAuthority('HR')")
    public ResponseEntity<String> sendRegisterTokenEmail(@RequestHeader("Authorization") String token, @Valid @RequestBody SentRegisterTokenRequest request) throws MessagingException {
        String email = request.getRecipientEmail();
        String creator = jwtUtil.resolveToken(token).getUsername();
        emailService.sendRegisterTokenMail(token, email, creator);
        return ResponseEntity.ok("Registration token sent successfully.");
    }

    @PostMapping("/reject/{applicationId}")
    @PreAuthorize("hasAuthority('HR')")
    public ResponseEntity<String> sendApplicationRejectEmail(@PathVariable Long applicationId) throws MessagingException {
        emailService.sendApplicationRejectMail(applicationId);
        return ResponseEntity.ok("Application rejection email sent successfully.");
    }

    @PostMapping("/approve/{applicationId}")
    @PreAuthorize("hasAuthority('HR')")
    public ResponseEntity<String> sendApplicationApproveEmail(@PathVariable Long applicationId) throws MessagingException {
        emailService.sendApplicationApproveMail(applicationId);
        return ResponseEntity.ok("Application approval email sent successfully.");
    }

    @PostMapping("/i20/{applicationId}")
    public ResponseEntity<String> sendI20Email(@PathVariable Long applicationId) throws MessagingException {
        emailService.sendI20Email(applicationId);
        return ResponseEntity.ok("I-20 confirmation email sent successfully.");
    }

    @PostMapping("/opt-receipt/{applicationId}")
    public ResponseEntity<String> sendOptReceiptEMail(@PathVariable Long applicationId) throws MessagingException {
        emailService.sendOptReceiptEmail(applicationId);
        return ResponseEntity.ok("OPT receipt email sent successfully.");
    }

    @PostMapping("/opt-ead/{applicationId}")
    public ResponseEntity<String> sendEadEmail(@PathVariable Long applicationId) throws MessagingException {
        emailService.sendEadEmail(applicationId);
        return ResponseEntity.ok("EAD email sent successfully.");
    }
}
