package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.*;
import java.util.List;

public record LendingDeskProfileReplaceRequest(
        @NotBlank @TrimmedSize(min = 2, max = 100) String name,
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @TrimmedSize(min = 5, max = 1000) String summary,
        @NotNull @Size(max = 10) List<@NotBlank @TrimmedSize String> tags) {}
