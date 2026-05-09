package com.beaconfire.applicationservice.service;

import com.beaconfire.applicationservice.domain.response.DocumentResponse;
import com.beaconfire.applicationservice.entity.DigitalDocument;
import com.beaconfire.applicationservice.repository.DocumentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final S3Service s3Service;

    public DocumentService(DocumentRepository documentRepository, S3Service s3Service) {
        this.documentRepository = documentRepository;
        this.s3Service = s3Service;
    }

    public DigitalDocument saveDocument(DigitalDocument document) {
        return documentRepository.save(document);
    }

    public List<DigitalDocument> getAllDocuments() {
        return documentRepository.findAll();
    }

    public List<DocumentResponse> getDocumentsByType(String type) {
        return documentRepository.findByType(type).stream()
                .map(doc -> new DocumentResponse(
                        doc.getId(),
                        doc.getType(),
                        doc.getTitle(),
                        doc.getDescription(),
                        doc.getIsRequired(),
                        s3Service.generatePresignedUrl(doc.getPath())
                ))
                .collect(Collectors.toList());
    }
}
