package com.beaconfire.employeeservice.dto;

import lombok.Data;

@Data
public class DocumentCommentUpdate {
    private String documentId;
    private String comment;
}