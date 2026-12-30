package me.medicationdispenser.api.repositories;

import java.util.List;
import me.medicationdispenser.api.models.Prescription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {

    List<Prescription> findAllByUserIdAndMedicineId(Long userId, Long medicineId);

    List<Prescription> findAllByUserId(Long userId);

    List<Prescription> findAllByMedicineId(Long medicineId);

}
