package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.*;
import java.util.List;

public record EquipmentItemReplaceRequest(
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Size(max = 800) String description,
        @NotEmpty @Size(max = 20) List<@NotBlank @Size(max = 48) String> tags,
        @NotNull @Positive Long ownerId) {}
