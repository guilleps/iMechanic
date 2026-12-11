package com.imechanic.back_project.order.service.impl;

import com.imechanic.back_project.common.exception.BusinessRuleException;
import com.imechanic.back_project.common.exception.InvalidRequestException;
import com.imechanic.back_project.common.exception.ResourceNotFoundException;
import com.imechanic.back_project.common.security.AuthenticatedUser;
import com.imechanic.back_project.common.storage.ImageType;
import com.imechanic.back_project.common.storage.MediaStorage;
import com.imechanic.back_project.common.storage.StoredMedia;
import com.imechanic.back_project.common.util.Texts;
import com.imechanic.back_project.order.controller.response.EvidenceResponse;
import com.imechanic.back_project.order.entity.Evidence;
import com.imechanic.back_project.order.entity.OrderItem;
import com.imechanic.back_project.order.entity.ServiceOrder;
import com.imechanic.back_project.order.enumeration.ItemStatus;
import com.imechanic.back_project.order.enumeration.OrderEventType;
import com.imechanic.back_project.order.mapper.OrderMapper;
import com.imechanic.back_project.order.repository.EvidenceRepository;
import com.imechanic.back_project.order.service.EvidenceService;
import com.imechanic.back_project.order.service.OrderLocks;
import com.imechanic.back_project.order.service.OrderTimeline;
import com.imechanic.back_project.workshop.entity.StaffMember;
import com.imechanic.back_project.workshop.service.StaffService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class EvidenceServiceImpl implements EvidenceService {

    static final int MAX_PER_ORDER = 40;
    static final int MAX_DESCRIPTION = 500;

    private final EvidenceRepository repository;
    private final StaffService staffService;
    private final MediaStorage storage;
    private final OrderLocks locks;
    private final OrderTimeline orderTimeline;
    private final OrderMapper mapper;

    @Override
    @Transactional
    public EvidenceResponse addToOrder(AuthenticatedUser staff, Long orderId, MultipartFile file,
                                       String description) {
        ServiceOrder order = locks.lockOrder(staff.workshopId(), orderId);
        StaffMember uploader = staffService.getEntity(staff.workshopId(), staff.staffId());
        Evidence evidence = store(order, null, uploader, file, description);
        orderTimeline.record(order, null, OrderEventType.EVIDENCE_ADDED, "Foto agregada en recepción",
                uploader.getFullName());
        return mapper.toEvidence(evidence);
    }

    @Override
    @Transactional
    public void deleteFromOrder(AuthenticatedUser staff, Long orderId, Long evidenceId) {
        ServiceOrder order = locks.lockOrder(staff.workshopId(), orderId);
        order.ensureModifiable();
        delete(find(order, evidenceId));
    }

    @Override
    @Transactional
    public EvidenceResponse addToTask(AuthenticatedUser mechanic, Long taskId, MultipartFile file,
                                      String description) {
        ServiceOrder order = locks.lockOrderOfTask(mechanic.workshopId(), mechanic.staffId(), taskId);
        OrderItem item = order.getItem(taskId);
        if (item.getStatus() == ItemStatus.PENDING) {
            throw new BusinessRuleException("Inicia el servicio antes de subir fotos.");
        }
        Evidence evidence = store(order, item, item.getMechanic(), file, description);
        orderTimeline.record(order, item, OrderEventType.EVIDENCE_ADDED, "Foto agregada en " + item.getServiceName(),
                item.getMechanic().getFullName());
        return mapper.toEvidence(evidence);
    }

    @Override
    @Transactional
    public void deleteFromTask(AuthenticatedUser mechanic, Long taskId, Long evidenceId) {
        ServiceOrder order = locks.lockOrderOfTask(mechanic.workshopId(), mechanic.staffId(), taskId);
        order.ensureModifiable();
        Evidence evidence = find(order, evidenceId);
        if (!Objects.equals(evidence.getItemId(), taskId)
                || !evidence.getUploadedBy().getId().equals(mechanic.staffId())) {
            throw new ResourceNotFoundException("Foto no encontrada");
        }
        delete(evidence);
    }

    // ---------------------------------------------------------------- auxiliares

    private Evidence store(ServiceOrder order, OrderItem item, StaffMember uploader, MultipartFile file,
                           String description) {
        order.ensureModifiable();
        if (repository.countByOrderId(order.getId()) >= MAX_PER_ORDER) {
            throw new BusinessRuleException("La orden ya tiene " + MAX_PER_ORDER + " fotos, el máximo permitido.");
        }
        String cleanDescription = Texts.trimToNull(description);
        if (cleanDescription != null && cleanDescription.length() > MAX_DESCRIPTION) {
            throw new InvalidRequestException("La descripción admite hasta " + MAX_DESCRIPTION + " caracteres.");
        }
        byte[] content = read(file);
        ImageType type = ImageType.detect(content).orElseThrow(() -> new InvalidRequestException(
                "Formato no permitido. Sube una imagen " + ImageType.allowedNames() + "."));

        StoredMedia stored = storage.store(content, type);
        // Si la transacción no llega a confirmarse, el archivo no debe quedar huérfano
        afterRollback(() -> storage.delete(stored.key()));
        return repository.save(Evidence.of(order, item, uploader, cleanDescription, stored.key(), stored.url(),
                type.contentType(), content.length));
    }

    private Evidence find(ServiceOrder order, Long evidenceId) {
        return repository.findByIdAndOrderId(evidenceId, order.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Foto no encontrada"));
    }

    private void delete(Evidence evidence) {
        String key = evidence.getStorageKey();
        repository.delete(evidence);
        // El archivo se borra solo si el borrado en la base de datos se confirma
        afterCommit(() -> storage.delete(key));
    }

    private static byte[] read(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new InvalidRequestException("Adjunta una imagen.");
        }
        try {
            return file.getBytes();
        } catch (IOException e) {
            throw new InvalidRequestException("No se pudo leer el archivo.");
        }
    }

    private static void afterCommit(Runnable action) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                runQuietly(action);
            }
        });
    }

    private static void afterRollback(Runnable action) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status != STATUS_COMMITTED) {
                    runQuietly(action);
                }
            }
        });
    }

    private static void runQuietly(Runnable action) {
        try {
            action.run();
        } catch (RuntimeException e) {
            log.warn("No se pudo borrar un archivo de evidencia", e);
        }
    }
}
