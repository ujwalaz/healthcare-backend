package com.healthcare.service;

import com.healthcare.constants.MessageCode;
import com.healthcare.dto.PatientRegisterRequest;
import com.healthcare.entity.Patient;
import com.healthcare.entity.SecurityQuestion;
import com.healthcare.exception.BadRequestException;
import com.healthcare.exception.ConflictException;
import com.healthcare.repository.AuthTransactionLock;
import com.healthcare.repository.OtpStateRepository;
import com.healthcare.repository.PatientRepository;
import com.healthcare.repository.SecurityQuestionRepository;
import com.healthcare.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthRegistrationTest {
    private static final String MOBILE = "9876543210";
    private final PatientRepository patients = mock(PatientRepository.class);
    private final SecurityQuestionRepository questions = mock(SecurityQuestionRepository.class);
    private final AuthTransactionLock lock = mock(AuthTransactionLock.class);
    private final OtpStateRepository otpState = mock(OtpStateRepository.class);
    private final AuthService service = new AuthService(patients, null, null, mock(PasswordEncoder.class),
            mock(JwtUtil.class), null, questions, null, null, lock, otpState);

    @BeforeEach
    void setUp() {
        var question = mock(SecurityQuestion.class);
        when(question.getIsActive()).thenReturn(true);
        when(question.getId()).thenReturn(1L);
        when(questions.findById(1L)).thenReturn(Optional.of(question));
    }

    @Test
    void newPatientRegistrationDoesNotUseOtpLockOrState() {
        when(patients.findByMobileNumber(MOBILE)).thenReturn(Optional.empty());
        when(patients.saveAndFlush(any(Patient.class))).thenAnswer(invocation -> {
            Patient patient = invocation.getArgument(0);
            patient.setId(7L);
            return patient;
        });

        assertEquals(7L, service.registerPatient(request()).getId());
        verifyNoInteractions(lock, otpState);
    }

    @Test
    void guestProfileStillRequiresVerification() {
        when(patients.findByMobileNumber(MOBILE)).thenReturn(Optional.of(new Patient()));

        var error = assertThrows(BadRequestException.class, () -> service.registerPatient(request()));

        assertEquals(MessageCode.AUTH_VERIFICATION_TOKEN_REQUIRED, error.getMessageCode());
        verify(patients, never()).saveAndFlush(any(Patient.class));
        verifyNoInteractions(lock, otpState);
    }

    @Test
    void concurrentMobileDuplicateReturnsConflict() {
        when(patients.findByMobileNumber(MOBILE)).thenReturn(Optional.empty());
        var duplicate = new SQLException("Duplicate key in unique index 'uq_patients_mobile_present'.", "23000", 2601);
        when(patients.saveAndFlush(any(Patient.class)))
                .thenThrow(new DataIntegrityViolationException("Duplicate", duplicate));

        var error = assertThrows(ConflictException.class, () -> service.registerPatient(request()));

        assertEquals(MessageCode.PATIENT_MOBILE_EXISTS, error.getMessageCode());
        verifyNoInteractions(lock, otpState);
    }

    private PatientRegisterRequest request() {
        return new PatientRegisterRequest().name("Example Patient").gender("FEMALE")
                .dob(LocalDate.of(1995, 1, 1)).mobileNumber(MOBILE).password("examplePassword")
                .securityQuestionId(1L).securityAnswer("example answer");
    }
}