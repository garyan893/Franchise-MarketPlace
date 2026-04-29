package com.Franchise.Franchise.service;

import com.Franchise.Franchise.entity.Application;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@Slf4j
public class EmailService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    private final JavaMailSender mailSender;

    @Value("${application.mail.from:}")
    private String fromAddress;

    @Value("${spring.mail.username:}")
    private String mailUsername;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendNewApplicationEmail(Application application) {
        String to = application.getFranchise().getVendor().getEmail();
        String subject = "New Franchise Application Received";
        String applicationDate = (application.getAppliedAt() != null ? application.getAppliedAt() : LocalDateTime.now())
                .format(DATE_FORMATTER);
        String html = """
                <h2>New Franchise Application Received</h2>
                <p>A new user has applied for your franchise. Please login to review.</p>
                <table>
                  <tr><td><strong>Applicant Name:</strong></td><td>%s</td></tr>
                  <tr><td><strong>Applicant Email:</strong></td><td>%s</td></tr>
                  <tr><td><strong>Franchise Name:</strong></td><td>%s</td></tr>
                  <tr><td><strong>Application Date:</strong></td><td>%s</td></tr>
                </table>
                """.formatted(
                application.getApplicant().getName(),
                application.getApplicant().getEmail(),
                application.getFranchise().getTitle(),
                applicationDate
        );

        String text = "A new user has applied for your franchise. Please login to review.\n\n"
                + "Applicant Name: " + application.getApplicant().getName() + "\n"
                + "Applicant Email: " + application.getApplicant().getEmail() + "\n"
                + "Franchise Name: " + application.getFranchise().getTitle() + "\n"
                + "Application Date: " + applicationDate;

        sendEmail(to, subject, text, html);
    }

    public void sendApplicationStatusEmail(Application application) {
        String status = application.getStatus().name();
        String displayStatus = status.charAt(0) + status.substring(1).toLowerCase();
        String statusMessage = "APPROVED".equals(status)
                ? "Congratulations! Your application has been approved."
                : "We regret to inform you your application was not approved.";

        String html = """
                <h2>Your Franchise Application Status Update</h2>
                <p>%s</p>
                <table>
                  <tr><td><strong>Franchise Name:</strong></td><td>%s</td></tr>
                  <tr><td><strong>Status:</strong></td><td>%s</td></tr>
                  <tr><td><strong>Vendor Name:</strong></td><td>%s</td></tr>
                </table>
                """.formatted(
                statusMessage,
                application.getFranchise().getTitle(),
                displayStatus,
                application.getFranchise().getVendor().getName()
        );

        String text = statusMessage + "\n\n"
                + "Franchise Name: " + application.getFranchise().getTitle() + "\n"
                + "Status: " + displayStatus + "\n"
                + "Vendor Name: " + application.getFranchise().getVendor().getName();

        sendEmail(application.getApplicant().getEmail(), "Your Franchise Application Status Update", text, html);
    }

    public void sendEmail(String to, String subject, String text, String html) {
        if (!StringUtils.hasText(mailUsername)) {
            log.warn("Mail username is not configured. Skipping email to {}", to);
            return;
        }

        try {
            sendHtmlEmail(to, subject, text, html);
        } catch (Exception htmlException) {
            log.warn("HTML email failed for {}. Falling back to simple mail. Reason: {}", to, htmlException.getMessage());
            try {
                sendSimpleEmail(to, subject, text);
            } catch (Exception simpleException) {
                log.error("Email delivery failed for {}. API flow will continue.", to, simpleException);
            }
        }
    }

    private void sendSimpleEmail(String to, String subject, String text) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(resolveFromAddress());
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);
        mailSender.send(message);
        log.info("Sent simple email to {}", to);
    }

    private void sendHtmlEmail(String to, String subject, String text, String html) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        helper.setFrom(resolveFromAddress());
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(text, html);
        mailSender.send(message);
        log.info("Sent HTML email to {}", to);
    }

    private String resolveFromAddress() {
        return StringUtils.hasText(fromAddress) ? fromAddress : mailUsername;
    }
}
