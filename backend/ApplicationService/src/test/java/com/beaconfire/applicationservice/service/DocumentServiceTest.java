package com.beaconfire.applicationservice.service;

import com.beaconfire.applicationservice.domain.response.DocumentResponse;
import com.beaconfire.applicationservice.entity.DigitalDocument;
import com.beaconfire.applicationservice.repository.DocumentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DocumentServiceTest {

    @Mock
    private DocumentRepository documentRepository;

    @Mock
    private S3Service s3Service;

    @InjectMocks
    private DocumentService documentService;

    private DigitalDocument document;

    @BeforeEach
    void setUp() {
        document = new DigitalDocument();
        document.setId(1L);
        document.setType("OPT");
        document.setTitle("OPT Receipt");
        document.setDescription("OPT receipt document");
        document.setIsRequired(true);
        document.setPath("s3://bucket/documents/opt_receipt.pdf");
    }

    @Test
    void testSaveDocument() {
        when(documentRepository.save(any(DigitalDocument.class))).thenReturn(document);

        DigitalDocument result = documentService.saveDocument(document);

        assertNotNull(result);
        assertEquals("OPT", result.getType());
        assertEquals("OPT Receipt", result.getTitle());
        verify(documentRepository, times(1)).save(any(DigitalDocument.class));
    }

    @Test
    void testGetAllDocuments() {
        when(documentRepository.findAll()).thenReturn(Arrays.asList(document));

        List<DigitalDocument> result = documentService.getAllDocuments();

        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        verify(documentRepository, times(1)).findAll();
    }

    @Test
    void testGetDocumentsByType() {
        when(documentRepository.findByType("OPT")).thenReturn(Arrays.asList(document));
        when(s3Service.generatePresignedUrl(document.getPath())).thenReturn("https://signed-url.com/opt_receipt.pdf");

        List<DocumentResponse> result = documentService.getDocumentsByType("OPT");

        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        assertEquals("OPT", result.get(0).getType());
        assertEquals("https://signed-url.com/opt_receipt.pdf", result.get(0).getFileUrl());
        verify(documentRepository, times(1)).findByType("OPT");
        verify(s3Service, times(1)).generatePresignedUrl(document.getPath());
    }
}
