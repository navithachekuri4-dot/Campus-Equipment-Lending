package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.*;
import java.util.List;

public record LendingDeskProfileReplaceRequest(
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Size(max = 800) String summary,
        @NotEmpty @Size(max = 20) List<@NotBlank @Size(max = 48) String> tags) {}
