package com.oit.skillportal.service;

import com.oit.skillportal.constants.EmployeeStatus;
import com.oit.skillportal.constants.EntityModificationType;
import com.oit.skillportal.dto.AuTrailRequestDto;
import com.oit.skillportal.dto.AuTrailResponseDto;
import com.oit.skillportal.entity.AuditTrail;
import com.oit.skillportal.entity.Employee;
import com.oit.skillportal.entity.EmployeeCertificate;
import com.oit.skillportal.enums.CommonStatus;
import com.oit.skillportal.repository.AuditTrailRepository;
import com.oit.skillportal.repository.EmployeeRepository;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.text.SimpleDateFormat;
import java.util.*;

import static org.junit.jupiter.api.TestInstance.Lifecycle.PER_CLASS;
import static org.mockito.Mockito.lenient;

@TestInstance(PER_CLASS)
@ExtendWith(MockitoExtension.class)
public class AuditTrailServiceTest {

    @InjectMocks
    private AuditTrailService auditTrailService;

    @Mock
    EmployeeRepository employeeRepository;

    @Mock
    AuditTrailRepository auditTrailRepository;

    private String testAuEmployeeId = "E25432";
    private Employee testAuEmployee;

    private String auditTrailUUID;

    private String testAPIName;

    private AuditTrail testAuditTrail;

    private String testModifiedEntityName;

    private String testRemark;

    private String testAuTransactionId;


    @BeforeAll
    public void setUpBeforeClass() throws Exception {
        testAuEmployee = Employee.builder().employeeId(testAuEmployeeId).firstName("AuFirstName")
                .lastName("AuLastName").ga(Long.valueOf(50)).oh(Long.valueOf(50)).build();
        testAPIName = "\testAPI";
        auditTrailUUID = UUID.randomUUID().toString();
        testModifiedEntityName = "TestEntity";
        testRemark = "Test Remark";
        testAuTransactionId = "a6c5e99d-9d5f-4f8e-a0c2-4c2264f0a670";

        testAuditTrail = AuditTrail.builder()
                .employee(testAuEmployee)
                .apiCalled(testAPIName)
                .modifiedEntityName(testModifiedEntityName)
                .entityBeforeModification("")
                .entityAfterModification("")
                .modificationType(EntityModificationType.Test)
                .remark("")
                .transactionId(auditTrailUUID)
                .build();
    }

    @Test
    @DisplayName("test saving of audit trail :success")
    void testCreateAuditTrailForEntity() throws Throwable {

        AuditTrailService auditTrailServiceTemp = Mockito.spy(auditTrailService);
        Employee empBeforeModification = buildEmployeeObjectBeforeModification();
        Employee empAfterModification = buildEmployeeObjectAfterModification();

        String entityBeforeModification = auditTrailServiceTemp.getJsonFromEntity(empBeforeModification, Employee.class);
        String entityAfterModification = auditTrailServiceTemp.getJsonFromEntity(empAfterModification, Employee.class);

        AuditTrail auditTrail = AuditTrail.builder()
                .employee(testAuEmployee)
                .apiCalled(testAPIName)
                .modifiedEntityName(Employee.class.getSimpleName())
                .entityBeforeModification(entityBeforeModification)
                .entityAfterModification(entityAfterModification)
                .modificationType(EntityModificationType.EditEmployee)
                .remark(testRemark)
                .transactionId(auditTrailUUID)
                .build();


        lenient().when(employeeRepository.findById(testAuEmployeeId)).thenReturn(Optional.of(testAuEmployee));
        lenient().when(auditTrailRepository.save(auditTrail)).thenReturn(auditTrail);

        auditTrailService.createAuditTrailForEntity(
                empBeforeModification,
                empAfterModification,
                Employee.class,
                testAuEmployeeId,
                testRemark,
                testAPIName,
                EntityModificationType.EditEmployee,
                auditTrailUUID
        );

    }

    @Test
    @DisplayName("test create Employee fetching of audit trail : success")
    void testFetchCreateAuTrails() throws Throwable {
        String testAuditTrailAPI = "/createEmployee";

        AuditTrailService auditTrailServiceTemp = Mockito.spy(auditTrailService);
        AuTrailRequestDto auTrailRequest = buildAuTrailRequestDtoObject(testAuditTrailAPI);

        try {
            List<String> auditTrailTransaction = List.of(testAuTransactionId);
            lenient().when(auditTrailRepository.findDistinctByTransactionId(testAuditTrailAPI)).thenReturn(auditTrailTransaction);

            List<AuditTrail> testAuditTrails = buildCreateTypeAuditTrails(auditTrailServiceTemp, testAuditTrailAPI);
            lenient().when(auditTrailRepository.findByTransactionId(testAuTransactionId)).thenReturn(testAuditTrails);

            List<AuTrailResponseDto> lstAuTrailResponseDto = auditTrailServiceTemp.fetchAuTrails(auTrailRequest);
            Assertions.assertThat(lstAuTrailResponseDto).isNotNull().isNotEmpty().hasSizeGreaterThanOrEqualTo(1);

        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    @Test
    @DisplayName("test edit Employee fetching of audit trail : success")
    void testFetchEditAuTrails() throws Throwable {
        String testAuditTrailAPI = "/editEmployee";

        AuditTrailService auditTrailServiceTemp = Mockito.spy(auditTrailService);
        AuTrailRequestDto auTrailRequest = buildAuTrailRequestDtoObject(testAuditTrailAPI);

        try {
            List<String> auditTrailTransaction = List.of(testAuTransactionId);
            lenient().when(auditTrailRepository.findDistinctByTransactionId(testAuditTrailAPI)).thenReturn(auditTrailTransaction);

            List<AuditTrail> testAuditTrails = buildEditTypeAuditTrails(auditTrailServiceTemp, testAuditTrailAPI);
            lenient().when(auditTrailRepository.findByTransactionId(testAuTransactionId)).thenReturn(testAuditTrails);

            List<AuTrailResponseDto> lstAuTrailResponseDto = auditTrailServiceTemp.fetchAuTrails(auTrailRequest);
            Assertions.assertThat(lstAuTrailResponseDto).isNotNull().isNotEmpty().hasSizeGreaterThanOrEqualTo(1);

        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    @Test
    @DisplayName("test delete Employee fetching of audit trail : success")
    void testFetchDeleteAuTrails() throws Throwable {
        String testAuditTrailAPI = "/deleteEmployee";

        AuditTrailService auditTrailServiceTemp = Mockito.spy(auditTrailService);
        AuTrailRequestDto auTrailRequest = buildAuTrailRequestDtoObject(testAuditTrailAPI);

        try {
            List<String> auditTrailTransaction = List.of(testAuTransactionId);
            lenient().when(auditTrailRepository.findDistinctByTransactionId(testAuditTrailAPI)).thenReturn(auditTrailTransaction);

            List<AuditTrail> testAuditTrails = buildDeleteTypeAuditTrails(auditTrailServiceTemp, testAuditTrailAPI);
            lenient().when(auditTrailRepository.findByTransactionId(testAuTransactionId)).thenReturn(testAuditTrails);

            List<AuTrailResponseDto> lstAuTrailResponseDto = auditTrailServiceTemp.fetchAuTrails(auTrailRequest);
            Assertions.assertThat(lstAuTrailResponseDto).isNotNull().isNotEmpty().hasSizeGreaterThanOrEqualTo(1);

        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }



    private Employee buildEmployeeObjectBeforeModification() throws Throwable {

        Date dateOfJoin = new SimpleDateFormat("yyyy-MM-dd").parse("2022-01-01");
        Date effectiveDate = new SimpleDateFormat("yyyy-MM-dd").parse("2023-04-01");
        List<EmployeeCertificate> employeeCertificateList = new ArrayList<>();
        EmployeeCertificate cert = EmployeeCertificate.builder().id(1l).certificateName("SCJP").build();
        employeeCertificateList.add(cert);
        Employee employee = Employee.builder().employeeId("E232323").lastName("user").designation("manager")
                .dateOfJoin(dateOfJoin).effectiveDate(effectiveDate).firstName("Ravi").middleName("Kumar").roleId(6)
                .officeLocation("J&K").email("test.user@gmail.com").education("BE").status(EmployeeStatus.ACTIVE)
                .dbStatus(CommonStatus.ACTIVE).certificates(employeeCertificateList).uploadPicture("sample.jpeg")
                .uploadResume("sampleFile.pdf").deployable(100l).ga(0l).oh(0l).build();

        return employee;
    }

    private Employee buildEmployeeObjectAfterModification() throws Throwable {

        Date dateOfJoin = new SimpleDateFormat("yyyy-MM-dd").parse("2022-01-01");
        Date effectiveDate = new SimpleDateFormat("yyyy-MM-dd").parse("2023-04-01");
        List<EmployeeCertificate> employeeCertificateList = new ArrayList<>();
        EmployeeCertificate cert = EmployeeCertificate.builder().id(1l).certificateName("SCJP").build();
        employeeCertificateList.add(cert);
        Employee employee = Employee.builder().employeeId("E232324").lastName("user").designation("manager")
                .dateOfJoin(dateOfJoin).effectiveDate(effectiveDate).firstName("Ravi").roleId(6)
                .officeLocation("J&K").email("test.user@gmail.com").education("BE").status(EmployeeStatus.ACTIVE)
                .dbStatus(CommonStatus.ACTIVE).certificates(employeeCertificateList).uploadPicture("sample.jpeg")
                .uploadResume("sampleFile.pdf").deployable(100l).ga(0l).oh(0l).remark("Doing Unit Testing").build();

        return employee;
    }

    private AuTrailRequestDto buildAuTrailRequestDtoObject(String testAuditTrailAPI) throws Throwable {
        AuTrailRequestDto dto= AuTrailRequestDto.builder()
                .type(testAuditTrailAPI)
                .build();

        return dto;
    }

    private List<AuditTrail> buildCreateTypeAuditTrails(AuditTrailService auditTrailServiceTemp, String testAuditTrailAPI) throws Throwable {
        Date dateOfModification = new SimpleDateFormat("yyyy-MM-dd").parse("2022-01-01");
        Date dateOfJoin = new SimpleDateFormat("yyyy-MM-dd").parse("2022-01-01");
        Date effectiveDate = new SimpleDateFormat("yyyy-MM-dd").parse("2022-06-30");

        Employee empAfterModification = buildEmployeeObjectAfterModification();

        String entityBeforeModification = "{}";
        String entityAfterModification = auditTrailServiceTemp.getJsonFromEntity(empAfterModification, Employee.class);

        Employee testEmployee = Employee.builder().employeeId("E232323").lastName("user").designation("manager")
                .dateOfJoin(dateOfJoin).effectiveDate(effectiveDate).firstName("Ravi").middleName("sdfsfd").roleId(6)
                .officeLocation("J&K").email("test.user@gmail.com").education("BE").status(EmployeeStatus.ACTIVE)
                .dbStatus(CommonStatus.ACTIVE).build();

        List<AuditTrail> testAuditTrails = new ArrayList<>();
        AuditTrail firstAuditTrail = AuditTrail.builder()
                .auditTrailId(1L)
                .employee(testEmployee)
                .apiCalled(testAuditTrailAPI)
                .modifiedEntityName("Employee")
                .entityBeforeModification(entityBeforeModification)
                .entityAfterModification(entityAfterModification)
                .modificationType(EntityModificationType.EditEmployee)
                .remark("Test")
                .createdOn(dateOfModification)
                .transactionId(testAuTransactionId)
                .build();

        testAuditTrails.add(firstAuditTrail);
        return testAuditTrails;
    }

    private List<AuditTrail> buildEditTypeAuditTrails(AuditTrailService auditTrailServiceTemp, String testAuditTrailAPI) throws Throwable {
        Date dateOfModification = new SimpleDateFormat("yyyy-MM-dd").parse("2022-01-01");
        Date dateOfJoin = new SimpleDateFormat("yyyy-MM-dd").parse("2022-01-01");
        Date effectiveDate = new SimpleDateFormat("yyyy-MM-dd").parse("2022-06-30");

        Employee empBeforeModification = buildEmployeeObjectBeforeModification();
        Employee empAfterModification = buildEmployeeObjectAfterModification();

        String entityBeforeModification = auditTrailServiceTemp.getJsonFromEntity(empBeforeModification, Employee.class);
        String entityAfterModification = auditTrailServiceTemp.getJsonFromEntity(empAfterModification, Employee.class);

        Employee testEmployee = Employee.builder().employeeId("E232323").lastName("user").designation("manager")
                .dateOfJoin(dateOfJoin).effectiveDate(effectiveDate).firstName("Ravi").middleName("sdfsfd").roleId(6)
                .officeLocation("J&K").email("test.user@gmail.com").education("BE").status(EmployeeStatus.ACTIVE)
                .dbStatus(CommonStatus.ACTIVE).build();

        List<AuditTrail> testAuditTrails = new ArrayList<>();
        AuditTrail firstAuditTrail = AuditTrail.builder()
                .auditTrailId(1L)
                .employee(testEmployee)
                .apiCalled(testAuditTrailAPI)
                .modifiedEntityName("Employee")
                .entityBeforeModification(entityBeforeModification)
                .entityAfterModification(entityAfterModification)
                .modificationType(EntityModificationType.EditEmployee)
                .remark("Test")
                .createdOn(dateOfModification)
                .transactionId(testAuTransactionId)
                .build();

        testAuditTrails.add(firstAuditTrail);
        return testAuditTrails;
    }

    private List<AuditTrail> buildDeleteTypeAuditTrails(AuditTrailService auditTrailServiceTemp, String testAuditTrailAPI) throws Throwable {
        Date dateOfModification = new SimpleDateFormat("yyyy-MM-dd").parse("2022-01-01");
        Date dateOfJoin = new SimpleDateFormat("yyyy-MM-dd").parse("2022-01-01");
        Date effectiveDate = new SimpleDateFormat("yyyy-MM-dd").parse("2022-06-30");

        Employee empBeforeModification = buildEmployeeObjectBeforeModification();


        String entityBeforeModification = auditTrailServiceTemp.getJsonFromEntity(empBeforeModification, Employee.class);
        String entityAfterModification = "{}";

        Employee testEmployee = Employee.builder().employeeId("E232323").lastName("user").designation("manager")
                .dateOfJoin(dateOfJoin).effectiveDate(effectiveDate).firstName("Ravi").middleName("sdfsfd").roleId(6)
                .officeLocation("J&K").email("test.user@gmail.com").education("BE").status(EmployeeStatus.ACTIVE)
                .dbStatus(CommonStatus.ACTIVE).build();

        List<AuditTrail> testAuditTrails = new ArrayList<>();
        AuditTrail firstAuditTrail = AuditTrail.builder()
                .auditTrailId(1L)
                .employee(testEmployee)
                .apiCalled(testAuditTrailAPI)
                .modifiedEntityName("Employee")
                .entityBeforeModification(entityBeforeModification)
                .entityAfterModification(entityAfterModification)
                .modificationType(EntityModificationType.EditEmployee)
                .remark("Test")
                .createdOn(dateOfModification)
                .transactionId(testAuTransactionId)
                .build();

        testAuditTrails.add(firstAuditTrail);
        return testAuditTrails;
    }
}
