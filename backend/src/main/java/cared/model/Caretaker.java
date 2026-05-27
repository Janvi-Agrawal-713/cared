package cared.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "caretakers")
@Data
public class Caretaker {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;

    @Enumerated(EnumType.STRING)
    private CareType careType;

    private String bio;
    private String location;
    private Double hourlyRate;
    private Double averageRating = 0.0;
    private Boolean available = true;
    private String experience;

    // Document paths
    private String idProofPath;
    private String certificatePath;
    private Boolean documentsVerified = false;
}