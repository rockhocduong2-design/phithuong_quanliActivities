package com.example.demo2.repository;

import com.example.demo2.model.Activity;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ActivityRepository extends JpaRepository<Activity, Long> {
        @Query("SELECT a FROM Activity a WHERE " +
                        "(:status IS NULL OR a.status = :status) AND " +
                        "(:search IS NULL OR :search = '' OR LOWER(a.subject) LIKE LOWER(CONCAT('%', :search, '%'))) AND "
                        +
                        "(:type IS NULL OR a.type = :type) AND " +
                        "(:fromDate IS NULL OR a.startDate >= :fromDate) AND " +
                        "(:toDate IS NULL OR a.startDate <= :toDate) AND " +
                        "(:performedBy IS NULL OR a.performedBy.id = :performedBy) AND " +
                        "(:customerId IS NULL OR a.relatedToId = :customerId)")
        List<Activity> filterActivities(
                        @Param("status") Byte status,
                        @Param("search") String search,
                        @Param("type") com.example.demo2.enums.ActivityType type,
                        @Param("fromDate") java.time.LocalDateTime fromDate,
                        @Param("toDate") java.time.LocalDateTime toDate,
                        @Param("performedBy") Long performedBy,
                        @Param("customerId") Long customerId);
}