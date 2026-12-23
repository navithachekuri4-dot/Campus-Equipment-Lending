package edu.sst.campusequipmentlending.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import java.util.List;

public class EquipmentItemPatchRequest {
    @JsonSetter(nulls = Nulls.FAIL)
    private String name;

    @JsonSetter(nulls = Nulls.FAIL)
    private String description;

    @JsonSetter(nulls = Nulls.FAIL)
    private List<String> tags;

    @JsonSetter(nulls = Nulls.FAIL)
    private Long ownerId;

    public String name() { return name; }
    public String description() { return description; }
    public List<String> tags() { return tags; }
    public Long ownerId() { return ownerId; }
}
