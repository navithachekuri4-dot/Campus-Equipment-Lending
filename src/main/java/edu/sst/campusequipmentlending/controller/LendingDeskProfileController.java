package edu.sst.campusequipmentlending.controller;

import edu.sst.campusequipmentlending.dto.*;
import edu.sst.campusequipmentlending.service.LendingDeskProfileService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.validation.annotation.Validated;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@Validated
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
    public LendingDeskProfilePageResponse findAll(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        return service.findAll(page, size);
    }

    @GetMapping("/{id}")
    public LendingDeskProfileResponse findById(@PathVariable @Positive Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public LendingDeskProfileResponse replace(@PathVariable @Positive Long id, @Valid @RequestBody LendingDeskProfileReplaceRequest body) {
        return service.replace(id, body);
    }

    @PatchMapping("/{id}")
    public LendingDeskProfileResponse patch(@PathVariable @Positive Long id, @Valid @RequestBody LendingDeskProfilePatchRequest body) {
        return service.patch(id, body);
    }

    @GetMapping("/search")
    public LendingDeskProfilePageResponse searchByTag(@RequestParam @NotBlank @TrimmedSize String tag,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        return service.searchByTag(tag, page, size);
    }
}
