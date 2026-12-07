/**
 * CLASS: BusinessRuleException
 * PURPOSE: Carries a safe HTTP status and stable error code for rejected domain operations.
 * OOP CONCEPTS: Inheritance extends RuntimeException; encapsulation hides mutable error state.
 * INTERACTION: Services throw it and GlobalExceptionHandler converts it to an API response.
 * WHY IT EXISTS: Clients receive useful validation errors without leaking implementation details.
 * বাংলা: ব্যবসায়িক নিয়ম ভাঙলে এই exception নিরাপদ API error তৈরি করে।
 */
package com.emergency.management.shared.exception;

import org.springframework.http.HttpStatus;


public class BusinessRuleException extends RuntimeException {
    private final HttpStatus status;
    private final String code;

    public BusinessRuleException(HttpStatus status, String code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }

    public HttpStatus getStatus() { return status; }
    public String getCode() { return code; }
}
