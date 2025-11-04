package com.periferia.credibanco.card.backend.dto.audit;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditDTO {
    private String entityName;
    private String entityId;
    private String operation;
    private String userName;
    private String oldData;
    private String newData;
    private String description;
}
