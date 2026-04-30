package com.SpringBootTesting.repository;

import com.SpringBootTesting.entity.FailedTestCase;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FailedTestCaseRepository extends JpaRepository<FailedTestCase, Long> {

    Optional<FailedTestCase> findByTestCaseId(String testCaseId);

    List<FailedTestCase> findByFeature(String feature);

    List<FailedTestCase> findByEnvironment(String environment);

    List<FailedTestCase> findByStatus(String status);

    List<FailedTestCase> findByFeatureAndStatus(String feature, String status);
}