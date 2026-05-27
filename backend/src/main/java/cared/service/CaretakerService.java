package cared.service;

import cared.dto.CaretakerRequest;
import cared.model.*;
import cared.repository.CaretakerRepository;
import cared.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CaretakerService {

    private final CaretakerRepository caretakerRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // Step 1: Save basic info and create User account
    public String registerBasicInfo(CaretakerRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered!");
        }
        User user = new User();
        user.setName(req.getName());
        user.setEmail(req.getEmail());
        user.setPhone(req.getPhone());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setRole(Role.CARETAKER);
        userRepository.save(user);
        return "Basic info saved! OTP will be sent to your email.";
    }

    // Step 4: Full application — add care details to existing user OR create fresh
    public String applyAsCaretaker(CaretakerRequest req) {
        // User may already exist from step1 — find or create
        User user = userRepository.findByEmail(req.getEmail()).orElse(null);

        if (user == null) {
            // Fresh apply without step1
            if (req.getPassword() == null || req.getPassword().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password is required!");
            }
            user = new User();
            user.setName(req.getName());
            user.setEmail(req.getEmail());
            user.setPhone(req.getPhone());
            user.setPassword(passwordEncoder.encode(req.getPassword()));
            user.setRole(Role.CARETAKER);
            userRepository.save(user);
        }

        // Check if caretaker profile already exists for this user
        Caretaker caretaker = caretakerRepository.findByUserId(user.getId()).orElse(new Caretaker());
        caretaker.setUser(user);

        if (req.getCareType() != null && !req.getCareType().isBlank()) {
            caretaker.setCareType(CareType.valueOf(req.getCareType().toUpperCase().replace(" ", "_")));
        }
        caretaker.setBio(req.getBio());
        caretaker.setLocation(req.getLocation());
        caretaker.setHourlyRate(req.getHourlyRate());
        caretaker.setExperience(req.getExperience());
        caretakerRepository.save(caretaker);

        return "Caretaker application submitted successfully!";
    }

    public List<Caretaker> getAllCaretakers() {
        return caretakerRepository.findAll();
    }

    public List<Caretaker> searchCaretakers(String careType, String location) {
        if (careType != null && !careType.isBlank() && location != null && !location.isBlank()) {
            try {
                CareType ct = CareType.valueOf(careType.toUpperCase().replace(" ", "_"));
                return caretakerRepository.findByCareTypeAndLocationContainingIgnoreCase(ct, location);
            } catch (IllegalArgumentException e) {
                return caretakerRepository.findByLocationContainingIgnoreCase(location);
            }
        } else if (careType != null && !careType.isBlank()) {
            try {
                CareType ct = CareType.valueOf(careType.toUpperCase().replace(" ", "_"));
                return caretakerRepository.findByCareType(ct);
            } catch (IllegalArgumentException e) {
                return caretakerRepository.findAll();
            }
        } else if (location != null && !location.isBlank()) {
            return caretakerRepository.findByLocationContainingIgnoreCase(location);
        }
        return caretakerRepository.findAll();
    }

    public Caretaker getCaretakerById(Long id) {
        return caretakerRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Caretaker not found!"));
    }
}
