package me.medicationdispenser.api.controllers;

import java.util.List;
import me.medicationdispenser.api.models.Medicine;
import me.medicationdispenser.api.models.Prescription;
import me.medicationdispenser.api.models.User;
import me.medicationdispenser.api.repositories.MedicineRepository;
import me.medicationdispenser.api.repositories.PrescriptionRepository;
import me.medicationdispenser.api.repositories.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class PrescriptionController {

    private final PrescriptionRepository prescriptionRepository;
    private final UserRepository userRepository;
    private final MedicineRepository medicineRepository;

    public PrescriptionController(PrescriptionRepository prescriptionRepository, UserRepository userRepository,
                                  MedicineRepository medicineRepository) {
        this.prescriptionRepository = prescriptionRepository;
        this.userRepository = userRepository;
        this.medicineRepository = medicineRepository;
    }

    @GetMapping(path = "/prescriptions", params = "userId")
    public List<Prescription> getPrescriptionsByUserId(@RequestParam Long userId) {

        userRepository.findById(userId)
                      .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                                                                     "no user found with id " + userId));

        return prescriptionRepository.findAllByUserId(userId);

    }

    @GetMapping(path = "/prescriptions", params = "medicineId")
    public List<Prescription> getPrescriptionsByMedicineId(@RequestParam Long medicineId) {

        medicineRepository.findById(medicineId)
                          .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                                                                         "no medicine found with id " + medicineId));

        return prescriptionRepository.findAllByMedicineId(medicineId);

    }

    @GetMapping(path = "/prescriptions", params = {"userId", "medicineId"})
    public List<Prescription> getPrescriptionsByUserIdAndMedicineId(@RequestParam Long userId,
                                                                 @RequestParam Long medicineId) {

        userRepository.findById(userId)
                      .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                                                                     "no user found with id " + userId));

        medicineRepository.findById(medicineId)
                          .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                                                                         "no medicine found with id " + medicineId));

        return prescriptionRepository.findAllByUserIdAndMedicineId(userId, medicineId);

    }

    @GetMapping("/prescriptions/{id}")
    public Prescription getPrescription(@PathVariable Long id) {

        return prescriptionRepository.findById(id)
                                     .orElseThrow(() -> new ResponseStatusException(
                                         HttpStatus.NOT_FOUND,
                                         "no prescription found with id " + id));

    }

    @PostMapping("/prescriptions")
    public Prescription postPrescription(@RequestBody Prescription prescription) {

        Long userId = prescription.getUser()
                                  .getId();
        User user = userRepository.findById(userId)
                                  .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                                                                                 "no user found with id " + userId));
        prescription.setUser(user);

        Long medicineId = prescription.getMedicine()
                                      .getId();
        Medicine medicine = medicineRepository.findById(medicineId)
                                              .orElseThrow(() -> new ResponseStatusException(
                                                  HttpStatus.NOT_FOUND,
                                                  "no medicine found with id " + medicineId));
        prescription.setMedicine(medicine);

        prescriptionRepository.save(prescription);

        return prescription;

    }

    @PutMapping("/prescriptions/{id}")
    public Prescription putPrescription(@PathVariable Long id, @RequestBody Prescription prescription) {

        prescriptionRepository.findById(id)
                              .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                                                                             "no prescription found with id " + id));

        prescription.setId(id);
        prescriptionRepository.save(prescription);

        return prescription;

    }

    @DeleteMapping("/prescriptions/{id}")
    public Prescription deletePrescription(@PathVariable Long id) {

        Prescription prescription = prescriptionRepository.findById(id)
                                                          .orElseThrow(() -> new ResponseStatusException(
                                                              HttpStatus.NOT_FOUND,
                                                              "no prescription found with id " + id));

        prescriptionRepository.delete(prescription);

        return prescription;

    }

    @DeleteMapping(path = "/prescriptions", params = "userId")
    public List<Prescription> deletePrescriptionsByUserId(@RequestParam Long userId) {

        userRepository.findById(userId)
                      .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                                                                     "no user found with id " + userId));

        List<Prescription> prescriptions = prescriptionRepository.findAllByUserId(userId);

        prescriptionRepository.deleteAll(prescriptions);

        return prescriptions;

    }
}
