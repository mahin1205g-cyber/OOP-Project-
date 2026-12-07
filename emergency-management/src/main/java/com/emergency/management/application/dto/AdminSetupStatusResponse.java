/**
 * RECORD: AdminSetupStatusResponse
 * PURPOSE: Reports whether the public first-admin setup page may be used.
 * OOP CONCEPTS: The immutable record encapsulates one safe status value without exposing account details.
 * INTERACTION: AdminAccountService returns it through AdminSetupController.
 * WHY IT EXISTS: The frontend can hide the public setup entry after the first ADMIN exists.
 * বাংলা: প্রথম Admin তৈরি করা যাবে কি না শুধু সেই status জানায়।
 */
package com.emergency.management.application.dto;

public record AdminSetupStatusResponse(boolean available) { }
