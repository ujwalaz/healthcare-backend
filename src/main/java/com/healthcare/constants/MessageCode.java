package com.healthcare.constants;

public enum MessageCode {

    // Generic
    SUCCESS("SUCCESS", "Operation completed successfully"),
    CREATED("CREATED", "Resource created successfully"),
    UPDATED("UPDATED", "Resource updated successfully"),
    DELETED("DELETED", "Resource deleted successfully"),
    FETCHED("FETCHED", "Resource fetched successfully"),
    VALIDATION_FAILED("VALIDATION_FAILED", "Validation failed"),
    INTERNAL_ERROR("INTERNAL_ERROR", "An internal error occurred"),

    // Auth
    AUTH_LOGIN_SUCCESS("AUTH_LOGIN_SUCCESS", "Login successful"),
    AUTH_REGISTER_SUCCESS("AUTH_REGISTER_SUCCESS", "Registration successful"),
    AUTH_INVALID_CREDENTIALS("AUTH_INVALID_CREDENTIALS", "Invalid credentials"),
    AUTH_ACCOUNT_INACTIVE("AUTH_ACCOUNT_INACTIVE", "Account is inactive"),
    AUTH_TOKEN_INVALID("AUTH_TOKEN_INVALID", "Authentication token is invalid or expired"),
    AUTH_UNAUTHORIZED("AUTH_UNAUTHORIZED", "You are not authorized to perform this action"),
    AUTH_LOGOUT_SUCCESS("AUTH_LOGOUT_SUCCESS", "Logout successful"),
    AUTH_INVALID_ROLE("AUTH_INVALID_ROLE", "Invalid role. Must be PATIENT, DOCTOR, or ADMIN"),
    AUTH_INTERNAL_TOKEN_INVALID("AUTH_INTERNAL_TOKEN_INVALID", "Missing or invalid internal token"),
    AUTH_RESET_INVALID("AUTH_RESET_INVALID", "Password reset details are invalid or expired"),
    AUTH_OTP_INVALID("AUTH_OTP_INVALID", "OTP or verification token is invalid or expired"),
    AUTH_VERIFICATION_TOKEN_REQUIRED("AUTH_VERIFICATION_TOKEN_REQUIRED",
            "verificationToken is required to claim an existing guest patient profile. Verify the mobile number and submit the returned token."),
    AUTH_VERIFICATION_TOKEN_INVALID("AUTH_VERIFICATION_TOKEN_INVALID",
            "verificationToken is invalid or expired for this mobile number. Verify the mobile number again."),
    AUTH_SECURITY_QUESTION_INVALID("AUTH_SECURITY_QUESTION_INVALID",
            "securityQuestionId must identify an active security question."),
    AUTH_RATE_LIMITED("AUTH_RATE_LIMITED", "Too many authentication requests"),
    AUTH_REQUEST_BUSY("AUTH_REQUEST_BUSY", "Authentication request is busy. Please retry shortly."),
    AUTH_OTP_UNAVAILABLE("AUTH_OTP_UNAVAILABLE", "SMS verification is temporarily unavailable"),
    AUTH_RESET_QUESTIONS_FETCHED("AUTH_RESET_QUESTIONS_FETCHED", "Password reset questions fetched successfully"),
    AUTH_RESET_TOKEN_ISSUED("AUTH_RESET_TOKEN_ISSUED", "Password reset verification successful"),
    AUTH_RESET_COMPLETED("AUTH_RESET_COMPLETED", "Password reset completed successfully"),

    // Generic routing
    ENDPOINT_NOT_FOUND("ENDPOINT_NOT_FOUND", "The requested endpoint does not exist"),

    // Patient
    PATIENT_FETCHED("PATIENT_FETCHED", "Patient fetched successfully"),
    PATIENT_PROFILE_UPDATED("PATIENT_PROFILE_UPDATED", "Patient profile updated successfully"),
    PATIENT_NOT_FOUND("PATIENT_NOT_FOUND", "Patient not found"),
    PATIENT_MOBILE_EXISTS("PATIENT_MOBILE_EXISTS", "A patient with this mobile number already exists"),
    PATIENT_GUEST_PROFILE_MISMATCH("PATIENT_GUEST_PROFILE_MISMATCH",
            "Guest profile details require review. Contact support to complete registration."),
    DOCTOR_EMAIL_EXISTS("DOCTOR_EMAIL_EXISTS", "A doctor with this email already exists"),
    DOCTOR_PHONE_EXISTS("DOCTOR_PHONE_EXISTS", "A doctor with this phone number already exists"),

    // Hospital
    HOSPITAL_FETCHED("HOSPITAL_FETCHED", "Hospital fetched successfully"),
    HOSPITAL_NOT_FOUND("HOSPITAL_NOT_FOUND", "Hospital not found"),

    // Doctor
    DOCTOR_FETCHED("DOCTOR_FETCHED", "Doctor fetched successfully"),
    DOCTOR_PROFILE_UPDATED("DOCTOR_PROFILE_UPDATED", "Doctor profile updated successfully"),
    DOCTOR_NOT_FOUND("DOCTOR_NOT_FOUND", "Doctor not found"),
    DOCTOR_SCHEDULE_FETCHED("DOCTOR_SCHEDULE_FETCHED", "Doctor schedule fetched successfully"),
    DOCTOR_SCHEDULE_SAVED("DOCTOR_SCHEDULE_SAVED", "Doctor schedule saved successfully"),
    DOCTOR_CALENDAR_FETCHED("DOCTOR_CALENDAR_FETCHED", "Doctor calendar fetched successfully"),

    // Admin profile
    ADMIN_PROFILE_FETCHED("ADMIN_PROFILE_FETCHED", "Admin profile fetched successfully"),
    ADMIN_PROFILE_UPDATED("ADMIN_PROFILE_UPDATED", "Admin profile updated successfully"),
    ADMIN_EMAIL_EXISTS("ADMIN_EMAIL_EXISTS", "An admin with this email already exists"),
    ADMIN_NOT_FOUND("ADMIN_NOT_FOUND", "Admin account not found"),

    // Appointment
    APPOINTMENT_BOOKED("APPOINTMENT_BOOKED", "Appointment booked successfully"),
    APPOINTMENT_FETCHED("APPOINTMENT_FETCHED", "Appointment fetched successfully"),
    APPOINTMENT_STATUS_UPDATED("APPOINTMENT_STATUS_UPDATED", "Appointment status updated successfully"),
    APPOINTMENT_SLOTS_FETCHED("APPOINTMENT_SLOTS_FETCHED", "Available slots fetched successfully"),
    APPOINTMENT_SLOTS_SUMMARY_FETCHED("APPOINTMENT_SLOTS_SUMMARY_FETCHED", "Today's available slots summary fetched successfully"),
    APPOINTMENT_NOT_FOUND("APPOINTMENT_NOT_FOUND", "Appointment not found"),
    APPOINTMENT_SLOT_UNAVAILABLE("APPOINTMENT_SLOT_UNAVAILABLE", "The requested appointment slot is already booked"),
    APPOINTMENT_SLOT_INVALID("APPOINTMENT_SLOT_INVALID", "The requested slot does not match any valid schedule slot"),
    APPOINTMENT_TRANSITION_INVALID("APPOINTMENT_TRANSITION_INVALID", "Invalid appointment status transition"),

    // PMR
    PMR_FETCHED("PMR_FETCHED", "Medical record fetched successfully"),
    PMR_ENTRIES_FETCHED("PMR_ENTRIES_FETCHED", "Medical record entries fetched successfully"),
    PMR_ENTRY_CREATED("PMR_ENTRY_CREATED", "Medical record entry created successfully"),
    PMR_NOT_FOUND("PMR_NOT_FOUND", "Medical record not found"),
    PMR_ACCESS_DENIED("PMR_ACCESS_DENIED", "You do not have active access to this patient's medical record"),

    // Document
    DOCUMENT_UPLOADED("DOCUMENT_UPLOADED", "Document uploaded successfully"),
    DOCUMENT_FETCHED("DOCUMENT_FETCHED", "Documents fetched successfully"),
    DOCUMENT_DOWNLOAD_URL_READY("DOCUMENT_DOWNLOAD_URL_READY", "Download URL generated successfully"),
    DOCUMENT_REMOVED("DOCUMENT_REMOVED", "Document removed successfully"),
    DOCUMENT_NOT_FOUND("DOCUMENT_NOT_FOUND", "Document not found"),
    DOCUMENT_ACCESS_DENIED("DOCUMENT_ACCESS_DENIED", "You do not have access to this document"),

    // Notification
    NOTIFICATION_SENT("NOTIFICATION_SENT", "Notification sent successfully"),
    NOTIFICATION_FETCHED("NOTIFICATION_FETCHED", "Notifications fetched successfully"),
    NOTIFICATION_MARKED_READ("NOTIFICATION_MARKED_READ", "Notification marked as read"),
    NOTIFICATION_NOT_FOUND("NOTIFICATION_NOT_FOUND", "Notification not found"),
    NOTIFICATION_COUNT_FETCHED("NOTIFICATION_COUNT_FETCHED", "Unread notification count fetched"),
    NOTIFICATION_ALL_MARKED_READ("NOTIFICATION_ALL_MARKED_READ", "All notifications marked as read");

    private final String code;
    private final String defaultMessage;

    MessageCode(String code, String defaultMessage) {
        this.code = code;
        this.defaultMessage = defaultMessage;
    }

    public String getCode() {
        return code;
    }

    public String getDefaultMessage() {
        return defaultMessage;
    }
}