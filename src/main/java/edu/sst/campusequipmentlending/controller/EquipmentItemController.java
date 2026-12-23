package edu.sst.campusequipmentlending.controller;

import edu.sst.campusequipmentlending.dto.*;
import edu.sst.campusequipmentlending.service.EquipmentItemService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/listings")
public class EquipmentItemController {
    private final EquipmentItemService service;

    public EquipmentItemController(EquipmentItemService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EquipmentItemResponse create(@Valid @RequestBody EquipmentItemCreateRequest body) {
        return service.create(body);
    }

    @GetMapping
    public List<EquipmentItemResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public EquipmentItemResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public EquipmentItemResponse replace(@PathVariable Long id, @Valid @RequestBody EquipmentItemReplaceRequest body) {
        return service.replace(id, body);
    }

    @PatchMapping("/{id}")
    public EquipmentItemResponse patch(@PathVariable Long id, @Valid @RequestBody EquipmentItemPatchRequest body) {
        return service.patch(id, body);
    }

    @GetMapping("/search")
    public List<EquipmentItemResponse> searchByTag(@RequestParam String tag) {
        return service.searchByTag(tag);
    }

    @GetMapping("/by-owner/{ownerId}")
    public List<EquipmentItemResponse> findByOwnerId(@PathVariable Long ownerId) {
        return service.findByOwnerId(ownerId);
    }
}
