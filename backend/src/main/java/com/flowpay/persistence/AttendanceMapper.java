package com.flowpay.persistence;

import com.flowpay.domain.Attendance;
import com.flowpay.persistence.entity.AttendanceEntity;

import java.util.List;

public final class AttendanceMapper {

    private AttendanceMapper() {
    }

    public static Attendance toDomain(AttendanceEntity entity) {
        return new Attendance(
                entity.getId(),
                entity.getCustomerName(),
                entity.getSubject(),
                entity.getTeam(),
                entity.getStatus(),
                entity.getAgentId(),
                entity.getCreatedAt(),
                entity.getStartedAt(),
                entity.getCompletedAt()
        );
    }

    public static List<Attendance> toDomainList(List<AttendanceEntity> entities) {
        return entities.stream().map(AttendanceMapper::toDomain).toList();
    }
}
