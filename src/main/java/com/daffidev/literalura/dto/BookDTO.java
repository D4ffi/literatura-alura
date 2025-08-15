package com.daffidev.literalura.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class BookDTO {
    
    private Long id;
    
    private String title;
    
    private List<PersonDTO> authors;
    
    private List<String> languages;
    
    private List<String> subjects;
    
    private List<String> bookshelves;
    
    @JsonProperty("download_count")
    private Integer downloadCount;
    
    @JsonProperty("media_type")
    private String mediaType;
    
    private Boolean copyright;
    
    private Map<String, String> formats;
}