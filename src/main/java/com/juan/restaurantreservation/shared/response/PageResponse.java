package com.juan.restaurantreservation.shared.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Schema(name = "PageResponse", description = "Generic paginated response wrapper")
@Data
@NoArgsConstructor
public class PageResponse<T> {

    @Schema(description = "List of items for the current page")
    private List<T> content;

    @Schema(description = "Current page number (0-based index)")
    private int pageNumber;

    @Schema(description = "size of the page")
    private int pageSize;

    @Schema(description = "Total number of elements")
    private Long totalElements;

    @Schema(description = "Total number of pages")
    private int totalPages;

    @Schema(description = "Number of elemnts int the current page")
    private int numberOfElements;

    @Schema(description = "Whether this is the last page")
    private boolean last;

    @Schema(description = "Whether this is the first page")
    private boolean first;

    @Schema(description = "Whether the page is empty")
    private boolean empty;

    public PageResponse(org.springframework.data.domain.Page<T> page) {
        this.content = page.getContent();
        this.pageNumber = page.getNumber();
        this.pageSize = page.getSize();
        this.totalElements = page.getTotalElements();
        this.totalPages = page.getTotalPages();
        this.numberOfElements = page.getNumberOfElements();
        this.last = page.isLast();
        this.first = page.isFirst();
        this.empty = page.isEmpty();
    }


}
