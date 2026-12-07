/**
 * ENUM: Role
 * PURPOSE: Defines the only three account roles supported by SERMS.
 * OOP CONCEPTS: Type safety limits role values to the declared enum constants instead of arbitrary strings.
 * INTERACTION: AppUser stores one role and Spring Security maps it to a ROLE_ authority.
 * WHY IT EXISTS: Backend authorization must use the stored account role.
 * বাংলা: এই enum নাগরিক, উদ্ধারকারী দল ও অ্যাডমিনের নির্দিষ্ট ভূমিকা রাখে।
 */
package com.emergency.management.user;


public enum Role {
    CITIZEN,
    RESCUE_TEAM,
    ADMIN
}
