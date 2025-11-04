package com.periferia.credibanco.card.backend.service.impl;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.periferia.credibanco.card.backend.dto.audit.AuditDTO;
import com.periferia.credibanco.card.backend.model.entity.AuditLog;
import com.periferia.credibanco.card.backend.repository.AuditLogRepository;
import com.periferia.credibanco.card.backend.service.interfaces.AuditLogService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository repository;

    @Override
    public void log(AuditDTO dto) {
        AuditLog log = new AuditLog();
        log.setEntityName(dto.getEntityName());
        log.setEntityId(dto.getEntityId());
        log.setOperation(dto.getOperation());
        log.setUserName(dto.getUserName());
        log.setTimestamp(LocalDateTime.now());
        log.setOldData(dto.getOldData());
        log.setNewData(dto.getNewData());
        log.setDescription(dto.getDescription());

        repository.save(log);
    }

}
