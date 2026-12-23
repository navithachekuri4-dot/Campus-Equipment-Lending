package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.*;
import java.util.List;

public record EquipmentItemReplaceRequest(
        @NotBlank @TrimmedSize(min = 2, max = 100) String name,
        @NotBlank @TrimmedSize(min = 5, max = 1000) String description,
        @NotNull @Size(max = 10) List<@NotBlank @TrimmedSize String> tags,
        @NotNull @Positive Long ownerId) {}
