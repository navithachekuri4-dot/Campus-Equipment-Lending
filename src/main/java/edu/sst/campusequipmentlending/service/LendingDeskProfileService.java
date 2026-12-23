package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.*;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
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
public class LendingDeskProfileService {
    private final LendingDeskProfileRepository records;
    private final Validator validator;

    public LendingDeskProfileService(LendingDeskProfileRepository records, Validator validator) {
        this.records = records;
        this.validator = validator;
    }

    public LendingDeskProfilePageResponse findAll(int page, int size) {
        return new LendingDeskProfilePageResponse(
                records.findAll(Paging.request(page, size)).map(this::view));
    }

    private LendingDeskProfile require(Long id) {
        Paging.checkId(id);
        return records.findById(id).orElseThrow(() -> new LendingDeskProfileNotFoundException(id));
    }

    public LendingDeskProfileResponse findById(Long id) {
        return view(require(id));
    }

    public LendingDeskProfilePageResponse searchByTag(String tag, int page, int size) {
        if (tag == null || tag.isBlank() || tag.strip().length() > 40) throw new InvalidRequestException("Invalid request fields");
        return new LendingDeskProfilePageResponse(
                records.findDistinctByTag(tag.strip(), Paging.request(page, size)).map(this::view));
    }

    @Transactional
    public LendingDeskProfileResponse create(LendingDeskProfileCreateRequest body) {
        if (body == null) throw new InvalidRequestException("Request body is required");
        return store(new LendingDeskProfile(), new LendingDeskProfileReplaceRequest(
                body.name(), body.email(), body.summary(), body.tags()));
    }

    @Transactional
    public LendingDeskProfileResponse replace(Long id, LendingDeskProfileReplaceRequest body) {
        if (body == null) throw new InvalidRequestException("Request body is required");
        return store(require(id), body);
    }

    @Transactional
    public LendingDeskProfileResponse patch(Long id, LendingDeskProfilePatchRequest body) {
        if (body == null) throw new InvalidRequestException("Request body is required");
        LendingDeskProfile row = require(id);
        LendingDeskProfileResponse old = view(row);
        return store(row, new LendingDeskProfileReplaceRequest(
                body.name() == null ? old.name() : body.name(),
                body.email() == null ? old.email() : body.email(),
                body.summary() == null ? old.summary() : body.summary(),
                body.tags() == null ? old.tags() : body.tags()));
    }

    private LendingDeskProfileResponse view(LendingDeskProfile row) {
        return new LendingDeskProfileResponse(row.getId(),
                row.getName(),
                row.getEmail(),
                row.getSummary(),
                row.getTags().stream().sorted().toList());
    }

    // Validate the entire merged state before changing a managed entity.
    private LendingDeskProfileResponse store(LendingDeskProfile row, LendingDeskProfileReplaceRequest body) {
        if (body == null) throw new InvalidRequestException("Request body is required");
        if (!validator.validate(body).isEmpty()) throw new InvalidRequestException("Invalid request fields");

        String email = body.email().toLowerCase(Locale.ROOT);
        if (records.findByEmailIgnoreCase(email)
                .filter(other -> !other.getId().equals(row.getId())).isPresent()) {
            throw new DuplicateLendingDeskProfileEmailException();
        }
        row.setEmail(email);
        row.setSummary(body.summary().strip());
        row.setName(body.name().strip());
        row.getTags().clear();
        for (String tag : body.tags()) {
            row.getTags().add(tag.strip().toLowerCase(Locale.ROOT));
        }
        try {
            records.save(row);
            records.flush(); // Also catch simultaneous inserts of the same email.
            return view(row);
        } catch (DataIntegrityViolationException duplicate) {
            throw new DuplicateLendingDeskProfileEmailException();
        }
    }
}
