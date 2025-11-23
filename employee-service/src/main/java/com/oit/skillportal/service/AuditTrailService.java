package com.oit.skillportal.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.MapDifference;
import com.google.common.collect.Maps;
import com.oit.skillportal.constants.EntityModificationType;
import com.oit.skillportal.dto.*;
import com.oit.skillportal.entity.AuditTrail;
import com.oit.skillportal.entity.Employee;
import com.oit.skillportal.repository.AuditTrailRepository;
import com.oit.skillportal.repository.EmployeeRepository;
import com.oit.skillportal.utility.FlatMapUtil;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

import static com.oit.skillportal.utility.CommonHelper.objectToJson;

@AllArgsConstructor
@NoArgsConstructor
@Slf4j
@Service
public class AuditTrailService {

    @Autowired
    EmployeeRepository employeeRepository;

    @Autowired
    AuditTrailRepository auditTrailRepository;

    //Audit Trail
    public <T> String getJsonFromEntity(T entity, Class<T> entityClass) {
        return entity != null ? objectToJson(entity, entityClass) :  "";
    }

    public <T> void createAuditTrailForEntity(T entityBefore, T entityAfter, Class<T> entityClass, String auEmployeeId, String remark, String apiName, EntityModificationType modificationType, String uniqueTransactionId) {
        try {
            String entityBeforeModification = getJsonFromEntity(entityBefore, entityClass);
            String entityAfterModification = getJsonFromEntity(entityAfter, entityClass);
            String modifiedEntityName =entityClass.getSimpleName();

            createAuditTrailForEntity(entityBeforeModification, entityAfterModification, modifiedEntityName, auEmployeeId, remark, apiName, modificationType, uniqueTransactionId);

        } catch (Exception ex) {
            log.error("Employee-service : auditTrail : error", ex.fillInStackTrace());
        }
    }

    public void createAuditTrailForEntity(String entityBeforeModification, String entityAfterModification, String modifiedEntityName, String auEmployeeId, String remark, String apiName, EntityModificationType modificationType, String uniqueTransactionId) {
        try {
            Optional<Employee> auditEmployee = employeeRepository.findById(auEmployeeId);
            //Audit Trail
            if(auditEmployee.isPresent()) {
                AuditTrail auditTrail = AuditTrail.builder()
                        .employee(auditEmployee.get())
                        .apiCalled(apiName)
                        .modifiedEntityName(modifiedEntityName)
                        .entityBeforeModification(entityBeforeModification)
                        .entityAfterModification(entityAfterModification)
                        .modificationType(modificationType)
                        .remark(remark)
                        .transactionId(uniqueTransactionId)
                        .build();
                auditTrailRepository.save(auditTrail);
            }


        } catch (Exception ex) {
            log.error("Employee-service : auditTrail : error", ex.fillInStackTrace());
        }
    }

    public List<AuTrailResponseDto> fetchAuTrails(AuTrailRequestDto auTrailRequest) {
        try {
            String apiName = auTrailRequest.getType();

            List<AuTrailResponseDto> auditTrailResponse = new ArrayList<>();
            List<String> auditTrailTransaction = auditTrailRepository.findDistinctByTransactionId(apiName);
            for (String transactionId : auditTrailTransaction) {
                AuTrailResponseDto auTrailResponseDto = fetchAuTrailByTransactionId(transactionId);
                if(auTrailResponseDto != null) {
                    auditTrailResponse.add(auTrailResponseDto);
                }
            }
            return auditTrailResponse;
        } catch (Exception ex) {
            log.error("Employee-service : auditTrail : error", ex.fillInStackTrace());
        }

        return null;
    }

    public AuTrailResponseDto fetchAuTrailByTransactionId(String transactionId) {
        List<AuditTrail> auditTrails = auditTrailRepository.findByTransactionId(transactionId);
        if(auditTrails.size() > 0) {
            AuditTrail firstAuditTrail = auditTrails.get(0);
            AuTrailEmployeeDto auTrailEmployeeDto = AuTrailEmployeeDto.builder()
                    .id(firstAuditTrail.getEmployee().getEmployeeId())
                    .name(String.format("%s %s", firstAuditTrail.getEmployee().getFirstName(), firstAuditTrail.getEmployee().getLastName()))
                    .build();
            List<AuTransactionDto> auTransactionDtos = fetchAuTransactions(auditTrails);
            return AuTrailResponseDto.builder()
                    .transactionId(firstAuditTrail.getTransactionId())
                    .auEmployee(auTrailEmployeeDto)
                    .dateOfModification(firstAuditTrail.getCreatedOn())
                    .transactions(auTransactionDtos)
                    .build();

        }

        return null;
    }

    public List<AuTransactionDto> fetchAuTransactions(List<AuditTrail> auditTrails){
        List<AuTransactionDto> auTransactionDtos = new ArrayList<>();
        try{
            for(AuditTrail auditTrail : auditTrails){
                String modificationType = auditTrail.getModificationType().name();
                String entityBeforeModification = auditTrail.getEntityBeforeModification();
                if(entityBeforeModification == null || entityBeforeModification.isEmpty() || entityBeforeModification.isBlank()){
                    entityBeforeModification = "{}";
                }
                String entityAfterModification = auditTrail.getEntityAfterModification();
                if(entityAfterModification == null || entityAfterModification.isEmpty() || entityAfterModification.isBlank()){
                    entityAfterModification = "{}";
                }
                List<AuModificationDto> auModificationDtos = getEntityModification(entityBeforeModification, entityAfterModification, auditTrail.getModifiedEntityName());
                AuTransactionDto auTransactionDto = AuTransactionDto.builder()
                        .type(modificationType)
                        .modifications(auModificationDtos)
                        .modifications(auModificationDtos)
                        .build();
                auTransactionDtos.add(auTransactionDto);
            }
        } catch (Exception ex) {
            log.error("Employee-service : auditTrail : error", ex.fillInStackTrace());
        }

        return auTransactionDtos;
    }

    public List<AuModificationDto> getEntityModification(String entityBeforeModification, String entityAfterModification, String modifiedEntityName) throws Exception {
        List<AuModificationDto> auModificationDtos = new ArrayList<>();

        try {
            ObjectMapper mapper = new ObjectMapper();
            TypeReference<HashMap<String, Object>> type =
                    new TypeReference<HashMap<String, Object>>() {};

            Map<String, Object> entityBeforeModificationMap = mapper.readValue(entityBeforeModification, type);
            Map<String, Object> entityAfterModificationMap = mapper.readValue(entityAfterModification, type);


            Map<String, Object> entityBeforeModificationMapFlatMap = FlatMapUtil.flatten(entityBeforeModificationMap);
            Map<String, Object> entityAfterModificationFlatMap = FlatMapUtil.flatten(entityAfterModificationMap);

            MapDifference<String, Object> difference = Maps.difference(entityBeforeModificationMapFlatMap, entityAfterModificationFlatMap);

            if(entityBeforeModification == null || entityBeforeModification.isBlank() || entityBeforeModification.isEmpty() || entityBeforeModification.equals("{}")) {
                //create
                difference.entriesOnlyOnRight()
                        .forEach((key, value) -> {
                            //System.out.println(key + ": " + value);
                            String theModification = String.format("(%s, %s)", "NA", value.toString());
                            AuModificationDto auModificationDto = AuModificationDto.builder()
                                    .modification(theModification)
                                    .name(key)
                                    .build();
                            auModificationDtos.add(auModificationDto);
                        });
            } else if(entityAfterModification == null || entityAfterModification.isBlank() || entityAfterModification.isEmpty() || entityAfterModification.equals("{}")) {
                //delete
                difference.entriesOnlyOnLeft()
                        .forEach((key, value) -> {
                            //System.out.println(key + ": " + value);
                            String theModification = String.format("(%s, %s)", value.toString(), "NA");
                            AuModificationDto auModificationDto = AuModificationDto.builder()
                                    .modification(theModification)
                                    .name(key)
                                    .build();
                            auModificationDtos.add(auModificationDto);
                        });
            } else {
                //modify
                difference.entriesOnlyOnLeft()
                        .forEach((key, value) -> {
                            //System.out.println(key + ": " + value);
                            String theModification = String.format("(%s, %s)", value.toString() ,"NA");
                            AuModificationDto auModificationDto = AuModificationDto.builder()
                                    .modification(theModification)
                                    .name(key)
                                    .build();
                            auModificationDtos.add(auModificationDto);
                        });

                difference.entriesOnlyOnRight()
                        .forEach((key, value) -> {
                            //System.out.println(key + ": " + value);
                            String theModification = String.format("(%s, %s)", "NA", value.toString());
                            AuModificationDto auModificationDto = AuModificationDto.builder()
                                    .modification(theModification)
                                    .name(key)
                                    .build();
                            auModificationDtos.add(auModificationDto);
                        });

                difference.entriesDiffering()
                        .forEach((key, value) -> {
                            System.out.println(key + ": " + value);


                            AuModificationDto auModificationDto = AuModificationDto.builder()
                                    .modification(value.toString())
                                    .name(key)
                                    .build();
                            auModificationDtos.add(auModificationDto);
                        });
            }
        } catch (Exception ex) {
            log.error("Employee-service : auditTrail : error", ex.fillInStackTrace());
        }

        return auModificationDtos;
    }
}
