package edu.sst.campusequipmentlending.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import java.util.List;

public class LendingDeskProfilePatchRequest {
    @JsonSetter(nulls = Nulls.FAIL)
    private String name;

    @JsonSetter(nulls = Nulls.FAIL)
    private String email;

    @JsonSetter(nulls = Nulls.FAIL)
    private String summary;

    @JsonSetter(nulls = Nulls.FAIL)
    private List<String> tags;

    public String name() { return name; }
    public String email() { return email; }
    public String summary() { return summary; }
    public List<String> tags() { return tags; }
}
