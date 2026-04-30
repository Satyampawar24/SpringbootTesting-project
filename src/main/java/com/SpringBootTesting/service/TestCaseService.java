package com.SpringBootTesting.service;

import com.SpringBootTesting.entity.Status;
import com.SpringBootTesting.entity.TestCase;
import com.SpringBootTesting.repository.TestCaseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TestCaseService {

    @Autowired
    private TestCaseRepository repo;

    // ✅ Save new test case
    public TestCase save(TestCase testCase) {

        if (testCase == null || testCase.getTestCaseId() == null || testCase.getTestCaseId().trim().isEmpty()) {
            throw new IllegalArgumentException("Test Case ID cannot be empty");
        }

        if (testCase.getTestScenario() == null || testCase.getTestScenario().trim().isEmpty()) {
            throw new IllegalArgumentException("Test Scenario cannot be empty");
        }

        // Default status
        if (testCase.getStatus() == null) {
            testCase.setStatus(Status.NOT_EXECUTED);
        }

        return repo.save(testCase);
    }

    // ✅ Retrieve all test cases
    public List<TestCase> getAll() {
        return repo.findAll();
    }

    // ✅ Find by ID
    public TestCase getById(Long id) {
        return repo.findById(id).orElse(null);
    }

    // ✅ Update Test Case
    public TestCase update(Long id, TestCase updated) {

        return repo.findById(id).map(existing -> {

            // Validation
            if (updated.getTestCaseId() == null || updated.getTestCaseId().trim().isEmpty()) {
                throw new IllegalArgumentException("Test Case ID cannot be empty");
            }

            // Update fields
            existing.setTestCaseId(updated.getTestCaseId());
            existing.setFeature(updated.getFeature());
            existing.setTestScenario(updated.getTestScenario());
            existing.setPreconditions(updated.getPreconditions());
            existing.setTestSteps(updated.getTestSteps());
            existing.setTestData(updated.getTestData());
            existing.setExpectedResult(updated.getExpectedResult());
            existing.setActualResult(updated.getActualResult());

            // Update status only if provided
            if (updated.getStatus() != null) {
                existing.setStatus(updated.getStatus());
            }

            return repo.save(existing);

        }).orElse(null);
    }
    public TestCase getTestCaseById(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Test Case not found"));
    }

    // ✅ Delete test case by ID
    public boolean delete(Long id) {
        if (!repo.existsById(id)) {
            return false;
        }
        repo.deleteById(id);
        return true;
    }
}