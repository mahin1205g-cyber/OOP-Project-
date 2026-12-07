/**
 * RECORD: ApiErrorResponse
 * PURPOSE: Provides a small, immutable error body for API clients.
 * OOP CONCEPTS: Encapsulation is supplied by the immutable record components.
 * INTERACTION: GlobalExceptionHandler serializes it for validation and business errors.
 * WHY IT EXISTS: Frontend forms need a stable error code and readable message.
 * বাংলা: API error-এর নির্দিষ্ট ও অপরিবর্তনীয় response কাঠামো।
 */
package com.emergency.management.shared.exception;


public record ApiErrorResponse(String code, String message) {
}
