package cared.dto;

import lombok.Data;

@Data
public class CaretakerRequest {
    private String name;
    private String email;
    private String phone;
    private String password;
    private String careType;
    private String bio;
    private String location;
    private Double hourlyRate;
    private String experience;
}