package com.vetpharma.demo.Util;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;

public final class PageUtil {

    private PageUtil() {}

    public static Pageable of(int pageNumber, int pageSize, String sortBy, String sortDir,
                              List<String> allowedSortFields) {
        String sortField = (sortBy != null && allowedSortFields.contains(sortBy)) ? sortBy : "id";
        Sort.Direction direction = "asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC;

        int page = Math.max(pageNumber, 0);
        int size = Math.min(Math.max(pageSize, 1), 100);
        return PageRequest.of(page, size, Sort.by(direction, sortField));
    }

    public static OffsetDateTime startOfDay(LocalDate date) {
        return date == null ? null : date.atStartOfDay(ZoneId.systemDefault()).toOffsetDateTime();
    }

    public static OffsetDateTime endOfDay(LocalDate date) {
        return date == null ? null
                : date.plusDays(1).atStartOfDay(ZoneId.systemDefault()).minusNanos(1).toOffsetDateTime();
    }
}