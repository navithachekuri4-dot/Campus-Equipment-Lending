package edu.sst.campusequipmentlending.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import java.util.List;
import jakarta.validation.constraints.*;

public class EquipmentItemPatchRequest {
    @JsonSetter(nulls = Nulls.FAIL)
    @TrimmedSize(min = 2, max = 100) private String name;

    @JsonSetter(nulls = Nulls.FAIL)
    @TrimmedSize(min = 5, max = 1000) private String description;

    @JsonSetter(nulls = Nulls.FAIL)
    @Size(max = 10) private List<@NotBlank @TrimmedSize String> tags;

    @JsonSetter(nulls = Nulls.FAIL)
    @Positive private Long ownerId;

    public String name() { return name; }
    public String description() { return description; }
    public List<String> tags() { return tags; }
    public Long ownerId() { return ownerId; }
}
