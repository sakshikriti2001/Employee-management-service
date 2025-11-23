package com.oit.skillportal.dao;

import com.oit.skillportal.constants.EmployeeStatus;
import com.oit.skillportal.entity.Employee;
import lombok.RequiredArgsConstructor;
import org.hibernate.Filter;
import org.hibernate.Session;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class EmployeeSearchDao {
    private final EntityManager entityManager;

    public List<Employee> findEmployeeByStatus(EmployeeStatus employeeStatus) throws Exception{
        Session session = entityManager.unwrap(Session.class);
        Filter filter = session.enableFilter("activeEmpFilter");
        filter.setParameter("status", employeeStatus);

        //Execute the query
        List<Employee> employees = entityManager.createQuery("select e from Employee e", Employee.class)
                .getResultList();

        session.disableFilter("activeEmpFilter");
        session.clear();
        session.close();

        return employees;
    }
}
