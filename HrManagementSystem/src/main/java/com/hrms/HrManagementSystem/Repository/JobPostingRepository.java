package com.hrms.HrManagementSystem.Repository;

import com.hrms.HrManagementSystem.Entity.JobPosting;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobPostingRepository extends JpaRepository<JobPosting, Long> {
    List<JobPosting> findByStatus(JobPosting.PostingStatus status);
    List<JobPosting> findByDepartment(String department);
}