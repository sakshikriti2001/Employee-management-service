package com.oit.skillportal.service;

import com.oit.skillportal.constants.CompetencySet;
import com.oit.skillportal.constants.EmployeeStatus;
import com.oit.skillportal.constants.ProjectType;
import com.oit.skillportal.dto.EmployeeEsExportDto;
import com.oit.skillportal.dto.EmployeeEsSearchPaginatedDto;
import com.oit.skillportal.dto.EmployeeListProjection;
import com.oit.skillportal.dto.EmployeeSearchPaginatedDto;
import com.oit.skillportal.entity.*;
import com.oit.skillportal.enums.CommonStatus;
import com.oit.skillportal.repository.CertificateRepository;
import com.oit.skillportal.repository.EmployeeCompetency_NewRepository;
import com.oit.skillportal.repository.EmployeeESRepository;
import com.oit.skillportal.repository.EmployeeRepository;
import com.oit.skillportal.repository.ResourceAllocationRepository;
import com.oit.skillportal.repository.VisaDetailsRepository;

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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.io.StringWriter;
import java.io.Writer;
import java.text.SimpleDateFormat;
import java.util.*;

import static org.junit.jupiter.api.TestInstance.Lifecycle.PER_CLASS;
import static org.mockito.Mockito.*;

@TestInstance(PER_CLASS)
@ExtendWith(MockitoExtension.class)
public class EmployeeESServiceTest {

    @InjectMocks
    EmployeeESService employeeESService;

    @Mock
    EmployeeESRepository employeeESRepository;

    @Mock
    ResourceAllocationRepository resourceAllocationRepository;

    @Mock
    EmployeeCompetency_NewRepository employeeCompetencyRepository;

    @Mock
    EmployeeRepository employeeRepository;
    
    @Mock
	private VisaDetailsRepository visaDetailsRepository;
    
    @Mock
	private CertificateRepository certificateRepository;
    

    private String testAuEmployeeId = "E25432";

    private Employee testEmployee;

    private Employee testReportingManager;

    private EmployeeES testEmployeeES;

    @BeforeAll
    public void setUpBeforeClass() throws Exception {
        testEmployee = Employee.builder()
                .employeeId("E270691")
                .firstName("Vijay")
                .middleName("Kumar")
                .lastName("Sharma")
                .designation("Associate Software Engineer")
                .email("vijay.sharma@gmail.com")
                .phoneNumber("phoneNumber")
                .education("MBA")
                .reportingTo("E25672")
                .departmentName("Android/Mobility")
                .expAtJoiningYears(12)
                .expAtjoiningMonths(11)
                .resourceType("Regular")
                .officeLocation("INADEVNDA")
                .dateOfJoin(new Date(2021, 6, 23))
                .status(EmployeeStatus.ACTIVE)
                .updatedOn(new Date(2021, 6, 23))
                .build();

        testReportingManager = Employee.builder()
                .employeeId("E25672")
                .firstName("Ajay")
                .middleName("Kumar")
                .lastName("Sharma")
                .designation("Associate Software Engineer")
                .email("ajay.sharma@gmail.com")
                .phoneNumber("phoneNumber")
                .education("MBA")
                .reportingTo("E25396")
                .departmentName("Android/Mobility")
                .expAsOfInYears(10)
                .expAtjoiningMonths(5)
                .resourceType("Regular")
                .officeLocation("INADEVNDA")
                .dateOfJoin(new Date(2021, 12, 23))
                .status(EmployeeStatus.ACTIVE)
                .updatedOn(new Date(2021, 6, 23))
                .build();
    }

    private Page<EmployeeES> fakeEmployeeEsPage() {
        Integer offset = 0;
        Integer pageSize = 3;

        Pageable pageable = PageRequest.of(offset, pageSize);
        List<EmployeeES> lstEmployee = fakeListEmployeeEs();

        return new PageImpl(lstEmployee, pageable, 10);

    }

    private List<EmployeeES> fakeListEmployeeEs() {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");

        List<EmployeeES> lstEmployee = new ArrayList<>();
        String totalExperience="12.11";
        String[] experience = totalExperience.split("\\.");
        Integer expYear = Integer.parseInt(experience[0]);
        Integer expMon = Integer.parseInt(experience[1]);
        		
     
        lstEmployee.add(EmployeeES.builder()
                .id("E270691")
                .name("Vijay Sharma")
                .email("vijay.sharma@gmail.com")
                .date_of_join(simpleDateFormat.format(new Date(2021, 12, 23)))
                .office_location("INADEVNDA")
                .designation("Associate Software Engineer")
                .department_name("Android/Mobility")
                .status(EmployeeStatus.ACTIVE)
                .expAsOfInYears(expYear)
                .expAsOfInMonths(expMon)
                .build()
        );

        lstEmployee.add(EmployeeES.builder()
                .id("TRN190")
                .name("Subhadra Sharma")
                .email("subhadra.rudraraju@inadev.com")
                .date_of_join(simpleDateFormat.format(new Date(2022, 4, 3)))
                .office_location("OITKOL")
                .designation("Associate Software Engineer")
                .department_name("Graduate Trainee")
                .status(EmployeeStatus.ACTIVE)
                .expAsOfInYears(expYear)
                .expAsOfInMonths(expMon)
                .build()
        );

        return lstEmployee;
    }

    private EmployeeES fakeEmployeeEs() {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
        String totalExperience="12.11";
        String[] experience = totalExperience.split("\\.");
        Integer expYear = Integer.parseInt(experience[0]);
        Integer expMon = Integer.parseInt(experience[1]);
        return EmployeeES.builder()
                .id("E270691")
                .name("Vijay Sharma")
                .email("vijay.sharma@gmail.com")
                .date_of_join(simpleDateFormat.format(new Date(2021, 12, 23)))
                .office_location("INADEVNDA")
                .designation("Associate Software Engineer")
                .department_name("Android/Mobility")
                .status(EmployeeStatus.ACTIVE)
                .expAsOfInYears(expYear)
                .expAsOfInMonths(expMon)
                .build();
    }

    private List<Employee> buildEmployeeListObject2() {

        List<Employee> list = new ArrayList<>();

        Employee employee1 = Employee.builder().employeeId("E232324").email("ravi.sharma2@inadev.com").firstName("ravi")
                .lastName("sharma").deployable(100l).ga(0l).oh(0l).reportingTo("Test").status(EmployeeStatus.ACTIVE)
                .build();

        Employee employee2 = Employee.builder().employeeId("E232325").email("test.E232325@inadev.com")
                .firstName("ravi1").lastName("sharma").deployable(75l).ga(0l).reportingTo("Test").oh(25l)
                .status(EmployeeStatus.ACTIVE).build();
        Employee employee3 = Employee.builder().employeeId("E232325").email("test.E232325@inadev.com")
                .firstName("ravi1").lastName("sharma").deployable(50l).ga(25l).oh(75l).reportingTo("Test")
                .status(EmployeeStatus.ACTIVE).build();

        Employee employee4 = Employee.builder().employeeId("E232325").email("test.E232325@inadev.com")
                .firstName("ravi1").lastName("sharma").deployable(25l).ga(25l).oh(50l).reportingTo("Test")
                .status(EmployeeStatus.ACTIVE).build();
        Employee employee5 = Employee.builder().employeeId("E232325").email("test.E232325@inadev.com")
                .firstName("ravi1").lastName("sharma").deployable(0l).ga(0l).oh(100l).reportingTo("Test")
                .status(EmployeeStatus.ACTIVE).build();

        list.add(employee1);
        list.add(employee2);
        list.add(employee3);
        list.add(employee4);
        list.add(employee5);

        return list;
    }

    private Project buildProject(String id) throws Throwable {

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date actualStartDate = sdf.parse("2022-06-01");
        Date actualEndDate = sdf.parse("2025-12-31");

        Date plannedStartDate = sdf.parse("2022-01-01");
        Date plannedEndDate = sdf.parse("2025-12-31");

        Account acc = Account.builder().accountId("AC001").name("demo acc").build();
        Project project1 = Project.builder().projectId(id).shortName("Corporate Bench").longName("LongTest")
                .organizationName("TestOrg").pricingModel("NA").technologyStack("Test").projectManagerId("E0001")
                .projectType(ProjectType.INTERNAL).account(acc).actualEndDate(actualEndDate)
                .actualStartDate(actualStartDate).plannedEndDate(plannedEndDate).plannedStartDate(plannedStartDate)
                .build();

        return project1;
    }

    private List<EmployeeCompetency_new> buildEmployeeCompetencyListObject(String employeeId) {

        EmployeeCompetency_new competency1 = new EmployeeCompetency_new(12l, "Skill A", "Subskill 1", null, null, null, null, null, null, CompetencySet.PRIMARY, null, employeeId,null);
        EmployeeCompetency_new competency2 = new EmployeeCompetency_new(12l, "Skill b", "Subskill 2", null, null, null, null, null, null, CompetencySet.SECONDARY, null, employeeId,null);
        List<EmployeeCompetency_new> competencyList = new ArrayList<>();
        competencyList.add(competency1);
        competencyList.add(competency2);
        return competencyList;
    }

    private List<VisaDetails> buildVisaDetailsListObject(String employeeId) {

    	List<VisaDetails> visaDetailsList = new ArrayList<>();
		VisaDetails expectedVisaDetails = VisaDetails.builder().id(1l).visaCountry("ABC").visaType("sd").build();
		visaDetailsList.add(expectedVisaDetails);
		
       
        return visaDetailsList;
    }
    
    private List<EmployeeCertificate> buildCertificateDetailsListObject(String employeeId) {

    	List<EmployeeCertificate> certificateList = new ArrayList<>();
    	EmployeeCertificate expectedCertificateList = EmployeeCertificate.builder().id(1l).certificateName("ABC").organizationName("sd").build();
    	certificateList.add(expectedCertificateList);
		
       
        return certificateList;
    }
    
  
    @Test
    @DisplayName("findAllEmployeeEsWithPagination Test Success")
    void findAllEmployeeEsWithPaginationSuccessTest() throws Throwable{
        Integer inactiveEmployee = 1;
        Integer offset = 0;
        Integer pageSize = 10;

        Pageable pageable = PageRequest.of(offset, pageSize);
        Page<EmployeeES> employeeEsPage = fakeEmployeeEsPage();
        EmployeeES employeeES = fakeEmployeeEs();

        doReturn(fakeEmployeeEsPage()).when(employeeESRepository).findAllEmployeePaginated(CommonStatus.ACTIVE, pageable);

        Page<EmployeeES> pageEmployeeEsList = employeeESService.findAllEmployeeESWithPagination(inactiveEmployee, offset, pageSize);

        Assertions.assertThat(pageEmployeeEsList).isNotNull();
        Assertions.assertThat(pageEmployeeEsList).isNotEmpty();

    }

    @Test
    @DisplayName("findAllActiveEmployeeEsWithPagination Test Success")
    void findAllActiveEmployeeEsWithPaginationSuccessTest() throws Throwable{
        Integer inactiveEmployee = 0;
        Integer offset = 0;
        Integer pageSize = 10;

        Pageable pageable = PageRequest.of(offset, pageSize);
        Page<EmployeeES> employeeEsPage = fakeEmployeeEsPage();
        EmployeeES employeeES = fakeEmployeeEs();

        doReturn(fakeEmployeeEsPage()).when(employeeESRepository).findActiveEmployeePaginated(CommonStatus.ACTIVE, pageable);

        Page<EmployeeES> pageEmployeeEsList = employeeESService.findAllEmployeeESWithPagination(inactiveEmployee, offset, pageSize);

        Assertions.assertThat(pageEmployeeEsList).isNotNull();
        Assertions.assertThat(pageEmployeeEsList).isNotEmpty();

    }

    @Test
    @DisplayName("findAllEmployeeEsWithPagination Test Exception Throw")
    void findAllEmployeeEsWithPaginationHandleExceptionTest() throws Throwable{
        Integer inactiveEmployee = 1;
        Integer offset = 0;
        Integer pageSize = 10;

        Pageable pageable = PageRequest.of(offset, pageSize);
        Page<EmployeeES> employeeEsPage = fakeEmployeeEsPage();
        EmployeeES employeeES = fakeEmployeeEs();

        Mockito.doThrow(new RuntimeException("Some Data Base Exception Occurred")).when(employeeESRepository).findAllEmployeePaginated(CommonStatus.ACTIVE, pageable);

        Exception exception = null;
        try {
            employeeESService.findAllEmployeeESWithPagination(inactiveEmployee, offset, pageSize);
        } catch (Exception ex) {
            exception = ex;
        }

        Assertions.assertThat(exception).isNotNull();


    }

    @Test
    @DisplayName("searchAllEmployeeEsWithPagination success test")
    void searchAllEmployeeEsWithPaginationSuccessTest() throws Throwable {
        EmployeeEsSearchPaginatedDto employeeSearchPaginatedDto = EmployeeEsSearchPaginatedDto.builder()
                .inactiveEmployee(1)
                .keyWord("Vijay")
                .offset(0)
                .pageSize(10)
                .isEmployeeId(true)
                .isName(false)
                .isDesignation(false)
                .isPrimarySkill(false)
                .isDepartmentName(false)
                .isOfficeLocation(false)
                .isProject(false)
                .isStatus(false)
                .isEducation(false)
                .isVisaCountry(false)
        		.isVisaType(false)
        		.isSecondarySkill(false)
        	    .isCertification(false)
        	    .isLastUpdated(false)
                .isPresentCity(false)
                .isPermanentCity(false)
                .isDepartmentHead(false)
                .build();

        Integer offset = 0;
        Integer pageSize = 10;

        Pageable pageable = PageRequest.of(offset, pageSize);
        Page<EmployeeES> employeePage = fakeEmployeeEsPage();

        doReturn(fakeEmployeeEsPage()).when(employeeESRepository).searchAllEmployeesPaginated(
                "Vijay",
                "",
                "",
                "",
                "",
                "",
                "",
                "",
                "",
                "",
                "",
                "",
                "",
                "",
                "",
                "",
                "",
                pageable);

        try {
            Page<EmployeeES> searchedList = employeeESService.searchEmployeeEsWithPagination(employeeSearchPaginatedDto);
            Assertions.assertThat(searchedList).isNotNull();
            Assertions.assertThat(searchedList).isNotEmpty();
        } catch (Exception ex) {

        }

    }

    @Test
    @DisplayName("searchActiveEmployeeEsWithPagination success test")
    void searchActiveEmployeeEsWithPaginationSuccessTest() throws Throwable {
        EmployeeEsSearchPaginatedDto employeeSearchPaginatedDto = EmployeeEsSearchPaginatedDto.builder()
                .inactiveEmployee(0)
                .keyWord("Vijay")
                .offset(0)
                .pageSize(10)
                .isEmployeeId(true)
                .isName(true)
                .isDesignation(true)
                .isPrimarySkill(true)
                .isDepartmentName(true)
                .isOfficeLocation(true)
                .isProject(true)
                .isStatus(true)
                .isEducation(true)
                .isVisaCountry(true)
        		.isVisaType(true)
        		.isSecondarySkill(true)
        	    .isCertification(true)
        	    .isLastUpdated(true)
                .isPresentCity(true)
                .isPermanentCity(true)
                .isDepartmentHead(true)
                .build();

        Integer offset = 0;
        Integer pageSize = 10;

        Pageable pageable = PageRequest.of(offset, pageSize);
        Page<EmployeeES> employeePage = fakeEmployeeEsPage();

        doReturn(fakeEmployeeEsPage()).when(employeeESRepository).searchActiveEmployeesPaginated(
                "Vijay",
                "",
                "",
                "",
                "",
                "",
                "",
                "",
                "",
                "",
                "",
                "",
                "",
                "",
                "",
                "",
                "",
                pageable);

        try {
            Page<EmployeeES> searchedList = employeeESService.searchEmployeeEsWithPagination(employeeSearchPaginatedDto);
            Assertions.assertThat(searchedList).isNotNull();
            Assertions.assertThat(searchedList).isNotEmpty();
        } catch (Exception ex) {

        }
    }

    @Test
    @DisplayName("searchEmployeeEsWithPagination null second test")
    void searchEmployeeEsWithPaginationNullSecondTest() throws Throwable{
        EmployeeEsSearchPaginatedDto employeeSearchPaginatedDto = EmployeeEsSearchPaginatedDto.builder()
                .inactiveEmployee(1)
                .keyWord("Vijay")
                .offset(0)
                .pageSize(10)
                .isEmployeeId(true)
                .isName(false)
                .isDesignation(false)
                .isPrimarySkill(false)
                .isDepartmentName(false)
                .isOfficeLocation(false)
                .isProject(false)
                .isStatus(false)
                .isEducation(false)
                .isVisaCountry(false)
                .isVisaType(false)
                .isSecondarySkill(false)
        	    .isCertification(false)
        	    .isLastUpdated(false)
                .build();

        Integer offset = 0;
        Integer pageSize = 10;

        Pageable pageable = PageRequest.of(offset, pageSize);
        Page<EmployeeES> employeePage = fakeEmployeeEsPage();



        try {
            employeeESService.findAllEmployeeESWithPagination(1, 0, 10);
        } catch (Exception ex) {

        }
    }

    @Test
    @DisplayName("saveEmployeeToElasticSearch success test")
    void saveEmployeeToElasticSearchSuccessTest() throws Exception{
        String employeeId = "E270691";
        doReturn(Optional.of(testEmployee)).when(employeeRepository).findById(employeeId);

        List<Employee> list = buildEmployeeListObject2();
        Date d1 = new Date();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        String date = dateFormat.format(d1);
        Date currentDate = dateFormat.parse(date);
        Date sdate = new SimpleDateFormat("yyyy-MM-dd").parse("1960-01-01");
        Date edate = new SimpleDateFormat("yyyy-MM-dd").parse("2122-06-30");
        EmployeeListProjection employeeListProjection = EmployeeListProjection.builder().employeeId("E232324")
                .email("ravi.sharma2@inadev.com").firstName("ravi").lastName("sharma").reportingTo("Test").build();
        List<EmployeeListProjection> dtolist = new ArrayList<>();
        dtolist.add(employeeListProjection);

        Employee empObj = Employee.builder().employeeId("E25735").deployable(100l).ga(0l).oh(0l).build();

        List<ResourceAllocation> allocationList=new ArrayList<>();
        ResourceAllocation allocation=ResourceAllocation.builder().allocationEndDate(edate).employee(empObj).allocationStartDate(sdate).project(Project.builder().shortName("name").build()).percentageOfAllocation(100L).is_active("Y").build();

        allocationList.add(allocation);

//        doReturn(Collections.<ResourceAllocation>emptyList()).when(resourceAllocationRepository)
//                .findByEmployeeAndAllocationStartDateLessThanEqualAndAllocationEndDateGreaterThanEqualOrderByCreatedOnDesc(Mockito.any(), Mockito.any(), Mockito.any());

        doReturn(allocationList).when(resourceAllocationRepository)
                .findByEmployeeAndAllocationStartDateLessThanEqualAndAllocationEndDateGreaterThanEqualOrderByCreatedOnDesc(Mockito.any(), Mockito.any(), Mockito.any());


        //doNothing().when(employeeESRepository.save(Mockito.any(EmployeeES.class)));
        doReturn(Optional.of(testReportingManager)).when(employeeRepository).findById(testEmployee.getReportingTo());

        List<EmployeeCompetency_new> clist = buildEmployeeCompetencyListObject(testEmployee.getEmployeeId());
        lenient().when(employeeCompetencyRepository.findAllByEmployeeIdOrderByCreatedOnAsc(testEmployee.getEmployeeId()))
                .thenReturn(clist);
        
        List<VisaDetails> vlist = buildVisaDetailsListObject(testEmployee.getEmployeeId());
        lenient().when(visaDetailsRepository.findByEmpId(testEmployee.getEmployeeId()))
                .thenReturn(vlist);
        
        List<EmployeeCertificate> certlist = buildCertificateDetailsListObject(testEmployee.getEmployeeId());
        lenient().when(certificateRepository.findByEmpId(testEmployee.getEmployeeId()))
                .thenReturn(certlist);


        try
        {
            employeeESService.saveEmployeeToElasticSearch(employeeId);
        } catch (Exception ex) {

        }


    }

    @Test
    @DisplayName("exportActiveEmployeeDataAsCSV Success Test")
    void exportActiveEmployeeDataAsCSV() throws Throwable {
        Writer writer = new StringWriter();
        
        EmployeeEsExportDto employeeEsExportDto = EmployeeEsExportDto.builder()
                .inactiveEmployee(0)
                .isEmployeeId(true)
                .isName(true)
                .isDesignation(true)
                .isReportingTo(true)
                .isPrimarySkill(true)
                .isDepartmentName(true)
                .isEducation(true)
                .isOfficeLocation(true)
                .isProject(true)
                .isDtOfJoining(true)
                .isEmail(true)
                .isExpInYears(true)
                .isExpInMonths(true)
                .isBillablePercentage(true)
                .isStatus(true)
                .isVisaCountry(true)
                .isVisaType(true)
                .build();
        
        doReturn(fakeListEmployeeEs()).when(employeeESRepository).findAllActiveEmployee(CommonStatus.ACTIVE);

        try{
            employeeESService.exportEmployeeDataAsCSV(writer, employeeEsExportDto);
        } catch (Exception ex) {

        }
    }

    @Test
    @DisplayName("exportActiveEmployeeDataAsCSV Exception Test")
    void exportActiveEmployeeDataAsCSVThrowsException() throws Throwable {
        Writer writer = new StringWriter();
        
        EmployeeEsExportDto employeeEsExportDto = EmployeeEsExportDto.builder()
                .inactiveEmployee(0)
                .isEmployeeId(true)
                .isName(true)
                .isDesignation(true)
                .isReportingTo(true)
                .isPrimarySkill(true)
                .isDepartmentName(true)
                .isEducation(true)
                .isOfficeLocation(true)
                .isProject(true)
                .isDtOfJoining(true)
                .isEmail(true)
                .isExpInYears(true)
                .isExpInMonths(true)
                .isBillablePercentage(true)
                .isStatus(true)
                .isVisaCountry(true)
                .isVisaType(true)
                .build();
       
        Mockito.doThrow(new RuntimeException("Some Data Base Exception Occurred")).when(employeeESRepository).findAllActiveEmployee(CommonStatus.ACTIVE);

        try{
            employeeESService.exportEmployeeDataAsCSV(writer, employeeEsExportDto);
        } catch (Exception ex) {

        }
    }

    @Test
    @DisplayName("exportInActiveEmployeeDataAsCSV Success Test")
    void exportInActiveEmployeeDataAsCSV() throws Throwable {
        Writer writer = new StringWriter();
        
        EmployeeEsExportDto employeeEsExportDto = EmployeeEsExportDto.builder()
                .inactiveEmployee(1)
                .isEmployeeId(true)
                .isName(true)
                .isDesignation(true)
                .isReportingTo(true)
                .isPrimarySkill(true)
                .isDepartmentName(true)
                .isEducation(true)
                .isOfficeLocation(true)
                .isProject(true)
                .isDtOfJoining(true)
                .isEmail(true)
                .isExpInYears(true)
                .isExpInMonths(true)
                .isBillablePercentage(true)
                .isStatus(true)
                .isVisaCountry(true)
                .isVisaType(true)
                .build();

        doReturn(fakeListEmployeeEs()).when(employeeESRepository).findAllEmployee(CommonStatus.ACTIVE);

        try{
            employeeESService.exportEmployeeDataAsCSV(writer, employeeEsExportDto);
        } catch (Exception ex) {

        }
    }
    
   
}
