package com.healthcare.service;

import com.azure.storage.blob.BlobClient;
import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.BlobServiceClient;
import com.healthcare.constants.MessageCode;
import com.healthcare.entity.Document;
import com.healthcare.exception.AppDeniedException;
import com.healthcare.repository.AppointmentRepository;
import com.healthcare.repository.DocumentRepository;
import com.healthcare.repository.HospitalRepository;
import com.healthcare.repository.PatientRepository;
import com.healthcare.security.JwtClaims;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DocumentAdminAccessTest {
    private static final JwtClaims ADMIN = new JwtClaims(9L, "ADMIN", 3L);
    private final DocumentRepository documents = mock(DocumentRepository.class);
    private final AppointmentRepository appointments = mock(AppointmentRepository.class);
    private final PatientRepository patients = mock(PatientRepository.class);
    private final HospitalRepository hospitals = mock(HospitalRepository.class);
    private final BlobServiceClient storage = mock(BlobServiceClient.class);
    private final DocumentService service = new DocumentService(documents, appointments, patients, hospitals, storage);

    @Test
    void adminCannotListDownloadOrDeleteEvenWithAKnownDocumentId() {
        var listError = assertThrows(AppDeniedException.class,
                () -> service.getDocuments(5L, null, null, Pageable.unpaged(), ADMIN));
        var downloadError = assertThrows(AppDeniedException.class, () -> service.getDownloadUrl(7L, ADMIN));
        var deleteError = assertThrows(AppDeniedException.class, () -> service.deleteDocument(7L, ADMIN));
        assertEquals(MessageCode.DOCUMENT_ACCESS_DENIED, listError.getMessageCode());
        assertEquals(MessageCode.DOCUMENT_ACCESS_DENIED, downloadError.getMessageCode());
        assertEquals(MessageCode.DOCUMENT_ACCESS_DENIED, deleteError.getMessageCode());
        verifyNoInteractions(documents, storage);
    }

    @Test
    void adminCanStillUploadForTheirHospital() {
        ReflectionTestUtils.setField(service, "containerName", "documents");
        var container = mock(BlobContainerClient.class);
        var blob = mock(BlobClient.class);
        when(patients.existsById(5L)).thenReturn(true);
        when(hospitals.existsById(3L)).thenReturn(true);
        when(storage.getBlobContainerClient("documents")).thenReturn(container);
        when(container.getBlobClient(anyString())).thenReturn(blob);
        when(documents.save(any(Document.class))).thenAnswer(invocation -> {
            Document document = invocation.getArgument(0);
            document.setId(7L);
            return document;
        });

        var file = new MockMultipartFile("file", "report.pdf", "application/pdf", new byte[]{1});
        var response = service.upload(file, 5L, 3L, null, "REPORT", ADMIN);

        assertEquals(7L, response.getId());
        assertEquals("ADMIN", response.getUploadedByRole());
    }
}