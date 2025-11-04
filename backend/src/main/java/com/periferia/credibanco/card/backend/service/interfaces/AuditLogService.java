package com.periferia.credibanco.card.backend.service.interfaces;

import com.periferia.credibanco.card.backend.dto.audit.AuditDTO;

public interface AuditLogService {
    public void log(AuditDTO dto);
}
