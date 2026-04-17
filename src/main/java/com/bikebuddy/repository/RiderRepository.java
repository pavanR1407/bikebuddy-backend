package com.bikebuddy.repository;

import com.bikebuddy.entity.Rider;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RiderRepository extends JpaRepository<Rider, Long> {
    List<Rider> findByUserPhone(String phone);
    List<Rider> findByStatus(String status);
}
