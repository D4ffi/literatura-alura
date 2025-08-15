package com.daffidev.literalura.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@Table(name = "books")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Book {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "gutendx_id", unique = true)
    private Long gutendxId;
    
    @Column(nullable = false, length = 500)
    private String title;
    
    @ElementCollection
    @CollectionTable(name = "book_languages", joinColumns = @JoinColumn(name = "book_id"))
    @Column(name = "language")
    private List<String> languages;
    
    @ElementCollection
    @CollectionTable(name = "book_subjects", joinColumns = @JoinColumn(name = "book_id"))
    @Column(name = "subject")
    private List<String> subjects;
    
    @Column(name = "download_count")
    private Integer downloadCount;
    
    @Column(name = "media_type")
    private String mediaType;
    
    @Column(name = "copyright_status")
    private Boolean copyrightStatus;
    
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.EAGER)
    @JoinTable(
        name = "book_authors",
        joinColumns = @JoinColumn(name = "book_id"),
        inverseJoinColumns = @JoinColumn(name = "author_id")
    )
    private List<Author> authors;
    
    public Book(Long gutendxId, String title, List<String> languages, Integer downloadCount) {
        this.gutendxId = gutendxId;
        this.title = title;
        this.languages = languages;
        this.downloadCount = downloadCount;
    }
}