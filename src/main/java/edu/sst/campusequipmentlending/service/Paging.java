package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.exception.InvalidRequestException;
import org.springframework.data.domain.*;

final class Paging {
    static Pageable request(int page, int size) {
        if (page < 0 || size < 1 || size > 100)
            throw new InvalidRequestException("Invalid page or size");
        return PageRequest.of(page, size, Sort.by("id").ascending());
    }

    static void checkId(Long id) {
        if (id == null || id <= 0) throw new InvalidRequestException("ID must be positive");
    }
}
