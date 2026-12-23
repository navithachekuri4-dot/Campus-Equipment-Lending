package edu.sst.campusequipmentlending.controller;

import edu.sst.campusequipmentlending.dto.*;
import edu.sst.campusequipmentlending.service.LendingDeskProfileService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profiles")
public class LendingDeskProfileController {
    private final LendingDeskProfileService service;

    public LendingDeskProfileController(LendingDeskProfileService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LendingDeskProfileResponse create(@Valid @RequestBody LendingDeskProfileCreateRequest body) {
        return service.create(body);
    }

    @GetMapping
    public List<LendingDeskProfileResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public LendingDeskProfileResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public LendingDeskProfileResponse replace(@PathVariable Long id, @Valid @RequestBody LendingDeskProfileReplaceRequest body) {
        return service.replace(id, body);
    }

    @PatchMapping("/{id}")
    public LendingDeskProfileResponse patch(@PathVariable Long id, @Valid @RequestBody LendingDeskProfilePatchRequest body) {
        return service.patch(id, body);
    }

    @GetMapping("/search")
    public List<LendingDeskProfileResponse> searchByTag(@RequestParam String tag) {
        return service.searchByTag(tag);
    }
}
