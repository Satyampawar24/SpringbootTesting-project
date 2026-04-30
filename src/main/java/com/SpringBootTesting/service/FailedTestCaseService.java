package com.SpringBootTesting.service;

import com.SpringBootTesting.entity.FailedTestCase;
import com.SpringBootTesting.repository.FailedTestCaseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class FailedTestCaseService {

    @Autowired
    private FailedTestCaseRepository repo;

    // ✅ SAVE
    public FailedTestCase save(FailedTestCase testCase) {

        if (testCase == null || testCase.getTestCaseId() == null || testCase.getTestCaseId().trim().isEmpty()) {
            throw new IllegalArgumentException("Test Case ID cannot be empty");
        }

        if (testCase.getTestScenario() == null || testCase.getTestScenario().trim().isEmpty()) {
            throw new IllegalArgumentException("Test Scenario cannot be empty");
        }

        // Default values
        if (testCase.getStatus() == null) {
            testCase.setStatus("OPEN");
        }

        testCase.setCreatedAt(LocalDateTime.now());
        testCase.setUpdatedAt(LocalDateTime.now());

        return repo.save(testCase);
    }

    // ✅ GET ALL
    public List<FailedTestCase> getAll() {
        return repo.findAll();
    }

    // ✅ GET BY ID
    public FailedTestCase getById(Long id) {
        return repo.findById(id).orElse(null);
    }

    // ✅ UPDATE - SINGLE TEST CASE
    public FailedTestCase update(Long id, FailedTestCase updated) {

        return repo.findById(id).map(existing -> {

            if (updated.getTestCaseId() == null || updated.getTestCaseId().trim().isEmpty()) {
                throw new IllegalArgumentException("Test Case ID cannot be empty");
            }

            existing.setTestCaseId(updated.getTestCaseId());
            existing.setFeature(updated.getFeature());
            existing.setTestScenario(updated.getTestScenario());
            existing.setTestSteps(updated.getTestSteps());
            existing.setExpectedResult(updated.getExpectedResult());
            existing.setActualResult(updated.getActualResult());
            existing.setFailureReason(updated.getFailureReason());
            existing.setScreenshotPath(updated.getScreenshotPath());
            existing.setErrorLog(updated.getErrorLog());
            existing.setExecutionTime(updated.getExecutionTime());
            existing.setEnvironment(updated.getEnvironment());

            // Status update
            if (updated.getStatus() != null) {
                existing.setStatus(updated.getStatus());
            }

            // ✅ Update timestamp
            existing.setUpdatedAt(LocalDateTime.now());

            return repo.save(existing);

        }).orElse(null);
    }

    // ✅ UPDATE - MULTIPLE TEST CASES SEQUENTIALLY
    @Transactional
    public List<FailedTestCase> updateMultipleSequential(List<FailedTestCase> testCasesToUpdate) {

        if (testCasesToUpdate == null || testCasesToUpdate.isEmpty()) {
            throw new IllegalArgumentException("Test cases list cannot be empty");
        }

        List<FailedTestCase> updatedTestCases = new ArrayList<>();

        // Update each test case sequentially
        for (FailedTestCase testCase : testCasesToUpdate) {
            try {
                if (testCase.getId() == null) {
                    throw new IllegalArgumentException("Test Case ID cannot be null for update");
                }

                FailedTestCase updated = update(testCase.getId(), testCase);

                if (updated != null) {
                    updatedTestCases.add(updated);
                }

            } catch (Exception e) {
                // Log error for individual test case but continue with others
                System.err.println("Error updating test case with ID: " + testCase.getId() + " - " + e.getMessage());
            }
        }

        return updatedTestCases;
    }

    // ✅ UPDATE - BULK UPDATE WITH SERIAL NUMBERING
    @Transactional
    public List<FailedTestCase> updateWithSerialNumbers(List<FailedTestCase> testCases) {

        if (testCases == null || testCases.isEmpty()) {
            throw new IllegalArgumentException("Test cases list cannot be empty");
        }

        List<FailedTestCase> updatedCases = new ArrayList<>();
        int serialNumber = 1;

        for (FailedTestCase testCase : testCases) {
            try {
                if (testCase.getId() != null) {
                    // Update existing test case with new serial number
                    FailedTestCase existing = repo.findById(testCase.getId()).orElse(null);

                    if (existing != null) {
                        existing.setTestCaseId(String.valueOf(serialNumber));
                        existing.setFeature(testCase.getFeature());
                        existing.setTestScenario(testCase.getTestScenario());
                        existing.setTestSteps(testCase.getTestSteps());
                        existing.setExpectedResult(testCase.getExpectedResult());
                        existing.setActualResult(testCase.getActualResult());
                        existing.setFailureReason(testCase.getFailureReason());
                        existing.setScreenshotPath(testCase.getScreenshotPath());
                        existing.setErrorLog(testCase.getErrorLog());
                        existing.setExecutionTime(testCase.getExecutionTime());
                        existing.setEnvironment(testCase.getEnvironment());

                        if (testCase.getStatus() != null) {
                            existing.setStatus(testCase.getStatus());
                        }

                        existing.setUpdatedAt(LocalDateTime.now());
                        updatedCases.add(repo.save(existing));
                    }
                } else {
                    // Save new test case with serial number
                    testCase.setTestCaseId(String.valueOf(serialNumber));
                    if (testCase.getStatus() == null) {
                        testCase.setStatus("OPEN");
                    }
                    testCase.setCreatedAt(LocalDateTime.now());
                    testCase.setUpdatedAt(LocalDateTime.now());
                    updatedCases.add(repo.save(testCase));
                }

                serialNumber++;

            } catch (Exception e) {
                System.err.println("Error processing test case: " + e.getMessage());
            }
        }

        return updatedCases;
    }

    // ✅ UPDATE STATUS SEQUENTIALLY
    @Transactional
    public List<FailedTestCase> updateStatusSequential(List<Long> testCaseIds, String newStatus) {

        if (testCaseIds == null || testCaseIds.isEmpty()) {
            throw new IllegalArgumentException("Test case IDs list cannot be empty");
        }

        if (newStatus == null || newStatus.trim().isEmpty()) {
            throw new IllegalArgumentException("Status cannot be empty");
        }

        List<FailedTestCase> updatedCases = new ArrayList<>();

        for (Long id : testCaseIds) {
            try {
                FailedTestCase testCase = repo.findById(id).orElse(null);

                if (testCase != null) {
                    testCase.setStatus(newStatus);
                    testCase.setUpdatedAt(LocalDateTime.now());
                    updatedCases.add(repo.save(testCase));
                }

            } catch (Exception e) {
                System.err.println("Error updating status for test case ID: " + id + " - " + e.getMessage());
            }
        }

        return updatedCases;
    }

    // ✅ DELETE
    public boolean delete(Long id) {
        if (!repo.existsById(id)) {
            return false;
        }
        repo.deleteById(id);
        return true;
    }

    // ✅ FILTER BY STATUS
    public List<FailedTestCase> getByStatus(String status) {
        return repo.findByStatus(status);
    }

    // ✅ COUNT
    public long count() {
        return repo.count();
    }
}