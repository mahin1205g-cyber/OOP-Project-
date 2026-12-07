/**
 * ENUM: RecoveryPurpose
 * PURPOSE: Separates one-time username recovery from password reset tokens.
 * OOP CONCEPTS: Encapsulation limits a token to a known purpose instead of free-form values.
 * INTERACTION: RecoveryToken and RecoveryService verify the purpose before consuming a token.
 * WHY IT EXISTS: A token issued for one recovery action cannot authorize the other.
 * বাংলা: পাসওয়ার্ড ও username পুনরুদ্ধারের token আলাদা করে।
 */
package com.emergency.management.auth.domain;


public enum RecoveryPurpose {
    PASSWORD_RESET,
    USERNAME_RECOVERY
}
