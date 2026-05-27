package com.labtest.config;

import com.labtest.entity.*;
import com.labtest.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {
    
    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private LabTestRepository labTestRepository;
    
    @Autowired
    private TimeSlotRepository timeSlotRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Override
    public void run(String... args) throws Exception {
        log.info("Starting database initialization...");
        
        // Create users if not exist
        if (userRepository.count() == 0) {
            createUsers();
        }
        
        // Create lab tests if not exist
        if (labTestRepository.count() == 0) {
            createLabTests();
        }
        
        // Create time slots if not exist
        if (timeSlotRepository.count() == 0) {
            createTimeSlots();
        }
        
        log.info("Database initialization completed!");
    }
    
    private void createUsers() {
        // Create PATIENT user
        User patient = new User();
        patient.setUsername("patient1");
        patient.setPassword(passwordEncoder.encode("password123"));
        patient.setRole(UserRole.PATIENT);
        patient.setFullName("John Doe");
        patient.setEmail("patient1@example.com");
        userRepository.save(patient);
        log.info("Created PATIENT user: patient1 / password123");
        
        // Create LAB_TECHNICIAN user
        User technician = new User();
        technician.setUsername("tech1");
        technician.setPassword(passwordEncoder.encode("password123"));
        technician.setRole(UserRole.LAB_TECHNICIAN);
        technician.setFullName("Jane Smith");
        technician.setEmail("tech1@example.com");
        userRepository.save(technician);
        log.info("Created LAB_TECHNICIAN user: tech1 / password123");
        
        // Create ADMIN user
        User admin = new User();
        admin.setUsername("admin1");
        admin.setPassword(passwordEncoder.encode("password123"));
        admin.setRole(UserRole.ADMIN);
        admin.setFullName("Admin User");
        admin.setEmail("admin1@example.com");
        userRepository.save(admin);
        log.info("Created ADMIN user: admin1 / password123");
    }
    
    private void createLabTests() {
        // Blood Test
        LabTest bloodTest = new LabTest();
        bloodTest.setName("Blood Test");
        bloodTest.setDescription("Complete Blood Count (CBC) test");
        bloodTest.setAverageProcessingMinutes(30);
        labTestRepository.save(bloodTest);
        log.info("Created lab test: Blood Test (30 min)");
        
        // X-Ray
        LabTest xray = new LabTest();
        xray.setName("X-Ray");
        xray.setDescription("Chest X-Ray imaging");
        xray.setAverageProcessingMinutes(45);
        labTestRepository.save(xray);
        log.info("Created lab test: X-Ray (45 min)");
        
        // MRI Scan
        LabTest mri = new LabTest();
        mri.setName("MRI Scan");
        mri.setDescription("Magnetic Resonance Imaging");
        mri.setAverageProcessingMinutes(60);
        labTestRepository.save(mri);
        log.info("Created lab test: MRI Scan (60 min)");
        
        // CT Scan
        LabTest ct = new LabTest();
        ct.setName("CT Scan");
        ct.setDescription("Computed Tomography scan");
        ct.setAverageProcessingMinutes(40);
        labTestRepository.save(ct);
        log.info("Created lab test: CT Scan (40 min)");
    }
    
    private void createTimeSlots() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime tomorrow = now.plusDays(1).withHour(9).withMinute(0).withSecond(0).withNano(0);
        
        // Create slots for next 7 days, 9 AM to 5 PM
        for (int day = 0; day < 7; day++) {
            LocalDateTime slotDate = tomorrow.plusDays(day);
            
            // Morning slots (9 AM - 12 PM)
            for (int hour = 9; hour < 12; hour++) {
                TimeSlot slot = new TimeSlot();
                slot.setSlotTime(slotDate.withHour(hour));
                slot.setTotalCapacity(10);
                slot.setRemainingCapacity(10);
                timeSlotRepository.save(slot);
            }
            
            // Afternoon slots (2 PM - 5 PM)
            for (int hour = 14; hour < 17; hour++) {
                TimeSlot slot = new TimeSlot();
                slot.setSlotTime(slotDate.withHour(hour));
                slot.setTotalCapacity(10);
                slot.setRemainingCapacity(10);
                timeSlotRepository.save(slot);
            }
        }
        
        log.info("Created time slots for next 7 days (9 AM - 5 PM, excluding 12-2 PM)");
    }
}
