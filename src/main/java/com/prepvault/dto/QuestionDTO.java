package com.prepvault.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class QuestionDTO {
    private Long id;
    private String text;
    private String company;
    private String role;
    private String tags;
    private String difficulty;
    private boolean isPublic;
    private boolean improved;
}
