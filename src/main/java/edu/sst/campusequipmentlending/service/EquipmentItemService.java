package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.*;
import edu.sst.campusequipmentlending.entity.EquipmentItem;
import edu.sst.campusequipmentlending.repository.*;
import jakarta.validation.Validator;
import java.util.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import edu.sst.campusequipmentlending.exception.*;
import org.springframework.data.domain.*;


@Service
@Transactional(readOnly = true)
public class EquipmentItemService {
    private final EquipmentItemRepository records;
    private final Validator validator;
    private final LendingDeskProfileRepository desks;

    public EquipmentItemService(EquipmentItemRepository records, Validator validator, LendingDeskProfileRepository desks) {
        this.records = records;
        this.validator = validator;
        this.desks = desks;
    }

    public EquipmentItemPageResponse findAll(int page, int size) {
        return new EquipmentItemPageResponse(
                records.findAll(Paging.request(page, size)).map(this::view));
    }

    private EquipmentItem require(Long id) {
        Paging.checkId(id);
        return records.findById(id).orElseThrow(() -> new EquipmentItemNotFoundException(id));
    }

    public EquipmentItemResponse findById(Long id) {
        return view(require(id));
    }

    public EquipmentItemPageResponse searchByTag(String tag, int page, int size) {
        if (tag == null || tag.isBlank() || tag.strip().length() > 40) throw new InvalidRequestException("Invalid request fields");
        return new EquipmentItemPageResponse(
                records.findDistinctByTag(tag.strip(), Paging.request(page, size)).map(this::view));
    }

    @Transactional
    public EquipmentItemResponse create(EquipmentItemCreateRequest body) {
        if (body == null) throw new InvalidRequestException("Request body is required");
        return store(new EquipmentItem(), new EquipmentItemReplaceRequest(
                body.name(), body.description(), body.tags(), body.ownerId()));
    }

    @Transactional
    public EquipmentItemResponse replace(Long id, EquipmentItemReplaceRequest body) {
        if (body == null) throw new InvalidRequestException("Request body is required");
        return store(require(id), body);
    }

    @Transactional
    public EquipmentItemResponse patch(Long id, EquipmentItemPatchRequest body) {
        if (body == null) throw new InvalidRequestException("Request body is required");
        EquipmentItem row = require(id);
        EquipmentItemResponse old = view(row);
        return store(row, new EquipmentItemReplaceRequest(
                body.name() == null ? old.name() : body.name(),
                body.description() == null ? old.description() : body.description(),
                body.tags() == null ? old.tags() : body.tags(),
                body.ownerId() == null ? old.ownerId() : body.ownerId()));
    }

    private EquipmentItemResponse view(EquipmentItem row) {
        return new EquipmentItemResponse(row.getId(),
                row.getName(),
                row.getDescription(),
                row.getTags().stream().sorted().toList(),
                row.getOwner().getId());
    }

    private edu.sst.campusequipmentlending.entity.LendingDeskProfile owner(Long id) {
        Paging.checkId(id);
        return desks.findById(id).orElseThrow(() -> new LendingDeskProfileNotFoundException(id));
    }

    public EquipmentItemPageResponse findByOwnerId(Long ownerId, int page, int size) {
        owner(ownerId);
        return new EquipmentItemPageResponse(
                records.findByOwner_Id(ownerId, Paging.request(page, size)).map(this::view));
    }

    // Validate the entire merged state before changing a managed entity.
    private EquipmentItemResponse store(EquipmentItem row, EquipmentItemReplaceRequest body) {
        if (body == null) throw new InvalidRequestException("Request body is required");
        if (!validator.validate(body).isEmpty()) throw new InvalidRequestException("Invalid request fields");
        row.setOwner(owner(body.ownerId()));
        row.setDescription(body.description().strip());
        row.setName(body.name().strip());
        row.getTags().clear();
        for (String tag : body.tags()) {
            row.getTags().add(tag.strip().toLowerCase(Locale.ROOT));
        }
        return view(records.save(row));
    }
}
