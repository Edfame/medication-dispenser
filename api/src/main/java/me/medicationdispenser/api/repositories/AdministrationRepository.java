package me.medicationdispenser.api.repositories;

import java.util.List;
import me.medicationdispenser.api.models.Administration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AdministrationRepository extends JpaRepository<Administration, Long> {

    List<Administration> findAllByPrescriptionId(Long prescriptionId);

    List<Administration> findAllByPrescriptionUserId(Long userId);

}
