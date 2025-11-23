package com.oit.skillportal.repository.dao;

import com.oit.skillportal.dto.EmployeeRequestDto;
import com.oit.skillportal.dto.EmployeeResponseDto;
import com.oit.skillportal.repository.CustomEmployeeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.Query;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;


@Slf4j
@Repository
public class CustomEmployeeRepositoryImpl implements CustomEmployeeRepository {
    private final EntityManager entityManager;

    public CustomEmployeeRepositoryImpl(EntityManager entityManager) {
        this.entityManager = entityManager.getEntityManagerFactory().createEntityManager();
    }

    @Override
    public List<EmployeeResponseDto> getAllEmployees(EmployeeRequestDto employeeRequestDto) {
        List<EmployeeResponseDto> lstEmployeeResponseDto = new ArrayList<>();
        try {
            Pageable pageable = PageRequest.of(employeeRequestDto.getPageNo(), employeeRequestDto.getPageSize());
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            Date d1 = new Date();
            String date = dateFormat.format(d1);
            Date currentDate = dateFormat.parse(date);

            StringBuilder sb = new StringBuilder();
            sb.append("SELECT e, ra FROM Employee e, ResourceAllocation ra WHERE");

        } catch (Exception ex) {
            log.error(ex.getMessage());
        }

        return lstEmployeeResponseDto;
    }

    @Override
    public List<EmployeeResponseDto> searchEmployeeContainsKeyWords(EmployeeRequestDto employeeRequestDto) {
        List<EmployeeResponseDto> lstEmployeeResponseDto = new ArrayList<>();

        return lstEmployeeResponseDto;
    }
}
