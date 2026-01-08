package com.example.carrental.controller;

import com.example.carrental.model.Car;
import com.example.carrental.repository.CarRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.*;
import java.util.*;

@RestController
@RequestMapping("/api/cars")
@CrossOrigin(origins = "http://localhost:5173")
public class CarController {

    private final CarRepository carRepository;
    private final Path uploadDir = Paths.get("uploads");

    public CarController(CarRepository carRepository) {
        this.carRepository = carRepository;
    }

    // Get all approved cars
    @GetMapping
    public List<Car> getAllCars() {
        return carRepository.findByApprovedTrue();
    }

    // Get car by ID (only approved cars visible to users)
    @GetMapping("/{id}")
    public ResponseEntity<Car> getCarById(@PathVariable Long id) {
        Car car = carRepository.findById(id).orElse(null);
        if (car == null) {
            return ResponseEntity.notFound().build();
        }
        // Only return approved cars to regular users
        if (!car.isApproved()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(car);
    }

    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<?> createCar(
            @RequestParam String title,
            @RequestParam int price,
            @RequestParam String location,
            @RequestParam(required = false, defaultValue = "") String transmission,

            // ✅ BOOLEAN FIELDS (VERY IMPORTANT)
            @RequestParam(defaultValue = "false") boolean spareKey,
            @RequestParam(defaultValue = "false") boolean noAccident,
            @RequestParam(defaultValue = "false") boolean noRepaint,
            @RequestParam(defaultValue = "false") boolean fuelEfficient,
            @RequestParam(defaultValue = "false") boolean noWaterDamage,
            @RequestParam(defaultValue = "false") boolean noOdometerTampering,

            // ✅ OPTIONAL FIELDS
            @RequestParam(required = false) Integer kmDriven,
            @RequestParam(required = false) Integer engineCc,

            // ✅ IMAGES
            @RequestParam(required = false) MultipartFile[] exteriorImages,
            @RequestParam(required = false) MultipartFile[] interiorImages
    ) {
        try {
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }

            // Validate required fields
            if (title == null || title.trim().isEmpty()) {
                return ResponseEntity.status(400).body(Map.of("error", "Car title is required"));
            }
            if (location == null || location.trim().isEmpty()) {
                return ResponseEntity.status(400).body(Map.of("error", "Location is required"));
            }
            if (price <= 0) {
                return ResponseEntity.status(400).body(Map.of("error", "Price must be greater than 0"));
            }

            Car car = new Car();
            car.setTitle(title.trim());
            car.setPrice(price);
            car.setLocation(location.trim());
            // Set transmission only if provided and not empty
            car.setTransmission((transmission != null && !transmission.trim().isEmpty()) ? transmission.trim() : null);

            car.setSpareKey(spareKey);
            car.setNoAccident(noAccident);
            car.setNoRepaint(noRepaint);
            car.setFuelEfficient(fuelEfficient);
            car.setNoWaterDamage(noWaterDamage);
            car.setNoOdometerTampering(noOdometerTampering);

            car.setApproved(false);
            car.setSold(false);
            // Set kmDriven if provided, otherwise default to 0
            car.setKmDriven(kmDriven != null && kmDriven >= 0 ? kmDriven : 0);
            // Set engineCc if provided, otherwise set to null (will be handled by database default or nullable constraint)
            car.setEngineCc((engineCc != null && engineCc > 0) ? engineCc : null);

            List<String> extImages = saveImages(exteriorImages);
            List<String> intImages = saveImages(interiorImages);
            
            // Validate that at least one exterior image is provided
            if (extImages == null || extImages.isEmpty()) {
                return ResponseEntity.status(400).body(Map.of("error", "At least one exterior image is required"));
            }
            
            // Set image lists - Car model initializes them, so just set the values
            car.setExteriorImages(extImages);
            car.setInteriorImages(intImages != null && !intImages.isEmpty() ? intImages : new ArrayList<>());

            Car savedCar = carRepository.save(car);
            return ResponseEntity.ok(savedCar);
        } catch (org.hibernate.exception.ConstraintViolationException e) {
            e.printStackTrace();
            String errorMsg = "Database constraint violation. Please check all required fields are filled correctly.";
            Throwable cause = e;
            while (cause != null) {
                errorMsg += "\n" + cause.getClass().getSimpleName() + ": " + cause.getMessage();
                cause = cause.getCause();
            }
            return ResponseEntity.status(400).body(Map.of("error", errorMsg));
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            e.printStackTrace();
            String errorMsg = "Data integrity violation: " + e.getMessage();
            Throwable cause = e.getCause();
            while (cause != null) {
                errorMsg += "\nCause: " + cause.getMessage();
                cause = cause.getCause();
            }
            return ResponseEntity.status(400).body(Map.of("error", errorMsg));
        } catch (Exception e) {
            e.printStackTrace();
            String errorMsg = "Failed to create car: " + e.getMessage();
            Throwable cause = e.getCause();
            while (cause != null) {
                errorMsg += "\nCause: " + cause.getMessage();
                cause = cause.getCause();
            }
            return ResponseEntity.status(500).body(Map.of("error", errorMsg));
        }
    }

    private List<String> saveImages(MultipartFile[] files) throws Exception {
        List<String> names = new ArrayList<>();

        if (files != null) {
            for (MultipartFile file : files) {
                if (!file.isEmpty()) {
                    String filename = UUID.randomUUID() + "_" + file.getOriginalFilename();
                    Files.copy(
                            file.getInputStream(),
                            uploadDir.resolve(filename),
                            StandardCopyOption.REPLACE_EXISTING
                    );
                    names.add(filename);
                }
            }
        }
        return names;
    }
}
