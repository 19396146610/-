package com.example.chinesecostumeevolution.repository;

import com.example.chinesecostumeevolution.entity.CostumePeriod;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CostumePeriodRepository extends JpaRepository<CostumePeriod, Long> {
}
