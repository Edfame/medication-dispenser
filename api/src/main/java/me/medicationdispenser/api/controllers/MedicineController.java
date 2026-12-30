package me.medicationdispenser.api.controllers;

import java.util.List;
import me.medicationdispenser.api.models.Medicine;
import me.medicationdispenser.api.repositories.MedicineRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class MedicineController {

    private final MedicineRepository medicineRepository;

    public MedicineController(MedicineRepository medicineRepository) {
        this.medicineRepository = medicineRepository;
    }

    @GetMapping("/medicines")
    public List<Medicine> getMedicines() {

        return medicineRepository.findAll();
    }

    @GetMapping("/medicines/{id}")
    public Medicine getMedicine(@PathVariable Long id) {

        return medicineRepository.findById(id)
                                 .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                                                                                "no medicine found with id " + id));

    }

    @PostMapping("/medicines")
    public Medicine postMedicine(@RequestBody Medicine medicine) {

        return medicineRepository.save(medicine);

    }

    @PutMapping("/medicines/{id}")
    public Medicine putMedicine(@PathVariable Long id, @RequestBody Medicine medicine) {

        medicineRepository.findById(id)
                          .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                                                                         "no medicine found with id " + id));

        medicine.setId(id);
        medicineRepository.save(medicine);

        return medicine;

    }

    @DeleteMapping("/medicines/{id}")
    public Medicine deleteMedicine(@PathVariable Long id) {

        Medicine medicine = medicineRepository.findById(id)
                                              .orElseThrow(() -> new ResponseStatusException(
                                                  HttpStatus.NOT_FOUND,
                                                  "no medicine found with id " + id));

        medicineRepository.delete(medicine);

        return medicine;

    }
}
