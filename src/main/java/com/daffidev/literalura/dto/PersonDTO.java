package com.daffidev.literalura.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class PersonDTO {
    
    private String name;
    
    @JsonProperty("birth_year")
    private Integer birthYear;
    
    @JsonProperty("death_year")
    private Integer deathYear;
}