package com.leavemanagement.repository;

import com.leavemanagement.model.LeaveRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {

    List<LeaveRequest> findByEmployee_Id(Long employeeId);
    List<LeaveRequest> findByStatus(LeaveRequest.Status status);





    @Query("select count(l) from LeaveRequest l where l.employee.id = :employeeId and l.status in :statuses and l.startDate <= :endDate and l.endDate >= :startDate")
    long countOverlaps(@Param("employeeId") Long employeeId,
                       @Param("statuses") List<LeaveRequest.Status> statuses,
                       @Param("startDate") LocalDate startDate,
                       @Param("endDate") LocalDate endDate);

    @Query("select count(l) from LeaveRequest l where l.employee.id = :employeeId and l.id <> :leaveId and l.status in :statuses and l.startDate <= :endDate and l.endDate >= :startDate")
    long countOverlapsExcludingId(@Param("employeeId") Long employeeId,
                                  @Param("leaveId") Long leaveId,
                                  @Param("statuses") List<LeaveRequest.Status> statuses,
                                  @Param("startDate") LocalDate startDate,
                                  @Param("endDate") LocalDate endDate);
}
