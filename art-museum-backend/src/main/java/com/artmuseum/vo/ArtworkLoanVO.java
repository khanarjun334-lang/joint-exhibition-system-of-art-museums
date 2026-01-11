package com.artmuseum.vo;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class ArtworkLoanVO {
    private Long id;
    private Long artworkId;
    private String artworkName;
    private Long fromMuseumId;
    private String fromMuseumName;
    private Long toMuseumId;
    private String toMuseumName;
    private Long exhibitionId;
    private String exhibitionName;
    private LocalDate loanDate;
    private LocalDate returnDate;
    private LocalDate expectedReturnDate;
    private Integer status;
    private String statusText;
    private String remark;
    private LocalDateTime createTime;
}
