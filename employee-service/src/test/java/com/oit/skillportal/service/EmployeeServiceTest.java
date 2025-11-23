package com.oit.skillportal.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.TestInstance.Lifecycle.PER_CLASS;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.assertj.core.api.Assertions;
import org.junit.Assert;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.oit.skillportal.constants.AllocationStatus;
import com.oit.skillportal.constants.AllocationType;
import com.oit.skillportal.constants.CompetencySet;
import com.oit.skillportal.constants.CompetencyType;
import com.oit.skillportal.constants.EmployeeStatus;
import com.oit.skillportal.constants.EntityModificationType;
import com.oit.skillportal.constants.ProjectType;
import com.oit.skillportal.constants.RemarkType;
import com.oit.skillportal.constants.SubAllocationType;
import com.oit.skillportal.dto.AttributeDto;
import com.oit.skillportal.dto.CertificateDto;
import com.oit.skillportal.dto.ChartDataDto;
import com.oit.skillportal.dto.EmployeeAllocationDataDto;
import com.oit.skillportal.dto.EmployeeCompetencyDto;
import com.oit.skillportal.dto.EmployeeCompetency_NewDto;
import com.oit.skillportal.dto.EmployeeDataDto;
import com.oit.skillportal.dto.EmployeeDto;
import com.oit.skillportal.dto.EmployeeListProjection;
import com.oit.skillportal.dto.EmployeeSearchPaginatedDto;
import com.oit.skillportal.dto.EmployeesRoleDto;
import com.oit.skillportal.dto.PresentAllocationDto;
import com.oit.skillportal.dto.ProjectHistoryDto;
import com.oit.skillportal.dto.RemarkDto;
import com.oit.skillportal.dto.RoleDto;
import com.oit.skillportal.dto.VisaDetailsDto;
import com.oit.skillportal.entity.Account;
import com.oit.skillportal.entity.AllocationHistory;
import com.oit.skillportal.entity.AuditTrail;
import com.oit.skillportal.entity.Competency;
import com.oit.skillportal.entity.CompetencyAttribute;
import com.oit.skillportal.entity.Competency_new;
import com.oit.skillportal.entity.Department;
import com.oit.skillportal.entity.Designation;
import com.oit.skillportal.entity.Education;
import com.oit.skillportal.entity.Employee;
import com.oit.skillportal.entity.EmployeeCertificate;
import com.oit.skillportal.entity.EmployeeCompetency;
import com.oit.skillportal.entity.EmployeeCompetencyAttribute;
import com.oit.skillportal.entity.EmployeeCompetency_new;
import com.oit.skillportal.entity.EmployeeType;
import com.oit.skillportal.entity.Location;
import com.oit.skillportal.entity.Project;
import com.oit.skillportal.entity.Remark;
import com.oit.skillportal.entity.ResourceAllocation;
import com.oit.skillportal.entity.Role;
import com.oit.skillportal.entity.VisaDetails;
import com.oit.skillportal.enums.CommonStatus;
import com.oit.skillportal.repository.AllocationHistoryRepository;
import com.oit.skillportal.repository.AuditTrailRepository;
import com.oit.skillportal.repository.AuthUserRepository;
import com.oit.skillportal.repository.CertificateRepository;
import com.oit.skillportal.repository.CompetencyAttributeRepository;
import com.oit.skillportal.repository.CompetencyRepository;
import com.oit.skillportal.repository.Competency_newRepository;
import com.oit.skillportal.repository.DepartmentRepository;
import com.oit.skillportal.repository.DesignationRepository;
import com.oit.skillportal.repository.EducationRepository;
import com.oit.skillportal.repository.EmployeeCompetencyAttributeRepository;
import com.oit.skillportal.repository.EmployeeCompetencyRepository;
import com.oit.skillportal.repository.EmployeeCompetency_NewRepository;
import com.oit.skillportal.repository.EmployeeRepository;
import com.oit.skillportal.repository.EmployeeTypeRepository;
import com.oit.skillportal.repository.LocationRepository;
import com.oit.skillportal.repository.ProjectRepository;
import com.oit.skillportal.repository.RemarkRepository;
import com.oit.skillportal.repository.ResourceAllocationRepository;
import com.oit.skillportal.repository.RoleRepository;
import com.oit.skillportal.repository.UserRoleRepository;
import com.oit.skillportal.repository.VisaDetailsRepository;
import com.oit.skillportal.utility.CommonUtils;

@TestInstance(PER_CLASS)
@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

	@InjectMocks
	EmployeeService employeeService;

	@Mock
	EmployeeRepository employeeRepository;

	@Mock
	UserRoleRepository userRoleRepository;

	@Mock
	CompetencyRepository competencyRepository;
	
	@Mock
	Competency_newRepository competency_newRepository;

	@Mock
	CertificateRepository certificateRepository;

	@Mock
	UserService userService;

	@Mock
	private DepartmentRepository departmentRepository;

	@Mock
	private DesignationRepository designationRepository;

	@Mock
	private LocationRepository locationRepository;

	@Mock
	RemarkRepository remarkRepository;

	@Mock
	private EducationRepository educationRepository;

	@Mock
	private RoleRepository roleRepository;

	@Mock
	EmployeeCompetencyRepository employeeCompetencyRepository;
	
	@Mock
	EmployeeCompetency_NewRepository employeeCompetency_NewRepository;

	@Mock
	EmployeeCompetencyAttributeRepository employeeCompetencyAttributeRepository;

	@Mock
	CompetencyAttributeRepository competencyAttributeRepository;
	@Mock
	private ModelMapper modelMapper;

	@Mock
	private AllocationHistoryRepository allocationHistoryRepository;

	@Mock
	private UploadService uploadService;

	@Mock
	private ResourceAllocationRepository resourceAllocationRepository;

	@Mock
	private ProjectRepository projectRepository;
	
	@Mock
	private EmployeeTypeRepository employeeTypeRepository;


	@Mock
	private AuditTrailService auditTrailService;

	@Mock
	AuditTrailRepository auditTrailRepository;

	@Mock
	private AuthUserRepository authUserRepository;
	
	@Mock
	private VisaDetailsRepository visaDetailsRepository;
	

	private String testAuEmployeeId = "E25432";
	private Employee testAuEmployee;

	private String auditTrailUUID;

	private String testAPIName;

	private AuditTrail testAuditTrail;

	private String testModifiedEntityName;

	private String testRemark;

	@BeforeAll
	public void setUpBeforeClass() throws Exception {
		testAuEmployee = Employee.builder().employeeId(testAuEmployeeId).firstName("AuFirstName")
				.lastName("AuLastName").ga(Long.valueOf(50)).oh(Long.valueOf(50)).build();
		testAPIName = "\testAPI";
		auditTrailUUID = UUID.randomUUID().toString();
		testModifiedEntityName = "TestEntity";
		testRemark = "Test Remark";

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
	@DisplayName("save new Empolyee :success")
	void saveEmpolyeeTest() throws Throwable

	{

		EmployeeService employeeServiceTemp = Mockito.spy(employeeService);

		EmployeeCompetency savedEmployeeCompetency = EmployeeCompetency.builder().id(1l).name("backend").build();
		EmployeeCompetency_new savedEmployeeCompetencyNew = EmployeeCompetency_new.builder().id(1l).competencyId(1l)
				.employeeId("E232324").name("JAVA").build();
		EmployeeDto employeeDto = buildEmployeeDtoObject();
		Boolean resumeUploaded = true;
	    employeeDto.setResumeUploaded(resumeUploaded);

		Employee expectedEmployee = buildEmployeeObject();
		Role role = Role.builder().id(6l).name("Employee").build();

		Project project = buildProject("PROO1");

		List<EmployeeCompetencyDto> skillsDtoList = buildEmployeeCompetencyDtoListObject();
		employeeDto.setCompetencies(skillsDtoList);
		
		List<EmployeeCompetency_NewDto> skillsDtoList1 = buildEmployeeCompetency_NewDtoListObject();
		employeeDto.setCompetenciesNew(skillsDtoList1);
		

		List<EmployeeCertificate> employeeCertificateList = expectedEmployee.getCertificates();

		Mockito.doReturn(employeeCertificateList).when(employeeServiceTemp).mapList(Mockito.any(), Mockito.any());

		when(modelMapper.map(Mockito.any(Employee.class), Mockito.any())).thenReturn(employeeDto);
		when(modelMapper.map(Mockito.any(EmployeeDto.class), Mockito.any())).thenReturn(expectedEmployee);

		// when(roleRepository.getById(employeeDto.getRoleId())).thenReturn(role);
		lenient().when(projectRepository.findFirstByShortName("Corporate Bench")).thenReturn(project);

		lenient().when(employeeCompetencyRepository.save(Mockito.any(EmployeeCompetency.class)))
				.thenReturn(savedEmployeeCompetency);
		lenient().when(employeeCompetency_NewRepository.save(Mockito.any(EmployeeCompetency_new.class)))
		.thenReturn(savedEmployeeCompetencyNew);
		when(employeeRepository.save(Mockito.any(Employee.class))).thenReturn(expectedEmployee);

		EmployeeDto actualEmployee = employeeServiceTemp.saveEmpolyee(employeeDto);

		Assertions.assertThat(actualEmployee).isNotNull();
		Assertions.assertThat(actualEmployee.getFirstName()).isEqualTo(expectedEmployee.getFirstName());
	}
	@Test
	@DisplayName("Test SetUpdateDate in Save")
	void testSetUpdateDate() {
	    // Arrange
	    Employee employee = new Employee();
		employee.setUpdateDate(LocalDateTime.now());
	    
	    // Act
	    employee.setUpdateDate(null);
	    
	    // Assert
	    assertNull(employee.getUpdateDate());
	}
	@Test
	@DisplayName("save new Empolyee Skills")
	void saveEmpolyeeSkillsTest() throws Throwable

	{

		EmployeeService employeeServiceTemp = Mockito.spy(employeeService);

		EmployeeCompetency savedEmployeeCompetency = EmployeeCompetency.builder().id(1l).competencyId(1l)
				.employeeId("E232324").name("JAVA").build();
		;
		EmployeeCompetency_new savedEmployeeCompetencyNew = EmployeeCompetency_new.builder().id(1l).competencyId(1l)
				.employeeId("E232324").name("JAVA").build();
		;
		EmployeeDto employeeDto = buildEmployeeDtoObject();
	    Boolean resumeUploaded = true;
	    employeeDto.setResumeUploaded(resumeUploaded);
	    Employee expectedEmployee = buildEmployeeObject();
		Role role = Role.builder().id(6l).name("Employee").build();

		Project project = buildProject("PROO1");

		List<EmployeeCompetencyDto> skillsDtoList = buildEmployeeCompetencyDtoListObject();
		employeeDto.setCompetencies(skillsDtoList);
		List<EmployeeCompetency_NewDto> skillsDtoList1 = buildEmployeeCompetency_NewDtoListObject();
		employeeDto.setCompetenciesNew(skillsDtoList1);
		List<EmployeeCertificate> employeeCertificateList = expectedEmployee.getCertificates();

		Mockito.doReturn(employeeCertificateList).when(employeeServiceTemp).mapList(Mockito.any(), Mockito.any());

		when(modelMapper.map(Mockito.any(Employee.class), Mockito.any())).thenReturn(employeeDto);
		when(modelMapper.map(Mockito.any(EmployeeDto.class), Mockito.any())).thenReturn(expectedEmployee);
		// lenient().when(roleRepository.getById(employeeDto.getRoleId())).thenReturn(role);
		lenient().when(projectRepository.findFirstByShortName("Corporate Bench")).thenReturn(project);
		lenient().when(employeeCompetencyRepository.save(Mockito.any(EmployeeCompetency.class)))
				.thenReturn(savedEmployeeCompetency);
		lenient().when(employeeCompetency_NewRepository.save(Mockito.any(EmployeeCompetency_new.class)))
		.thenReturn(savedEmployeeCompetencyNew);

		when(employeeRepository.save(Mockito.any(Employee.class))).thenReturn(expectedEmployee);

		EmployeeDto actualEmployee = employeeServiceTemp.saveEmpolyee(employeeDto);

		Assertions.assertThat(actualEmployee).isNotNull();
		Assertions.assertThat(actualEmployee.getFirstName()).isEqualTo(expectedEmployee.getFirstName());
	}
	@Test
	@DisplayName("save new Empolyee Skills1")
	void saveEmpolyeeSkillsTest1() throws Throwable

	{

		EmployeeService employeeServiceTemp = Mockito.spy(employeeService);

		EmployeeCompetency_new savedEmployeeCompetencyNew = EmployeeCompetency_new.builder().id(1l).competencyId(1l)
				.employeeId("E232324").name("JAVA").build();
		;
		EmployeeDto employeeDto = buildEmployeeDtoObject();
	    Boolean resumeUploaded = true;
	    employeeDto.setResumeUploaded(resumeUploaded);
	    Employee expectedEmployee = buildEmployeeObject();
		Role role = Role.builder().id(6l).name("Employee").build();

		Project project = buildProject("PROO1");

		List<EmployeeCompetency_NewDto> skillsDtoList1 = buildEmployeeCompetency_NewDtoListObject();
		employeeDto.setCompetenciesNew(skillsDtoList1);
		List<EmployeeCertificate> employeeCertificateList = expectedEmployee.getCertificates();

		Mockito.doReturn(employeeCertificateList).when(employeeServiceTemp).mapList(Mockito.any(), Mockito.any());

		when(modelMapper.map(Mockito.any(Employee.class), Mockito.any())).thenReturn(employeeDto);
		when(modelMapper.map(Mockito.any(EmployeeDto.class), Mockito.any())).thenReturn(expectedEmployee);
		// lenient().when(roleRepository.getById(employeeDto.getRoleId())).thenReturn(role);
		lenient().when(projectRepository.findFirstByShortName("Corporate Bench")).thenReturn(project);

		lenient().when(employeeCompetency_NewRepository.save(Mockito.any(EmployeeCompetency_new.class)))
		.thenReturn(savedEmployeeCompetencyNew);

		when(employeeRepository.save(Mockito.any(Employee.class))).thenReturn(expectedEmployee);

		EmployeeDto actualEmployee = employeeServiceTemp.saveEmpolyee(employeeDto);

		Assertions.assertThat(actualEmployee).isNotNull();
		Assertions.assertThat(actualEmployee.getFirstName()).isEqualTo(expectedEmployee.getFirstName());
	}

	@Test
	@DisplayName("edit bench Allocation ")
	void editBenchAllocationTest() throws Throwable {

		String shortName = "Corporate Bench";
		Date startDate = new SimpleDateFormat("yyyy-MM-dd").parse("2022-01-01");
		Date endDate = new SimpleDateFormat("yyyy-MM-dd").parse("2023-04-01");

		Project project = Project.builder().shortName(shortName).actualStartDate(startDate).build();
		Employee expectedEmployee = buildEmployeeObject();

		ResourceAllocation allocation = ResourceAllocation.builder().id(1l).percentageOfAllocation(100l)
				.allocationType(AllocationType.NONBILLABLE).subAllocationType(SubAllocationType.CENTRALBENCH)
				.allocationEndDate(endDate).employee(expectedEmployee).build();

		lenient().when(projectRepository.findFirstByShortName(shortName)).thenReturn(project);
		lenient().when(resourceAllocationRepository.findFirstByEmployeeAndSubAllocationTypeOrderByCreatedOnDesc(
				expectedEmployee, SubAllocationType.CENTRALBENCH)).thenReturn(allocation);

		employeeService.editBenchAllocation(expectedEmployee);

		Assertions.assertThat(expectedEmployee).isNotNull();
	}

	@Test
	@DisplayName("edit bench Allocation:Date of join after actual date ")
	void editBenchAllocationdateofjoinTest() throws Throwable {

		String shortName = "Corporate Bench";
		Date startDate = new SimpleDateFormat("yyyy-MM-dd").parse("2020-01-01");
		Date endDate = new SimpleDateFormat("yyyy-MM-dd").parse("2023-04-01");

		Project project = Project.builder().shortName(shortName).actualStartDate(startDate).build();

		Employee expectedEmployee = buildEmployeeObject();

		ResourceAllocation allocation = ResourceAllocation.builder().id(1l).percentageOfAllocation(100l)
				.allocationType(AllocationType.NONBILLABLE).subAllocationType(SubAllocationType.CENTRALBENCH)
				.allocationEndDate(endDate).employee(expectedEmployee).build();

		lenient().when(projectRepository.findFirstByShortName(shortName)).thenReturn(project);
		lenient().when(resourceAllocationRepository.findFirstByEmployeeAndSubAllocationTypeOrderByCreatedOnDesc(
				expectedEmployee, SubAllocationType.CENTRALBENCH)).thenReturn(allocation);

		employeeService.editBenchAllocation(expectedEmployee);

		Assertions.assertThat(expectedEmployee).isNotNull();
	}

	@Test
	@DisplayName("edit bench Allocation:Deployable : 0 ")
	void editBenchAllocationDeployableZeroTest() throws Throwable {

		String shortName = "Corporate Bench";
		Date startDate = new SimpleDateFormat("yyyy-MM-dd").parse("2020-01-01");
		Date endDate = new SimpleDateFormat("yyyy-MM-dd").parse("2023-04-01");

		Project project = Project.builder().shortName(shortName).actualStartDate(startDate).build();

		Date dateOfJoin = new SimpleDateFormat("yyyy-MM-dd").parse("2022-01-01");
		Date effectiveDate = new SimpleDateFormat("yyyy-MM-dd").parse("2023-04-01");
		List<EmployeeCertificate> employeeCertificateList = new ArrayList<>();
		EmployeeCertificate cert = EmployeeCertificate.builder().id(1l).certificateName("SCJP").build();
		employeeCertificateList.add(cert);
		List<VisaDetails> visaDetailsList = new ArrayList<>();
		VisaDetails visa = VisaDetails.builder().id(1l).visaCountry("ABC").visaType("sd").expiryDate(dateOfJoin).build();
		visaDetailsList.add(visa);
		
		Employee expectedEmployee = Employee.builder().employeeId("E232323").lastName("user").designation("manager")
				.dateOfJoin(dateOfJoin).effectiveDate(effectiveDate).firstName("Ravi").middleName("sdfsfd").roleId(6)
				.officeLocation("J&K").email("test.user@gmail.com").education("BE").status(EmployeeStatus.ACTIVE)
				.dbStatus(CommonStatus.ACTIVE).certificates(employeeCertificateList).visaDetails(visaDetailsList).uploadPicture("sample.jpeg")
				.uploadResume("sampleFile.pdf").deployable(00l).ga(50l).oh(50l).build();

		ResourceAllocation allocation = ResourceAllocation.builder().id(1l).percentageOfAllocation(100l)
				.allocationType(AllocationType.NONBILLABLE).subAllocationType(SubAllocationType.CENTRALBENCH)
				.allocationEndDate(endDate).employee(expectedEmployee).build();

		lenient().when(projectRepository.findFirstByShortName(shortName)).thenReturn(project);
		lenient().when(resourceAllocationRepository.findFirstByEmployeeAndSubAllocationTypeOrderByCreatedOnDesc(
				expectedEmployee, SubAllocationType.CENTRALBENCH)).thenReturn(allocation);

		employeeService.editBenchAllocation(expectedEmployee);

		Assertions.assertThat(expectedEmployee).isNotNull();
	}

	@Test
	@DisplayName("edit bench Allocation:EffectiveDateAfterEmployeeStartdate ")
	void editBenchAllocationEffectiveDateafterTest() throws Throwable {

		String shortName = "Corporate Bench";
		Date startDate = new SimpleDateFormat("yyyy-MM-dd").parse("2020-01-01");
		Date endDate = new SimpleDateFormat("yyyy-MM-dd").parse("2023-04-01");

		Project project = Project.builder().shortName(shortName).actualStartDate(startDate).build();

		Date dateOfJoin = new SimpleDateFormat("yyyy-MM-dd").parse("2022-01-01");
		Date effectiveDate = new SimpleDateFormat("yyyy-MM-dd").parse("2023-04-01");
		List<EmployeeCertificate> employeeCertificateList = new ArrayList<>();
		EmployeeCertificate cert = EmployeeCertificate.builder().id(1l).certificateName("SCJP").build();
		employeeCertificateList.add(cert);
		List<VisaDetails> visaDetailsList = new ArrayList<>();
		VisaDetails visa = VisaDetails.builder().id(1l).visaCountry("ABC").visaType("sd").expiryDate(dateOfJoin).build();
		visaDetailsList.add(visa);
		Employee expectedEmployee = Employee.builder().employeeId("E232323").lastName("user").designation("manager")
				.dateOfJoin(dateOfJoin).effectiveDate(effectiveDate).firstName("Ravi").middleName("sdfsfd").roleId(6)
				.officeLocation("J&K").email("test.user@gmail.com").education("BE").status(EmployeeStatus.ACTIVE)
				.dbStatus(CommonStatus.ACTIVE).certificates(employeeCertificateList).visaDetails(visaDetailsList).uploadPicture("sample.jpeg")
				.uploadResume("sampleFile.pdf").deployable(00l).ga(50l).oh(50l).build();

		ResourceAllocation allocation = ResourceAllocation.builder().id(1l).percentageOfAllocation(100l)
				.allocationType(AllocationType.NONBILLABLE).subAllocationType(SubAllocationType.CENTRALBENCH)
				.allocationEndDate(endDate).allocationStartDate(startDate).employee(expectedEmployee).build();

		lenient().when(projectRepository.findFirstByShortName(shortName)).thenReturn(project);
		lenient().when(resourceAllocationRepository.findFirstByEmployeeAndSubAllocationTypeOrderByCreatedOnDesc(
				expectedEmployee, SubAllocationType.CENTRALBENCH)).thenReturn(allocation);

		employeeService.editBenchAllocation(expectedEmployee);

		Assertions.assertThat(expectedEmployee).isNotNull();
	}

	@Test
	@DisplayName("save bench Allocation")
	void savBenchAllocationTest() throws Throwable {

		String shortName = "Corporate Bench";
		Date startDate = new SimpleDateFormat("yyyy-MM-dd").parse("2020-01-01");
		Date endDate = new SimpleDateFormat("yyyy-MM-dd").parse("2023-04-01");

		Project project = Project.builder().shortName(shortName).actualStartDate(startDate).build();

		Date dateOfJoin = new SimpleDateFormat("yyyy-MM-dd").parse("2022-01-01");
		Date effectiveDate = new SimpleDateFormat("yyyy-MM-dd").parse("2023-04-01");
		List<EmployeeCertificate> employeeCertificateList = new ArrayList<>();
		EmployeeCertificate cert = EmployeeCertificate.builder().id(1l).certificateName("SCJP").build();
		employeeCertificateList.add(cert);
		List<VisaDetails> visaDetailsList = new ArrayList<>();
		VisaDetails visa = VisaDetails.builder().id(1l).visaCountry("ABC").visaType("sd").expiryDate(dateOfJoin).build();
		visaDetailsList.add(visa);
		Employee expectedEmployee = Employee.builder().employeeId("E232323").lastName("user").designation("manager")
				.dateOfJoin(dateOfJoin).effectiveDate(effectiveDate).firstName("Ravi").middleName("sdfsfd").roleId(6)
				.officeLocation("J&K").email("test.user@gmail.com").education("BE").status(EmployeeStatus.ACTIVE)
				.dbStatus(CommonStatus.ACTIVE).certificates(employeeCertificateList).visaDetails(visaDetailsList).uploadPicture("sample.jpeg")
				.uploadResume("sampleFile.pdf").deployable(00l).ga(50l).oh(50l).build();

		ResourceAllocation allocation = ResourceAllocation.builder().id(1l).percentageOfAllocation(100l)
				.allocationType(AllocationType.NONBILLABLE).subAllocationType(SubAllocationType.CENTRALBENCH)
				.allocationEndDate(endDate).allocationStartDate(startDate).employee(expectedEmployee).build();

		lenient().when(projectRepository.findFirstByShortName(shortName)).thenReturn(project);
		lenient().when(resourceAllocationRepository.findFirstByEmployeeAndSubAllocationTypeOrderByCreatedOnDesc(
				expectedEmployee, SubAllocationType.CENTRALBENCH)).thenReturn(allocation);

		//lenient().doNothing().when(auditTrailService).createAuditTrailForEntity(null, Mockito.any(ResourceAllocation.class), ResourceAllocation.class, testAuEmployeeId, testRemark, testAPIName, EntityModificationType.CreateResourceAllocation, auditTrailUUID);

		employeeService.saveBenchAllocation(expectedEmployee, testAuEmployeeId, testRemark, testAPIName, auditTrailUUID);

		Assertions.assertThat(expectedEmployee).isNotNull();
	}

	@Test
	@DisplayName("delete previous Attributes")
	void deletePreviousAttributesTest() throws Throwable {

		EmployeeCompetency employeeCompetency = EmployeeCompetency.builder().competencyId(1l).name("Test").build();

		List<EmployeeCompetencyAttribute> list = new ArrayList<>();
		EmployeeCompetencyAttribute employeeCompetencyAttribute = EmployeeCompetencyAttribute.builder()
				.competencyAttributeId(1l).employeeCompetency(1l).name("Test").build();
		list.add(employeeCompetencyAttribute);

		lenient().when(employeeCompetencyAttributeRepository.existsByEmployeeCompetency(1l)).thenReturn(true);
		lenient().when(employeeCompetencyAttributeRepository.findAllByEmployeeCompetency(employeeCompetency.getId()))
				.thenReturn(list);
		employeeService.deletePreviousAttributes(employeeCompetency, testAuEmployeeId, testRemark, testAPIName, testAuEmployeeId);

	}

	@Test
	@DisplayName("delete previous Attributes:Error")
	void deletePreviousAttributesErrorTest() throws Throwable {

		EmployeeCompetency employeeCompetency = EmployeeCompetency.builder().competencyId(1l).name("Test").build();

		List<EmployeeCompetencyAttribute> list = new ArrayList<>();
		EmployeeCompetencyAttribute employeeCompetencyAttribute = EmployeeCompetencyAttribute.builder()
				.competencyAttributeId(1l).employeeCompetency(1l).name("Test").build();
		list.add(employeeCompetencyAttribute);

		when(employeeCompetencyAttributeRepository.existsByEmployeeCompetency(employeeCompetency.getId()))
				.thenReturn(true);
		when(employeeCompetencyAttributeRepository.findAllByEmployeeCompetency(employeeCompetency.getId()))
				.thenReturn(list);
		employeeService.deletePreviousAttributes(employeeCompetency, testAuEmployeeId, testRemark, testAPIName, testAuEmployeeId);

	}

	@Test
	@DisplayName("save bench Allocation:Error")
	void savBenchAllocationErrorTest() throws Throwable {

		String shortName = "Corporate Bench";
		Date startDate = new SimpleDateFormat("yyyy-MM-dd").parse("2020-01-01");
		Date endDate = new SimpleDateFormat("yyyy-MM-dd").parse("2023-04-01");

		Project project = Project.builder().shortName(shortName).actualStartDate(startDate).build();

		Date dateOfJoin = new SimpleDateFormat("yyyy-MM-dd").parse("2022-01-01");
		Date effectiveDate = new SimpleDateFormat("yyyy-MM-dd").parse("2023-04-01");
		List<EmployeeCertificate> employeeCertificateList = new ArrayList<>();
		EmployeeCertificate cert = EmployeeCertificate.builder().id(1l).certificateName("SCJP").build();
		employeeCertificateList.add(cert);
		List<VisaDetails> visaDetailsList = new ArrayList<>();
		VisaDetails visa = VisaDetails.builder().id(1l).visaCountry("ABC").visaType("sd").expiryDate(dateOfJoin).build();
		visaDetailsList.add(visa);
		Employee expectedEmployee = Employee.builder().employeeId("E232323").lastName("user").designation("manager")
				.dateOfJoin(dateOfJoin).effectiveDate(effectiveDate).firstName("Ravi").middleName("sdfsfd").roleId(6)
				.officeLocation("J&K").email("test.user@gmail.com").education("BE").status(EmployeeStatus.ACTIVE)
				.dbStatus(CommonStatus.ACTIVE).certificates(employeeCertificateList).visaDetails(visaDetailsList).uploadPicture("sample.jpeg")
				.uploadResume("sampleFile.pdf").deployable(00l).ga(50l).oh(50l).build();

		ResourceAllocation allocation = ResourceAllocation.builder().id(1l).percentageOfAllocation(100l)
				.allocationType(AllocationType.NONBILLABLE).subAllocationType(SubAllocationType.CENTRALBENCH)
				.allocationEndDate(endDate).allocationStartDate(startDate).employee(expectedEmployee).build();

		lenient().when(projectRepository.findFirstByShortName(shortName)).thenReturn(null);
		lenient().when(resourceAllocationRepository.findFirstByEmployeeAndSubAllocationTypeOrderByCreatedOnDesc(
				expectedEmployee, SubAllocationType.CENTRALBENCH)).thenReturn(null);

		employeeService.saveBenchAllocation(expectedEmployee, testAuEmployeeId, testRemark, testAPIName, testAuEmployeeId);

		Assertions.assertThat(expectedEmployee).isNotNull();
	}


	@Test
	@DisplayName("edit  Empolyee :no skills")
	void editEmpolyeeNoSkillsTest() throws Throwable {

		EmployeeService employeeServiceTemp = Mockito.spy(employeeService);

		EmployeeDto employeeDto = buildEmployeeDtoObject3();

		Employee expectedEmployee = buildEmployeeObject3();
		Role role = Role.builder().id(6l).name("Employee").build();
		Optional<Employee> employeeObject = Optional.of(expectedEmployee);

		List<EmployeeCompetencyDto> skillsDtoList = new ArrayList<>();
		List<EmployeeCompetency_NewDto> skillsDtoList1 = new ArrayList<>();
		// buildEmployeeCompetencyDtoListObject();
		ResourceAllocation allocation = ResourceAllocation.builder().id(1l).percentageOfAllocation(100l)
				.allocationType(AllocationType.NONBILLABLE).subAllocationType(SubAllocationType.CENTRALBENCH)
				.employee(expectedEmployee).build();

		employeeDto.setCompetenciesNew(skillsDtoList1);
		Boolean resumeUploaded = true;
	    employeeDto.setResumeUploaded(resumeUploaded);
		EmployeeCompetency employeeCompetency = EmployeeCompetency.builder().id(1l).name("backend").build();
		EmployeeCompetencyAttribute employeeCompetencyAttribute = EmployeeCompetencyAttribute.builder().id(1l)
				.name("JAVA").maxScore(3l).build();
		List<EmployeeCompetencyAttribute> oldAttrList = new ArrayList<>();
		oldAttrList.add(employeeCompetencyAttribute);

		lenient().when(modelMapper.map(Mockito.any(Employee.class), Mockito.any())).thenReturn(employeeDto);
		lenient().when(modelMapper.map(Mockito.any(EmployeeDto.class), Mockito.any())).thenReturn(expectedEmployee);
		lenient().when(roleRepository.getById(employeeDto.getRoleId())).thenReturn(role);
		lenient().when(employeeRepository.findById(employeeDto.getEmployeeId())).thenReturn(employeeObject);
		lenient().when(resourceAllocationRepository.findFirstByEmployeeAndSubAllocationTypeOrderByCreatedOnDesc(
				expectedEmployee, SubAllocationType.CENTRALBENCH)).thenReturn(allocation);
		lenient().when(employeeCompetencyAttributeRepository.findAllByEmployeeCompetency(1l)).thenReturn(oldAttrList);
		// doNothing().when(employeeCompetencyAttributeRepository).deleteAll(oldAttrList);
		lenient().when(employeeCompetencyRepository.save(Mockito.any(EmployeeCompetency.class)))
				.thenReturn(employeeCompetency);

		when(employeeRepository.save(Mockito.any(Employee.class))).thenReturn(expectedEmployee);

		Employee actualEmployee = employeeServiceTemp.editEmpolyee(employeeDto);

		Assertions.assertThat(actualEmployee).isNotNull();
		Assertions.assertThat(actualEmployee.getFirstName()).isEqualTo(expectedEmployee.getFirstName());

	}

	@Test
	@DisplayName("edit  Empolyee :Remark")
	void editEmpolyeeRemarkTest() throws Throwable {

		EmployeeService employeeServiceTemp = Mockito.spy(employeeService);

		EmployeeDto employeeDto = buildEmployeeDtoObject3();

		Employee expectedEmployee = buildEmployeeObject3();
		Role role = Role.builder().id(6l).name("Employee").build();
		Optional<Employee> employeeObject = Optional.of(expectedEmployee);

//		List<EmployeeCompetencyDto> skillsDtoList = new ArrayList<>();
		List<EmployeeCompetency_NewDto> skillsDtoList1 = new ArrayList<>();
		// buildEmployeeCompetencyDtoListObject();
		ResourceAllocation allocation = ResourceAllocation.builder().id(1l).percentageOfAllocation(100l)
				.allocationType(AllocationType.NONBILLABLE).subAllocationType(SubAllocationType.CENTRALBENCH)
				.employee(expectedEmployee).build();

		employeeDto.setCompetenciesNew(skillsDtoList1);
		Boolean resumeUploaded = true;
	    employeeDto.setResumeUploaded(resumeUploaded);
		EmployeeCompetency employeeCompetency = EmployeeCompetency.builder().id(1l).name("backend").build();
		EmployeeCompetencyAttribute employeeCompetencyAttribute = EmployeeCompetencyAttribute.builder().id(1l)
				.name("JAVA").maxScore(3l).build();
		List<EmployeeCompetencyAttribute> oldAttrList = new ArrayList<>();
		oldAttrList.add(employeeCompetencyAttribute);
		
		
		lenient().when(modelMapper.map(Mockito.any(Employee.class), Mockito.any())).thenReturn(employeeDto);
		lenient().when(modelMapper.map(Mockito.any(EmployeeDto.class), Mockito.any())).thenReturn(expectedEmployee);
		lenient().when(roleRepository.getById(employeeDto.getRoleId())).thenReturn(role);
		lenient().when(employeeRepository.findById(employeeDto.getEmployeeId())).thenReturn(employeeObject);
		lenient().when(resourceAllocationRepository.findFirstByEmployeeAndSubAllocationTypeOrderByCreatedOnDesc(
				expectedEmployee, SubAllocationType.CENTRALBENCH)).thenReturn(allocation);
		lenient().when(employeeCompetencyAttributeRepository.findAllByEmployeeCompetency(1l)).thenReturn(oldAttrList);
		// doNothing().when(employeeCompetencyAttributeRepository).deleteAll(oldAttrList);
		lenient().when(employeeCompetencyRepository.save(Mockito.any(EmployeeCompetency.class)))
				.thenReturn(employeeCompetency);

		when(employeeRepository.save(Mockito.any(Employee.class))).thenReturn(expectedEmployee);

		Employee actualEmployee = employeeServiceTemp.editEmpolyee(employeeDto);

		Assertions.assertThat(actualEmployee).isNotNull();
		Assertions.assertThat(actualEmployee.getFirstName()).isEqualTo(expectedEmployee.getFirstName());

	}

	@Test
	@DisplayName("delete  Employee")
	void deleteEmployeeTest() throws Throwable {
		Employee expectedEmployee = buildEmployeeObject();
		Role role = Role.builder().id(6l).name("Employee").build();
		Optional<Employee> employeeObject = Optional.of(expectedEmployee);
		when(employeeRepository.findById("E232323")).thenReturn(employeeObject);

		boolean flag = employeeService.deleteEmployee("E232323", testAuEmployeeId);

		assertTrue(flag);
	}

	@Test
	@DisplayName("check   Employee by email")
	void checkEmployeeEmailTest() {
		when(employeeRepository.existsByEmail("test.user@gmail.com")).thenReturn(true);

		boolean flag = employeeService.checkEmployeeEmail("test.user@gmail.com");
		assertTrue(flag);
	}

	@Test
	@DisplayName("check   Employee by Id")
	void checkEmployeeIdTest() {
		when(employeeRepository.existsById("E232323")).thenReturn(true);

		boolean flag = employeeService.checkEmployeeId("E232323");
		assertTrue(flag);

	}

	@Test
	@DisplayName("Display  Employee RemarksHistory")
	void getRemarksHistoryTest() {

		EmployeeService employeeServiceTemp = Mockito.spy(employeeService);
		List<Remark> remarksList = new ArrayList<>();
		Remark remark = Remark.builder().remarkId(1l).remarkText("test remark").build();
		remarksList.add(remark);
		when(remarkRepository.findAllByReferenceEntityAndRemarkTypeOrderByCreatedOnDesc("E232323",
				RemarkType.EmployeeEdited)).thenReturn(remarksList);
		List<RemarkDto> list = new ArrayList<>();
		RemarkDto remarkDto = RemarkDto.builder().remarkId(1l).remarkText("test remark").build();
		list.add(remarkDto);
		Mockito.doReturn(list).when(employeeServiceTemp).mapList(Mockito.any(), Mockito.any());

		List<RemarkDto> actualList = employeeServiceTemp.getRemarksHistory(RemarkType.EmployeeEdited, "E232323");

		Assertions.assertThat(actualList).isNotNull().isNotEmpty().hasSizeGreaterThanOrEqualTo(1);

	}

	@Test
	@DisplayName("Display  AllRoleNames")
	void findAllRoleNamesTest() {

		List<Employee> employeeList = buildEmployeeListObject();
		List<Long> roleNames = new ArrayList<>();
		roleNames.add(4l);

		when(employeeRepository.findAllByRoleNameAndStatusOrderByCreatedOnDesc(roleNames, EmployeeStatus.ACTIVE))
				.thenReturn(employeeList);

		List<EmployeesRoleDto> actualList = employeeService.findAllRoleNames(roleNames);

		Assertions.assertThat(actualList).isNotNull().isNotEmpty().hasSizeGreaterThanOrEqualTo(1);

	}

	@Test
	@DisplayName("Display  AllEmployeeByStatus")
	void findAllEmployeeByStatusTest() throws Throwable {

		EmployeeService employeeServiceTemp = Mockito.spy(employeeService);
		List<Employee> list = buildEmployeeListObject();

		EmployeeDto dto = buildEmployeeDtoObject();
		List<EmployeeDto> dtolist = new ArrayList<>();
		dtolist.add(dto);

		when(employeeRepository.findAllByStatus()).thenReturn(list);
		Mockito.doReturn(list).when(employeeServiceTemp).mapList(Mockito.any(), Mockito.any());

		List<EmployeeDto> actualList = employeeServiceTemp.findAllEmployeeByStatus();

		Assertions.assertThat(actualList).isNotNull().isNotEmpty().hasSizeGreaterThanOrEqualTo(1);

	}

	@Test
	@DisplayName("Display  ReportingManager")
	void findReportingManagerTest() throws Throwable {

		Employee empObj = buildEmployeeObject();
		String expectedValue = empObj.getFirstName() + " " + empObj.getLastName() + " (" + empObj.getEmployeeId() + ")";
		when(employeeRepository.getById("E232323")).thenReturn(empObj);

		String actualValue = employeeService.findReportingManager("E232323");

		Assertions.assertThat(actualValue).isNotNull().isEqualTo(expectedValue);
	}

	@Test
	@DisplayName("Display  AllEmployee")
	void findAllEmployeeTest() throws ParseException {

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
	

		List<EmployeeCompetency> clist = buildEmployeeCompetencyListObject();

		EmployeeCompetencyAttribute employeeCompetencyAttribute = EmployeeCompetencyAttribute.builder().id(1l)
				.name("JAVA").maxScore(3l).build();
		List<EmployeeCompetencyAttribute> oldAttrList = new ArrayList<>();
		oldAttrList.add(employeeCompetencyAttribute);
	//when(resourceAllocationRepository.findByEmployeeAndAllocationStartDateLessThanEqualAndAllocationEndDateGreaterThanEqualOrderByCreatedOnDesc(empObj, sdate, edate)).thenReturn(allocationList);
		
		lenient().when(employeeCompetencyAttributeRepository.findAllByEmployeeCompetency(1l)).thenReturn(oldAttrList);
		
		lenient().when(employeeCompetencyRepository.findAllByEmployeeIdOrderByCreatedOnAsc("E232324"))
				.thenReturn(clist);

		
		lenient().when(employeeRepository.findAllByDbStatusOrderByCreatedOnDesc(CommonStatus.ACTIVE)).thenReturn(list);
		 
		lenient().when(modelMapper.map(Mockito.any(Employee.class), Mockito.any())).thenReturn(employeeListProjection);

//		List<EmployeeListProjection> actualList = employeeService.findAllEmployee();

//		Assertions.assertThat(actualList).isNotNull().isNotEmpty().hasSizeGreaterThanOrEqualTo(1);

	}
	
	@Test
	@DisplayName("Display All project List ")
	void findAllProjectList() throws Throwable
	{
		 Date d1 = new Date();
	        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
	        String date = dateFormat.format(d1);
	       Date currentDate = dateFormat.parse(date);
	        Date sdate = new SimpleDateFormat("yyyy-MM-dd").parse("1960-01-01");
			Date edate = new SimpleDateFormat("yyyy-MM-dd").parse("2122-06-30");
			
			Employee employee=new Employee();
			ResourceAllocation allocation =ResourceAllocation.builder().allocationEndDate(edate)
					.employee(employee).is_active("Y")
					.allocationStartDate(edate).percentageOfAllocation(100L).build();
			
			List<ResourceAllocation> allocationList = new ArrayList<>();
			allocationList.add(allocation);
			
			lenient().when(resourceAllocationRepository.findByEmployeeAndAllocationStartDateLessThanEqualAndAllocationEndDateGreaterThanEqualOrderByCreatedOnDesc(employee, sdate, edate)).thenReturn(allocationList);
			
			employeeService.findEmployeePresentProjectList(employee);
			
	}
	@Test
	void testFindEmployeePresentProjectList() throws ParseException {
        Employee employee = new Employee();
        employee.setEmployeeId("E2197");
        employee.setFirstName("John");
        ResourceAllocation resourceAllocation1 = new ResourceAllocation();
        resourceAllocation1.setEmployee(employee);
        resourceAllocation1.setPercentageOfAllocation(50l);
        resourceAllocation1.setIs_active("A");
        Project project1 = new Project();
        project1.setProjectId("P00012");
        project1.setShortName("Project A");
        resourceAllocation1.setProject(project1);
        ResourceAllocation resourceAllocation2 = new ResourceAllocation();
        resourceAllocation2.setEmployee(employee);
        resourceAllocation2.setPercentageOfAllocation(25l);
        resourceAllocation2.setIs_active("A");
        Project project2 = new Project();
        project2.setProjectId("P00013");
        project2.setShortName("Project B");
        resourceAllocation2.setProject(project2);
        ResourceAllocation resourceAllocation3 = new ResourceAllocation();
        resourceAllocation3.setEmployee(employee);
        resourceAllocation3.setPercentageOfAllocation(100l);
        resourceAllocation3.setIs_active("D");
        Project project3 = new Project();
        project3.setProjectId("P00014");
        project3.setShortName("Project C");
        resourceAllocation3.setProject(project3);
        List<ResourceAllocation> allocationList = new ArrayList<>();
        allocationList.add(resourceAllocation1);
        allocationList.add(resourceAllocation2);
        allocationList.add(resourceAllocation3);

        when(employeeService.findPresentAllocations(employee)).thenReturn(allocationList);

        Map<String, String> result = employeeService.findEmployeePresentProjectList(employee);

        Assert.assertEquals("Project A,Project B", result.get("projects"));
        Assert.assertEquals("50,25", result.get("percentOfAllocation"));
 //       verify(employeeService, times(1)).findPresentAllocations(employee);
    }
	
	
	
	
	
	

//	@Test
//	@DisplayName("Display  AllocationByEmployee")
//	void findAllocationByEmployeeTest2() throws Throwable
//	
//	{
//		Employee employee=buildEmployeeObject();
//		employee.setPercentAllocation(75l);
//		
//		
//		EmployeeAllocationDataDto  actualObject = employeeService.findAllocationByEmployee(employee);
//		 Assertions.assertThat(actualObject).isNotNull();
//		 
//		
//	}
	@Test
	@DisplayName("Display  AllocationByEmployee:allocation % not zero")
	void findAllocationByEmployeeZeroTest() throws Throwable

	{
		Employee employee = buildEmployeeObject();

		ResourceAllocation allocation1 = ResourceAllocation.builder().id(1l).percentageOfAllocation(25l)
				.allocationType(AllocationType.NONBILLABLE).subAllocationType(SubAllocationType.CENTRALBENCH)
				.employee(employee).build();
		ResourceAllocation allocation2 = ResourceAllocation.builder().id(2l).percentageOfAllocation(50l)
				.allocationType(AllocationType.NONBILLABLE).subAllocationType(SubAllocationType.PROJECTBENCH)
				.employee(employee).build();

		AllocationHistory allocationHistory = AllocationHistory.builder().ga(50l).deployable(50l)
				.employeeId(employee.getEmployeeId()).build();

		List<ResourceAllocation> alloclist = new ArrayList<>();
		alloclist.add(allocation1);
		alloclist.add(allocation2);
		List<SubAllocationType> types = new ArrayList<>();
		types.add(SubAllocationType.CENTRALBENCH);
		types.add(SubAllocationType.PROJECTBENCH);
		Date currentDate = new Date();

		EmployeeAllocationDataDto actualObject;
		try {
			lenient().when(resourceAllocationRepository
					.findByEmployeeAndSubAllocationTypeNotInAndAllocationEndDateAfterOrderByCreatedOnDesc(employee,
							types, currentDate))
					.thenReturn(alloclist);
			lenient().when(
					allocationHistoryRepository.findByEmployeeIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
							employee.getEmployeeId(), currentDate, currentDate))
					.thenReturn(allocationHistory);

			actualObject = employeeService.findAllocationByEmployee(employee);
			Assertions.assertThat(actualObject).isNotNull();
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

	}

	@Test
	@DisplayName("Display  EmployeeById")
	void findEmployeeByIdTest() throws Throwable {

		Date dateOfJoin = new SimpleDateFormat("yyyy-MM-dd").parse("2022-01-01");
		Date effectiveDate = new SimpleDateFormat("yyyy-MM-dd").parse("2022-06-30");

		Date currentDate = new Date();

		List<EmployeeCertificate> employeeCertificateList = new ArrayList<>();
		EmployeeCertificate cert = EmployeeCertificate.builder().id(1l).certificateName("SCJP").build();
		List<VisaDetails> visaDetailsList = new ArrayList<>();
		VisaDetails visa = VisaDetails.builder().id(1l).visaCountry("ABC").visaType("sd").expiryDate(dateOfJoin).build();
		visaDetailsList.add(visa);
		employeeCertificateList.add(cert);
		Employee empObj = Employee.builder().employeeId("E232323").lastName("user").designation("manager")
				.dateOfJoin(dateOfJoin).effectiveDate(effectiveDate).firstName("Ravi").middleName("sdfsfd").roleId(6)
				.officeLocation("J&K").email("test.user@gmail.com").education("BE").status(EmployeeStatus.ACTIVE)
				.dbStatus(CommonStatus.ACTIVE).certificates(employeeCertificateList).visaDetails(visaDetailsList).uploadPicture("sample.jpeg")
				.uploadResume("sampleFile.pdf").deployable(100l).ga(0l).oh(0l).build();

		Optional<Employee> employee = Optional.of(empObj);

		// AllocationHistoryDto
		// allocationHistory=AllocationHistoryDto.builder().ga(empObj.getGa()).oh(empObj.getOh()).deployable(empObj.getDeployable()).employeeId(empObj.getEmployeeId()).build();
		AllocationHistory allocationHistory1 = AllocationHistory.builder().ga(empObj.getGa()).oh(empObj.getOh())
				.deployable(empObj.getDeployable()).employeeId(empObj.getEmployeeId()).build();

		EmployeeDto dto = buildEmployeeDtoObjectPresentDeployable();

		Project oh = Project.builder().shortName("Overhead").build();
		Project gA = Project.builder().shortName("G&A").build();

		Project bench = Project.builder().shortName("Corporate Bench").build();
		when(employeeRepository.findById(empObj.getEmployeeId())).thenReturn(employee);

		lenient().when(projectRepository.findByShortName("Overhead")).thenReturn(oh);
		lenient().when(projectRepository.findByShortName("G&A")).thenReturn(gA);
		lenient().when(projectRepository.findByShortName("Corporate Bench")).thenReturn(bench);
	
		// lenient().when(allocationHistoryRepository.findByEmployeeIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(empObj.getEmployeeId(),
		// currentDate, currentDate)).thenReturn(allocationHistory1);

		lenient().when(modelMapper.map(Mockito.any(EmployeeDto.class), Mockito.any())).thenReturn(empObj);
		lenient().when(modelMapper.map(Mockito.any(Employee.class), Mockito.any())).thenReturn(dto);
		// lenient().when(modelMapper.map(Mockito.any(AllocationHistoryDto.class),
		// Mockito.any())).thenReturn(allocationHistory1);

		try {
			employeeService.findEmployeeById(empObj.getEmployeeId());
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

	}
	@Test
	@DisplayName("TEST PRIMARY SKILLS NEW")
	void testFindEmployeePrimarySkillNew(){
	String employeeId=null;
	employeeId="E212718";
	EmployeeCompetency_new competency1 = new EmployeeCompetency_new(12l, "Skill A", "Subskill 1", null, null, null, null, null, null, CompetencySet.PRIMARY, null, employeeId,null);
	EmployeeCompetency_new competency2 = new EmployeeCompetency_new(12l, "Skill b", "Subskill 2", null, null, null, null, null, null, CompetencySet.SECONDARY, null, employeeId,null);
	List<EmployeeCompetency_new> competencyList = new ArrayList<>();
	competencyList.add(competency1);
	competencyList.add(competency2);
	when(employeeCompetency_NewRepository.findAllByEmployeeIdOrderByCreatedOnAsc(employeeId)).thenReturn(competencyList);// Expected output
	Map<String, String> expectedOutput = new HashMap<>();
	expectedOutput.put("skills", "Skill A,Skill b");
	expectedOutput.put("subskills", "Subskill 1,Subskill 2");// Call method and check output
	Map<String, String> result = employeeService.findEmployeePrimarySkillNew(employeeId);
//    assertEquals(expectedOutput, result);
    }
	
	@Test
	@DisplayName("TEST SECONDARY SKILLS NEW")
	void testFindEmployeeSecondarySkillNew(){
	String employeeId=null;
	employeeId="E212718";
	EmployeeCompetency_new competency1 = new EmployeeCompetency_new(12l, "Skill A", "Subskill 1", null, null, null, null, null, null, CompetencySet.PRIMARY, null, employeeId,null);
	EmployeeCompetency_new competency2 = new EmployeeCompetency_new(12l, "Skill b", "Subskill 2", null, null, null, null, null, null, CompetencySet.SECONDARY, null, employeeId,null);
	List<EmployeeCompetency_new> competencyList = new ArrayList<>();
	competencyList.add(competency1);
	competencyList.add(competency2);
	when(employeeCompetency_NewRepository.findAllByEmployeeIdOrderByCreatedOnAsc(employeeId)).thenReturn(competencyList);// Expected output
	Map<String, String> expectedOutput = new HashMap<>();
	expectedOutput.put("skills", "Skill A,Skill b");
	expectedOutput.put("subskills", "Subskill 1,Subskill 2");// Call method and check output
	Map<String, String> result = employeeService.findEmployeeSecondarySkillNew(employeeId);
//    assertEquals(expectedOutput, result);
    }
	
	@Test
	@DisplayName("Display  EmployeeById:GA and oh not null")
	void findEmployeeByIdGaOHNotnullTest() throws Throwable {

		Date dateOfJoin = new SimpleDateFormat("yyyy-MM-dd").parse("2022-01-01");
		Date effectiveDate = new SimpleDateFormat("yyyy-MM-dd").parse("2022-06-30");

		Date currentDate = new Date();

		List<EmployeeCertificate> employeeCertificateList = new ArrayList<>();
		EmployeeCertificate cert = EmployeeCertificate.builder().id(1l).certificateName("SCJP").build();
		List<VisaDetails> visaDetailsList = new ArrayList<>();
		VisaDetails visa = VisaDetails.builder().id(1l).visaCountry("ABC").visaType("sd").expiryDate(dateOfJoin).build();
		visaDetailsList.add(visa);
		employeeCertificateList.add(cert);
		Employee empObj = Employee.builder().employeeId("E232323").lastName("user").designation("manager")
				.dateOfJoin(dateOfJoin).effectiveDate(effectiveDate).firstName("Ravi").middleName("sdfsfd").roleId(6)
				.officeLocation("J&K").email("test.user@gmail.com").education("BE").status(EmployeeStatus.ACTIVE)
				.dbStatus(CommonStatus.ACTIVE).certificates(employeeCertificateList).visaDetails(visaDetailsList).uploadPicture("sample.jpeg")
				.uploadResume("sampleFile.pdf").deployable(100l).ga(0l).oh(0l).build();

		Optional<Employee> employee = Optional.of(empObj);

		// AllocationHistoryDto
		// allocationHistory=AllocationHistoryDto.builder().ga(empObj.getGa()).oh(empObj.getOh()).deployable(empObj.getDeployable()).employeeId(empObj.getEmployeeId()).build();
	 //EmployeeDto dto = buildEmployeeDtoObjectPresentDeployable();

		Project oh = Project.builder().shortName("Overhead").build();
		Project gA = Project.builder().shortName("G&A").build();
		SubAllocationType gA2=SubAllocationType.GA;
		ResourceAllocation gAPercent=ResourceAllocation.builder().project(gA).percentageOfAllocation(25L).employee(empObj).build();
		List<ResourceAllocation> list=new ArrayList<>();
		list.add(gAPercent);
		ResourceAllocation ohPercent=ResourceAllocation.builder().project(oh).percentageOfAllocation(25L).employee(empObj).build();
		Project bench = Project.builder().shortName("Corporate Bench").build();
		
		ChartDataDto chartData=ChartDataDto.builder().ga(gAPercent.getPercentageOfAllocation()).oh(25L).build();
		
		EmployeeDto dto = EmployeeDto.builder().employeeId("E232323").firstName("Ravi").middleName("s")
				.lastName("sdfsfd").roleId(6l).designation("manager").dateOfJoin(currentDate).departmentName("admin")
				.phoneNumber("1232131").officeLocation("J&K").reportingTo("E001").reportingManager("test manager")
				.resourceType("Contractual").email("test.user@gmail.com").education("BE")
				.status(EmployeeStatus.ACTIVE).uploadPicture("sample.jpeg").uploadResume("sampleFile.pdf")
				.deployable(100l).chartData(chartData).remark("rester").build();
		when(employeeRepository.findById(empObj.getEmployeeId())).thenReturn(employee);

		lenient().when(projectRepository.findByShortName("Overhead")).thenReturn(oh);
		//lenient().when(projectRepository.findByShortName("G&A")).thenReturn(gA);
		lenient().when(projectRepository.findByShortName("Corporate Bench")).thenReturn(bench);
		
		lenient().when(resourceAllocationRepository.findByEmployeeAndSubAllocationTypeAndAllocationStartDateLessThanEqualAndAllocationEndDateGreaterThanEqual(empObj, gA2, currentDate, currentDate)).thenReturn(list);
		// lenient().when(allocationHistoryRepository.findByEmployeeIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(empObj.getEmployeeId(),
		// currentDate, currentDate)).thenReturn(allocationHistory1);

		lenient().when(modelMapper.map(Mockito.any(EmployeeDto.class), Mockito.any())).thenReturn(empObj);
		lenient().when(modelMapper.map(Mockito.any(Employee.class), Mockito.any())).thenReturn(dto);
		// lenient().when(modelMapper.map(Mockito.any(AllocationHistoryDto.class),
		// Mockito.any())).thenReturn(allocationHistory1);

		try {
			employeeService.findEmployeeById(empObj.getEmployeeId());
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

	}


	@Test
	@DisplayName("findAllocationByEmployee")
	void findAllocationByEmployeeTest() throws Throwable {
		Date currentDate = new Date();
		Date dateOfJoin = new SimpleDateFormat("yyyy-MM-dd").parse("2022-01-01");
		Date effectiveDate = new SimpleDateFormat("yyyy-MM-dd").parse("2022-01-01");
		Date startdate = new SimpleDateFormat("yyyy-MM-dd").parse("2022-01-01");
		Date endDate = new SimpleDateFormat("yyyy-MM-dd").parse("2050-01-01");

		List<EmployeeCertificate> employeeCertificateList = new ArrayList<>();
		EmployeeCertificate cert = EmployeeCertificate.builder().id(1l).certificateName("SCJP").build();
		employeeCertificateList.add(cert);
		List<VisaDetails> visaDetailsList = new ArrayList<>();
		VisaDetails visa = VisaDetails.builder().id(1l).visaCountry("ABC").visaType("sd").expiryDate(dateOfJoin).build();
		visaDetailsList.add(visa);
		Employee employee = Employee.builder().employeeId("E232323").lastName("user").designation("manager")
				.dateOfJoin(dateOfJoin).effectiveDate(effectiveDate).firstName("Ravi").middleName("sdfsfd").roleId(6)
				.officeLocation("J&K").email("test.user@gmail.com").education("BE").status(EmployeeStatus.ACTIVE)
				.dbStatus(CommonStatus.ACTIVE).certificates(employeeCertificateList).visaDetails(visaDetailsList).uploadPicture("sample.jpeg")
				.uploadResume("sampleFile.pdf").deployable(100l).ga(0l).oh(0l).build();
		AllocationHistory allocationHistory = AllocationHistory.builder().deployable(employee.getDeployable())
				.oh(employee.getOh()).ga(employee.getGa()).id(1l).employeeId(employee.getEmployeeId())
				.effectiveDate(currentDate).startDate(startdate).endDate(endDate).build();

		try {

			lenient().when(
					allocationHistoryRepository.findByEmployeeIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
							employee.getEmployeeId(), currentDate, currentDate))
					.thenReturn(allocationHistory);
			employeeService.findAllocationByEmployee(employee);
		} catch (Exception e) {

		}

	}

//	@Test
//	@DisplayName("Display  EmployeeById")
//	void findEmployeeByIdTest() throws Throwable {
//		Date currentDate = new Date();
//		// EmployeeService employeeServiceTemp = Mockito.spy(employeeService);
//
//		Employee empObj = buildEmployeeObjectPresentDeplyable();
//		Optional<Employee> employee = Optional.of(empObj);
//		AllocationHistory allocationHistory = buildAllocationHistoryPresentDeplyable();
//
//		
//		ResourceAllocation allocation = ResourceAllocation.builder().id(1l).percentageOfAllocation(100l)
//				.allocationType(AllocationType.NONBILLABLE).subAllocationType(SubAllocationType.CENTRALBENCH)
//				.employee(empObj).build();
//
//		List<ResourceAllocation> alloclist = new ArrayList<>();
//		alloclist.add(allocation);
//
//		EmployeeDto dto = buildEmployeeDtoObjectPresentDeployable();
//		
//		
//		lenient().when(resourceAllocationRepository
//				.findByEmployeeAndAllocationStartDateLessThanEqualAndAllocationEndDateAfterOrderByCreatedOnDesc(empObj,
//						currentDate, currentDate))
//				.thenReturn(alloclist);
//
//			when(employeeRepository.findById(empObj.getEmployeeId())).thenReturn(employee);
//		
//		lenient().when(allocationHistoryRepository.findByEmployeeIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
//				empObj.getEmployeeId(), currentDate, currentDate)).thenReturn(allocationHistory);
//
//		lenient().when(modelMapper.map(Mockito.any(EmployeeDto.class), Mockito.any())).thenReturn(empObj);
//		lenient().when(modelMapper.map(Mockito.any(Employee.class), Mockito.any())).thenReturn(dto);
//		
//		
//		EmployeeDto actualObject = employeeService.findEmployeeById("E232323");
//
//		Assertions.assertThat(actualObject).isNotNull();
//		Assertions.assertThat(actualObject.getFirstName()).isEqualTo(empObj.getFirstName());
//	}	
//	

	@Test
	@DisplayName("Display  loadEmployeeCompetencies ")
	void loadEmployeeCompetenciesTest() throws Throwable {

		List<EmployeeCompetency> competencyList = buildEmployeeCompetencyListObject();
		List<EmployeeCompetency_new> competencyNewList = buildEmployeeCompetencyNewListObject();
		EmployeeCompetencyAttribute attribute = EmployeeCompetencyAttribute.builder().id(1l).name("corejava")
				.maxScore(3l).build();
		when(employeeCompetencyRepository.findAllByEmployeeIdOrderByCreatedOnAsc("E001")).thenReturn(competencyList);
		when(employeeCompetency_NewRepository.findAllByEmployeeIdOrderByCreatedOnAsc("E001")).thenReturn(competencyNewList);

		EmployeeCompetencyDto employeeCompetencyDto = buildEmployeeCompetencyDto();
		EmployeeCompetency_NewDto employeeCompetency_NewDto = buildEmployeeCompetency_NewDto();

		Competency competency = buildCompetencyObject();	
		Competency_new competency_new = buildCompetency_NewObject();

		when(competencyRepository.findByName("JAVA")).thenReturn(Optional.of(competency));
		when(competency_newRepository.findByName("JAVA")).thenReturn(Optional.of(competency_new));

		when(modelMapper.map(Mockito.any(EmployeeCompetency.class), Mockito.any())).thenReturn(employeeCompetencyDto);
		when(modelMapper.map(Mockito.any(EmployeeCompetency_new.class), Mockito.any())).thenReturn(employeeCompetency_NewDto);
		
		List<EmployeeCompetencyAttribute> attributesList = new ArrayList<>();
		attributesList.add(attribute);
		when(employeeCompetencyAttributeRepository.findAllByEmployeeCompetency(1l)).thenReturn(attributesList);

		List<EmployeeCompetencyDto> actualList = employeeService.loadEmployeeCompetencies("E001");
		List<EmployeeCompetency_NewDto> actualNewList = employeeService.loadEmployeeCompetenciesNew("E001");

		Assertions.assertThat(actualList).isNotNull().isNotEmpty().hasSizeGreaterThanOrEqualTo(1);
		Assertions.assertThat(actualNewList).isNotNull().isNotEmpty().hasSizeGreaterThanOrEqualTo(1);
	}

	@Test
	@DisplayName("Display  loadEmployeeFutureAllocations :Bench")
	void loadEmployeeFutureAllocationsBenchListTest() throws Throwable {

		Employee employee = buildEmployeeObject();
		Date currentDate = new SimpleDateFormat("yyyy-MM-dd").parse("2020-04-01");
		List<ResourceAllocation> list = buildResourceAllocationList(employee);

		
Project cbProject=Project.builder().shortName("Corporate bench").projectId("PR00001").build();
		
		
		when(projectRepository.findByShortName("Corporate bench")).thenReturn(cbProject);
		
		
		lenient()
				.when(resourceAllocationRepository
						.findByEmployeeAndAllocationStartDateAfterOrderByCreatedOnDesc(employee, currentDate))
				.thenReturn(list);

		List<ProjectHistoryDto> actualList = employeeService.loadEmployeeFutureAllocations(employee, list);

		Assertions.assertThat(actualList).isNotNull().isNotEmpty();

	}

	@Test
	@DisplayName("Display  loadEmployeeFutureAllocations :Billable")
	void loadEmployeeFutureAllocationsBillableListTest() throws Throwable {

		Employee employee = buildEmployeeObject();
		Date currentDate = new SimpleDateFormat("yyyy-MM-dd").parse("2020-04-01");
		List<ResourceAllocation> list = buildBillableResourceAllocationList(employee);

		Project cbProject=Project.builder().shortName("Corporate bench").projectId("PR00001").build();
		
		
		when(projectRepository.findByShortName("Corporate bench")).thenReturn(cbProject);
		
		lenient()
				.when(resourceAllocationRepository
						.findByEmployeeAndAllocationStartDateAfterOrderByCreatedOnDesc(employee, currentDate))
				.thenReturn(list);

		List<ProjectHistoryDto> actualList = employeeService.loadEmployeeFutureAllocations(employee, list);

		Assertions.assertThat(actualList).isNotNull().isNotEmpty();

	}

	@Test
	@DisplayName("Display  loadEmployee PresentAllocations :bench")
	void loadEmployeePresentAllocationsBenchTest() throws Throwable {

		Employee employee = buildEmployeeObject();
		Date currentDate = new SimpleDateFormat("yyyy-MM-dd").parse("2020-04-01");
		List<ResourceAllocation> list = buildResourceAllocationList(employee);

Project cbProject=Project.builder().shortName("Corporate bench").projectId("PR00001").build();
		
		
		when(projectRepository.findByShortName("Corporate bench")).thenReturn(cbProject);
		
		
		lenient().when(resourceAllocationRepository
				.findByEmployeeAndAllocationStartDateLessThanEqualAndAllocationEndDateGreaterThanEqualOrderByCreatedOnDesc(
						employee, currentDate, currentDate)

		).thenReturn(list);

		Map<Integer, List<PresentAllocationDto>> actualList = employeeService.loadEmployeePresentAllocations(employee,
				list);

		Assertions.assertThat(actualList).isNotNull().isNotEmpty();

	}

	@Test
	@DisplayName("Display  loadEmployee PresentAllocations :billable")
	void loadEmployeePresentAllocationsBillableTest() throws Throwable {

		Employee employee = buildEmployeeObject();
		Date currentDate = new SimpleDateFormat("yyyy-MM-dd").parse("2020-04-01");
		List<ResourceAllocation> list = buildBillableResourceAllocationList(employee);

		
Project cbProject=Project.builder().shortName("Corporate bench").projectId("PR00001").build();
		
		
		when(projectRepository.findByShortName("Corporate bench")).thenReturn(cbProject);
		
		
		lenient().when(resourceAllocationRepository
				.findByEmployeeAndAllocationStartDateLessThanEqualAndAllocationEndDateGreaterThanEqualOrderByCreatedOnDesc(
						employee, currentDate, currentDate)

		).thenReturn(list);

		Map<Integer, List<PresentAllocationDto>> actualList = employeeService.loadEmployeePresentAllocations(employee,
				list);

		Assertions.assertThat(actualList).isNotNull().isNotEmpty();

	}

	@Test
	@DisplayName("Display  loadEmployee CompletedAllocations :Bench")
	void loadEmployeeCompletedAllocationsBenchTest() throws Throwable {

		Employee employee = buildEmployeeObject();
		Date currentDate = new SimpleDateFormat("yyyy-MM-dd").parse("2020-04-01");
		List<ResourceAllocation> list = buildResourceAllocationList(employee);

		List<AllocationStatus> statuslist = new ArrayList<>();
		//statuslist.add(AllocationStatus.INACTIVE);
		statuslist.add(AllocationStatus.INACTIVEBENCH);
		
Project cbProject=Project.builder().shortName("Corporate bench").projectId("PR00001").build();
		
		
		when(projectRepository.findByShortName("Corporate bench")).thenReturn(cbProject);
		
		
		lenient().when(resourceAllocationRepository
				.findByEmployeeAndAllocationEndDateBeforeAndAllocationStatusNotInOrderByCreatedOnDesc(employee,
						currentDate, statuslist))
				.thenReturn(list);

		Map<Integer, List<ProjectHistoryDto>> actualList = employeeService.loadEmployeeCompletedAllocations(employee,
				list);

		Assertions.assertThat(actualList).isNotNull();

	}

	@Test
	@DisplayName("Display  loadEmployee CompletedAllocations :Billable")
	void loadEmployeeCompletedAllocationsBillableTest() throws Throwable {

		Employee employee = buildEmployeeObject();
		Date currentDate = new SimpleDateFormat("yyyy-MM-dd").parse("2020-04-01");
		List<ResourceAllocation> list = buildBillableResourceAllocationList(employee);

		
		
Project cbProject=Project.builder().shortName("Corporate bench").projectId("PR00001").build();
		
		
		when(projectRepository.findByShortName("Corporate bench")).thenReturn(cbProject);
		
		lenient().when(resourceAllocationRepository
				.findByEmployeeAndAllocationStartDateLessThanEqualAndAllocationEndDateGreaterThanEqualOrderByCreatedOnDesc(
						employee, currentDate, currentDate)

		).thenReturn(list);

		Map<Integer, List<ProjectHistoryDto>> actualList = employeeService.loadEmployeeCompletedAllocations(employee,
				list);

		Assertions.assertThat(actualList).isNotNull();

	}

	private List<ResourceAllocation> buildBillableResourceAllocationList(Employee employee) throws Throwable {

		Project project = buildProject("PR001");
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

		Date startdate = sdf.parse("2022-07-01");
		Date enddate = sdf.parse("2023-01-01");

		ResourceAllocation object = ResourceAllocation.builder().id(1l).project(project).allocationStartDate(startdate)
				.allocationEndDate(enddate).employee(employee).allocationType(AllocationType.BILLABLE)
				.is_active("Y").allocationStatus(AllocationStatus.ACTIVE).subAllocationType(SubAllocationType.BILLABLE)
				.percentageOfAllocation(50l).build();

		List<ResourceAllocation> list = new ArrayList<>();
		list.add(object);
		return list;
	}

	private List<ResourceAllocation> buildResourceAllocationList(Employee employee) throws Throwable {

		Project project = buildProject("PR001");
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

		Date startdate = sdf.parse("2022-07-01");
		Date enddate = sdf.parse("2023-01-01");

		ResourceAllocation object = ResourceAllocation.builder().id(1l).project(project).allocationStartDate(startdate)
				.allocationEndDate(enddate).employee(employee).allocationType(AllocationType.NONBILLABLE)
				.is_active("Y").allocationStatus(AllocationStatus.ACTIVE).subAllocationType(SubAllocationType.CENTRALBENCH)
				.percentageOfAllocation(50l).build();

		List<ResourceAllocation> list = new ArrayList<>();
		list.add(object);
		return list;
	}
	@Test
	@DisplayName("TestEditSkillsNew")
	void testEditSkillsNew() throws Throwable {
	    // Arrange
	    Employee employee = buildEmployeeObject3();
	    
	    EmployeeCompetency_NewDto competencyDto1 =EmployeeCompetency_NewDto.builder().id(1l)
	    	    .empComId(1l)
	    	    .name("Python Programming")
	    	    .experienceMonths(3l)
	    	    .experienceYears(2l)
	    	    .competencySet(CompetencySet.PRIMARY.toString())
	    	    .competencyType(CompetencyType.TECHNICAL.toString())
	    	    .subskill("Spring Framework").build();
	    
	    EmployeeCompetency_NewDto competencyDto2 = EmployeeCompetency_NewDto.builder().id(2l)
	    .empComId(2l)
	    .name("Java Programming")
	    .experienceMonths(6l)
	    .experienceYears(1l)
	    .competencySet(CompetencySet.PRIMARY.toString())
	    .competencyType(CompetencyType.TECHNICAL.toString())
	    .subskill("Python").build();
	    
	    Competency_new competency_new=Competency_new.builder().id(2l)
	    		.catagory("Backend")
	    		.competencyType(CompetencyType.TECHNICAL)
	    		.name("Java Programming").build();
	    List<EmployeeCompetency_NewDto> inputCompetencyList = new ArrayList<>();
	    inputCompetencyList.add(competencyDto1);
	    inputCompetencyList.add(competencyDto2);
	    Long count=(long) inputCompetencyList.size();
	    String auEmployeeId = "456";
	    String remark = "Adding new employee competencies";
	    String apiName = "addEmployeeCompetencies";
	    String auditTrailUUID = UUID.randomUUID().toString();
        for (EmployeeCompetency_NewDto competencyDto : inputCompetencyList) {
//        EmployeeCompetency_new employeeCompetency=employeeService.buildEmployeeCompetencyObjectNew(competencyDto, employee);
//        EmployeeCompetency_NewRepository mockRepository = mock(EmployeeCompetency_NewRepository.class);
//        when(mockRepository.countByEmployeeIdAndCompetencySet(eq(employee.getEmployeeId()), any(CompetencySet.class))).thenReturn(count);
//        when(count<=4).thenReturn(true);
//        when(mockRepository.save(employeeCompetency)).thenReturn(employeeCompetency);
//	    employeeCompetency = new EmployeeCompetency_new();
//	    employeeCompetency.setExperience_Months(competencyDto.getExperienceMonths());
//        employeeCompetency.setExperience_Years(competencyDto.getExperienceYears());
//        employeeCompetency.setName(competencyDto.getName());
//        employeeCompetency.setCompetencyId(competencyDto.getId());
//        employeeCompetency.setCompetencySet(CompetencySet.valueOf(CommonUtils.capitalizeStringRemoveSpace(competencyDto.getCompetencySet())));
//        employeeCompetency.setCompetencyType(CompetencyType.valueOf(CommonUtils.capitalizeStringRemoveSpace(competencyDto.getCompetencyType())));
//        employeeCompetency.setCatagory("Backend");
//        employeeCompetency.setSubskill(competencyDto.getSubskill());
//
//        employeeService.editSkillsNew(employee,inputCompetencyList,auEmployeeId,remark,apiName,auditTrailUUID);
        }
	    

//	    savedEmployeeCompetency.setId(1L);
//	    when(mockRepository.save(any(EmployeeCompetency_new.class))).thenReturn(savedEmployeeCompetency);
//	    when(mockRepository.countByEmployeeIdAndCompetencySet(eq(employee.getEmployeeId()), any(CompetencySet.class))).thenReturn(4L);
	    
//	    EmployeeService employeeService = new EmployeeService();
//	    employeeService.setEmployeeCompetency_NewRepository(mockRepository);
	    
	    // Act
//	    employeeService.editSkillsNew(employee, inputCompetencyList, auEmployeeId, remark, apiName, auditTrailUUID);
//	    
//	    // Assert
//	    verify(mockRepository, times(2)).save(any(EmployeeCompetency_new.class));
//	    verify(mockRepository, times(2)).countByEmployeeIdAndCompetencySet(eq(employee.getEmployeeId()), any(CompetencySet.class));
	}
	



	@Test
	@DisplayName("Display  AllSaticEmployee")
	void findAllSaticEmployeeData() {

		List<String> depts = new ArrayList<>();
		depts.add("admin");
		List<Department> deptlist = new ArrayList<>();
		deptlist.add(new Department(1l, "admin", "India"));
		List<String> eList = new ArrayList<>();
		eList.add("BE");
		List<Education> educationList = new ArrayList<>();
		educationList.add(new Education(1l, "BE", "test"));
		List<String> locList = new ArrayList<>();
		locList.add("Mumbai");
		List<Location> locationList = new ArrayList<>();
		locationList.add(new Location(1l, "Mumbai", "test"));
		List<String> deList = new ArrayList<>();
		deList.add("Manager");
		List<Designation> designationsList = new ArrayList<>();
		designationsList.add(new Designation(1l, "Manager"));
		
		
		List<EmployeeType> employeeType = new ArrayList<>();
		employeeType.add(new EmployeeType(1l, "Type","OIT"));
		Role role = Role.builder().id(6l).name("Employee").build();

		List<RoleDto> rolesdtoList = new ArrayList<>();
		rolesdtoList.add(new RoleDto(6l, "Employee"));
		List<Role> rolesList = new ArrayList<>();
		rolesList.add(role);
		lenient().when(departmentRepository.findAllByOrderByName()).thenReturn(deptlist);
		
		lenient().when(employeeTypeRepository.findAll()).thenReturn(employeeType);
		

		lenient().when(educationRepository.findAllByOrderByName()).thenReturn(educationList);

		lenient().when(locationRepository.findAllByOrderByName()).thenReturn(locationList);

		lenient().when(designationRepository.findAllByOrderByName()).thenReturn(designationsList);
		lenient().when(roleRepository.findAllByOrderByName()).thenReturn(rolesList);

		List<Long> allocationValues = new ArrayList<>();

		allocationValues.add(Long.valueOf(0));
		allocationValues.add(Long.valueOf(25));
		allocationValues.add(Long.valueOf(50));
		allocationValues.add(Long.valueOf(75));
		allocationValues.add(Long.valueOf(100));
		List<String> employeeTypeList = new ArrayList<>();

		employeeTypeList.add("Contractual");
		employeeTypeList.add("Full-time Employee");
		employeeTypeList.add("Intern");

		EmployeeDataDto expectedObj = EmployeeDataDto.builder().allocationValues(allocationValues).departments(depts)
				.educations(eList).designations(deList).employeeTypes(employeeTypeList).locations(locList)
				.roles(rolesdtoList).build();

		
		EmployeeDataDto actualObject = employeeService.findAllSaticEmployeeData();

		Assertions.assertThat(actualObject).isNotNull();
		Assertions.assertThat(actualObject.getDepartments().get(0)).isEqualTo(expectedObj.getDepartments().get(0));
	}

	private EmployeeDto buildEmployeeDtoObject() throws Throwable {

		Date dateOfJoin = new SimpleDateFormat("yyyy-MM-dd").parse("2022-04-01");
		Date effectiveDate = new SimpleDateFormat("yyyy-MM-dd").parse("2023-04-01");
		List<CertificateDto> employeeCertificateList = new ArrayList<>();
		CertificateDto cert = CertificateDto.builder().id(1l).certificateName("SCJP").build();
		List<VisaDetailsDto> visaDetailsList = new ArrayList<>();
		VisaDetailsDto visa = VisaDetailsDto.builder().id(1l).visaCountry("ABC").visaType("sd").expiryDate(dateOfJoin).build();
		employeeCertificateList.add(cert);
		List<EmployeeCompetencyDto> skillsDtoList = buildEmployeeCompetencyDtoListObject();
		visaDetailsList.add(visa);
		EmployeeDto dto = EmployeeDto.builder().employeeId("E232323").firstName("Ravi").middleName("s")
				.lastName("sdfsfd").roleId(6l).designation("manager").dateOfJoin(dateOfJoin).departmentName("admin")
				.phoneNumber("1232131").officeLocation("J&K").reportingTo("E001").reportingManager("test manager")
				.resourceType("Contractual").email("test.user@gmail.com").education("BE")
				.status(EmployeeStatus.ACTIVE).uploadPicture("sample.jpeg").uploadResume("sampleFile.pdf")
				.certificates(employeeCertificateList).visas(visaDetailsList).deployable(100l).remark("rester").build();

		return dto;
	}

	private EmployeeDto buildEmployeeDtoObjectPresentDeployable() throws Throwable {

		Date dateOfJoin = new SimpleDateFormat("yyyy-MM-dd").parse("2022-04-01");
		Date effectiveDate = new SimpleDateFormat("yyyy-MM-dd").parse("2023-04-01");

		Date currentDate = new Date();
		List<CertificateDto> employeeCertificateList = new ArrayList<>();
		CertificateDto cert = CertificateDto.builder().id(1l).certificateName("SCJP").build();
		employeeCertificateList.add(cert);
		List<VisaDetailsDto> visaDetailsList = new ArrayList<>();
		VisaDetailsDto visa = VisaDetailsDto.builder().id(1l).visaCountry("ABC").visaType("sd").expiryDate(dateOfJoin).build();
		visaDetailsList.add(visa);
		List<EmployeeCompetencyDto> skillsDtoList = buildEmployeeCompetencyDtoListObject();

		EmployeeDto dto = EmployeeDto.builder().employeeId("E232323").firstName("Ravi").middleName("s")
				.lastName("sdfsfd").roleId(6l).designation("manager").dateOfJoin(currentDate).departmentName("admin")
				.phoneNumber("1232131").officeLocation("J&K").reportingTo("E001").reportingManager("test manager")
				.resourceType("Contractual").email("test.user@gmail.com").education("BE")
				.status(EmployeeStatus.ACTIVE).uploadPicture("sample.jpeg").uploadResume("sampleFile.pdf")
				.certificates(employeeCertificateList).visas(visaDetailsList).deployable(100l).remark("rester").build();

		return dto;
	}

	private Employee buildEmployeeObject() throws Throwable {

		Date dateOfJoin = new SimpleDateFormat("yyyy-MM-dd").parse("2022-01-01");
		Date effectiveDate = new SimpleDateFormat("yyyy-MM-dd").parse("2023-04-01");
		List<EmployeeCertificate> employeeCertificateList = new ArrayList<>();
		EmployeeCertificate cert = EmployeeCertificate.builder().id(1l).certificateName("SCJP").build();
		employeeCertificateList.add(cert);
		List<VisaDetails> visaDetailsList = new ArrayList<>();
		VisaDetails visa = VisaDetails.builder().id(1l).visaCountry("ABC").visaType("sd").expiryDate(dateOfJoin).build();
		visaDetailsList.add(visa);
		Employee employee = Employee.builder().employeeId("E232323").lastName("user").designation("manager")
				.dateOfJoin(dateOfJoin).effectiveDate(effectiveDate).firstName("Ravi").middleName("sdfsfd").roleId(6)
				.officeLocation("J&K").email("test.user@gmail.com").education("BE").status(EmployeeStatus.ACTIVE)
				.dbStatus(CommonStatus.ACTIVE).certificates(employeeCertificateList).visaDetails(visaDetailsList).uploadPicture("sample.jpeg")
				.uploadResume("sampleFile.pdf").deployable(100l).ga(0l).oh(0l).build();

		return employee;
	}

	private Employee buildEmployeeObjectPresentDeplyable() throws Throwable {

		Date dateOfJoin = new SimpleDateFormat("yyyy-MM-dd").parse("2022-01-01");
		Date effectiveDate = new SimpleDateFormat("yyyy-MM-dd").parse("2022-06-30");

		Date currentDate = new Date();

		List<EmployeeCertificate> employeeCertificateList = new ArrayList<>();
		EmployeeCertificate cert = EmployeeCertificate.builder().id(1l).certificateName("SCJP").build();
		employeeCertificateList.add(cert);
		List<VisaDetails> visaDetailsList = new ArrayList<>();
		VisaDetails visa = VisaDetails.builder().id(1l).visaCountry("ABC").visaType("sd").expiryDate(dateOfJoin).build();
		visaDetailsList.add(visa);
		Employee employee = Employee.builder().employeeId("E232323").lastName("user").designation("manager")
				.dateOfJoin(currentDate).effectiveDate(effectiveDate).firstName("Ravi").middleName("sdfsfd").roleId(6)
				.officeLocation("J&K").email("test.user@gmail.com").education("BE").status(EmployeeStatus.ACTIVE)
				.dbStatus(CommonStatus.ACTIVE).certificates(employeeCertificateList).visaDetails(visaDetailsList).uploadPicture("sample.jpeg")
				.uploadResume("sampleFile.pdf").deployable(100l).ga(0l).oh(0l).build();

		return employee;
	}

	private AllocationHistory buildAllocationHistoryPresentDeplyable() throws Throwable {

		Date currentDate = new Date();
		Date dateOfJoin = new SimpleDateFormat("yyyy-MM-dd").parse("2022-01-01");
		Date effectiveDate = new SimpleDateFormat("yyyy-MM-dd").parse("2022-01-01");

		Date STARTDate = new SimpleDateFormat("yyyy-MM-dd").parse("2020-01-01");
		Date endDate = new SimpleDateFormat("yyyy-MM-dd").parse("2050-01-01");

		List<EmployeeCertificate> employeeCertificateList = new ArrayList<>();
		EmployeeCertificate cert = EmployeeCertificate.builder().id(1l).certificateName("SCJP").build();
		employeeCertificateList.add(cert);
		Employee employee = Employee.builder().employeeId("E232323").lastName("user").designation("manager")
				.dateOfJoin(currentDate).effectiveDate(effectiveDate).firstName("Ravi").middleName("sdfsfd").roleId(6)
				.officeLocation("J&K").email("test.user@gmail.com").education("BE").status(EmployeeStatus.ACTIVE)
				.dbStatus(CommonStatus.ACTIVE).certificates(employeeCertificateList).uploadPicture("sample.jpeg")
				.uploadResume("sampleFile.pdf").deployable(100l).ga(0l).oh(0l).build();

		AllocationHistory allocationHistory = AllocationHistory.builder().deployable(employee.getDeployable())
				.oh(employee.getOh()).ga(employee.getGa()).id(1l).employeeId(employee.getEmployeeId())
				.effectiveDate(currentDate).startDate(STARTDate).endDate(endDate).build();

		return allocationHistory;
	}

	private List<Employee> buildEmployeeListObject() {

		List<Employee> list = new ArrayList<>();

		Employee employee1 = Employee.builder().employeeId("E232324").email("ravi.sharma2@inadev.com").firstName("ravi")
				.lastName("sharma").deployable(100l).ga(0l).oh(0l).status(EmployeeStatus.ACTIVE).build();

		Employee employee2 = Employee.builder().employeeId("E232325").email("test.E232325@inadev.com")
				.firstName("ravi1").lastName("sharma").deployable(75l).ga(0l).oh(25l).status(EmployeeStatus.ACTIVE)
				.build();
		Employee employee3 = Employee.builder().employeeId("E232325").email("test.E232325@inadev.com")
				.firstName("ravi1").lastName("sharma").deployable(50l).ga(25l).oh(75l).status(EmployeeStatus.ACTIVE)
				.build();

		Employee employee4 = Employee.builder().employeeId("E232325").email("test.E232325@inadev.com")
				.firstName("ravi1").lastName("sharma").deployable(25l).ga(25l).oh(50l).status(EmployeeStatus.ACTIVE)
				.build();
		Employee employee5 = Employee.builder().employeeId("E232325").email("test.E232325@inadev.com")
				.firstName("ravi1").lastName("sharma").deployable(0l).ga(0l).oh(100l).status(EmployeeStatus.ACTIVE)
				.build();

		list.add(employee1);
		list.add(employee2);
		list.add(employee3);
		list.add(employee4);
		list.add(employee5);

		return list;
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

	private List<EmployeeCompetency> buildEmployeeCompetencyListObject() {

		EmployeeCompetency obj1 = EmployeeCompetency.builder().id(1l).competencyId(1l).employeeId("E232324")
				.name("JAVA").build();
		EmployeeCompetency obj2 = EmployeeCompetency.builder().id(2l).competencyId(3l).employeeId("E232324")
				.name("python").build();

		List<EmployeeCompetency> list = new ArrayList<>();
		list.add(obj1);
		list.add(obj2);
		return list;
	}

	private List<EmployeeCompetencyDto> buildEmployeeCompetencyDtoListObject() {

		EmployeeCompetencyDto obj = buildEmployeeCompetencyDto();
		List<AttributeDto> attList = buildAttributesList();
		obj.setAttributes(attList);
		List<EmployeeCompetencyDto> list = new ArrayList<>();
		list.add(obj);
		return list;
	}
	
	private List<EmployeeCompetency_NewDto> buildEmployeeCompetency_NewDtoListObject() {

		EmployeeCompetencyDto obj = buildEmployeeCompetencyDto();
//		List<AttributeDto> attList = buildAttributesList();
//		obj.setAttributes(attList);
		List<EmployeeCompetency_NewDto> list = new ArrayList<>();
//		list.add(obj);
		return list;
	}

	private Competency buildCompetencyObject() {

		CompetencyAttribute obj1 = CompetencyAttribute.builder().id(1l).name("corejava").build();
		CompetencyAttribute obj2 = CompetencyAttribute.builder().id(2l).name("javascript").build();
		CompetencyAttribute obj3 = CompetencyAttribute.builder().id(3l).name("python").build();
		List<CompetencyAttribute> attributes = new ArrayList<>();
		attributes.add(obj1);
		attributes.add(obj2);
		attributes.add(obj3);
		Competency competency = Competency.builder().id(3l).name("JAVA").attribute(attributes).build();
		return competency;
	}
	
	private EmployeeCompetency buildEmployeeCompetencyDtoObject() {

		EmployeeCompetencyAttribute obj1 = EmployeeCompetencyAttribute.builder().id(1l).name("corejava").build();
		EmployeeCompetencyAttribute obj2 = EmployeeCompetencyAttribute.builder().id(2l).name("javascript").build();
		EmployeeCompetencyAttribute obj3 = EmployeeCompetencyAttribute.builder().id(3l).name("python").build();
		List<EmployeeCompetencyAttribute> attributes = new ArrayList<>();
		attributes.add(obj1);
		attributes.add(obj2);
		attributes.add(obj3);
		EmployeeCompetency competency = EmployeeCompetency.builder().id(3l).name("JAVA").build();
		return competency;
	}
	private EmployeeCompetency_new buildEmployeeCompetencyNewList() {

		EmployeeCompetency_new competency = EmployeeCompetency_new.builder().id(3l).name("JAVA").build();
		return competency;
	}
	@Test
	@DisplayName("Test getAllocationHistory ")
	void getAllocationHistory() {
        //fetch data from allocaition_history table
    	String employeeId="E21313";
    	List<AllocationHistory> allocationHistoryList = new ArrayList<>();
    	AllocationHistory allocationHistory1 = new AllocationHistory();
        allocationHistory1.setId(1L);
        allocationHistory1.setEmployeeId(employeeId);
        allocationHistoryList.add(allocationHistory1);
        AllocationHistory allocationHistory2 = new AllocationHistory();
        allocationHistory2.setId(2L);
        allocationHistory2.setEmployeeId(employeeId);
        allocationHistoryList.add(allocationHistory2);
        Mockito.when(allocationHistoryRepository.findAllByEmployeeId(employeeId))
                .thenReturn(allocationHistoryList);

        // Act
        List<AllocationHistory> result = employeeService.getAllocationHistory(employeeId);

        // Assert
//        when(allocationHistoryRepository.findAllByEmployeeId(employeeId)).thenReturn(allocationHistoryList);

        Assert.assertEquals(allocationHistoryList, result);
        verify(allocationHistoryRepository, times(1)).findAllByEmployeeId(employeeId);
    }
	
	
	private EmployeeCompetencyDto buildEmployeeCompetencyDtoDtoObject() {

		AttributeDto obj1 = AttributeDto.builder().id(1l).name("corejava").build();
		AttributeDto obj2 = AttributeDto.builder().id(2l).name("javascript").build();
		AttributeDto obj3 = AttributeDto.builder().id(3l).name("python").build();
		List<AttributeDto> attributes = new ArrayList<>();
		attributes.add(obj1);
		attributes.add(obj2);
		attributes.add(obj3);
		EmployeeCompetencyDto competency = EmployeeCompetencyDto.builder().id(3l).attributes(attributes).name("JAVA").build();
		return competency;
	}
	private EmployeeCompetencyDto buildEmployeeCompetencyDto() {
		EmployeeCompetencyDto dto = EmployeeCompetencyDto.builder().id(3l).name("JAVA").build();
		return dto;
	}
	
	private List<EmployeeCompetency_NewDto> buildEmployeeCompetencyNew() {
		EmployeeCompetency_NewDto dto = EmployeeCompetency_NewDto.builder().id(3l).name("JAVA").build();
		return (List<EmployeeCompetency_NewDto>) dto;
	}
	private EmployeeCompetency_NewDto buildEmployeeCompetencyNewDto() {
		EmployeeCompetency_NewDto dto = EmployeeCompetency_NewDto.builder().id(3l).name("JAVA").build();
		return dto;
	}
	private List<AttributeDto> buildAttributesList() {
		AttributeDto attr1 = AttributeDto.builder().id(1l).name("corejava").maxScore(2l).build();
		AttributeDto attr2 = AttributeDto.builder().id(2l).name("javascript").maxScore(3l).build();
		AttributeDto attr3 = AttributeDto.builder().id(3l).name("python").maxScore(4l).build();

		List<AttributeDto> list = new ArrayList<>();

		list.add(attr3);
		list.add(attr1);
		list.add(attr2);

		return list;
	}
	
	@Test
	@DisplayName("Test BuildPresentAllocationObject ")
	void testBuildPresentAllocationObject() throws ParseException {
	    // Arrange
	    ResourceAllocation allocation = new ResourceAllocation();
	    SimpleDateFormat formatter = new SimpleDateFormat("dd-MMM-yyyy", Locale.ENGLISH);

	    String dateInString = "7-Jun-2013";
	    Date date = formatter.parse(dateInString);
	    allocation.setId(1L);
	    allocation.setAllocationStartDate(date);
	    allocation.setAllocationEndDate(date);
	    allocation.setPercentageOfAllocation(100l);
	    allocation.setSubAllocationType(SubAllocationType.CENTRALBENCH);
	    allocation.setAllocationType(AllocationType.NONBILLABLE);
	    allocation.setProjectRole("Developer");
	    Project project = new Project();
	    project.setProjectId("P00012");
	    project.setShortName("ABC");
	    Account account = new Account();
	    account.setAccountId("Acc001");
	    account.setName("XYZ");
	    project.setAccount(account);
	    allocation.setProject(project);

	    // Act
	    PresentAllocationDto result = employeeService.buildPresentAllocationObject(allocation);

	    // Assert
	    assertNotNull(result);
	    assertEquals("1", result.getId().toString());
	    assertEquals("ABC", result.getProjectName());
	    assertEquals("P00012", result.getProjectId());
	    assertEquals("XYZ", result.getAccountName());
	    assertEquals("Acc001", result.getAccountId());
	    assertEquals(date, result.getStartDate());
	    assertEquals(date, result.getEndDate());
	    assertEquals("100", result.getPercentOfAllocation().toString());
	    assertEquals("Non Billable", result.getAllocationType().toString());
	    assertEquals("Central Bench", result.getSubAllocationType().toString());
	    assertEquals("Developer", result.getRole());
	}

	@Test
	@DisplayName("Test for FindAllEmployee")
	void testFindAllEmployee() throws ParseException {
	    // Create some test data
	    Employee employee1 = new Employee();
	    employee1.setEmployeeId("123");
	    employee1.setFirstName("John");
	    employee1.setLastName("Doe");
	    employee1.setDbStatus(CommonStatus.ACTIVE);
	    employee1.setCreatedOn(new Date());
	    employeeRepository.save(employee1);

	    // Call the method being tested
	    List<EmployeeListProjection> result = employeeService.findAllEmployee();

	    // Verify that the result is not null
	    assertNotNull(result);

	    // Verify that the size of the result matches the number of employees in the database
//	    assertEquals(1, result.size());
//
//	    // Verify that the first employee in the result matches the test data
//	    EmployeeListProjection employeeProjection = result.get(0);
//	    assertEquals("123", employeeProjection.getEmployeeId());
//	    assertEquals("John", employeeProjection.getFirstName());
//	    assertEquals("Doe", employeeProjection.getLastName());
//	    assertEquals("ACTIVE", employeeProjection.getStatus());
	    // ... add more assertions for other fields
	}

	@Test
	@DisplayName("Save Allocation Details ")
	void SaveAllocationDetails() throws Throwable {
		Employee employee = buildEmployeeObject2();

		AllocationHistory allocationHistory = AllocationHistory.builder().employeeId(employee.getEmployeeId()).build();

		Project project = buildProject("PROO1");
		lenient().when(projectRepository.findFirstByShortName("Corporate Bench")).thenReturn(project);

		lenient().when(allocationHistoryRepository.save(allocationHistory)).thenReturn(allocationHistory);

		employeeService.saveAllocationDetails(employee, testAuEmployeeId, testRemark, testAPIName, testAuEmployeeId);
	}
	@Test
	@DisplayName("Save Allocation DetailsTest")
	void testSaveAllocationDetails() throws Throwable {
	    // Create a new Employee object with dummy data
		Employee employee = buildEmployeeObject2();
		AllocationHistory allocationHistory = AllocationHistory.builder().employeeId(employee.getEmployeeId()).build();

	    // Mock the ProjectRepository to return a project with the short name "Corporate Bench"
	    Project project = new Project();
	    project.setActualStartDate(new Date());
	    project.setActualEndDate(new Date());
	    ProjectRepository projectRepository = Mockito.mock(ProjectRepository.class);
//	    Mockito.when(projectRepository.findFirstByShortName("Corporate Bench")).thenReturn(project);

	    // Mock the AllocationHistoryRepository to verify that save() method is called with the expected AllocationHistory object
	    AllocationHistoryRepository allocationHistoryRepository = Mockito.mock(AllocationHistoryRepository.class);
//	    ArgumentCaptor<AllocationHistory> argument = ArgumentCaptor.forClass(AllocationHistory.class);

	    // Call the method being tested
//	    EmployeeService employeeService = new EmployeeService(projectRepository, allocationHistoryRepository);
	    employeeService.saveAllocationDetails(employee, "AU123", "Test remark", "Test API", "UUID123");

//		employeeService.saveAllocationDetails(employee, testAuEmployeeId, testRemark, testAPIName, testAuEmployeeId);

	}

	@Test
	@DisplayName("edit Allocation Details ")
	void editAllocationDetails() throws Throwable {
		Employee employee = buildEmployeeObject2();

		Date effectiveDate = new SimpleDateFormat("yyyy-MM-dd").parse("2025-01-01");
		AllocationHistory allocationHistory = AllocationHistory.builder().effectiveDate(effectiveDate)
				.employeeId(employee.getEmployeeId()).build();

		Project project = buildProject("PROO1");

		lenient().when(allocationHistoryRepository.findFirstByEmployeeIdOrderByCreatedOnDesc(employee.getEmployeeId()))
				.thenReturn(allocationHistory);
		lenient().when(projectRepository.findFirstByShortName("Corporate Bench")).thenReturn(project);

		lenient().when(allocationHistoryRepository.save(allocationHistory)).thenReturn(allocationHistory);

		employeeService.editAllocationDetails(employee, testAuEmployeeId, testRemark, testAPIName, testAuEmployeeId);
	}

	@Test
	@DisplayName("edit Allocation Details:EffectiveDate equal ")
	void editAllocationDetailsEffDateEqual() throws Throwable {
		Employee employee = buildEmployeeObject4();

		Date effectiveDate = new SimpleDateFormat("yyyy-MM-dd").parse("2026-01-01");
		AllocationHistory allocationHistory = AllocationHistory.builder().effectiveDate(effectiveDate)
				.employeeId(employee.getEmployeeId()).build();

		Project project = buildProject("PROO1");

		lenient().when(allocationHistoryRepository.findFirstByEmployeeIdOrderByCreatedOnDesc(employee.getEmployeeId()))
				.thenReturn(allocationHistory);
		lenient().when(projectRepository.findFirstByShortName("Corporate Bench")).thenReturn(project);

		lenient().when(allocationHistoryRepository.save(allocationHistory)).thenReturn(allocationHistory);

		employeeService.editAllocationDetails(employee, testAuEmployeeId, testRemark, testAPIName, testAuEmployeeId);
	}

	private Employee buildEmployeeObject2() throws Throwable {

		Date dateOfJoin = new SimpleDateFormat("yyyy-MM-dd").parse("2026-01-01");
		Date effectiveDate = new SimpleDateFormat("yyyy-MM-dd").parse("2023-04-01");
		List<EmployeeCertificate> employeeCertificateList = new ArrayList<>();
		EmployeeCertificate cert = EmployeeCertificate.builder().id(1l).certificateName("SCJP").build();
		employeeCertificateList.add(cert);
		List<VisaDetails> visaDetailsList = new ArrayList<>();
		VisaDetails visa = VisaDetails.builder().id(1l).visaCountry("ABC").visaType("sd").expiryDate(dateOfJoin).build();
		visaDetailsList.add(visa);
		Employee employee = Employee.builder().employeeId("E232323").lastName("user").designation("manager")
				.dateOfJoin(dateOfJoin).effectiveDate(effectiveDate).firstName("Ravi").middleName("sdfsfd").roleId(6)
				.officeLocation("J&K").email("test.user@gmail.com").education("BE").status(EmployeeStatus.ACTIVE)
				.dbStatus(CommonStatus.ACTIVE).certificates(employeeCertificateList).visaDetails(visaDetailsList).uploadPicture("sample.jpeg")
				.uploadResume("sampleFile.pdf").deployable(100l).ga(0l).oh(0l).build();

		return employee;
	}

	private Employee buildEmployeeObject4() throws Throwable {

		Date dateOfJoin = new SimpleDateFormat("yyyy-MM-dd").parse("2026-01-01");
		Date effectiveDate = new SimpleDateFormat("yyyy-MM-dd").parse("2026-01-01");
		List<EmployeeCertificate> employeeCertificateList = new ArrayList<>();
		EmployeeCertificate cert = EmployeeCertificate.builder().id(1l).certificateName("SCJP").build();
		employeeCertificateList.add(cert);
		List<VisaDetails> visaDetailsList = new ArrayList<>();
		VisaDetails visa = VisaDetails.builder().id(1l).visaCountry("ABC").visaType("sd").expiryDate(dateOfJoin).build();
		visaDetailsList.add(visa);
		Employee employee = Employee.builder().employeeId("E232323").lastName("user").designation("manager")
				.dateOfJoin(dateOfJoin).effectiveDate(effectiveDate).firstName("Ravi").middleName("sdfsfd").roleId(6)
				.officeLocation("J&K").email("test.user@gmail.com").education("BE").status(EmployeeStatus.ACTIVE)
				.dbStatus(CommonStatus.ACTIVE).certificates(employeeCertificateList).visaDetails(visaDetailsList).uploadPicture("sample.jpeg")
				.uploadResume("sampleFile.pdf").deployable(100l).ga(0l).oh(0l).build();

		return employee;
	}

	private Employee buildEmployeeObject3() throws Throwable {

		Date dateOfJoin = new SimpleDateFormat("yyyy-MM-dd").parse("2022-01-01");
		Date effectiveDate = new SimpleDateFormat("yyyy-MM-dd").parse("2023-04-01");
		List<EmployeeCertificate> employeeCertificateList = new ArrayList<>();
		EmployeeCertificate cert = EmployeeCertificate.builder().id(1l).certificateName("SCJP").build();
		employeeCertificateList.add(cert);
		List<VisaDetails> visaDetailsList = new ArrayList<>();
		VisaDetails visa = VisaDetails.builder().id(1l).visaCountry("ABC").visaType("sd").expiryDate(dateOfJoin).build();
		visaDetailsList.add(visa);
		Employee employee = Employee.builder().employeeId("E232323").lastName("user").designation("manager")
				.dateOfJoin(dateOfJoin).effectiveDate(effectiveDate).firstName("Ravi").middleName("sdfsfd").roleId(6)
				.officeLocation("J&K").email("test.user@gmail.com").education("BE").status(EmployeeStatus.ACTIVE)
				.dbStatus(CommonStatus.ACTIVE).certificates(employeeCertificateList).visaDetails(visaDetailsList).uploadPicture("sample.jpeg")
				.uploadResume("sampleFile.pdf").deployable(100l).ga(0l).oh(0l).remark("Test").build();

		return employee;
	}

	private EmployeeDto buildEmployeeDtoObject3() throws Throwable {

		Date dateOfJoin = new SimpleDateFormat("yyyy-MM-dd").parse("2022-04-01");
		Date effectiveDate = new SimpleDateFormat("yyyy-MM-dd").parse("2023-04-01");
		List<CertificateDto> employeeCertificateList = new ArrayList<>();
		CertificateDto cert = CertificateDto.builder().id(1l).certificateName("SCJP").build();
		employeeCertificateList.add(cert);
		List<VisaDetailsDto> visaDetailsList = new ArrayList<>();
		VisaDetailsDto visa = VisaDetailsDto.builder().id(1l).visaCountry("ABC").visaType("sd").expiryDate(dateOfJoin).build();
		visaDetailsList.add(visa);
		List<EmployeeCompetencyDto> skillsDtoList = buildEmployeeCompetencyDtoListObject();

		EmployeeDto dto = EmployeeDto.builder().employeeId("E232323").firstName("Ravi").middleName("s")
				.lastName("sdfsfd").roleId(6l).designation("manager").dateOfJoin(dateOfJoin).departmentName("admin")
				.phoneNumber("1232131").officeLocation("J&K").reportingTo("E001").reportingManager("test manager")
				.resourceType("Contractual").email("test.user@gmail.com").education("BE")
				.status(EmployeeStatus.ACTIVE).uploadPicture("sample.jpeg").uploadResume("sampleFile.pdf")
				.certificates(employeeCertificateList).visas(visaDetailsList).deployable(100l).remark("Test").build();

		return dto;
	}

	@Test
	@DisplayName("buildEmployeeCompetencyObject")
	void buildEmployeeCompetencyObject() throws Throwable {

		Employee employee = buildEmployeeObject3();
		EmployeeCompetency employeeCompetency = EmployeeCompetency.builder().name("Test").build();
		EmployeeCompetencyDto competencyDto = EmployeeCompetencyDto.builder().name("Test").build();

		when(employeeCompetencyRepository.existsByNameAndEmployeeId("Test", employee.getEmployeeId())).thenReturn(true);
		when(employeeCompetencyRepository.findByNameAndEmployeeId(competencyDto.getName(), employee.getEmployeeId()))
				.thenReturn(employeeCompetency);
		employeeService.buildEmployeeCompetencyObject(competencyDto, employee);
	}
	@Test
	@DisplayName("buildEmployeeCompetencyObjectFailTest")
	void buildEmployeeCompetencyObjectFailTest() throws Throwable {

		Employee employee = buildEmployeeObject3();
		EmployeeCompetency employeeCompetency = EmployeeCompetency.builder().name("Test").build();
		EmployeeCompetencyDto competencyDto = EmployeeCompetencyDto.builder().name("Test").build();

		when(employeeCompetencyRepository.existsByNameAndEmployeeId("Test", employee.getEmployeeId())).thenReturn(false);
		employeeCompetency = new EmployeeCompetency();
        employeeCompetency.setCompetencyId(competencyDto.getId());
        employeeCompetency.setEmployeeId(employee.getEmployeeId());
        employeeCompetency.setName(competencyDto.getName());
		employeeService.buildEmployeeCompetencyObject(competencyDto, employee);
	}
	@Test
	@DisplayName("BuildEmployeeCompetencyObjectNew")
	public void BuildEmployeeCompetencyObjectNew() throws Throwable {
	    // Create a test employee
	    Employee employee = buildEmployeeObject3();
	    //EmployeeCompetency_new
	    EmployeeCompetency_new employeeCompetency =EmployeeCompetency_new.builder().id(1l)
	    .competencyId(1l)
	    .employeeId("E2324")
	    .name("Java Programming")
	    .Experience_Months(6l)
	    .Experience_Years(1l)
	    .competencySet(CompetencySet.PRIMARY)
	    .competencyType(CompetencyType.TECHNICAL)
	    .catagory("programming")
	    .subskill("Spring Framework").build();
	    // Create a test competency DTO
	    EmployeeCompetency_NewDto competencyDto =EmployeeCompetency_NewDto.builder().id(1l)
	    .empComId(1l)
	    .name("Java Programming")
	    .experienceMonths(6l)
	    .experienceYears(1l)
	    .competencySet(CompetencySet.PRIMARY.toString())
	    .competencyType(CompetencyType.TECHNICAL.toString())
	    .subskill("Spring Framework").build();

	    // Create a test competency
	    Competency_new competency_new = new Competency_new();
	    competency_new.setId(1l);
	    competency_new.setName("Java Programming");
	    competency_new.setCatagory("programming");

	    // Mock the competency repository
	    when(competency_newRepository.getById(1l)).thenReturn(competency_new);

	    // Mock the employee competency repository
	    lenient().when(employeeCompetencyRepository.existsByNameAndEmployeeId(competencyDto.getName(), employee.getEmployeeId())).thenReturn(true);
	    lenient().when(employeeCompetency_NewRepository.findByIdAndEmployeeId(competencyDto.getEmpComId(), employee.getEmployeeId())).thenReturn(employeeCompetency);
	    employeeCompetency = new EmployeeCompetency_new();
	    employeeCompetency.setExperience_Months(competencyDto.getExperienceMonths());
        employeeCompetency.setExperience_Years(competencyDto.getExperienceYears());
        employeeCompetency.setName(competencyDto.getName());
        employeeCompetency.setCompetencyId(competencyDto.getId());
        employeeCompetency.setCompetencySet(CompetencySet.valueOf(CommonUtils.capitalizeStringRemoveSpace(competencyDto.getCompetencySet())));
        employeeCompetency.setCompetencyType(CompetencyType.valueOf(CommonUtils.capitalizeStringRemoveSpace(competencyDto.getCompetencyType())));
        employeeCompetency.setCatagory(competencyDto.getCatagory());
        employeeCompetency.setSubskill(competencyDto.getSubskill());

        employeeService.buildEmployeeCompetencyObjectNew(competencyDto, employee);
	}
	
	
	@Test
    @DisplayName("checkExistsCompetency by id ")
	void deleteEmployeeCompetencyTest()
	{
		when(employeeCompetencyRepository.existsById(4l)).thenReturn(false);	
		//employeeService.deleteCompetency(4l);
	
		
		employeeService.checkEmployeeCompetency(4l);
//		verify(employeeCompetencyRepository,times(1)).deleteById(4l);
		
	}
	
	
	@Test
    @DisplayName("delete employeeCompetency by id ")
	void deleteEmployeeCompetency1Test()
	{
		
List<EmployeeCompetencyAttribute> attr= new ArrayList<>();
EmployeeCompetencyAttribute att=EmployeeCompetencyAttribute.builder().competencyAttributeId(1L).employeeCompetency(4L).build();
attr.add(att);

       Optional<EmployeeCompetency> expectedCompetency = Optional.of(buildEmployeeCompetencyDtoObject());
       lenient().when(employeeCompetencyAttributeRepository.findAllByEmployeeCompetency(4L)).thenReturn(attr);
       doNothing().when(employeeCompetencyAttributeRepository).deleteById(attr.get(0).getId());

		when(employeeCompetencyRepository.findById(4L)).thenReturn(expectedCompetency);

		doNothing().when(employeeCompetencyRepository).deleteById(4L);
		
		
		
		employeeService.deleteCompetency(4L, testAuEmployeeId);
		
		verify(employeeCompetencyRepository,times(1)).deleteById(4L);
		
	}
	
	
	@Test
    @DisplayName("Display CompetencyByName ")
	void  getCompetencyByNameTest()
	{
		
		Optional<EmployeeCompetency> expectedCompetency = Optional.of(buildEmployeeCompetencyDtoObject());
		EmployeeCompetencyDto expectedDto =buildEmployeeCompetencyDtoDtoObject();
		List<EmployeeCompetencyAttribute> attr= new ArrayList<>();
		EmployeeCompetencyAttribute att=EmployeeCompetencyAttribute.builder().competencyAttributeId(1l).employeeCompetency(4l).build();
		attr.add(att);	
		List<AttributeDto> attributes = new ArrayList<>();
		
		
		when(employeeCompetencyAttributeRepository.findAllByEmployeeCompetency(3l)).thenReturn(attr);
		
		 when(employeeCompetencyRepository.findById(3l)).thenReturn(expectedCompetency);
		 when(modelMapper.map(Mockito.any(), Mockito.any())).thenReturn(expectedDto);
		 
		 EmployeeCompetencyDto actualObject=employeeService.getEmployeeCompetency(3l);
				 
		 Assertions.assertThat(actualObject).isNotNull();
		 Assertions.assertThat(expectedDto.getName()).isEqualTo(actualObject.getName());
		
		
	}
	
	@Test
    @DisplayName("Display EmployeeCompetencyNewById ")
	void  getEmpoyeeCompetencyNewByNameTest()
	{
		
//		Optional<EmployeeCompetency> expectedCompetency = Optional.of(buildEmployeeCompetencyDtoObject());
		List<EmployeeCompetency_new>  expectedCompetency= new ArrayList<>();
		EmployeeCompetency_new expectedCompetency1=buildEmployeeCompetencyNewList();
		EmployeeCompetency_NewDto expectedDto =buildEmployeeCompetencyNewDto();
		expectedCompetency.add(expectedCompetency1);	
		
		 when(employeeCompetency_NewRepository.findByEmployeeId("E2217")).thenReturn(expectedCompetency);
		 when(modelMapper.map(Mockito.any(), Mockito.any())).thenReturn(expectedDto);
		 
		 List<EmployeeCompetency_NewDto> actualObject=employeeService.getEmployeeCompetencyNewById("E2217");
				 
		 Assertions.assertThat(actualObject).isNotNull();
//		 Assertions.assertThat(expectedDto.getName()).isEqualTo(actualObject.toString());
		
		
	}
	
	@Test
    @DisplayName("checkExistsCompetency by id ")
	void deleteEmployeeCompetencyNewTest()
	{
		when(employeeCompetency_NewRepository.existsById(4l)).thenReturn(false);	
		//employeeService.deleteCompetency(4l);
	
		
		employeeService.checkEmployeeCompetencyNew(4l);
//		verify(employeeCompetencyRepository,times(1)).deleteById(4l);
		
	}
	
	@Test
    @DisplayName("delete employeeCompetency by id ")
	void deleteEmployeeCompetencyNew1Test()
	{
		
       Optional<EmployeeCompetency_new> expectedCompetency = Optional.of(buildEmployeeCompetency_newDtoObject());


		when(employeeCompetency_NewRepository.findById(4L)).thenReturn(expectedCompetency);

		doNothing().when(employeeCompetency_NewRepository).deleteById(4L);
		
		
		
		employeeService.deleteCompetencyNew(4L, testAuEmployeeId);
		
		verify(employeeCompetency_NewRepository,times(1)).deleteById(4L);
		
	}
	
	private EmployeeCompetency_new buildEmployeeCompetency_newDtoObject() {

		EmployeeCompetency_new competency = EmployeeCompetency_new.builder().id(3l).name("JAVA").build();
		return competency;
	}
	
	private EmployeeCompetency_NewDto buildEmployeeCompetency_NewDto() {
		EmployeeCompetency_NewDto dto = EmployeeCompetency_NewDto.builder().id(3l).name("JAVA").build();
		return dto;
	}
	private List<EmployeeCompetency_new> buildEmployeeCompetencyNewListObject() {

		EmployeeCompetency_new obj1 = EmployeeCompetency_new.builder().id(1l).competencyId(1l).employeeId("E232324")
				.name("JAVA").build();
		EmployeeCompetency_new obj2 = EmployeeCompetency_new.builder().id(2l).competencyId(3l).employeeId("E232324")
				.name("python").build();

		List<EmployeeCompetency_new> list = new ArrayList<>();
		list.add(obj1);
		list.add(obj2);
		return list;
	}
	private Competency_new buildCompetency_NewObject() {

		Competency_new competency = Competency_new.builder().id(3l).name("JAVA").build();
		return competency;
	}

	@Test
	@DisplayName("findAllEmployeeWithPagination Test Success")
	void findAllEmployeeWithPaginationSuccessTest() throws Throwable{
		Integer inactiveEmployee = 1;
		Integer offset = 0;
		Integer pageSize = 10;

		Pageable pageable = PageRequest.of(offset, pageSize);
		Page<Employee> employeePage = fakeEmployeePage();
		EmployeeListProjection employeeListProjection = fakeEmployeeListProjection();

		doReturn(employeePage).when(employeeRepository).findAllEmployeePaginated(CommonStatus.ACTIVE, pageable);
		when(modelMapper.map(Mockito.any(Employee.class), Mockito.any())).thenReturn(employeeListProjection);
		doReturn(Collections.<ResourceAllocation>emptyList()).when(resourceAllocationRepository)
				.findByEmployeeAndAllocationStartDateLessThanEqualAndAllocationEndDateGreaterThanEqualOrderByCreatedOnDesc(Mockito.any(), Mockito.any(), Mockito.any());

		//doReturn(Collections.<EmployeeCompetency_new>emptyList()).when(employeeCompetency_NewRepository)
		//		.findAllByEmployeeIdOrderByCreatedOnAsc(Mockito.any());

		Employee manager = Employee.builder().firstName("Subhash").lastName("Mishra").employeeId("E25672").build();
		doReturn(manager).when(employeeRepository).getById(manager.getEmployeeId());

		Employee fakeEmployee = fakeEmployee();
		doReturn(fakeEmployee).when(employeeRepository).getById(fakeEmployee.getEmployeeId());



		Page<EmployeeListProjection> pageEmployeeListProjection = employeeService.findAllEmployeeWithPagination(inactiveEmployee, offset, pageSize);

		Assertions.assertThat(pageEmployeeListProjection).isNotNull();
		Assertions.assertThat(pageEmployeeListProjection).isNotEmpty();

	}

	@Test
	@DisplayName("findActiveEmployeeWithPagination Test Success")
	void findActiveEmployeeWithPaginationSuccessTest() throws Throwable{
		Integer inactiveEmployee = 0;
		Integer offset = 0;
		Integer pageSize = 10;

		Pageable pageable = PageRequest.of(offset, pageSize);
		Page<Employee> employeePage = fakeEmployeePage();
		EmployeeListProjection employeeListProjection = fakeEmployeeListProjection();

		doReturn(employeePage).when(employeeRepository).findActiveEmployeePaginated(CommonStatus.ACTIVE, pageable);
		when(modelMapper.map(Mockito.any(Employee.class), Mockito.any())).thenReturn(employeeListProjection);
		doReturn(Collections.<ResourceAllocation>emptyList()).when(resourceAllocationRepository)
				.findByEmployeeAndAllocationStartDateLessThanEqualAndAllocationEndDateGreaterThanEqualOrderByCreatedOnDesc(Mockito.any(), Mockito.any(), Mockito.any());

		//doReturn(Collections.<EmployeeCompetency_new>emptyList()).when(employeeCompetency_NewRepository)
		//		.findAllByEmployeeIdOrderByCreatedOnAsc(Mockito.any());

		Employee manager = Employee.builder().firstName("Subhash").lastName("Mishra").employeeId("E25672").build();
		doReturn(manager).when(employeeRepository).getById(manager.getEmployeeId());

		Employee fakeEmployee = fakeEmployee();
		doReturn(fakeEmployee).when(employeeRepository).getById(fakeEmployee.getEmployeeId());



		Page<EmployeeListProjection> pageEmployeeListProjection = employeeService.findAllEmployeeWithPagination(inactiveEmployee, offset, pageSize);

		Assertions.assertThat(pageEmployeeListProjection).isNotNull();
		Assertions.assertThat(pageEmployeeListProjection).isNotEmpty();

	}

	@Test
	@DisplayName("findAllEmployeeWithPagination Null Test")
	void findAllEmployeeWithPaginationNullTest() throws Throwable{
		Integer inactiveEmployee = 1;
		Integer offset = 0;
		Integer pageSize = 10;

		Pageable pageable = PageRequest.of(offset, pageSize);
		doReturn(null).when(employeeRepository).findAllEmployeePaginated(CommonStatus.ACTIVE, pageable);

		try {
			employeeService.findAllEmployeeWithPagination(inactiveEmployee, offset, pageSize);
		} catch (Exception ex) {

		}

	}

	@Test
	@DisplayName("findAllEmployeeWithPagination Second Null Test")
	void findAllEmployeeWithPaginationSecondNullTest() throws Throwable{
		Integer inactiveEmployee = 1;
		Integer offset = 0;
		Integer pageSize = 10;

		Pageable pageable = PageRequest.of(offset, pageSize);
		Page<Employee> employeePage = fakeEmployeePage();
		//EmployeeListProjection employeeListProjection = null;//fakeEmployeeListProjection();

		doReturn(employeePage).when(employeeRepository).findAllEmployeePaginated(CommonStatus.ACTIVE, pageable);

		when(modelMapper.map(Mockito.any(Employee.class), Mockito.any())).thenReturn(null);


		try {
			employeeService.findAllEmployeeWithPagination(inactiveEmployee, offset, pageSize);
		} catch (Exception ex) {

		}

	}

	@Test
	@DisplayName("searchEmployeeWithPagination Test Success")
	void searchEmployeeWithPaginationTest() throws Throwable{
		EmployeeSearchPaginatedDto employeeSearchPaginatedDto = EmployeeSearchPaginatedDto.builder()
				.keyWord("Hitesh")
				.offset(0)
				.pageSize(10)
				.build();

		Integer offset = 0;
		Integer pageSize = 10;

		Pageable pageable = PageRequest.of(offset, pageSize);
		Page<Employee> employeePage = fakeEmployeePage();
		EmployeeListProjection employeeListProjection = fakeEmployeeListProjection();

		doReturn(employeePage).when(employeeRepository).searchEmployees(EmployeeStatus.ACTIVE, "Hitesh", pageable);


		when(modelMapper.map(Mockito.any(Employee.class), Mockito.any())).thenReturn(employeeListProjection);
		doReturn(Collections.<ResourceAllocation>emptyList()).when(resourceAllocationRepository)
				.findByEmployeeAndAllocationStartDateLessThanEqualAndAllocationEndDateGreaterThanEqualOrderByCreatedOnDesc(Mockito.any(), Mockito.any(), Mockito.any());

		// doReturn(Collections.<EmployeeCompetency_new>emptyList()).when(employeeCompetency_NewRepository)
			//	.findAllByEmployeeIdOrderByCreatedOnAsc(Mockito.any());

		Employee manager = Employee.builder().firstName("Subhash").lastName("Mishra").employeeId("E25672").build();
		doReturn(manager).when(employeeRepository).getById(manager.getEmployeeId());

		Employee fakeEmployee = fakeEmployee();
		doReturn(fakeEmployee).when(employeeRepository).getById(fakeEmployee.getEmployeeId());




		Page<EmployeeListProjection> pageEmployeeListProjection = employeeService.searchEmployeeWithPagination(employeeSearchPaginatedDto);

		Assertions.assertThat(pageEmployeeListProjection).isNotNull();
		Assertions.assertThat(pageEmployeeListProjection).isNotEmpty();

	}

	@Test
	@DisplayName("searchEmployeeWithPagination null test")
	void searchEmployeeWithPaginationNullTest() throws Throwable{
		EmployeeSearchPaginatedDto employeeSearchPaginatedDto = EmployeeSearchPaginatedDto.builder()
				.keyWord("Hitesh")
				.offset(0)
				.pageSize(10)
				.build();

		Integer offset = 0;
		Integer pageSize = 10;

		Pageable pageable = PageRequest.of(offset, pageSize);
		Page<Employee> employeePage = fakeEmployeePage();

		doReturn(employeePage).when(employeeRepository).searchEmployees(EmployeeStatus.ACTIVE, "Hitesh", pageable);

		when(modelMapper.map(Mockito.any(Employee.class), Mockito.any())).thenReturn(null);

		try {
			employeeService.searchEmployeeWithPagination(employeeSearchPaginatedDto);
		} catch (Exception ex) {

		}

	}

	@Test
	@DisplayName("searchEmployeeWithPagination null second test")
	void searchEmployeeWithPaginationNullSecondTest() throws Throwable{
		EmployeeSearchPaginatedDto employeeSearchPaginatedDto = EmployeeSearchPaginatedDto.builder()
				.keyWord("Hitesh")
				.offset(0)
				.pageSize(10)
				.build();

		Integer offset = 0;
		Integer pageSize = 10;

		Pageable pageable = PageRequest.of(offset, pageSize);
		Page<Employee> employeePage = fakeEmployeePage();

		doReturn(null).when(employeeRepository).searchEmployees(EmployeeStatus.ACTIVE, "Hitesh", pageable);

		try {
			employeeService.searchEmployeeWithPagination(employeeSearchPaginatedDto);
		} catch (Exception ex) {

		}

	}


	private Page<Employee> fakeEmployeePage() {
		Integer offset = 0;
		Integer pageSize = 3;

		Pageable pageable = PageRequest.of(offset, pageSize);
		List<Employee> lstEmployee = new ArrayList<>();
		lstEmployee.add(
				fakeEmployee()
		);

		return new PageImpl(lstEmployee, pageable, 10);

	}

	private Employee fakeEmployee() {
		return Employee.builder()
				.employeeId("TRN184")
				.firstName("Hitesh")
				.lastName("Langer")
				.email("hitesh.langer@optimizeitsystems.com")
				.dateOfJoin(new Date(2021, 12, 23))
				.officeLocation("OITKOL")
				.designation("Graduate Trainee Engineer")
				.departmentName("Graduate Trainee")
				.status(EmployeeStatus.ACTIVE)
				.reportingTo("E25672")
				.build();
	}

	private EmployeeListProjection fakeEmployeeListProjection() {
		return EmployeeListProjection.builder()
				.employeeId("TRN184")
				.firstName("Hitesh")
				.lastName("Langer")
				.email("hitesh.langer@optimizeitsystems.com")
				.dateOfJoin(new Date(2021, 12, 23))
				.officeLocation("OITKOL")
				.designation("Graduate Trainee Engineer")
				.departmentName("Graduate Trainee")
				.status("0")
				.build();
	}
	@Test
	@DisplayName("Load Visa Details Test ")
	void loadVisaDetailsTest() {

		String id = "abc";
		List<VisaDetailsDto> visaDetailsDtoList = new ArrayList<>();
		VisaDetailsDto visaDetailsDto = VisaDetailsDto.builder().id(1l).visaCountry("ABC").visaType("sd").build();
		visaDetailsDtoList.add(visaDetailsDto);
		
		List<VisaDetails> visaDetailsList = new ArrayList<>();
		VisaDetails expectedVisaDetails = VisaDetails.builder().id(1l).visaCountry("ABC").visaType("sd").build();
		visaDetailsList.add(expectedVisaDetails);	
		
		when(visaDetailsRepository.findByEmpId(id)).thenReturn(visaDetailsList);
		when(modelMapper.map(expectedVisaDetails, VisaDetailsDto.class)).thenReturn(visaDetailsDto);
		
		List<VisaDetailsDto> response = employeeService.loadVisaDetails(id);
		
	}

	@Test
	void testAllocationPercentExceeds100_shouldCapAt100() {
		// Setup mock project and account
		Account account = new Account();
		account.setAccountId("1L");
		account.setName("Test Account");

		Project project = new Project();
		project.setProjectId("100L");
		project.setShortName("Test Project");
		project.setAccount(account);

		Project cbProject = new Project();
		cbProject.setProjectId("999L");
		cbProject.setShortName("Corporate bench");
		cbProject.setAccount(account);

		when(projectRepository.findByShortName("Corporate bench")).thenReturn(cbProject);

		// Setup allocation
		ResourceAllocation allocation = new ResourceAllocation();
		allocation.setId(1L);
		allocation.setProject(project);
		allocation.setPercentageOfAllocation(120L); // intentionally > 100
		allocation.setIs_active("Y");
		allocation.setProjectRole("Developer");
		allocation.setSubAllocationType(SubAllocationType.CENTRALBENCH); // not bench
		allocation.setAllocationType(AllocationType.BILLABLE);
		allocation.setAllocationStartDate(Date.from(LocalDate.of(2025, 8, 1)
				.atStartOfDay(ZoneId.systemDefault())
				.toInstant()));
		allocation.setAllocationEndDate(Date.from(LocalDate.of(2025, 8, 30)
				.atStartOfDay(ZoneId.systemDefault())
				.toInstant()));

		Employee employee = new Employee();
		employee.setEmployeeId("1L");

		List<ProjectHistoryDto> result = employeeService.loadEmployeeFutureAllocations(employee, List.of(allocation));

		// Assert
		assertEquals(1, result.size());
		ProjectHistoryDto dto = result.get(0);
		assertEquals("Allocation should be capped at 100%", 100L, dto.getPercentOfAllocation().longValue());
		assertEquals("Developer", dto.getRole());
		assertEquals("Allocation type mismatch", "BILLABLE", dto.getAllocationType().toUpperCase());



	}


}
