package com.artmuseum.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class ArtworkLoanDTO {
    private Long toMuseumId;
    private Long exhibitionId;
    private LocalDate expectedReturnDate;
    private String remark;
}
