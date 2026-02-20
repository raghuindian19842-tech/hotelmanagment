package com.hotel.repository;

import com.hotel.model.HousekeepingTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HousekeepingTaskRepository extends JpaRepository<HousekeepingTask, Long> {
    List<HousekeepingTask> findByStatus(HousekeepingTask.TaskStatus status);
    List<HousekeepingTask> findByAssignedTo_UserId(Long userId);
    List<HousekeepingTask> findByRoom_RoomId(Long roomId);
}
