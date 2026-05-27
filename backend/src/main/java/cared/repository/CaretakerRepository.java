package cared.repository;

import cared.model.CareType;
import cared.model.Caretaker;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CaretakerRepository extends JpaRepository<Caretaker, Long> {
    List<Caretaker> findByCareType(CareType careType);
    List<Caretaker> findByLocationContainingIgnoreCase(String location);
    List<Caretaker> findByCareTypeAndLocationContainingIgnoreCase(CareType careType, String location);
    Optional<Caretaker> findByUserId(Long userId);
}