/**
 * RECORD: ApplicationAccountCandidate
 * PURPOSE: Carries a normalized applicant identity and either a pending BCrypt hash or a verified existing account.
 * OOP CONCEPTS: Immutable record encapsulates an application decision input without exposing it through HTTP.
 * INTERACTION: ApplicationAccountFactory returns it; application services store the hash or account association.
 * WHY IT EXISTS: Applications can safely reuse an existing account after password proof without creating duplicates.
 * বাংলা: নতুন account-এর hash অথবা password দিয়ে যাচাইকৃত existing account-কে application workflow-তে বহন করে।
 */
package com.emergency.management.application.service;

import com.emergency.management.user.AppUser;

public record ApplicationAccountCandidate(String username, String email, String mobileNumber,
        String passwordHash, AppUser existingAccount) { }
