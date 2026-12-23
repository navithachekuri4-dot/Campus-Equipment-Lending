package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.*;
import edu.sst.campusequipmentlending.entity.EquipmentItem;
import edu.sst.campusequipmentlending.repository.*;
import jakarta.validation.Validator;
import java.util.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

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

    public List<EquipmentItemResponse> findAll() {
        return records.findAll().stream().map(this::view).toList();
    }

    private EquipmentItem require(Long id) {
        return records.findById(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
    }

    public EquipmentItemResponse findById(Long id) {
        return view(require(id));
    }

    public List<EquipmentItemResponse> searchByTag(String tag) {
        if (tag.isBlank()) throw new ResponseStatusException(BAD_REQUEST);
        return records.findDistinctByTag(tag.strip()).stream().map(this::view).toList();
    }

    @Transactional
    public EquipmentItemResponse create(EquipmentItemCreateRequest body) {
        return store(new EquipmentItem(), new EquipmentItemReplaceRequest(
                body.name(), body.description(), body.tags(), body.ownerId()));
    }

    @Transactional
    public EquipmentItemResponse replace(Long id, EquipmentItemReplaceRequest body) {
        return store(require(id), body);
    }

    @Transactional
    public EquipmentItemResponse patch(Long id, EquipmentItemPatchRequest body) {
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
        return desks.findById(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
    }

    public List<EquipmentItemResponse> findByOwnerId(Long ownerId) {
        owner(ownerId);
        return records.findByOwner_Id(ownerId).stream().map(this::view).toList();
    }

    // Validate the entire merged state before changing a managed entity.
    private EquipmentItemResponse store(EquipmentItem row, EquipmentItemReplaceRequest body) {
        if (!validator.validate(body).isEmpty()) throw new ResponseStatusException(BAD_REQUEST);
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
