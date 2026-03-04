package com.freightfox.assignment.dataset.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InsertResponseDto {
    private String message;
    private String dataset;
    private Long recordId;
}
