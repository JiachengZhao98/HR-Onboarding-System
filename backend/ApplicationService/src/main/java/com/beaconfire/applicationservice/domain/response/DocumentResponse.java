package com.beaconfire.applicationservice.domain.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DocumentResponse {
    private Long id;
    private String type;
    private String title;
    private String description;
    private Boolean isRequired;
    private String fileUrl;
}

