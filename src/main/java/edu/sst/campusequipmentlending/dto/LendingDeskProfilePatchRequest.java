package edu.sst.campusequipmentlending.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import java.util.List;
import jakarta.validation.constraints.*;

public class LendingDeskProfilePatchRequest {
    @JsonSetter(nulls = Nulls.FAIL)
    @TrimmedSize(min = 2, max = 100) private String name;

    @JsonSetter(nulls = Nulls.FAIL)
    @Email @Size(min = 1, max = 254) private String email;

    @JsonSetter(nulls = Nulls.FAIL)
    @TrimmedSize(min = 5, max = 1000) private String summary;

    @JsonSetter(nulls = Nulls.FAIL)
    @Size(max = 10) private List<@NotBlank @TrimmedSize String> tags;

    public String name() { return name; }
    public String email() { return email; }
    public String summary() { return summary; }
    public List<String> tags() { return tags; }
}
