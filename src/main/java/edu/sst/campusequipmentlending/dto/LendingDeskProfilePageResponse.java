package edu.sst.campusequipmentlending.dto;

import java.util.List;
import org.springframework.data.domain.Page;

public record LendingDeskProfilePageResponse(
        List<LendingDeskProfileResponse> content, int page, int size, long totalElements,
        int totalPages, boolean first, boolean last) {

    public LendingDeskProfilePageResponse(Page<LendingDeskProfileResponse> result) {
        this(result.getContent(), result.getNumber(), result.getSize(), result.getTotalElements(),
                result.getTotalPages(), result.isEmpty() && result.getTotalElements() == 0 || result.isFirst(),
                result.isLast());
    }
}
