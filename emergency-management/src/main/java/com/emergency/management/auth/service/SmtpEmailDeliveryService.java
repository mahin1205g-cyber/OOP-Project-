/**
 * CLASS: SmtpEmailDeliveryService
 * PURPOSE: Sends a recovery link through configured SMTP credentials.
 * OOP CONCEPTS: Implements EmailDeliveryService (abstraction and runtime polymorphism); constructor injection
 * composes JavaMailSender; property-based construction keeps SMTP disabled by default.
 * INTERACTION: RecoveryService calls the interface and does not depend on SMTP details.
 * WHY IT EXISTS: Account recovery must send a real verification link, never a fabricated success.
 * বাংলা: configured SMTP থাকলে বাস্তব recovery email পাঠায়।
 */
package com.emergency.management.auth.service;

import com.emergency.management.auth.domain.RecoveryPurpose;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;


@Service
@ConditionalOnProperty(name = "serms.mail.enabled", havingValue = "true")
public class SmtpEmailDeliveryService implements EmailDeliveryService {
    private final JavaMailSender mailSender;
    private final String frontendBaseUrl;
    private final String fromAddress;

    public SmtpEmailDeliveryService(JavaMailSender mailSender,
                                    @Value("${serms.frontend-base-url}") String frontendBaseUrl,
                                    @Value("${serms.mail.from:no-reply@serms.local}") String fromAddress) {
        this.mailSender = mailSender;
        this.frontendBaseUrl = frontendBaseUrl;
        this.fromAddress = fromAddress;
    }

    @Override
    public void sendRecoveryLink(String registeredEmail, RecoveryPurpose purpose, String rawToken) {
        String action = purpose == RecoveryPurpose.PASSWORD_RESET ? "reset-password" : "recover-username";
        String queryPurpose = purpose == RecoveryPurpose.PASSWORD_RESET ? "password" : "username";
        String link = frontendBaseUrl.replaceAll("/$", "") + "/#recovery=" + queryPurpose + "&token="
                + URLEncoder.encode(rawToken, StandardCharsets.UTF_8);
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(registeredEmail);
        message.setSubject("SERMS account recovery");
        message.setText("Use this one-time link to " + action + ":\n\n" + link
                + "\n\nThe link expires in 15 minutes. If you did not request it, ignore this message.");
        mailSender.send(message);
    }
}
