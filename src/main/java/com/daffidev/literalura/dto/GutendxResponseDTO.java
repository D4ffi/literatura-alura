package com.daffidev.literalura.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class GutendxResponseDTO {
    
    private Integer count;
    
    private String next;
    
    private String previous;
    
    private List<BookDTO> results;
}