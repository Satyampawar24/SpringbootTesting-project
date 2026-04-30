package com.SpringBootTesting.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity

public class TestCase {
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTestCaseId() {
        return testCaseId;
    }

    public void setTestCaseId(String testCaseId) {
        this.testCaseId = testCaseId;
    }

    public String getFeature() {
        return feature;
    }

    public void setFeature(String feature) {
        this.feature = feature;
    }

    public String getTestScenario() {
        return testScenario;
    }

    public void setTestScenario(String testScenario) {
        this.testScenario = testScenario;
    }

    public String getPreconditions() {
        return preconditions;
    }

    public void setPreconditions(String preconditions) {
        this.preconditions = preconditions;
    }

    public String getTestSteps() {
        return testSteps;
    }

    public void setTestSteps(String testSteps) {
        this.testSteps = testSteps;
    }

    public String getTestData() {
        return testData;
    }

    public void setTestData(String testData) {
        this.testData = testData;
    }

    public String getExpectedResult() {
        return expectedResult;
    }

    public void setExpectedResult(String expectedResult) {
        this.expectedResult = expectedResult;
    }

    public String getActualResult() {
        return actualResult;
    }

    public void setActualResult(String actualResult) {
        this.actualResult = actualResult;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public String getExecutionTime() {
        return executionTime;
    }

    public void setExecutionTime(String executionTime) {
        this.executionTime = executionTime;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Test Case ID (TC_001, TC_002...)
    @Column(unique = true, nullable = false)
    private String testCaseId;

    // Feature Name (Login, Signup, etc.)
    private String feature;

    // Test Scenario
    @Column(length = 1000)
    private String testScenario;

    // Preconditions
    @Column(length = 1000)
    private String preconditions;

    // Steps (store as text or JSON string)
    @Column(length = 2000)
    private String testSteps;

    // Test Data
    @Column(length = 1000)
    private String testData;

    // Expected Result
    @Column(length = 1000)
    private String expectedResult;

    // Actual Result (filled after execution)
    @Column(length = 1000)
    private String actualResult;

    // Status (PASS / FAIL / SKIP)
    @Enumerated(EnumType.STRING)
    private Status status;

    // Optional: Execution timestamp
    private String executionTime;
}