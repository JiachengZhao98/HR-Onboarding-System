package com.beaconfire.applicationservice.controller;

import com.beaconfire.applicationservice.domain.response.DocumentResponse;
import com.beaconfire.applicationservice.entity.DigitalDocument;
import com.beaconfire.applicationservice.service.DocumentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/documents")
@Tag(name = "Document Controller", description = "Endpoints for retrieving/adding processing documents")
public class DocumentController {

    @Autowired
    private DocumentService documentService;

    @GetMapping()
    @Operation(summary = "Get all documents", description = "Gets all documents for onboarding/opt process")
    public List<DigitalDocument> getAllDocuments() {
        return documentService.getAllDocuments();
    }

    @PostMapping
    @PreAuthorize("hasAuthority('HR')")
    @Operation(summary = "Add new document (HR Only)", description = "Adds a new document for onboarding/opt process")
    public DigitalDocument saveDocument(@RequestBody DigitalDocument document) {
        return documentService.saveDocument(document);
    }

    @GetMapping("/type/{type}")
    @Operation(summary = "Get documents by application type", description = "Gets documents for either ONBOARDING or OPT application process")
    public List<DocumentResponse> getDocumentsByType(@PathVariable String type) {
        return documentService.getDocumentsByType(type);
    }
}
