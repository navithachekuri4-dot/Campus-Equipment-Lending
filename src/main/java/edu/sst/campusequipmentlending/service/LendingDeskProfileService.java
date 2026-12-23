package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.*;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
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
public class LendingDeskProfileService {
    private final LendingDeskProfileRepository records;
    private final Validator validator;

    public LendingDeskProfileService(LendingDeskProfileRepository records, Validator validator) {
        this.records = records;
        this.validator = validator;
    }

    public List<LendingDeskProfileResponse> findAll() {
        return records.findAll().stream().map(this::view).toList();
    }

    private LendingDeskProfile require(Long id) {
        return records.findById(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
    }

    public LendingDeskProfileResponse findById(Long id) {
        return view(require(id));
    }

    public List<LendingDeskProfileResponse> searchByTag(String tag) {
        if (tag.isBlank()) throw new ResponseStatusException(BAD_REQUEST);
        return records.findDistinctByTag(tag.strip()).stream().map(this::view).toList();
    }

    @Transactional
    public LendingDeskProfileResponse create(LendingDeskProfileCreateRequest body) {
        return store(new LendingDeskProfile(), new LendingDeskProfileReplaceRequest(
                body.name(), body.email(), body.summary(), body.tags()));
    }

    @Transactional
    public LendingDeskProfileResponse replace(Long id, LendingDeskProfileReplaceRequest body) {
        return store(require(id), body);
    }

    @Transactional
    public LendingDeskProfileResponse patch(Long id, LendingDeskProfilePatchRequest body) {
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
        if (!validator.validate(body).isEmpty()) throw new ResponseStatusException(BAD_REQUEST);

        String email = body.email().toLowerCase(Locale.ROOT);
        if (records.findByEmailIgnoreCase(email)
                .filter(other -> !other.getId().equals(row.getId())).isPresent()) {
            throw new ResponseStatusException(CONFLICT);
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
            throw new ResponseStatusException(CONFLICT, "Contact email already registered", duplicate);
        }
    }
}
