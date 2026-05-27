package cared.controller;

import cared.dto.CaretakerRequest;
import cared.model.Caretaker;
import cared.service.CaretakerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/caretakers")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class CaretakerController {

    private final CaretakerService caretakerService;

    // Apply as caretaker
    @PostMapping("/apply")
    public ResponseEntity<?> apply(@RequestBody CaretakerRequest req) {
        return ResponseEntity.ok(caretakerService.applyAsCaretaker(req));
    }

    @PostMapping("/apply-step1")
public ResponseEntity<?> applyStep1(@RequestBody CaretakerRequest req) {
    return ResponseEntity.ok(caretakerService.registerBasicInfo(req));
}

    // Get all / search
    @GetMapping
    public ResponseEntity<List<Caretaker>> getAll(
            @RequestParam(required = false) String careType,
            @RequestParam(required = false) String location) {
        return ResponseEntity.ok(caretakerService.searchCaretakers(careType, location));
    }

    // Get by ID
    @GetMapping("/{id}")
    public ResponseEntity<Caretaker> getById(@PathVariable Long id) {
        return ResponseEntity.ok(caretakerService.getCaretakerById(id));
    }
}