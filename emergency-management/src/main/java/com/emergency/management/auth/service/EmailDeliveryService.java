/**
 * INTERFACE: EmailDeliveryService
 * PURPOSE: Defines delivery of verification links without coupling recovery rules to SMTP.
 * OOP CONCEPTS: Abstraction lets RecoveryService depend on a contract; SmtpEmailDeliveryService implements it.
 * INTERACTION: RecoveryService supplies a registered email, token purpose, and one-time raw token.
 * WHY IT EXISTS: Recovery can report disabled delivery truthfully and use an alternate provider later.
 * বাংলা: recovery link পাঠানোর জন্য email provider-এর abstraction।
 */
package com.emergency.management.auth.service;

import com.emergency.management.auth.domain.RecoveryPurpose;


public interface EmailDeliveryService {
    void sendRecoveryLink(String registeredEmail, RecoveryPurpose purpose, String rawToken);
}
