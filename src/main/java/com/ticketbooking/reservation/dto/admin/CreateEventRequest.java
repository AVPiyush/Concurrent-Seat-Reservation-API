package com.ticketbooking.reservation.dto.admin;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.List;

public record CreateEventRequest(

        @NotBlank
        @Size(max = 150)
        String name,

        @NotBlank
        @Size(max = 200)
        String venue,

        @NotNull
        Instant startsAt,

        Instant salesOpenAt,

        Instant salesCloseAt,

        @NotEmpty
        List<@Valid RowRequest> rows

) {
    public record RowRequest(

            @NotBlank
            @Size(max = 20)
            String rowName,

            @Min(1)
            @Max(1000)
            int seatCount,

            @NotBlank
            @Size(max = 50)
            String category

    ) {}
}