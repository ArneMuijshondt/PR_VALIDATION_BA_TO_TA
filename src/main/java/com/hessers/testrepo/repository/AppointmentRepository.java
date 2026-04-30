package com.hessers.testrepo.repository;

import com.hessers.testrepo.model.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {

    @Query("SELECT a FROM Appointment a WHERE a.startAt < :endAt AND a.endAt > :startAt")
    List<Appointment> findOverlapping(@Param("startAt") Instant startAt, @Param("endAt") Instant endAt);

    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.email = :email AND a.startAt >= :dayStart AND a.startAt < :dayEnd")
    long countByEmailAndDay(@Param("email") String email, @Param("dayStart") Instant dayStart, @Param("dayEnd") Instant dayEnd);

    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.email = :email AND a.startAt = :startAt")
    long countByEmailAndStartAt(@Param("email") String email, @Param("startAt") Instant startAt);

    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.startAt >= :yearStart AND a.startAt < :yearEnd")
    long countForYear(@Param("yearStart") Instant yearStart, @Param("yearEnd") Instant yearEnd);
}
