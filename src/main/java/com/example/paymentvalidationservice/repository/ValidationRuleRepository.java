package com.example.paymentvalidationservice.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.example.paymentvalidationservice.entity.ValidationRuleEntity;

public interface ValidationRuleRepository extends JpaRepository<ValidationRuleEntity, Long> {
    boolean existsByValidatorName(String validatorName);

    @Query("SELECT v.validatorName FROM ValidationRuleEntity v WHERE v.isActive = true ORDER BY v.priority ASC")
    List<String> findAllActiveRules();

    @Query("""
                select distinct vr
                from ValidationRuleEntity vr
                left join fetch vr.params
                where vr.isActive = true
                order by vr.priority ASC
            """)
    List<ValidationRuleEntity> findActiveRulesWithParams();

}
