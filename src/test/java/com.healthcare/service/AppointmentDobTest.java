package com.healthcare.service;

import com.healthcare.dto.AppointmentRequest;
import com.healthcare.entity.Patient;
import com.healthcare.exception.BadRequestException;
import com.healthcare.exception.ConflictException;
import com.healthcare.repository.AppointmentRepository;
import com.healthcare.repository.PatientRepository;
import com.healthcare.security.JwtClaims;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.sql.Date;
import java.sql.Time;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AppointmentDobTest {
    private static final JwtClaims ADMIN = new JwtClaims(9L, "ADMIN", 3L);
    private final PatientRepository patients = mock(PatientRepository.class);
    private final AppointmentRepository appointments = mock(AppointmentRepository.class);
    private final EntityManager entityManager = mock(EntityManager.class);
    private final AppointmentService service = new AppointmentService(appointments, null, patients, null,
            null, null, null, null, null, null, entityManager);

    @Test
    void offlineBookingRequiresDobWhenTheProfileHasNone() {
        when(patients.findById(5L)).thenReturn(Optional.of(new Patient()));
        assertThrows(BadRequestException.class, () -> service.bookAppointment(offlineRequest(), ADMIN));
    }

    @Test
    void conflictingDobAfterRowLockDoesNotOverwriteTheProfile() {
        Patient patient = new Patient();
        when(patients.findById(5L)).thenReturn(Optional.of(patient));
        Date currentDob = Date.valueOf("2000-03-01");
        doAnswer(invocation -> {
            patient.setDob(currentDob);
            return null;
        }).when(entityManager).refresh(patient, LockModeType.PESSIMISTIC_WRITE);

        assertThrows(ConflictException.class, () -> service.bookAppointment(
                offlineRequest().patientDob(LocalDate.of(2000, 3, 2)), ADMIN));
        assertEquals(currentDob, patient.getDob());
    }

    @Test
    void listDerivesCompletedYearsOnlyForOfflineAppointmentsWithDob() {
        var offline = summary(true, Date.valueOf("2000-03-02"));
        var online = summary(false, Date.valueOf("2000-03-02"));
        var legacyOffline = summary(true, null);
        Pageable pageable = Pageable.unpaged();
        when(appointments.findWithFilters(null, null, 3L, null, null, pageable))
                .thenReturn(new PageImpl<>(List.of(offline, online, legacyOffline)));

        var result = service.getAppointments(null, null, pageable, ADMIN).getContent();

        assertEquals(25, result.get(0).getPatientAge());
        assertNull(result.get(1).getPatientAge());
        assertNull(result.get(2).getPatientAge());
    }

    private AppointmentRequest offlineRequest() {
        return new AppointmentRequest().patientId(5L).hospitalId(3L)
                .isOffline(true).appointmentDate(LocalDate.of(2026, 3, 1));
    }

    private AppointmentRepository.AppointmentSummaryProjection summary(boolean offline, Date dob) {
        var row = mock(AppointmentRepository.AppointmentSummaryProjection.class);
        when(row.getIsOffline()).thenReturn(offline);
        when(row.getPatientDob()).thenReturn(dob);
        when(row.getAppointmentDate()).thenReturn(Date.valueOf("2026-03-01"));
        when(row.getStartTime()).thenReturn(Time.valueOf("10:00:00"));
        when(row.getEndTime()).thenReturn(Time.valueOf("10:30:00"));
        return row;
    }
}