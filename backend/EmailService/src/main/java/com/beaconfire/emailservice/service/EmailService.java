package com.beaconfire.emailservice.service;

//import com.beaconfire.emailservice.dao.UserDAO;
//import com.beaconfire.emailservice.entity.User;
import com.beaconfire.emailservice.dto.request.GenerateTokenRequest;
import com.beaconfire.emailservice.service.remote.RemoteApplicationService;
import com.beaconfire.emailservice.service.remote.RemoteAuthenticationService;
import com.beaconfire.emailservice.service.remote.RemoteEmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;

@Service
public class EmailService {

    private JavaMailSender mailSender;
    @Value("${spring.mail.from}")
    private String from;
    @Value("${app.mail.sender-name}")
    private String senderName;

    private RemoteEmployeeService employeeService;
    private RemoteApplicationService applicationService;
    private RemoteAuthenticationService authenticationService;

    @Autowired
    public void setProp(JavaMailSender mailSender,
                        RemoteEmployeeService employeeService,
                        RemoteApplicationService applicationService,
                        RemoteAuthenticationService authenticationService) {
        this.mailSender = mailSender;
        this.employeeService = employeeService;
        this.applicationService = applicationService;
        this.authenticationService = authenticationService;
    }

    public void sendRegisterTokenMail(String token, String email, String creator) throws MessagingException {

        String formattedToken = token.startsWith("Bearer ") ? token : "Bearer " + token;
        System.out.println(formattedToken);

        ResponseEntity<String> response =
                authenticationService.generateToken(formattedToken, GenerateTokenRequest.builder()
                .email(email)
                .createdBy(creator)
                .build());

        String registerToken = response.getBody();
        String link = "http://localhost:5173/register?token=" + registerToken;

        String subject = "HR Onboarding System: Registration Invite";
        String text = "Click here to register: <a href=\"" + link + "\">Register Now</a>";

        MimeMessage message = prepareMessage(email, subject, text);
        mailSender.send(message);

    }

    public void sendApplicationRejectMail(Long applicationId) throws MessagingException {
        // temporarily disabled until employee id and application id are aligned
        // String recipientEmail = getRecipientEmail(applicationId);
        String recipientEmail = "anita1111chen@gmail.com";
        String subject = "HR Onboarding System: Application Rejected";
        String text = "Your application has been rejected. Please log in and try again.";

        MimeMessage message = prepareMessage(recipientEmail, subject, text);
        mailSender.send(message);
    }

    public void sendApplicationApproveMail(Long applicationId) throws MessagingException {
        // temporarily disabled until employee id and application id are aligned
        // String recipientEmail = getRecipientEmail(applicationId);
        String recipientEmail = "anita1111chen@gmail.com";
        String subject = "HR Onboarding System: Application Approved";
        String text = "Your application has been approved.";

        MimeMessage message = prepareMessage(recipientEmail, subject, text);
        mailSender.send(message);
    }

    public void sendI20Email(Long applicationId) throws MessagingException {
        // temporarily disabled until employee id and application id are aligned
        // String recipientEmail = getRecipientEmail(applicationId);
        String recipientEmail = "anita1111chen@gmail.com";
        String subject = "Visa Application: I-20 has been received";
        String text = "This mail is to confirm your [I-20] is uploaded and received.\n" +
                "Next Step: Please upload [OPT STEM Receipt]";

        MimeMessage message = prepareMessage(recipientEmail, subject, text);
        mailSender.send(message);
    }

    public void sendOptReceiptEmail(Long applicationId) throws MessagingException {
        // temporarily disabled until employee id and application id are aligned
        // String recipientEmail = getRecipientEmail(applicationId);
        String recipientEmail = "anita1111chen@gmail.com";
        String subject = "Visa Application: OPT STEM Receipt has been received";
        String text = "This mail is to confirm your [OPT STEM Receipt] is uploaded and received.\n" +
                "Next Step: Please upload [OPT STEM EAD]";

        MimeMessage message = prepareMessage(recipientEmail, subject, text);
        mailSender.send(message);
    }

    public void sendEadEmail(Long applicationId) throws MessagingException {
        // temporarily disabled until employee id and application id are aligned
        // String recipientEmail = getRecipientEmail(applicationId);
        String recipientEmail = "anita1111chen@gmail.com";
        String subject = "Visa Application: OPT STEM EAD has been received";
        String text = "This mail is to confirm your [OPT STEM EAD] is uploaded and received.\n" +
                "Next Step: Please wait for HR' s response";

        MimeMessage message = prepareMessage(recipientEmail, subject, text);
        mailSender.send(message);
    }

    public String getRecipientEmail(Long applicationId) {
         String employeeId = applicationService.getApplication(applicationId).getEmployeeId();
         return employeeService.getEmployeeById(employeeId).getEmail();
    }

    public MimeMessage prepareMessage(String recipientEmail, String subject, String text) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message);

        String fromWithName = String.format("%s <%s>", senderName, from);

        helper.setFrom(fromWithName);
        helper.setTo(recipientEmail);
        helper.setSubject(subject);
        helper.setText(text,true);

        return message;
    }
}
