package cared.dto;
import lombok.Data;

@Data
public class ReviewRequest {
    private Long familyUserId;
    private Long caretakerId;
    private Integer rating;
    private String comment;
}