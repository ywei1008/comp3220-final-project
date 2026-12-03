package edu.uwindsor.comp3220.group06;

import java.util.List;

public interface PatientRepository {
    void insert(Patient patient);
    List<Patient> findAll();
    Patient findById(String healthCardID);
}