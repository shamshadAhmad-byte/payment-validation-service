
package com.example.paymentvalidationservice.service.cache;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.example.paymentvalidationservice.entity.ValidationRuleEntity;
import com.example.paymentvalidationservice.repository.ValidationRuleRepository;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class ValidatorCache {

    private final ValidationRuleRepository validationRuleRepository;
    private List<String> validatorRules;


    private Map<String, Map<String, String>> validatorParams;


   @PostConstruct
    void init() {
        log.info("Initializing ValidatorCache");
        List<ValidationRuleEntity> validationRules = validationRuleRepository.findActiveRulesWithParams();
       
        validatorRules = validationRules.stream()
                .map(ValidationRuleEntity::getValidatorName)
                .toList();


        validatorParams = new HashMap<>();
        validationRules.forEach(rule -> {
            Map<String, String> paramMap = rule.getParams().stream()
                    .collect(Collectors.toMap(
                            param -> param.getParamName(),
                            param -> param.getParamValue()
                    ));
            validatorParams.put(rule.getValidatorName(), paramMap);
        });


        log.info("Validator rules loaded: {}", validatorRules);
        log.info("Validator parameters loaded: {}", validatorParams);
        log.info("Validator data loaded");
    }

     public List<String> getValidatorRules() {
        return validatorRules;
    }


    public Map<String, String> getValidatorParams(String validatorName) {
        return validatorParams.get(validatorName);
    }


}