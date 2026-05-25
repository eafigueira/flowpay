package com.flowpay.persistence.repository;

import com.flowpay.domain.AttendanceStatus;
import com.flowpay.domain.Team;
import com.flowpay.persistence.entity.AttendanceEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<AttendanceEntity, String> {

    Page<AttendanceEntity> findAllByOrderByCreatedAtDesc(Pageable pageable);

    Optional<AttendanceEntity> findFirstByTeamAndStatusOrderByCreatedAtAsc(Team team, AttendanceStatus status);

    List<AttendanceEntity> findByTeamAndStatusOrderByCreatedAtAsc(Team team, AttendanceStatus status);

    List<AttendanceEntity> findByAgentIdAndStatusOrderByStartedAtAsc(String agentId, AttendanceStatus status);

    long countByAgentIdAndStatus(String agentId, AttendanceStatus status);

    long countByStatus(AttendanceStatus status);

    List<AttendanceEntity> findTop10ByStatusOrderByCompletedAtDesc(AttendanceStatus status);

    @Query("""
            SELECT COUNT(a) FROM AttendanceEntity a
            WHERE a.team = :team AND a.status = :status
            """)
    long countByTeamAndStatus(@Param("team") Team team, @Param("status") AttendanceStatus status);
}
