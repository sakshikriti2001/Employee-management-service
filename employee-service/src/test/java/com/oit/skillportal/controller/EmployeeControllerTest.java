package com.oit.skillportal.controller;


import java.io.Writer;
import java.text.SimpleDateFormat;
import java.util.*;


import com.oit.skillportal.dto.*;
import com.oit.skillportal.entity.EmployeeES;
import com.oit.skillportal.entity.ExcludedEmailForResume;
import com.oit.skillportal.repository.ExcludedEmailRepository;
import com.oit.skillportal.service.EmployeeESService;
import com.oit.skillportal.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;

import com.oit.skillportal.constants.EmployeeStatus;

import com.oit.skillportal.entity.Employee;
import com.oit.skillportal.enums.CommonStatus;
import com.oit.skillportal.repository.RoleRepository;


import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;

import static org.hamcrest.CoreMatchers.is;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;

@ExtendWith(MockitoExtension.class)
@WebMvcTest(EmployeeController.class)
@Tag("IntegrationTest")
@DisplayName("Employee Service Integration Tests")
class EmployeeControllerTest {

	
	@Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;
	
    @MockBean
    private EmployeeService employeeService;
    
    @MockBean
    UserService userService;
    
    @MockBean
    private RoleRepository roleRepository; 
    @MockBean
    private CompetencyService competencyService;

	@MockBean
	private UploadService storageService;

	@MockBean
	AuditTrailService auditTrailService;

	@MockBean
	private EmployeeESService employeeESService;

	@MockBean
	private ExcludedEmailRepository excludedEmailRepository;

	private ExcludedEmailForResume sampleEmail;
	@BeforeEach
	void setup() {
		sampleEmail = new ExcludedEmailForResume(1L, "test@example.com");
	}
//	@MockBean
//	private EmployeeController employeeController;

	private String testAuEmployeeId = "E25432";

	private final byte[] dummyDocBytes = "dummy-doc-content".getBytes();
	private final byte[] dummyPdfBytes = "dummy-pdf-content".getBytes();



	@Test
	@DisplayName("check HealthTest")
	void checkHealthTest() throws Throwable
	{
		String expected="Server is running 2.2.8";
	    String jsonString = JsonUtil.objectToJson(expected);
	    mockMvc.perform(
				   get("/api/employee/isServiceUp")
			        .contentType(MediaType.APPLICATION_JSON_VALUE)
			        .content(jsonString))
			    	.andExpect(status().isOk())
			    	.andExpect(jsonPath("$", is(expected))
	 
			        
				    );	
	   	
	}
	
	@Test
	@DisplayName("create new Employee: success")
	void saveEmployeeTest()  throws Throwable
	{
		  EmployeeDto employeeDto  =buildEmployeeDtoObject();
		
		 // String jsonString = JsonUtil.objectToJson(employeeDto);
		  String jsonString = objectMapper.writeValueAsString(employeeDto);
		  when(employeeService.checkEmployeeEmail("test.user@gmail.com")).thenReturn(false);
		  when(employeeService.checkEmployeeId("E232323")).thenReturn(false);
		  when(employeeService.checkEmployeeId(testAuEmployeeId)).thenReturn(true);
		  lenient().when(employeeService.saveEmpolyee(Mockito.any(EmployeeDto.class))).thenReturn(employeeDto);
		
		  
		  mockMvc.perform(
			  	     post("/api/employee/createEmployee/")
			  	     .accept(MediaType.APPLICATION_JSON_VALUE)
			        .contentType(MediaType.APPLICATION_JSON_VALUE)
			        .content(jsonString))
	                .andExpect(status().isOk())
	            	.andExpect(jsonPath("$.message", is("Employee created successfully"))
	            			);
	}
	
	@Test
	@DisplayName("create new Employee: email validation")
	void saveEmployeeEmailTest()  throws Throwable
	{
		  EmployeeDto employeeDto  =buildEmployeeDtoObject();
		
		 // String jsonString = JsonUtil.objectToJson(employeeDto);
		  String jsonString = objectMapper.writeValueAsString(employeeDto);
		  when(employeeService.checkEmployeeEmail("test.user@gmail.com")).thenReturn(true);
		  when(employeeService.checkEmployeeId("E232323")).thenReturn(false);
		  lenient().when(employeeService.saveEmpolyee(Mockito.any(EmployeeDto.class))).thenReturn(employeeDto);
		
		  
		  mockMvc.perform(
			  	     post("/api/employee/createEmployee/")
			  	     .accept(MediaType.APPLICATION_JSON_VALUE)
			        .contentType(MediaType.APPLICATION_JSON_VALUE)
			        .content(jsonString))
	                .andExpect(status().isOk())
	            	.andExpect(jsonPath("$.message", is("email already exists"))
	            			
	            			);
		  
		  
	}
	
	@Test
	@DisplayName("create new Employee: ID validation")
	void saveEmployeeIDTest()  throws Throwable
	{
		  EmployeeDto employeeDto  =buildEmployeeDtoObject();
		
		 // String jsonString = JsonUtil.objectToJson(employeeDto);
		  String jsonString = objectMapper.writeValueAsString(employeeDto);
		  when(employeeService.checkEmployeeEmail("test.user@gmail.com")).thenReturn(false);
		  when(employeeService.checkEmployeeId("E232323")).thenReturn(true);
		  lenient().when(employeeService.saveEmpolyee(Mockito.any(EmployeeDto.class))).thenReturn(employeeDto);
		
		  
		  mockMvc.perform(
			  	     post("/api/employee/createEmployee/")
			  	     .accept(MediaType.APPLICATION_JSON_VALUE)
			        .contentType(MediaType.APPLICATION_JSON_VALUE)
			        .content(jsonString))
	                .andExpect(status().isOk())
	            	.andExpect(jsonPath("$.message", is("employeeId already exists"))
	            			
	            			);
		  
		  
	}
	
	@Test
	@DisplayName("create new Employee: Fail")
	void saveEmployeeFailTest()  throws Throwable
	{
		  EmployeeDto employeeDto  =buildEmployeeDtoObject();
		
		 // String jsonString = JsonUtil.objectToJson(employeeDto);
		  String jsonString = objectMapper.writeValueAsString(employeeDto);
		  when(employeeService.checkEmployeeEmail("test.user@gmail.com")).thenReturn(false);
		  when(employeeService.checkEmployeeId("E232323")).thenReturn(false);
		  when(employeeService.checkEmployeeId(testAuEmployeeId)).thenReturn(true);
		  lenient().when(employeeService.saveEmpolyee(Mockito.any(EmployeeDto.class))).thenReturn(null);
		
		  
		  mockMvc.perform(
			  	     post("/api/employee/createEmployee/")
			  	     .accept(MediaType.APPLICATION_JSON_VALUE)
			        .contentType(MediaType.APPLICATION_JSON_VALUE)
			        .content(jsonString))
	                .andExpect(status().isOk())
	            	.andExpect(jsonPath("$.message", is("Error in creating employee"))
	            			
	            			);
		  
		  
	}

	@Test
	@DisplayName("create new Employee: allocation Above 100")
	void saveEmployeeAllocationcheckAbvTest()  throws Throwable
	{
		

		Date dateOfJoin = new SimpleDateFormat("yyyy-MM-dd").parse("2022-04-01");
		EmployeeDto employeeDto=EmployeeDto.builder().employeeId("E232323")
                .firstName("ravi").middleName("s").lastName("sdfsfd").roleId(6l).designation("manager")
                .dateOfJoin(dateOfJoin).departmentName("admin").phoneNumber("1232131").officeLocation("Mumbai")
                .reportingTo("E001").reportingManager("test manager").resourceType("Contractual")
                .email("test.user@gmail.com").education("BE").status(EmployeeStatus.ACTIVE)
                .deployable(100l).remark("rester").build();
		
		  //employeeDto.setGa(50l);
//		  employeeDto.setAuEmployeeId(testAuEmployeeId);
		 // String jsonString = JsonUtil.objectToJson(employeeDto);
		  String jsonString = objectMapper.writeValueAsString(employeeDto);
		  when(employeeService.checkEmployeeEmail("test.user@gmail.com")).thenReturn(false);
		  when(employeeService.checkEmployeeId("E232323")).thenReturn(false);
		  when(employeeService.checkEmployeeId(testAuEmployeeId)).thenReturn(true);
		  lenient().when(employeeService.saveEmpolyee(Mockito.any(EmployeeDto.class))).thenReturn(employeeDto);
		
		  
		  mockMvc.perform(
			  	     post("/api/employee/createEmployee/")
			  	     .accept(MediaType.APPLICATION_JSON_VALUE)
			        .contentType(MediaType.APPLICATION_JSON_VALUE)
			        .content(jsonString))
	                .andExpect(status().isOk())
	            	.andExpect(jsonPath("$.message", is("Valid user needs to be provided for Saving an Employee."))
	            			
	            			);
		  
		  
	}
	
	@Test
	@DisplayName("create new Employee: allocation below 100")
	void saveEmployeeAllocationcheckBelowTest()  throws Throwable
	{
		  EmployeeDto employeeDto  =buildEmployeeDtoObject();
		  employeeDto.setDeployable(25l);
		  employeeDto.setAuEmployeeId(testAuEmployeeId);
		 // String jsonString = JsonUtil.objectToJson(employeeDto);
		  String jsonString = objectMapper.writeValueAsString(employeeDto);
		  when(employeeService.checkEmployeeEmail("test.user@gmail.com")).thenReturn(false);
		  when(employeeService.checkEmployeeId("E232323")).thenReturn(false);
		  when(employeeService.checkEmployeeId(testAuEmployeeId)).thenReturn(true);
		  lenient().when(employeeService.saveEmpolyee(Mockito.any(EmployeeDto.class))).thenReturn(employeeDto);
		
		  
		  mockMvc.perform(
			  	     post("/api/employee/createEmployee/")
			  	     .accept(MediaType.APPLICATION_JSON_VALUE)
			        .contentType(MediaType.APPLICATION_JSON_VALUE)
			        .content(jsonString))
	                .andExpect(status().isOk())
	            	.andExpect(jsonPath("$.message", is("Employee created successfully"))
	            			
	            			);
		  
		  
	}
	@Test
	@DisplayName("delete  Employee: fail case")
	void deleteEmployeeFailTest() throws Throwable
	{
		
		  when( employeeService.deleteEmployee("E001", testAuEmployeeId)).thenReturn(false);
		  when(employeeService.checkEmployeeId(testAuEmployeeId)).thenReturn(true);
		  
			 mockMvc.perform(
					  	delete("/api/employee/deleteEmployee/E001/E25432")
				        .contentType(MediaType.APPLICATION_JSON_VALUE)
				          )
		                .andExpect(status().isOk())
		            	.andExpect(jsonPath("$.message", is("Error in deleting employee"))
		            			
		            			);
	}

	@Test
	void uploadResume_shouldReturnError_whenResumeDtoIsNull() throws Exception {
		mockMvc.perform(multipart("/api/employee/v2/upload/resume"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void uploadResume_shouldReturnError_whenResumeFileIsMissing() throws Exception {
		MockMultipartFile empty = new MockMultipartFile("file", "", "application/pdf", new byte[0]);

		mockMvc.perform(multipart("/api/employee/v2/upload/resume")
						.file(empty)
						.param("employeeId", "1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.message").value("Resume data cannot be null."));
	}

	@Test
	void uploadResume_shouldReturnError_whenFileFormatIsUnsupported() throws Exception {
		MockMultipartFile file = new MockMultipartFile("file", "resume.txt", "text/plain", "dummy".getBytes());

		mockMvc.perform(multipart("/api/employee/v2/upload/resume")
						.file(file)
						.param("employeeId", "1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.message").value("Unsupported format: Only .doc/.docx are allowed."));
	}


	@Test
	void uploadResume_shouldReturnInternalServerError_whenExceptionOccurs() throws Exception {
		MockMultipartFile file = new MockMultipartFile("file", "resume.doc", "application/msword", "data".getBytes());

		EmployeeDto employeeDto = new EmployeeDto();
		employeeDto.setEmployeeId("E26094");
		employeeDto.setUploadResume("old_resume.doc");

		when(employeeService.findEmployeeById(anyString())).thenReturn(employeeDto);
		when(storageService.uploadResume(anyString(), any())).thenReturn("https://s3.bucket/resume/resume.doc");
		when(employeeService.justUpdateEmployee(anyString(), anyString()))
				.thenThrow(new RuntimeException("DB down"));

		mockMvc.perform(multipart("/api/employee/v2/upload/resume")
						.file(file)
						.param("employeeId", "E26094"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.message").value("Internal server error while updating resume."));
	}


	@Test
	void uploadResume_shouldReturnSuccess_whenValidInput() throws Exception {
		MockMultipartFile file = new MockMultipartFile("file", "resume.doc", "application/msword", "data".getBytes());

		EmployeeDto employeeDto = new EmployeeDto();
		employeeDto.setEmployeeId("E26094");
		employeeDto.setUploadResume("old_resume.doc");

		Employee savedEmployee = new Employee();
		savedEmployee.setEmployeeId("E26094");

		when(employeeService.findEmployeeById(anyString())).thenReturn(employeeDto);
		when(storageService.uploadResume(anyString(), any())).thenReturn("https://s3.bucket/resume/resume.doc");
		when(employeeService.justUpdateEmployee(anyString(), anyString())).thenReturn(savedEmployee);

		mockMvc.perform(multipart("/api/employee/v2/upload/resume")
						.file(file)
						.param("employeeId", "E26094"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.message").value("File upload success"));

		verify(employeeESService).saveEmployeeToElasticSearch("E26094");
	}


	@Test
	@DisplayName("edit  Employee: fail")
	void editEmployeeFailTest() throws Throwable
	{
		  EmployeeDto employeeDto  =buildEmployeeDtoObject();
		 
		 // String jsonString = JsonUtil.objectToJson(employeeDto);
		  String jsonString = objectMapper.writeValueAsString(employeeDto);
		  when(employeeService.editEmpolyee(Mockito.any(EmployeeDto.class))).thenReturn(null);
		  when(employeeService.checkEmployeeId(testAuEmployeeId)).thenReturn(true);
		  
		  mockMvc.perform(
			  	     put("/api/employee/editEmployee/")
			  	     .accept(MediaType.APPLICATION_JSON_VALUE)
			        .contentType(MediaType.APPLICATION_JSON_VALUE)
			        .content(jsonString))
	                .andExpect(status().isOk())
	            	.andExpect(jsonPath("$.message", is("Error in modifying employee"))
	            			
	            			);
		
	}
//	@Test
//	@DisplayName("edit  Employee: remark validation")
//	void editEmployeeRemarkTest() throws Throwable
//	{
//		  EmployeeDto employeeDto  =buildEmployeeDtoObject();
//		  Employee employee =buildEmployeeObject();
//		  employeeDto.setRemark(null);
//		 // String jsonString = JsonUtil.objectToJson(employeeDto);
//		  String jsonString = objectMapper.writeValueAsString(employeeDto);
//		  when(employeeService.editEmpolyee(Mockito.any(EmployeeDto.class))).thenReturn(employee);
//		
//		  
//		  mockMvc.perform(
//			  	     put("/api/employee/editEmployee/")
//			  	     .accept(MediaType.APPLICATION_JSON_VALUE)
//			        .contentType(MediaType.APPLICATION_JSON_VALUE)
//			        .content(jsonString))
//	                .andExpect(status().isOk())
//	            	.andExpect(jsonPath("$.message", is("Remark cannot be null or blank"))
//	            			
//	            			);
//		
//	}
	
	
	@Test
	@DisplayName("edit  Employee: success")
	void editEmployeeSuccessTest() throws Throwable
	{
		  EmployeeDto employeeDto  =buildEmployeeDtoObject();
		  Employee employee =buildEmployeeObject();

		 // String jsonString = JsonUtil.objectToJson(employeeDto);
		  String jsonString = objectMapper.writeValueAsString(employeeDto);
		  when(employeeService.editEmpolyee(Mockito.any(EmployeeDto.class))).thenReturn(employee);
		  when(employeeService.checkEmployeeId(testAuEmployeeId)).thenReturn(true);
		  
		  mockMvc.perform(
			  	     put("/api/employee/editEmployee/")
			  	     .accept(MediaType.APPLICATION_JSON_VALUE)
			        .contentType(MediaType.APPLICATION_JSON_VALUE)
			        .content(jsonString))
	                .andExpect(status().isOk())
	            	.andExpect(jsonPath("$.message", is("Employee modified successfully"))
	            			
	            			);
		
	}
	@Test
	@DisplayName("edit  Employee: allocation abv 100%")
	void editEmployeeAllocatinFailTest() throws Throwable
	{
		
		 EmployeeDto employeeDto  =buildEmployeeDtoObject();
		 Employee employee =buildEmployeeObject();
		// employeeDto.setGa(50l);
		 // String jsonString = JsonUtil.objectToJson(employeeDto);
		  String jsonString = objectMapper.writeValueAsString(employeeDto);
		  when(employeeService.editEmpolyee(Mockito.any(EmployeeDto.class))).thenReturn(employee);
		
		  
		  mockMvc.perform(
			  	     put("/api/employee/editEmployee/")
			  	     .accept(MediaType.APPLICATION_JSON_VALUE)
			        .contentType(MediaType.APPLICATION_JSON_VALUE)
			        .content(jsonString))
	                .andExpect(status().isOk())
	            	.andExpect(jsonPath("$.message", is("Valid user needs to be provided for Edit of an Employee."))
	            			
	            			);
		
		
		
	}
	@Test
	@DisplayName("edit  Employee: allocation below 100%")
	void editEmployeeAllocatinBelowTest() throws Throwable
	{
		 EmployeeDto employeeDto  =buildEmployeeDtoObject();
		 Employee employee =buildEmployeeObject();
		 employeeDto.setDeployable(25l);
		 // String jsonString = JsonUtil.objectToJson(employeeDto);
		  String jsonString = objectMapper.writeValueAsString(employeeDto);
		  when(employeeService.editEmpolyee(Mockito.any(EmployeeDto.class))).thenReturn(employee);
		
		  
		  mockMvc.perform(
			  	     put("/api/employee/editEmployee")
			  	     .accept(MediaType.APPLICATION_JSON_VALUE)
			        .contentType(MediaType.APPLICATION_JSON_VALUE)
			        .content(jsonString))
	                .andExpect(status().isOk())
	            	.andExpect(jsonPath("$.message", is("Valid user needs to be provided for Edit of an Employee."))
	            			
	            			);
		
		
	}
	
	
	@Test
	@DisplayName("delete  Employee: success")
	void deleteEmployeeSuccessTest() throws Throwable
	{
		  when( employeeService.deleteEmployee("E001", testAuEmployeeId)).thenReturn(true);
		  when(employeeService.checkEmployeeId(testAuEmployeeId)).thenReturn(true);
		  
		 mockMvc.perform(
				  	delete("/api/employee/deleteEmployee/E001/E25432")
			        .contentType(MediaType.APPLICATION_JSON_VALUE)
			          )
	                .andExpect(status().isOk())
	            	.andExpect(jsonPath("$.message", is("Employee deleted successfully"))
	            			
	            			);
		
		
	}
	@Test
	@DisplayName("No content: Display  AllEmployee")
	void getAllEmployeeNoContentTest() throws Throwable
	{
		List<EmployeeListProjection> resultList =null;
				 
			   	 
			   	  String jsonString = JsonUtil.objectToJson(resultList);
				  when( employeeService.findAllEmployee()).thenReturn(resultList);
					 
					mockMvc.perform(
											  	     get("/api/employee/getAllEmployee")
											        .contentType(MediaType.APPLICATION_JSON_VALUE)
											        .content(jsonString))
					                                 .andExpect(status().isOk())
					                             	.andExpect(jsonPath("$.message", is("No Content"))
					                             			
					                             			);
					
	}
	@Test
	@DisplayName("Display  AllEmployee")
	void getAllEmployeeTest() throws Throwable
	{
		

		List<EmployeeListProjection> resultList =buildEmployeesList();
		 
	   	 
	   	  String jsonString = JsonUtil.objectToJson(resultList);
		  when( employeeService.findAllEmployee()).thenReturn(resultList);
			 
			mockMvc.perform(
									  	     get("/api/employee/getAllEmployee")
									        .contentType(MediaType.APPLICATION_JSON_VALUE)
									        .content(jsonString))
			                                 .andExpect(status().isOk())
			                             	.andExpect(jsonPath("$.data.data.[0].firstName", is("test1"))
			                             			
			                             			);
		
		
		
		
	}
	
	private List<EmployeeListProjection> buildEmployeesList() {


		EmployeeListProjection obj=EmployeeListProjection.builder().firstName("test1").lastName("user1").email("test1.user1@test.com").build();
		EmployeeListProjection obj2=EmployeeListProjection.builder().firstName("test1").lastName("user1").email("test1.user1@test.com").build();
		List<EmployeeListProjection> list=new ArrayList<>();
		list.add(obj2);list.add(obj);
		return list;
	}

	@Test
	@DisplayName("Display  EmployeeByID")
	void getEmployeeByIDTest() throws Throwable
	{
		EmployeeDto employeeDto =buildEmployeeDtoObject();
		 
	   	 
 	     String jsonString = JsonUtil.objectToJson(employeeDto);
		 when(employeeService.findEmployeeById("E232323")).thenReturn(employeeDto);
		 
		mockMvc.perform(
								  	     get("/api/employee//getEmployee/E232323")
								        .contentType(MediaType.APPLICATION_JSON_VALUE)
								        .content(jsonString))
		                                 .andExpect(status().isOk())
		                             	.andExpect(jsonPath("$.data.email", is("test.user@gmail.com"))
		                             			
		                             			);
	}
	
	
	@Test
	@DisplayName("No Content: Display  EmployeeByID")
	void getEmployeeByIDNoContentTest() throws Throwable
	{
		EmployeeDto employeeDto =null;
		 
   	 
  	     String jsonString = JsonUtil.objectToJson(employeeDto);
		 when(employeeService.findEmployeeById("EOO1")).thenReturn(employeeDto);
		 
		mockMvc.perform(
								  	     get("/api/employee/getEmployee/E001")
								        .contentType(MediaType.APPLICATION_JSON_VALUE)
								        .content(jsonString))
		                                 .andExpect(status().isOk())
		                             	.andExpect(jsonPath("$.message", is("No Content"))
		                             			
		                             			);
				                       
	}
	
	@Test
	@DisplayName("check EmployeeEmail")
	void checkEmployeeEmailTest() throws Throwable
	{
		when(employeeService.checkEmployeeEmail("test@gmail.com")).thenReturn(true);
		boolean expected=true;
		 String jsonString = JsonUtil.objectToJson(expected);	
		 mockMvc.perform(
			        get("/api/employee/checkEmployeeEmail/test@gmail.com")
			        .contentType(MediaType.APPLICATION_JSON_VALUE)
			        .content(jsonString)  ) 
	                .andExpect(status().isOk())
                     .andExpect(jsonPath("$.data", is(true))
		    		   );
	}
	
	
	@Test
	@DisplayName("check EmployeeId")
	void checkEmployeeIdTest() throws Throwable
	{
		when(employeeService.checkEmployeeId("E001")).thenReturn(true);
		boolean expected=true;
		 String jsonString = JsonUtil.objectToJson(expected);	
		 mockMvc.perform(
			        get("/api/employee/checkEmployeeId/E001")
			        .contentType(MediaType.APPLICATION_JSON_VALUE)
			        .content(jsonString)  ) 
	                .andExpect(status().isOk())
                     .andExpect(jsonPath("$.data", is(true))
		    		   );
		
		
		
		
	}
	@Test
	@DisplayName("Display skill by id ")
	void getSkillTest() throws Throwable
	{
		CompetencyDto skillDto = buildCompetencyDtoObject();
		 
   	 
   	    String jsonString = JsonUtil.objectToJson(skillDto);
		 when(competencyService.getCompetency(3l)).thenReturn(skillDto);
		 
		mockMvc.perform(
								  	     get("/api/employee/getCompetency/3")
								        .contentType(MediaType.APPLICATION_JSON_VALUE)
								        .content(jsonString))
		                                 .andExpect(status().isOk())
		                                 .andExpect(jsonPath("$.data.name", is("JAVA"))
		                             			
		                             			);
	}
	
	
	@Test
	@DisplayName("Display skill by id ")
	void getEmployeeSkillTest() throws Throwable
	{
		EmployeeCompetencyDto skillDto = buildEmployeeCompetencyDtoObject();
		 
   	 
   	    String jsonString = JsonUtil.objectToJson(skillDto);
		 when(employeeService.getEmployeeCompetency(3l)).thenReturn(skillDto);
		 
		mockMvc.perform(
								  	     get("/api/employee/getEmployeeCompetency/3")
								        .contentType(MediaType.APPLICATION_JSON_VALUE)
								        .content(jsonString))
		                                 .andExpect(status().isOk())
		                                 .andExpect(jsonPath("$.data.name", is("JAVA"))
		                             			
		                             			);
	}
	@Test
	@DisplayName("No Content: Display skill by id")
	void getSkillNoContentTest() throws Throwable
	{
		CompetencyDto skillDto =null;
		 
    	 
   	    String jsonString = JsonUtil.objectToJson(skillDto);
		 when(competencyService.getCompetency(3l)).thenReturn(skillDto);
		 
		mockMvc.perform(
								  	     get("/api/employee/getCompetency/3")
								        .contentType(MediaType.APPLICATION_JSON_VALUE)
								        .content(jsonString))
		                                 .andExpect(status().isOk())
		                             	.andExpect(jsonPath("$.message", is("No Content"))
		                             			
		                             			);
	}
	
	
	@Test
	@DisplayName("No Content: Display employee skill by id")
	void getSkillNoEmployeeContentTest() throws Throwable
	{
		EmployeeCompetencyDto skillDto =null;
		 
    	 
   	    String jsonString = JsonUtil.objectToJson(skillDto);
		 when(employeeService.getEmployeeCompetency(3l)).thenReturn(skillDto);
		 
		mockMvc.perform(
								  	     get("/api/employee/getEmployeeCompetency/3")
								        .contentType(MediaType.APPLICATION_JSON_VALUE)
								        .content(jsonString))
		                                 .andExpect(status().isOk())
		                             	.andExpect(jsonPath("$.message", is("No Content"))
		                             			
		                             			);
	}
	
	
	
	
	/** **/
	
	@Test
	@DisplayName("Display Skills")
	void getSkillsTest() throws Throwable
	{
     
		 CompetencyDto dto=buildCompetencyDtoObject();
		 List<CompetencyDto> list=new ArrayList<>();list.add(dto);
		 
   	     String jsonString = JsonUtil.objectToJson(list);
		 when(competencyService.getAllCompetency()).thenReturn(list);
		 
		 mockMvc.perform(
								  	     get("/api/employee/getAllCompetency")
								         .contentType(MediaType.APPLICATION_JSON_VALUE)
								         .content(jsonString))
		                                 .andExpect(status().isOk())
		                             	.andExpect(jsonPath("$.data.data.[0].name", is("JAVA"))
		                             			
		                             			);
	}
	
	@Test
	@DisplayName("No Content: Display Skills")
	void getSkillsNoContenTest() throws Throwable
	{
		 List<CompetencyDto> list=null;
		 
    	 
   	     String jsonString = JsonUtil.objectToJson(list);
		 when(competencyService.getAllCompetency()).thenReturn(list);
		 
		 mockMvc.perform(
								  	     get("/api/employee/getAllCompetency")
								        .contentType(MediaType.APPLICATION_JSON_VALUE)
								        .content(jsonString))
		                                 .andExpect(status().isOk())
		                             	.andExpect(jsonPath("$.message", is("No Content"))
		                             			
		                             			);
	}
	
	
	
	
	
	
	@Test
	@DisplayName("Display SkillsList")
	void getSkillsListTest() throws Throwable
	{
		CompetencyListDto obj= CompetencyListDto.builder().id(1l).name("java").build();
		List<CompetencyListDto> expectedList=new ArrayList<>();expectedList.add(obj);
	
		
		 String jsonString = JsonUtil.objectToJson(expectedList);
		 when(competencyService.getAllCompetencyList()).thenReturn(expectedList);
		
		 mockMvc.perform(
				 get("/api/employee/getAllCompetencyList")
		        .contentType(MediaType.APPLICATION_JSON_VALUE)
		        .content(jsonString))
		    	.andExpect(status().isOk())
		    	.andExpect(jsonPath("$.data.[0].name", is("java"))
		        
		        
			    );	
		 
		 
		
	}
	
	@Test
	@DisplayName("No Content: Display SkillsList")
	void getSkillsListNoContentTest() throws Throwable
	{
		
		List<CompetencyListDto> list=null;
		
		 String jsonString = JsonUtil.objectToJson(list);
		 when(competencyService.getAllCompetencyList()).thenReturn(list);
		
		mockMvc.perform(
		  	     get("/api/employee/getAllCompetencyList")
		        .contentType(MediaType.APPLICATION_JSON_VALUE)
		        .content(jsonString))
                .andExpect(status().isOk())
            	.andExpect(jsonPath("$.message", is("No Content"))
            			
            			);
		
		
		
	
	}
	
	@Test
	@DisplayName("Display AllAttributeNames")
	void getAllAttributeNamesTest() throws Throwable
	{
		List<String> attributes=buildSkillNamesArray();
		
		 String jsonString = JsonUtil.objectToJson(attributes);
		 when(competencyService.getAllAttributeNames()).thenReturn(attributes);
		
		mockMvc.perform(
		  	     get("/api/employee/getAllAttributeNames")
		        .contentType(MediaType.APPLICATION_JSON_VALUE)
		        .content(jsonString))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.data.[0]", is("java"))
       		        
          			
          		);
	}
	
	@Test
	@DisplayName("No Content: Display AllAttributeNames")
	void getAllAttributeNamesNoContentTest() throws Throwable
	{
		List<String> attributes=null;
		
		 String jsonString = JsonUtil.objectToJson(attributes);
		 when(competencyService.getAllAttributeNames()).thenReturn(attributes);
		
		mockMvc.perform(
		  	     get("/api/employee/getAllAttributeNames")
		        .contentType(MediaType.APPLICATION_JSON_VALUE)
		        .content(jsonString))
                .andExpect(status().isOk())
           	    .andExpect(jsonPath("$.message", is("No Content"))
           			
           		);
		
		
	}
	
	
	@Test
	@DisplayName("Display Skills")
	void getAllSkillNamesTest() throws Throwable
	{
		
        List<String> skills=buildSkillNamesArray();
		 
    	 
   	     String jsonString = JsonUtil.objectToJson(skills);
		 when(competencyService.getAllSkillNames()).thenReturn(skills);
		 
		mockMvc.perform(
								  	     get("/api/employee/getAllCompetencyNames")
								        .contentType(MediaType.APPLICATION_JSON_VALUE)
								        .content(jsonString))
		                                 .andExpect(status().isOk())
		                             	.andExpect(jsonPath("$.data.[2]", is("devops"))
		                             			
		                             			);
	}
	
	@Test
	@DisplayName("No Content : Display Skills")
	void getAllSkillNamesNoContentTest() throws Throwable
	{
		 List<String> skills=null;
		 
    	 
   	     String jsonString = JsonUtil.objectToJson(skills);
		 when(competencyService.getAllSkillNames()).thenReturn(skills);
		 
		mockMvc.perform(
								  	     get("/api/employee/getAllCompetencyNames")
								        .contentType(MediaType.APPLICATION_JSON_VALUE)
								        .content(jsonString))
		                                 .andExpect(status().isOk())
		                             	.andExpect(jsonPath("$.message", is("No Content"))
		                             			
		                             			);
	}

	@Test
	@DisplayName("Display Attributes")
	void getAttributesTest() throws Throwable
	{
		AttributeListDto attr1=AttributeListDto.builder().id(1l).name("corejava").maxScore(4.0).build();
		AttributeListDto attr2=AttributeListDto.builder().id(2l).name("python").maxScore(3.0).build();
		List<AttributeListDto> attributeList =new ArrayList<>();attributeList.add(attr1);attributeList.add(attr2);

    	 
   	     String jsonString = JsonUtil.objectToJson(attributeList);
		 when(competencyService.getAllAttributesList(3l)).thenReturn(attributeList);
		 
		mockMvc.perform(
								  	     get("/api/employee/getAttributesByCompetency/3")
								        .contentType(MediaType.APPLICATION_JSON_VALUE)
								        .content(jsonString))
		                                 .andExpect(status().isOk())
		                                 .andExpect(jsonPath("$.data.[1].name", is("python"))
		                             			
		                             			);
	}
	
	@Test
	@DisplayName("No Content:Display Attributes")
	void getAttributesNoContentTest() throws Throwable
	{
		
		List<AttributeListDto> attributeList=null;
		 
    	 
   	     String jsonString = JsonUtil.objectToJson(attributeList);
		 when(competencyService.getAllAttributesList(3l)).thenReturn(attributeList);
		 
		mockMvc.perform(
								  	     get("/api/employee/getAttributesByCompetency/3")
								        .contentType(MediaType.APPLICATION_JSON_VALUE)
								        .content(jsonString))
		                                 .andExpect(status().isOk())
		                             	.andExpect(jsonPath("$.message", is("No Content"))
		                             			
		                             			);
		
		
		
	}
	
	
	
	
	@Test
	@DisplayName("save new Competency")
	void saveCompetencyTest() throws Throwable
	{
		CompetencyDto skill =buildCompetencyDtoObject();
		String jsonString = JsonUtil.objectToJson(skill);
		when(
		   competencyService.checkCompetency("java")).thenReturn(false);
		when(competencyService.saveCompetency(Mockito.any(CompetencyDto.class))).thenReturn(skill);
		when(employeeService.checkEmployeeId(testAuEmployeeId)).thenReturn(true);

		mockMvc.perform(
		  	     post("/api/employee/createCompetency")
		        .contentType(MediaType.APPLICATION_JSON_VALUE)
		        .content(jsonString))
                .andExpect(status().isOk())
            	.andExpect(jsonPath("$.message", is("competency added successfully"))
            			
            			);
	
	
	}
	
	@Test
	@DisplayName("save new Competency:fail")
	void saveCompetencyFailTest() throws Throwable
	{
		
		CompetencyDto skill =buildCompetencyDtoObject();
		String jsonString = JsonUtil.objectToJson(skill);
		when(
		   competencyService.checkCompetency("java")).thenReturn(false);
		when(competencyService.saveCompetency(Mockito.any(CompetencyDto.class))).thenReturn(null);
		when(employeeService.checkEmployeeId(testAuEmployeeId)).thenReturn(true);

		mockMvc.perform(
				  post("/api/employee/createCompetency")
		        .contentType(MediaType.APPLICATION_JSON_VALUE)
		        .content(jsonString))
                .andExpect(status().isOk())
            	.andExpect(jsonPath("$.message", is("Error in creating competency"))
            			
            			);
		
	
	}
	
	@Test
	@DisplayName("save new Competency:Validation")
	void saveCompetencyValidationTest() throws Throwable
	{
		
		CompetencyDto skill =buildCompetencyDtoObject();
		String jsonString = JsonUtil.objectToJson(skill);
		when(
		competencyService.checkCompetency("JAVA")).thenReturn(true);
		when(competencyService.saveCompetency(Mockito.any(CompetencyDto.class))).thenReturn(skill);

		mockMvc.perform(
				  post("/api/employee/createCompetency")
		        .contentType(MediaType.APPLICATION_JSON_VALUE)
		        .content(jsonString))
                .andExpect(status().isOk())
            	.andExpect(jsonPath("$.message", is("skill already exists"))
            			
            			);
		
	
	}
	@Test
	@DisplayName("edit Competency:success")
	void editCompetencySuccessTest() throws Throwable
	{ 
		CompetencyDto skill =buildCompetencyDtoObject();
		String jsonString = JsonUtil.objectToJson(skill);
		when(competencyService.editCompetency(Mockito.any(CompetencyDto.class))).thenReturn(skill);
		when(employeeService.checkEmployeeId(testAuEmployeeId)).thenReturn(true);

		mockMvc.perform(
		  	     put("/api/employee/editCompetency")
		        .contentType(MediaType.APPLICATION_JSON_VALUE)
		        .content(jsonString))
                .andExpect(status().isOk())
            	.andExpect(jsonPath("$.message", is("competency edited successfully."))
            			
            			);
	}
	
	@Test
	@DisplayName("edit Competency:Fail")
	void editCompetencyFailTest() throws Throwable
	{ 
		CompetencyDto skill =buildCompetencyDtoObject();
		String jsonString = JsonUtil.objectToJson(skill);
		when(competencyService.editCompetency(Mockito.any(CompetencyDto.class))).thenReturn(null);
		when(employeeService.checkEmployeeId(testAuEmployeeId)).thenReturn(true);

		mockMvc.perform(
				put("/api/employee/editCompetency")
		        .contentType(MediaType.APPLICATION_JSON_VALUE)
		        .content(jsonString))
                .andExpect(status().isOk())
            	.andExpect(jsonPath("$.message", is("Error in editing competency"))
            			
            			);
	}
	
	@Test
	@DisplayName("delete Competency:Success")
	void deleteCompetencySuccessTest() throws Throwable
	{
	
		when(
		   competencyService.checkCompetency(3l)).thenReturn(true);
		doNothing().when(competencyService).deleteCompetency(3l, testAuEmployeeId);
		when(employeeService.checkEmployeeId(testAuEmployeeId)).thenReturn(true);

		mockMvc.perform(
			  	delete("/api/employee/deleteCompetency/3/E25432")
		        .contentType(MediaType.APPLICATION_JSON_VALUE)
		          )
                .andExpect(status().isOk())
            	.andExpect(jsonPath("$.message", is("competency deleted successfully."))
            			
            			);
	
	}
	
	@Test
	@DisplayName("delete EmployeeCompetency:Success")
	void deleteEmployeeCompetencySuccessTest() throws Throwable
	{
	
		when(
		   employeeService.checkEmployeeCompetency(3l)).thenReturn(true);
		doNothing().when(employeeService).deleteCompetency(3l, testAuEmployeeId);
		when(employeeService.checkEmployeeId(testAuEmployeeId)).thenReturn(true);

		mockMvc.perform(
			  	delete("/api/employee/deleteEmployeeCompetency/3/E25432")
		        .contentType(MediaType.APPLICATION_JSON_VALUE)
		          )
                .andExpect(status().isOk())
            	.andExpect(jsonPath("$.message", is("Employeecompetency deleted successfully."))
            			
            			);
	
	}
	

	@Test
	@DisplayName("delete Competency:Valiation")
	void deleteCompetencyValidationTest() throws Throwable
	{
		
		
		when(
		   competencyService.checkCompetency(3l)).thenReturn(false);
		doNothing().when(competencyService).deleteCompetency(3l, testAuEmployeeId);
		when(employeeService.checkEmployeeId(testAuEmployeeId)).thenReturn(true);

		mockMvc.perform(
			  	delete("/api/employee/deleteCompetency/3/E25432")
		        .contentType(MediaType.APPLICATION_JSON_VALUE)
		          )
                .andExpect(status().isOk())
            	.andExpect(jsonPath("$.message", is("competency you trying to delete does not exists."))
            			
            			);
		
	}
	
	
	
	@Test
	@DisplayName("delete EmployeeCompetency:Valiation")
	void deleteEmployeeCompetencyValidationTest() throws Throwable
	{
		
		
		when(
		   employeeService.checkEmployeeCompetency(3l)).thenReturn(false);
		doNothing().when(employeeService).deleteCompetency(3l, testAuEmployeeId);
		when(employeeService.checkEmployeeId(testAuEmployeeId)).thenReturn(true);

		mockMvc.perform(
			  	delete("/api/employee/deleteEmployeeCompetency/3/E25432")
		        .contentType(MediaType.APPLICATION_JSON_VALUE)
		          )
                .andExpect(status().isOk())
            	.andExpect(jsonPath("$.message", is("competency you trying to delete does not exists."))
            			
            			);
		
	}
	
	
	@Test
	@DisplayName("Display EmployeeStaticData")
	void allEmployeeStaticDataTest() throws Throwable
	{
		 List<String> employeeTypes =new ArrayList<>();employeeTypes.add("permenant");employeeTypes.add("contractual");
		    List<Long> allocationValues=new ArrayList<>();allocationValues.add(1l);allocationValues.add(2l);
		EmployeeDataDto list=EmployeeDataDto.builder().allocationValues(allocationValues).employeeTypes(employeeTypes).build();
		 
	   	 
 	     String jsonString = JsonUtil.objectToJson(list);
		 when(employeeService.findAllSaticEmployeeData()).thenReturn(list);
		 
		mockMvc.perform(
								  	     get("/api/employee/getAllEmployeeStaticData")
								        .contentType(MediaType.APPLICATION_JSON_VALUE)
								        .content(jsonString))
		                                 .andExpect(status().isOk())
		                             	.andExpect(jsonPath("$.data.allocationValues.[0]", is(1))
		                             			
		                             			);
	}
	
	@Test
	@DisplayName("No Content: Display EmployeeStaticData")
	void allEmployeeStaticDataNoContentTest() throws Throwable
	{
		EmployeeDataDto list=null;
		 
   	 
  	     String jsonString = JsonUtil.objectToJson(list);
		 when(employeeService.findAllSaticEmployeeData()).thenReturn(list);
		 
		mockMvc.perform(
								  	     get("/api/employee/getAllEmployeeStaticData")
								        .contentType(MediaType.APPLICATION_JSON_VALUE)
								        .content(jsonString))
		                                 .andExpect(status().isOk())
		                                 
		                             	.andExpect(jsonPath("$.message", is("No Content"))
		                             			
		                             			);
	}
	
	
	@Test
	@DisplayName("Display AllEmployeeRoles")
	void getAllEmployeeRolesTest() throws Throwable
	{
		EmployeesRoleDto rmployeesRoleDto1 =EmployeesRoleDto.builder().firstName("test").lastName("user").employeeId("E009").build();
		EmployeesRoleDto rmployeesRoleDto2 =EmployeesRoleDto.builder().firstName("test1").lastName("user2").employeeId("E006").build();
		
		List<EmployeesRoleDto> allroles =new ArrayList<>();allroles.add(rmployeesRoleDto1);allroles.add(rmployeesRoleDto2);
		
		List<Long> roleNames = new ArrayList<>();
		roleNames.add(Long.valueOf(4));
		
		  String jsonString = JsonUtil.objectToJson(allroles);
			 when(employeeService.findAllRoleNames(roleNames)).thenReturn(allroles);
			 
			mockMvc.perform(
									  	     get("/api/employee/getReportingTo")
									        .contentType(MediaType.APPLICATION_JSON_VALUE));
	}
	

	@Test
	@DisplayName("No Content: Display AllEmployeeRoles")
	void getAllEmployeeRolesNoContentTest() throws Throwable
	{
		List<EmployeesRoleDto> allroles =null;
		List<Long> roleNames = new ArrayList<>();
		roleNames.add(Long.valueOf(1));
		roleNames.add(Long.valueOf(2));
		roleNames.add(Long.valueOf(3));
		roleNames.add(Long.valueOf(4));
		roleNames.add(Long.valueOf(5));
		roleNames.add(Long.valueOf(6));
		roleNames.add(Long.valueOf(7));
		roleNames.add(Long.valueOf(8));
		roleNames.add(Long.valueOf(9));
		roleNames.add(Long.valueOf(10));
		
		
		
		String jsonString = JsonUtil.objectToJson(allroles);
			 when(employeeService.findAllRoleNames(roleNames)).thenReturn(allroles);
			 
			mockMvc.perform(
									  	     get("/api/employee/getReportingTo")
									        .contentType(MediaType.APPLICATION_JSON_VALUE)
									        .content(jsonString))
			                                 .andExpect(status().isOk())
			                             	.andExpect(jsonPath("$.message", is("No Content"))
			                             			
			                             			);
		
	}
	
	
	
	@Test
	@DisplayName("Display AllProjectManagers")
	void getAllProjectManagersTest() throws Throwable
	{
		
		EmployeesRoleDto rmployeesRoleDto1 =EmployeesRoleDto.builder().firstName("test").lastName("user").employeeId("E009").build();
		EmployeesRoleDto rmployeesRoleDto2 =EmployeesRoleDto.builder().firstName("test1").lastName("user2").employeeId("E006").build();
		
		List<EmployeesRoleDto> allroles =new ArrayList<>();allroles.add(rmployeesRoleDto1);allroles.add(rmployeesRoleDto2);
		
		List<Long> roleNames = new ArrayList<>();
		roleNames.add(Long.valueOf(4));
		
		  String jsonString = JsonUtil.objectToJson(allroles);
			 when(employeeService.findAllRoleNames(roleNames)).thenReturn(allroles);
			 
			mockMvc.perform(
									  	     get("/api/employee/getAllProjectManangers")
									        .contentType(MediaType.APPLICATION_JSON_VALUE));
	}
	
	@Test
	@DisplayName("No Content: Display AllProjectManagers")
	void getAllProjectManagersNoContentTest() throws Throwable
	{
		List<EmployeesRoleDto> allroles =null;
		List<Long> roleNames = new ArrayList<>();
		roleNames.add(Long.valueOf(4));
		roleNames.add(Long.valueOf(2));
		roleNames.add(Long.valueOf(5));
		
		  String jsonString = JsonUtil.objectToJson(allroles);
			 when(employeeService.findAllRoleNames(roleNames)).thenReturn(allroles);
			 
			mockMvc.perform(
									  	     get("/api/employee/getAllProjectManangers")
									        .contentType(MediaType.APPLICATION_JSON_VALUE)
									        .content(jsonString))
			                                 .andExpect(status().isOk())
			                             	.andExpect(jsonPath("$.message", is("No Content"))
			                             			
			                             			);
		
		
	}
	
	
	
	@Test
	@DisplayName("upload profile image:success")
	void uploadSuccessTest() throws Throwable 
	{ 
		 String file = "sampleFile.jpeg";
		 MockMultipartFile sampleFile = new MockMultipartFile(
		      "file",
		      file, 
		      "image/jpeg",
		      "This is the file content".getBytes()
		    );
	
		    String fileName = org.apache.commons.io.FilenameUtils.getName(sampleFile.getOriginalFilename());
			String suffix = fileName.substring(fileName.lastIndexOf("."), fileName.length());
	     
		  when(storageService.uploadPofileImage(suffix.trim().toLowerCase(), sampleFile)).thenReturn("dummy URl"); 
		    
		 MockMultipartHttpServletRequestBuilder multipartRequest =
				        multipart("/api/employee/upload/image/");
		
	
		 
		mockMvc.perform(multipartRequest.file(sampleFile))
				        .andExpect(status().isOk())
				        .andExpect(jsonPath("$.message", is("File upload success"))
				        
				        );
	}
	
	
	
	@Test
	@DisplayName("upload profile image:Error in uploading")
	void uploadErrorTest() throws Throwable 
	{ 
		
		
		 String file = "sampleFile.jpeg";
		 MockMultipartFile sampleFile = new MockMultipartFile(
			      "file",
			      file, 
			      "image/jpeg",
			      "This is the file content".getBytes()
			    );
		

		    String fileName = org.apache.commons.io.FilenameUtils.getName(sampleFile.getOriginalFilename());
			String suffix = fileName.substring(fileName.lastIndexOf("."), fileName.length());
	    
		  when(storageService.uploadPofileImage(suffix.trim().toLowerCase(), sampleFile)).thenReturn(""); 
		    
		 MockMultipartHttpServletRequestBuilder multipartRequest =
				        multipart("/api/employee/upload/image/");
		
	
		 
		mockMvc.perform(multipartRequest.file(sampleFile))
				        .andExpect(status().isOk())
				        .andExpect(jsonPath("$.message", is("Error in  uploading"))
				        		
				        		
				        		);
				        
				       
	}
	
	@Test
	@DisplayName("upload profile image:file to large")
	void uploadFileSizeTest() throws Throwable 
	{ 
		
		
		 byte[] bytestest = new byte[1024 * 1024 * 10];
	
		 String file = "sampleFile.jpeg";
		 MockMultipartFile sampleFile = new MockMultipartFile(
			      "file",
			      file, 
			      "image/jpeg",
			      bytestest
			    );
		
	
		 
		 
		 
		    String fileName = org.apache.commons.io.FilenameUtils.getName(sampleFile.getOriginalFilename());
			String suffix = fileName.substring(fileName.lastIndexOf("."), fileName.length());
	    
		  when(storageService.uploadPofileImage(suffix.trim().toLowerCase(), sampleFile)).thenReturn("duumy"); 
		    
		 MockMultipartHttpServletRequestBuilder multipartRequest =
				        multipart("/api/employee/upload/image/");
		
	
		 
		mockMvc.perform(multipartRequest.file(sampleFile))
				        .andExpect(status().isOk())
				        .andExpect(jsonPath("$.message", is("Image too Large : max size 2MB"))
				        		
				        		
				        		);
				        
				       
	}
	
	
	@Test
	@DisplayName("upload profile image:wrong format")
	void uploadWrongFormatTest() throws Throwable 
	{ 
		
	
	
		 String file = "sampleFile.pdf";
		 MockMultipartFile sampleFile = new MockMultipartFile(
			      "file",
			      file, 
			      "image/jpeg",
			      "This is the file content".getBytes()
			    );
		
	
		 
		 
		 
		    String fileName = org.apache.commons.io.FilenameUtils.getName(sampleFile.getOriginalFilename());
			String suffix = fileName.substring(fileName.lastIndexOf("."), fileName.length());
	    
		  when(storageService.uploadPofileImage(suffix.trim().toLowerCase(), sampleFile)).thenReturn("duumy"); 
		    
		 MockMultipartHttpServletRequestBuilder multipartRequest =
				        multipart("/api/employee/upload/image/");
		
	
		 
		mockMvc.perform(multipartRequest.file(sampleFile))
				        .andExpect(status().isOk())
				        .andExpect(jsonPath("$.message", is("format not supported"))
				        		
				        		
				        		);
				        
				       
	}
	
	
	@Test
	@DisplayName("Upload resume:success")
	void uploadDocSccessTest() throws Throwable
	{
		String file = "sampleFile.pdf";
		 MockMultipartFile sampleFile = new MockMultipartFile(
		      "file",
		      file, 
		      "text/plain",
		      "This is the file content".getBytes()
		    );
	
		    String fileName = org.apache.commons.io.FilenameUtils.getName(sampleFile.getOriginalFilename());
			String suffix = fileName.substring(fileName.lastIndexOf("."), fileName.length());
	     
		  when(storageService.uploadResume(suffix.trim().toLowerCase(), sampleFile)).thenReturn("dummy URl"); 
		    
		 MockMultipartHttpServletRequestBuilder multipartRequest =
				        multipart("/api/employee/upload/resume/");
		
	
		 
		mockMvc.perform(multipartRequest.file(sampleFile))
				        .andExpect(status().isOk())
				        .andExpect(jsonPath("$.message", is("File upload success"))
				         );
	}
	
	
	@Test
	@DisplayName("upload resume :Error ")
	void uploadDocErrorTest() throws Throwable 
	{ 
		
		

	
		 String file = "sampleFile.pdf";
		 MockMultipartFile sampleFile = new MockMultipartFile(
			      "file",
			      file, 
			      "text/plain",
			      "This is the file content".getBytes()
			    );
		

		    String fileName = org.apache.commons.io.FilenameUtils.getName(sampleFile.getOriginalFilename());
			String suffix = fileName.substring(fileName.lastIndexOf("."), fileName.length());
	    
		  when(storageService.uploadPofileImage(suffix.trim().toLowerCase(), sampleFile)).thenReturn(""); 
		    
		 MockMultipartHttpServletRequestBuilder multipartRequest =
				        multipart("/api/employee/upload/resume/");
		
	
		 
		mockMvc.perform(multipartRequest.file(sampleFile))
				        .andExpect(status().isOk())
				        .andExpect(jsonPath("$.message", is("Error in  uploading"))
				        		
				        		
				        		);
				        
				       
	}
	
	@Test
	@DisplayName("upload profile image:wrong format")
	void uploadDocWrongFormatTest() throws Throwable 
	{ 
			
		 String file = "sampleFile.txt";
		 MockMultipartFile sampleFile = new MockMultipartFile(
			      "file",
			      file, 
			      "text/plain",
			      "This is the file content".getBytes()
			    );
		
	
		 		 
		    String fileName = org.apache.commons.io.FilenameUtils.getName(sampleFile.getOriginalFilename());
			String suffix = fileName.substring(fileName.lastIndexOf("."), fileName.length());
	    
		  when(storageService.uploadPofileImage(suffix.trim().toLowerCase(), sampleFile)).thenReturn("duumy"); 
		    
		 MockMultipartHttpServletRequestBuilder multipartRequest =
				        multipart("/api/employee/upload/resume/");
		
	
		 
		mockMvc.perform(multipartRequest.file(sampleFile))
				        .andExpect(status().isOk())
				        .andExpect(jsonPath("$.message", is("format not supported : supported formats .doc/.pdf"))
				        		
				        		
				        		);
				        
				       
	}
	@Test
	@DisplayName("Download image")
	void downloadFileImageTest() throws Throwable
	{
		byte[] data = "This is the file content".getBytes();
		ByteArrayResource expectedresource = new ByteArrayResource(data); 
		 String file = "sampleFile.jpeg";
		 
		  when(storageService.downloadImage(file)).thenReturn(data); 
		  
		 mockMvc.perform(
			  	     get("/api/employee/download/sampleFile.jpeg")
			        .contentType(MediaType.APPLICATION_OCTET_STREAM)
			        )
                    .andExpect(status().isOk())
                	.andExpect(jsonPath("$", is("This is the file content"))
                			
               	);
			                             			
		
	}
	
	@Test
	@DisplayName("Download resume")
	void downloadFileDocTest() throws Throwable
	{
		byte[] data = "This is the file content".getBytes();
		ByteArrayResource expectedresource = new ByteArrayResource(data); 
		 String file = "sampleFile.pdf";
		 
		  when(storageService.downloadResume(file)).thenReturn(data); 
		  
		 mockMvc.perform(
			  	     get("/api/employee/download/sampleFile.pdf")
			        .contentType(MediaType.APPLICATION_OCTET_STREAM)
			        )
                    .andExpect(status().isOk())
                	.andExpect(jsonPath("$", is("This is the file content"))
                			
               	);
			                             			
		
	}
	
	@Test
	@DisplayName("delete image")
	void deleteFileImageTest() throws Throwable
	{
		 String file = "sampleFile.jpeg";
		 
		  when(storageService.deleteImage(file)).thenReturn("sampleFile.jpeg deleted"); 
		  
		  
		  

		  mockMvc.perform(delete("/api/employee/delete/sampleFile.jpeg")
	        .contentType(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
      	   .andExpect(jsonPath("$.message", is("sampleFile.jpeg deleted")));
		  
		  
		  
	}
	
	@Test
	@DisplayName("delete resume")
	void deleteFileResumeTest() throws Throwable
	{
		
		 String file = "sampleFile.pdf";
		 
		  when(storageService.deleteResume(file)).thenReturn("sampleFile.pdf deleted"); 
		  
		  
		  mockMvc.perform(delete("/api/employee/delete/sampleFile.pdf")
			        .contentType(MediaType.APPLICATION_JSON_VALUE))
		           .andExpect(status().isOk())
		      	   .andExpect(jsonPath("$.message", is("sampleFile.pdf deleted")));
				  
		
		 
	}
	
	@Test
	@DisplayName("delete file:error")
	void deleteFileErrorTest() throws Throwable
	{
		
		 String file = "sampleFile.xls";
		 
		  when(storageService.deleteResume(file)).thenReturn("sampleFile.pdf deleted"); 
		  
		  
		  mockMvc.perform(delete("/api/employee/delete/sampleFile.xls")
			        .contentType(MediaType.APPLICATION_JSON_VALUE))
		           .andExpect(status().isOk())
		      	   .andExpect(jsonPath("$.message", is("Error in deleting file")));
				  
		
		 
	}
	
	
	
	private EmployeeDto buildEmployeeDtoObject() throws Throwable {
		
		Date dateOfJoin = new SimpleDateFormat("yyyy-MM-dd").parse("2022-04-01");
		Date effectiveDate = new SimpleDateFormat("yyyy-MM-dd").parse("2023-04-01");
		 
		
		EmployeeDto dto=EmployeeDto.builder().employeeId("E232323")
                .firstName("ravi").middleName("s").lastName("sdfsfd").roleId(6l).designation("manager")
                .dateOfJoin(dateOfJoin).departmentName("admin").phoneNumber("1232131").officeLocation("Mumbai")
                .reportingTo("E001").reportingManager("test manager").resourceType("Contractual")
                .email("test.user@gmail.com").education("BE").status(EmployeeStatus.ACTIVE)
                .deployable(100l).remark("rester").auEmployeeId(testAuEmployeeId).build();
		
		return dto;
	}
	
	private Employee buildEmployeeObject() {

		Employee employee =  Employee.builder().employeeId("E232323").lastName("user").designation("manager")
				                     .firstName("ravi").middleName("sdfsfd").roleId(6l)
				                     .email("test.user@gmail.com").education("BE").status(EmployeeStatus.ACTIVE).dbStatus(CommonStatus.ACTIVE)
				                     .deployable(100l).ga(0l).oh(0l).build();
				
				
				

		return employee;
	}

	
	
	private List<Employee> buildEmployeeListObject() {

		List<Employee> list=new ArrayList<>();
	
		Employee employee1 = Employee.builder().employeeId("E232324")
				                              .email("ravi.sharma2@inadev.com")
				                              .firstName("ravi")
				                              .lastName("sharma")
				                              .deployable(100l)
				                              .ga(0l)
				                              .oh(0l)
				                              .status(EmployeeStatus.ACTIVE).build();
		
		Employee employee2 = Employee.builder().employeeId("E232325")
                .email("test.E232325@inadev.com")
                .firstName("ravi1")
                .lastName("sharma")
                .deployable(75l)
                .ga(0l)
                .oh(25l)
                .status(EmployeeStatus.ACTIVE).build();
		Employee employee3 = Employee.builder().employeeId("E232325")
                .email("test.E232325@inadev.com")
                .firstName("ravi1")
                .lastName("sharma")
                .deployable(50l)
                .ga(25l)
                .oh(75l)
                .status(EmployeeStatus.ACTIVE).build();
		
		Employee employee4 = Employee.builder().employeeId("E232325")
                .email("test.E232325@inadev.com")
                .firstName("ravi1")
                .lastName("sharma")
                .deployable(25l)
                .ga(25l)
                .oh(50l)
                .status(EmployeeStatus.ACTIVE).build();
		Employee employee5 = Employee.builder().employeeId("E232325")
                .email("test.E232325@inadev.com")
                .firstName("ravi1")
                .lastName("sharma")
                .deployable(0l)
                .ga(0l)
                .oh(100l)
                .status(EmployeeStatus.ACTIVE).build();
		
		
		list.add(employee1);   
		list.add(employee2);   
		list.add(employee3);   
		list.add(employee4);   
		list.add(employee5);   
		

		return list;
	}
	
	
	private List<String> buildSkillNamesArray() {
		List<String>  list=new ArrayList<>();
		list.add("java");list.add("UI");list.add("devops");list.add("python");list.add("testing");list.add("nodejs");
		return list;
	}
	
	
	private CompetencyDto  buildCompetencyDtoObject()
	{
		String attributesString="corejava,javascript,python";
		CompetencyAttributeDto obj1 =CompetencyAttributeDto.builder().id(1l).name("corejava").build();
		CompetencyAttributeDto obj2 =CompetencyAttributeDto.builder().id(2l).name("javascript").build();
		CompetencyAttributeDto obj3 =CompetencyAttributeDto.builder().id(3l).name("python").build();
		 List<CompetencyAttributeDto> attributes =new ArrayList<>();attributes.add(obj1);attributes.add(obj2);attributes.add(obj3);
		CompetencyDto competencyDto =CompetencyDto.builder().id(3l).name("JAVA").attribute(attributes).attributesString(attributesString).auEmployeeId(testAuEmployeeId).build();
		return competencyDto;
	}
	
	private EmployeeCompetencyDto  buildEmployeeCompetencyDtoObject()
	{
		String attributesString="corejava,javascript,python";
		AttributeDto obj1 =AttributeDto.builder().id(1l).name("corejava").build();
		AttributeDto obj2 =AttributeDto.builder().id(2l).name("javascript").build();
		AttributeDto obj3 =AttributeDto.builder().id(3l).name("python").build();
		 List<AttributeDto> attributes =new ArrayList<>();
		 attributes.add(obj1);
		 attributes.add(obj2);
		 attributes.add(obj3);
		EmployeeCompetencyDto competencyDto =EmployeeCompetencyDto.builder().id(3l).name("JAVA").attributes(attributes).attributes(attributes).build();
		return competencyDto;
	}

	@Test
	@DisplayName("Audit Trail:success")
	void fetchAuTrialsTest() throws Throwable
	{

		AuTrailRequestDto auTrailRequestDto  = buildAuTrailRequestDtoObject();

		List<AuTrailResponseDto> auTrailResponseDtos = buildAuTrailResponseDtoObject();

		String jsonString = objectMapper.writeValueAsString(auTrailRequestDto);

		lenient().when(auditTrailService.fetchAuTrails(auTrailRequestDto)).thenReturn(auTrailResponseDtos);


		mockMvc.perform(
						post("/api/employee/auTrail")
								.accept(MediaType.APPLICATION_JSON_VALUE)
								.contentType(MediaType.APPLICATION_JSON_VALUE)
								.content(jsonString))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data[0].transactionId", is("a6c5e99d-9d5f-4f8e-a0c2-4c2264f0a670"))
				);
	}

	@Test
	@DisplayName("Audit Trail: Fail")
	void fetchAuTrialsFailTest()  throws Throwable
	{
		AuTrailRequestDto auTrailRequestDto  = buildAuTrailRequestDtoObject();

		String jsonString = objectMapper.writeValueAsString(auTrailRequestDto);
		lenient().when(auditTrailService.fetchAuTrails(auTrailRequestDto)).thenReturn(null);


		mockMvc.perform(
						post("/api/employee/auTrail")
								.accept(MediaType.APPLICATION_JSON_VALUE)
								.contentType(MediaType.APPLICATION_JSON_VALUE)
								.content(jsonString))
				                .andExpect(status().isOk())
				                .andExpect(jsonPath("$.message", is("Error in fetching audit trails"))
				);
	}

	private AuTrailRequestDto buildAuTrailRequestDtoObject() throws Throwable {
		AuTrailRequestDto dto= AuTrailRequestDto.builder()
				.type("/test")
				.build();

		return dto;
	}

	private List<AuTrailResponseDto> buildAuTrailResponseDtoObject() throws Throwable {
		List<AuTrailResponseDto> auTrailsResponse = new ArrayList<>();
		AuTrailResponseDto auTrailResponseDto = AuTrailResponseDto.builder()
				.transactionId("a6c5e99d-9d5f-4f8e-a0c2-4c2264f0a670")
				.build();
		auTrailsResponse.add(auTrailResponseDto);

		return auTrailsResponse;
	}
	
	/**
	 * new Skill
	 * */
	private Competency_newDto  buildCompetency_newDtoObject()
	{
		String competencyType="Technical";
		String catagory="Backend";
		Competency_newDto competency_newDto =Competency_newDto.builder().id(3l).name("JAVA").status(CommonStatus.ACTIVE.toString()).catagory(catagory).competencyType(competencyType).auEmployeeId(testAuEmployeeId).build();
		return competency_newDto;
	}
	
	@Test
	@DisplayName("Display skill by id ")
	void getSkillByIdTest() throws Throwable
	{
		Competency_newDto skillDto = buildCompetency_newDtoObject();
		 
   	 
   	    String jsonString = JsonUtil.objectToJson(skillDto);
		 when(competencyService.getCompetencyById(3l)).thenReturn(skillDto);
		 
		mockMvc.perform(
								  	     get("/api/employee/getCompetencyNew/3")
								        .contentType(MediaType.APPLICATION_JSON_VALUE)
								        .content(jsonString))
		                                 .andExpect(status().isOk())
		                                 .andExpect(jsonPath("$.data.name", is("JAVA"))
		                             			
		                             			);
	}
	@Test
	@DisplayName("No Content: Display skill by id")
	void getSkillByIdNoContentTest() throws Throwable
	{
		Competency_newDto skillDto =null;
		 
    	 
   	    String jsonString = JsonUtil.objectToJson(skillDto);
		 when(competencyService.getCompetencyById(3l)).thenReturn(skillDto);
		 
		mockMvc.perform(
								  	     get("/api/employee/getCompetencyNew/3")
								        .contentType(MediaType.APPLICATION_JSON_VALUE)
								        .content(jsonString))
		                                 .andExpect(status().isOk())
		                             	.andExpect(jsonPath("$.message", is("No Content"))
		                             			
		                             			);
	}
	@DisplayName("Display Skills")
	void getSkillsNewTest() throws Throwable
	{
     
		 Competency_newDto dto=buildCompetency_newDtoObject();
		 List<Competency_newDto> list=new ArrayList<>();list.add(dto);
		 
   	     String jsonString = JsonUtil.objectToJson(list);
		 when(competencyService.getAllActiveCompetency()).thenReturn(list);
		 
		 mockMvc.perform(
								  	     get("/api/employee/getAllCompetencyNew")
								         .contentType(MediaType.APPLICATION_JSON_VALUE)
								         .content(jsonString))
		                                 .andExpect(status().isOk())
		                             	.andExpect(jsonPath("$.data.data.[0].name", is("JAVA"))
		                             			
		                             			);
	}
	@Test
	@DisplayName("No Content: Display Skills")
	void getSkillsNewNoContenTest() throws Throwable
	{
		 List<Competency_newDto> list=null;
		 
    	 
   	     String jsonString = JsonUtil.objectToJson(list);
		 when(competencyService.getAllActiveCompetency()).thenReturn(list);
		 
		 mockMvc.perform(
								  	     get("/api/employee/getAllCompetencyNew")
								        .contentType(MediaType.APPLICATION_JSON_VALUE)
								        .content(jsonString))
		                                 .andExpect(status().isOk())
		                             	.andExpect(jsonPath("$.message", is("No Content"))
		                             			
		                             			);
	}
	@Test
	@DisplayName("No Content: Display Inactive Skills")
	void getInactiveSkillsNewNoContenTest() throws Throwable
	{
		 List<Competency_newDto> list=null;
		 
    	 
   	     String jsonString = JsonUtil.objectToJson(list);
		 when(competencyService.getAllInactiveCompetency()).thenReturn(list);
		 
		 mockMvc.perform(
								  	     get("/api/employee/getAllInactiveCompetency")
								        .contentType(MediaType.APPLICATION_JSON_VALUE)
								        .content(jsonString))
		                                 .andExpect(status().isOk())
		                             	.andExpect(jsonPath("$.message", is("No Content"))
		                             			
		                             			);
	}
	@Test
	@DisplayName("save new Competency")
	void saveNewCompetencyTest() throws Throwable
	{
		Competency_newDto skill =buildCompetency_newDtoObject();
		String jsonString = JsonUtil.objectToJson(skill);
		when(
		   competencyService.checkCompetencyNew("java",CommonStatus.ACTIVE)).thenReturn(false);
		when(competencyService.saveCompetencyNew(Mockito.any(Competency_newDto.class))).thenReturn(skill);
		when(employeeService.checkEmployeeId(testAuEmployeeId)).thenReturn(true);

		mockMvc.perform(
		  	     post("/api/employee/createCompetencynew")
		        .contentType(MediaType.APPLICATION_JSON_VALUE)
		        .content(jsonString))
                .andExpect(status().isOk())
            	.andExpect(jsonPath("$.message", is("competency added successfully"))
            			
            			);
	
	
	}
	@Test
	@DisplayName("save new Competency:fail")
	void saveNewCompetencyFailTest() throws Throwable
	{
		
		Competency_newDto skill =buildCompetency_newDtoObject();
		String jsonString = JsonUtil.objectToJson(skill);
		when(
		   competencyService.checkCompetencyNew("java",CommonStatus.ACTIVE)).thenReturn(false);
		when(competencyService.saveCompetencyNew(Mockito.any(Competency_newDto.class))).thenReturn(null);
		when(employeeService.checkEmployeeId(testAuEmployeeId)).thenReturn(true);

		mockMvc.perform(
				  post("/api/employee/createCompetencynew")
		        .contentType(MediaType.APPLICATION_JSON_VALUE)
		        .content(jsonString))
                .andExpect(status().isOk())
            	.andExpect(jsonPath("$.message", is("Error in creating competency"))
            			
            			);
		
	
	}
	@Test
	@DisplayName("save new Competency:Validation")
	void saveNewCompetencyValidationTest() throws Throwable
	{
		
		Competency_newDto skill =buildCompetency_newDtoObject();
		String jsonString = JsonUtil.objectToJson(skill);
		when(
		competencyService.checkCompetencyNew("JAVA",CommonStatus.ACTIVE)).thenReturn(true);
		when(competencyService.saveCompetencyNew(Mockito.any(Competency_newDto.class))).thenReturn(skill);

		mockMvc.perform(
				  post("/api/employee/createCompetencynew")
		        .contentType(MediaType.APPLICATION_JSON_VALUE)
		        .content(jsonString))
                .andExpect(status().isOk())
            	.andExpect(jsonPath("$.message", is("Skill already exists"))
            			
            			);
		
	
	}
	@Test
	@DisplayName("save new Competency:Validation Inactive")
	void saveNewCompetencyValidationInactiveTest() throws Throwable
	{
		
		Competency_newDto skill =buildCompetency_newDtoObject();
		String jsonString = JsonUtil.objectToJson(skill);
		when(
		competencyService.checkCompetencyNew("JAVA",CommonStatus.INACTIVE)).thenReturn(true);
		when(competencyService.saveCompetencyNew(Mockito.any(Competency_newDto.class))).thenReturn(skill);

		mockMvc.perform(
				  post("/api/employee/createCompetencynew")
		        .contentType(MediaType.APPLICATION_JSON_VALUE)
		        .content(jsonString))
                .andExpect(status().isOk())
            	.andExpect(jsonPath("$.message", is("Skill already inactive, make it active"))
            			
            			);
		
	
	}
	@Test
	@DisplayName("edit Competency:success")
	void editNewCompetencySuccessTest() throws Throwable
	{ 
		Competency_newDto skill =buildCompetency_newDtoObject();
		String jsonString = JsonUtil.objectToJson(skill);
		when(competencyService.editCompetencyNew(Mockito.any(Competency_newDto.class))).thenReturn(skill);
		when(employeeService.checkEmployeeId(testAuEmployeeId)).thenReturn(true);

		mockMvc.perform(
		  	     put("/api/employee/editCompetencyNew")
		        .contentType(MediaType.APPLICATION_JSON_VALUE)
		        .content(jsonString))
                .andExpect(status().isOk())
            	.andExpect(jsonPath("$.message", is("Competency edited successfully."))
            			
            			);
	}
	@Test
	@DisplayName("edit Competency:Fail")
	void editNewCompetencyFailTest() throws Throwable
	{ 
		Competency_newDto skill =buildCompetency_newDtoObject();
		String jsonString = JsonUtil.objectToJson(skill);
		when(competencyService.editCompetencyNew(Mockito.any(Competency_newDto.class))).thenReturn(null);
		when(employeeService.checkEmployeeId(testAuEmployeeId)).thenReturn(true);

		mockMvc.perform(
				put("/api/employee/editCompetencyNew")
		        .contentType(MediaType.APPLICATION_JSON_VALUE)
		        .content(jsonString))
                .andExpect(status().isOk())
            	.andExpect(jsonPath("$.message", is("Error in editing competency"))
            			
            			);
	}
	@Test
	@DisplayName("reactiveCompetency:success")
	void reactiveCompetencySuccessTest() throws Throwable
	{ 
		Competency_newDto skill =buildCompetency_newDtoObject();
		String jsonString = JsonUtil.objectToJson(skill);
		when(competencyService.reactiveCompetency(Mockito.any(Competency_newDto.class))).thenReturn(skill);
		when(employeeService.checkEmployeeId(testAuEmployeeId)).thenReturn(true);

		mockMvc.perform(
		  	     put("/api/employee/reactiveCompetency")
		        .contentType(MediaType.APPLICATION_JSON_VALUE)
		        .content(jsonString))
                .andExpect(status().isOk())
            	.andExpect(jsonPath("$.message", is("Competency reactive successfully."))
            			
            			);
	}
	@Test
	@DisplayName("reactiveCompetency:Fail")
	void reactiveCompetencyFailTest() throws Throwable
	{ 
		Competency_newDto skill =buildCompetency_newDtoObject();
		String jsonString = JsonUtil.objectToJson(skill);
		when(competencyService.reactiveCompetency(Mockito.any(Competency_newDto.class))).thenReturn(null);
		when(employeeService.checkEmployeeId(testAuEmployeeId)).thenReturn(true);

		mockMvc.perform(
				put("/api/employee/reactiveCompetency")
		        .contentType(MediaType.APPLICATION_JSON_VALUE)
		        .content(jsonString))
                .andExpect(status().isOk())
            	.andExpect(jsonPath("$.message", is("Error in recative competency"))
            			
            			);
	}
	@Test
	@DisplayName("delete Competency:Success")
	void deleteNewCompetencySuccessTest() throws Throwable
	{
	
		when(
		   competencyService.checkCompetencyNew(3l)).thenReturn(true);
		doNothing().when(competencyService).deleteCompetencyNew(3l, testAuEmployeeId);
		when(employeeService.checkEmployeeId(testAuEmployeeId)).thenReturn(true);

		mockMvc.perform(
			  	delete("/api/employee/deleteCompetencyNew/3/E25432")
		        .contentType(MediaType.APPLICATION_JSON_VALUE)
		          )
                .andExpect(status().isOk())
            	.andExpect(jsonPath("$.message", is("competency deleted successfully."))
            			
            			);
	
	}
	@Test
	@DisplayName("delete NewCompetency:Valiation")
	void deleteNewCompetencyValidationTest() throws Throwable
	{
		
		
		when(
			competencyService.checkCompetencyNew(3l)).thenReturn(false);
		doNothing().when(competencyService).deleteCompetencyNew(3l, testAuEmployeeId);
		when(employeeService.checkEmployeeId(testAuEmployeeId)).thenReturn(true);

		mockMvc.perform(
			  	delete("/api/employee/deleteCompetencyNew/3/E25432")
		        .contentType(MediaType.APPLICATION_JSON_VALUE)
		          )
                .andExpect(status().isOk())
            	.andExpect(jsonPath("$.message", is("competency you trying to delete does not exists."))
            			
            			);
		
	}
	
	
//	@Test
//	@DisplayName("edit  EmployeeNew: success")
//	void editEmployeeNewSuccessTest() throws Throwable
//	{
//		  EmployeeDto employeeDto  =buildEmployeeDtoObject();
//		  Employee employee =buildEmployeeObject();
//
//		 // String jsonString = JsonUtil.objectToJson(employeeDto);
//		  String jsonString = objectMapper.writeValueAsString(employeeDto);
//		  when(employeeService.editEmpolyeeNew(Mockito.any(EmployeeDto.class))).thenReturn(employee);
//		  when(employeeService.checkEmployeeId(testAuEmployeeId)).thenReturn(true);
//		  
//		  mockMvc.perform(
//			  	     put("/api/employee/editEmployee1/")
//			  	     .accept(MediaType.APPLICATION_JSON_VALUE)
//			        .contentType(MediaType.APPLICATION_JSON_VALUE)
//			        .content(jsonString))
//	                .andExpect(status().isOk())
//	            	.andExpect(jsonPath("$.message", is("Employee modified successfully"))
//	            			
//	            			);
//		
//	}
//	@Test
//	@DisplayName("edit  EmployeeNew: allocation abv 100%")
//	void editEmployeeNewAllocatinFailTest() throws Throwable
//	{
//		
//		 EmployeeDto employeeDto  =buildEmployeeDtoObject();
//		 Employee employee =buildEmployeeObject();
//		 //employeeDto.setGa(50l);
//		 // String jsonString = JsonUtil.objectToJson(employeeDto);
//		  String jsonString = objectMapper.writeValueAsString(employeeDto);
//		  when(employeeService.editEmpolyeeNew(Mockito.any(EmployeeDto.class))).thenReturn(employee);
//		
//		  
//		  mockMvc.perform(
//			  	     put("/api/employee/editEmployee1/")
//			  	     .accept(MediaType.APPLICATION_JSON_VALUE)
//			        .contentType(MediaType.APPLICATION_JSON_VALUE)
//			        .content(jsonString))
//	                .andExpect(status().isOk())
//	            	.andExpect(jsonPath("$.message", is("Valid user needs to be provided for Edit of an Employee."))
//	            			
//	            			);
//		
//		
//		
//	}
//	@Test
//	@DisplayName("edit  EmployeeNew: allocation below 100%")
//	void editEmployeeNewAllocatinBelowTest() throws Throwable
//	{
//		 EmployeeDto employeeDto  =buildEmployeeDtoObject();
//		 Employee employee =buildEmployeeObject();
//		 employeeDto.setDeployable(25l);
//		 // String jsonString = JsonUtil.objectToJson(employeeDto);
//		  String jsonString = objectMapper.writeValueAsString(employeeDto);
//		  when(employeeService.editEmpolyeeNew(Mockito.any(EmployeeDto.class))).thenReturn(employee);
//		
//		  
//		  mockMvc.perform(
//			  	     put("/api/employee/editEmployee1")
//			  	     .accept(MediaType.APPLICATION_JSON_VALUE)
//			        .contentType(MediaType.APPLICATION_JSON_VALUE)
//			        .content(jsonString))
//	                .andExpect(status().isOk())
//	            	.andExpect(jsonPath("$.message", is("Valid user needs to be provided for Edit of an Employee."))
//	            			
//	            			);
//		
//		
//	}
//	@Test
//	@DisplayName("edit  EmployeeNew: fail")
//	void editEmployeeNewFailTest() throws Throwable
//	{
//		  EmployeeDto employeeDto  =buildEmployeeDtoObject();
//		 
//		 // String jsonString = JsonUtil.objectToJson(employeeDto);
//		  String jsonString = objectMapper.writeValueAsString(employeeDto);
//		  when(employeeService.editEmpolyeeNew(Mockito.any(EmployeeDto.class))).thenReturn(null);
//		  when(employeeService.checkEmployeeId(testAuEmployeeId)).thenReturn(true);
//		  
//		  mockMvc.perform(
//			  	     put("/api/employee/editEmployee1/")
//			  	     .accept(MediaType.APPLICATION_JSON_VALUE)
//			        .contentType(MediaType.APPLICATION_JSON_VALUE)
//			        .content(jsonString))
//	                .andExpect(status().isOk())
//	            	.andExpect(jsonPath("$.message", is("Error in modifying employee"))
//	            			
//	            			);
//		
//	}
	
	
	@Test
	@DisplayName("delete EmployeeCompetency:Success")
	void deleteEmployeeCompetencyNewSuccessTest() throws Throwable
	{
	
		when(
		   employeeService.checkEmployeeCompetencyNew(3l)).thenReturn(true);
		doNothing().when(employeeService).deleteCompetencyNew(3l, testAuEmployeeId);
		when(employeeService.checkEmployeeId(testAuEmployeeId)).thenReturn(true);

		mockMvc.perform(
			  	delete("/api/employee/deleteEmployeeCompetencyNew/3/E25432")
		        .contentType(MediaType.APPLICATION_JSON_VALUE)
		          )
                .andExpect(status().isOk())
            	.andExpect(jsonPath("$.message", is("Employeecompetency deleted successfully."))
            			
            			);
	
	}
	
	@Test
	@DisplayName("delete EmployeeCompetency:Valiation")
	void deleteEmployeeCompetencyNewValidationTest() throws Throwable
	{
		
		
		when(
		   employeeService.checkEmployeeCompetencyNew(3l)).thenReturn(false);
		doNothing().when(employeeService).deleteCompetencyNew(3l, testAuEmployeeId);
		when(employeeService.checkEmployeeId(testAuEmployeeId)).thenReturn(true);

		mockMvc.perform(
			  	delete("/api/employee/deleteEmployeeCompetencyNew/3/E25432")
		        .contentType(MediaType.APPLICATION_JSON_VALUE)
		          )
                .andExpect(status().isOk())
            	.andExpect(jsonPath("$.message", is("competency you trying to delete does not exists."))
            			
            			);
		
	}

	/**
	 * author: Abdul Hamid
	 * @throws Throwable
	 */
	@Test
	@DisplayName("Show Employee List with Pagination Success")
	void getAllEmployeeWithPaginationTest() throws Throwable {
		//Page<EmployeeListProjection> employeeProjectionWithPagination = employeeService.findAllEmployeeWithPagination(offset, pageSize);
		Integer inactiveEmployee = 1;
		Integer offset = 0;
		Integer pageSize = 10;
		Page<EmployeeListProjection> employeeProjectionWithPagination = fakeEmployeePage();
		doReturn(employeeProjectionWithPagination).when(employeeService).findAllEmployeeWithPagination(inactiveEmployee, offset, pageSize);
		mockMvc.perform(
				get("/api/employee/getAllEmployeePagination/1/0/10")
						.contentType(MediaType.APPLICATION_JSON_VALUE)
		).andExpect(status().isOk())
				.andExpect(jsonPath("$.data.data.numberOfElements", is(2)));
	}

	/**
	 * author: Abdul Hamid
	 * @throws Throwable
	 */
	@Test
	@DisplayName("Show Empty Employee List with Pagination Success")
	void getAllEmployeeWithPaginationTestEmptyList() throws Throwable {
		Integer inactiveEmployee = 1;
		Integer offset = 0;
		Integer pageSize = 10;

		Page<EmployeeListProjection> employeeProjectionWithPagination = Page.empty();
		doReturn(employeeProjectionWithPagination).when(employeeService).findAllEmployeeWithPagination(inactiveEmployee, offset, pageSize);
		mockMvc.perform(
						get("/api/employee/getAllEmployeePagination/1/0/10")
								.contentType(MediaType.APPLICATION_JSON_VALUE)
				).andExpect(status().isOk())
				.andExpect(jsonPath("$.message", is("No Content")));

	}

	@Test
	@DisplayName("Paginated Employee List with Null pointer exception")
	void getAllEmployeeWithPaginationTestNullList() throws Throwable {
		Integer inactiveEmployee = 1;
		Integer offset = 0;
		Integer pageSize = 10;

		doReturn(null).when(employeeService).findAllEmployeeWithPagination(inactiveEmployee, offset, pageSize);
		mockMvc.perform(
						get("/api/employee/getAllEmployeePagination/1/0/10")
								.contentType(MediaType.APPLICATION_JSON_VALUE)
				).andExpect(status().isOk())
				.andExpect(jsonPath("$.message", is("Fetch Employee Failed")));

	}

	/**
	 * author: Abdul Hamid
	 * @throws Throwable
	 */
	@Test
	@DisplayName("Search Employee with Pagination Success")
	void searchEmployeeWithPaginationTest() throws Throwable {
		EmployeeSearchPaginatedDto employeeSearchPaginatedDto = EmployeeSearchPaginatedDto.builder()
				.keyWord("Hitesh")
				.offset(0)
				.pageSize(10)
				.build();
		Page<EmployeeListProjection> employeeProjectionWithPagination = fakeEmployeePage();
		String jsonString = objectMapper.writeValueAsString(employeeProjectionWithPagination);


		lenient().when(employeeService.searchEmployeeWithPagination(Mockito.any(EmployeeSearchPaginatedDto.class))).thenReturn(employeeProjectionWithPagination);

		mockMvc.perform(
						post("/api/employee/searchAllEmployeePagination")
								.accept(MediaType.APPLICATION_JSON_VALUE)
								.contentType(MediaType.APPLICATION_JSON_VALUE)
								.content(jsonString))
				.andExpect(status().isOk());
	}

	/**
	 * author: Abdul Hamid
	 * @throws Throwable
	 */
	@Test
	@DisplayName("Search Employee with Pagination Empty ")
	void searchEmployeeWithPaginationEmptyTest() throws Throwable {
		EmployeeSearchPaginatedDto employeeSearchPaginatedDto = EmployeeSearchPaginatedDto.builder()
				.keyWord("Hitesh")
				.offset(0)
				.pageSize(10)
				.build();
		Page<EmployeeListProjection> employeeProjectionWithPagination = Page.empty();
		String jsonString = objectMapper.writeValueAsString(employeeProjectionWithPagination);


		lenient().when(employeeService.searchEmployeeWithPagination(Mockito.any(EmployeeSearchPaginatedDto.class))).thenReturn(Page.empty());

		mockMvc.perform(
						post("/api/employee/searchAllEmployeePagination")
								.accept(MediaType.APPLICATION_JSON_VALUE)
								.contentType(MediaType.APPLICATION_JSON_VALUE)
								.content(jsonString))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.message", is("No Content"))
				);
	}

	@Test
	@DisplayName("Search Employee with Null Pointer Exception ")
	void searchEmployeeWithPaginationNullTest() throws Throwable {

		Page<EmployeeListProjection> employeeProjectionWithPagination = Page.empty();
		String jsonString = objectMapper.writeValueAsString(employeeProjectionWithPagination);


		lenient().when(employeeService.searchEmployeeWithPagination(Mockito.any(EmployeeSearchPaginatedDto.class))).thenReturn(null);

		mockMvc.perform(
						post("/api/employee/searchAllEmployeePagination")
								.accept(MediaType.APPLICATION_JSON_VALUE)
								.contentType(MediaType.APPLICATION_JSON_VALUE)
								.content(jsonString))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.message", is("Search Employee Failed"))
				);

	}


	/**
	 * author: Abdul Hmaid
	 * @return
	 */
	private Page<EmployeeListProjection> fakeEmployeePage() {
		Integer offset = 0;
		Integer pageSize = 3;

		Pageable pageable = PageRequest.of(offset, pageSize);
		List<EmployeeListProjection> lstEmployeeListProjection = new ArrayList<>();
		lstEmployeeListProjection.add(EmployeeListProjection.builder()
						.employeeId("TRN184")
						.firstName("Hitesh")
						.lastName("Langer")
						.email("hitesh.langer@optimizeitsystems.com")
						.dateOfJoin(new Date(2021, 12, 23))
						.officeLocation("OITKOL")
						.designation("Graduate Trainee Engineer")
						.departmentName("Graduate Trainee")
						.present_address_city("Noida")
						.permanent_address_city("Noida")
						.status("0")
				.build()
		);

		lstEmployeeListProjection.add(EmployeeListProjection.builder()
				.employeeId("TRN190")
				.firstName("Subhadra")
				.lastName("Rudraraju")
				.email("subhadra.rudraraju@inadev.com")
				.dateOfJoin(new Date(2022, 4, 3))
				.officeLocation("OITKOL")
				.designation("Graduate Trainee Engineer")
				.departmentName("Graduate Trainee")
				.present_address_city("Mumbai")
				.permanent_address_city("Delhi")
				.status("0")
				.build()
		);

		return new PageImpl(lstEmployeeListProjection, pageable, 10);

	}

	@Test
	@DisplayName("Show Employee Es List with Pagination Success")
	void getAllEmployeeEsWithPaginationTest() throws Throwable {
		//Page<EmployeeListProjection> employeeProjectionWithPagination = employeeService.findAllEmployeeWithPagination(offset, pageSize);
		Integer inactiveEmployee = 1;
		Integer offset = 0;
		Integer pageSize = 10;
		Page<EmployeeES> employeeEsWithPagination = fakeEmployeeEsPage();
		doReturn(employeeEsWithPagination).when(employeeESService).findAllEmployeeESWithPagination(inactiveEmployee, offset, pageSize);
		mockMvc.perform(
						get("/api/employee/getAllEmployeeEsPagination/1/0/10")
								.contentType(MediaType.APPLICATION_JSON_VALUE)
				).andExpect(status().isOk())
				.andExpect(jsonPath("$.data.data.numberOfElements", is(2)));
	}

	@Test
	@DisplayName("Show Empty Employee Es List with Pagination Success")
	void getAllEmployeeEsWithPaginationTestEmptyList() throws Throwable {
		Integer inactiveEmployee = 1;
		Integer offset = 0;
		Integer pageSize = 10;

		Page<EmployeeES> employeeEsWithPagination = Page.empty();
		doReturn(employeeEsWithPagination).when(employeeESService).findAllEmployeeESWithPagination(inactiveEmployee, offset, pageSize);
		mockMvc.perform(
						get("/api/employee/getAllEmployeeEsPagination/1/0/10")
								.contentType(MediaType.APPLICATION_JSON_VALUE)
				).andExpect(status().isOk())
				.andExpect(jsonPath("$.message", is("No Content")));

	}

	@Test
	@DisplayName("Paginated Employee Es List with Null pointer exception")
	void getAllEmployeeEsWithPaginationTestNullList() throws Throwable {
		Integer inactiveEmployee = 1;
		Integer offset = 0;
		Integer pageSize = 10;

		doReturn(null).when(employeeESService).findAllEmployeeESWithPagination(inactiveEmployee, offset, pageSize);
		mockMvc.perform(
						get("/api/employee/getAllEmployeeEsPagination/1/0/10")
								.contentType(MediaType.APPLICATION_JSON_VALUE)
				).andExpect(status().isOk())
				.andExpect(jsonPath("$.message", is("Fetch Employee Elastic Search Failed")));

	}

	@Test
	@DisplayName("Search Employee Es with Pagination Success")
	void searchEmployeeEsWithPaginationTest() throws Throwable {
		EmployeeEsSearchPaginatedDto employeeEsSearchPaginatedDto = EmployeeEsSearchPaginatedDto.builder()
				.keyWord("Hitesh")
				.offset(0)
				.pageSize(10)
				.build();
		Page<EmployeeES> employeeEsProjectionWithPagination = fakeEmployeeEsPage();
		String jsonString = objectMapper.writeValueAsString(employeeEsProjectionWithPagination);


		lenient().when(employeeESService.searchEmployeeEsWithPagination(Mockito.any(EmployeeEsSearchPaginatedDto.class))).thenReturn(employeeEsProjectionWithPagination);

		mockMvc.perform(
						post("/api/employee/searchAllEmployeeEsPagination")
								.accept(MediaType.APPLICATION_JSON_VALUE)
								.contentType(MediaType.APPLICATION_JSON_VALUE)
								.content(jsonString))
				.andExpect(status().isOk());
	}

	@Test
	@DisplayName("Search Employee ESwith Pagination Empty ")
	void searchEmployeeEsWithPaginationEmptyTest() throws Throwable {
		EmployeeEsSearchPaginatedDto employeeWsSearchPaginatedDto = EmployeeEsSearchPaginatedDto.builder()
				.keyWord("Hitesh")
				.offset(0)
				.pageSize(10)
				.build();

		Page<EmployeeES> employeeEsWithPagination = Page.empty();
		String jsonString = objectMapper.writeValueAsString(employeeEsWithPagination);


		lenient().when(employeeESService.searchEmployeeEsWithPagination(Mockito.any(EmployeeEsSearchPaginatedDto.class))).thenReturn(Page.empty());

		mockMvc.perform(
						post("/api/employee/searchAllEmployeeEsPagination")
								.accept(MediaType.APPLICATION_JSON_VALUE)
								.contentType(MediaType.APPLICATION_JSON_VALUE)
								.content(jsonString))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.message", is("No Content"))
				);
	}

	@Test
	@DisplayName("Search Employee elastic search with Null Pointer Exception ")
	void searchEmployeeEsWithPaginationNullTest() throws Throwable {

		Page<EmployeeES> employeeESWithPagination = Page.empty();
		String jsonString = objectMapper.writeValueAsString(employeeESWithPagination);


		lenient().when(employeeESService.searchEmployeeEsWithPagination(Mockito.any(EmployeeEsSearchPaginatedDto.class))).thenReturn(null);

		mockMvc.perform(
						post("/api/employee/searchAllEmployeeEsPagination")
								.accept(MediaType.APPLICATION_JSON_VALUE)
								.contentType(MediaType.APPLICATION_JSON_VALUE)
								.content(jsonString))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.message", is("Search Employee Failed"))
				);

	}

	@Test
	@DisplayName("exportEmployeeDataAsCSV Test")
	void exportEmployeeDataAsCSVTest() throws Throwable {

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
				.isStatus(true)
				.build();
		String jsonString = JsonUtil.objectToJson(employeeEsExportDto);
		doNothing().when(employeeESService).exportEmployeeDataAsCSV(Mockito.any(Writer.class), Mockito.any(EmployeeEsExportDto.class));
		mockMvc.perform(
				post("/api/employee/exportEmployeeDataAsCSV")
						.accept(MediaType.APPLICATION_JSON_VALUE)
						.contentType(MediaType.APPLICATION_JSON_VALUE)
						.content(jsonString))
				.andExpect(status().isOk());

	}

	private EmployeeES fakeEmployeeEs() {
		SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
		return EmployeeES.builder()
				.id("TRN184")
				.name("Hitesh Langer")
				.email("hitesh.langer@optimizeitsystems.com")
				.date_of_join(simpleDateFormat.format(new Date(2021, 12, 23)))
				.office_location("OITKOL")
				.designation("Graduate Trainee Engineer")
				.department_name("Graduate Trainee")
				.status(EmployeeStatus.ACTIVE)
				.build();
	}

	private Page<EmployeeES> fakeEmployeeEsPage() {
		Integer offset = 0;
		Integer pageSize = 3;

		SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");

		Pageable pageable = PageRequest.of(offset, pageSize);
		List<EmployeeES> lstEmployee = new ArrayList<>();
		lstEmployee.add(EmployeeES.builder()
				.id("TRN184")
				.name("Hitesh Langer")
				.email("hitesh.langer@optimizeitsystems.com")
				.date_of_join(simpleDateFormat.format(new Date(2021, 12, 23)))
				.office_location("OITKOL")
				.designation("Graduate Trainee Engineer")
				.department_name("Graduate Trainee")
				.status(EmployeeStatus.ACTIVE)
				.build()
		);

		lstEmployee.add(EmployeeES.builder()
				.id("TRN190")
				.name("Subhadra Rudraraju")
				.email("subhadra.rudraraju@inadev.com")
				.date_of_join(simpleDateFormat.format(new Date(2022, 4, 3)))
				.office_location("OITKOL")
				.designation("Graduate Trainee Engineer")
				.department_name("Graduate Trainee")
				.status(EmployeeStatus.ACTIVE)
				.build()
		);

		return new PageImpl(lstEmployee, pageable, 10);

	}
	@Test
	void testViewResumePdf_success_docx() throws Exception {
		String fileName = "resume.docx";

		Mockito.when(storageService.downloadResume(fileName)).thenReturn(dummyDocBytes);
		Mockito.when(storageService.convertDocToPdf(dummyDocBytes, fileName)).thenReturn(dummyPdfBytes);

		mockMvc.perform(get("/api/employee/view/{fileName}", fileName))
				.andExpect(status().isOk())
				.andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"resume.pdf\""))
				.andExpect(content().contentType(MediaType.APPLICATION_PDF))
				.andExpect(content().bytes(dummyPdfBytes));
	}

	@Test
	void testViewResumePdf_success_doc() throws Exception {
		String fileName = "resume.doc";

		Mockito.when(storageService.downloadResume(fileName)).thenReturn(dummyDocBytes);
		Mockito.when(storageService.convertDocToPdf(dummyDocBytes, fileName)).thenReturn(dummyPdfBytes);

		mockMvc.perform(get("/api/employee/view/{fileName}", fileName))
				.andExpect(status().isOk())
				.andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"resume.pdf\""))
				.andExpect(content().contentType(MediaType.APPLICATION_PDF))
				.andExpect(content().bytes(dummyPdfBytes));
	}

	@Test
	void testViewResumePdf_unsupportedFileType() throws Exception {
		String fileName = "resume.txt";

		mockMvc.perform(get("/api/employee/view/{fileName}", fileName))
				.andExpect(status().isBadRequest())
				.andExpect(content().string("Unsupported file type. Only .doc and .docx are supported."));
	}

	@Test
	void testViewResumePdf_conversionFails() throws Exception {
		String fileName = "resume.docx";

		Mockito.when(storageService.downloadResume(fileName)).thenReturn(dummyDocBytes);
		Mockito.when(storageService.convertDocToPdf(dummyDocBytes, fileName)).thenReturn(null);

		mockMvc.perform(get("/api/employee/view/{fileName}", fileName))
				.andExpect(status().isInternalServerError())
				.andExpect(content().string("Failed to convert DOC/DOCX to PDF."));
	}

	@Test
	void testViewResumePdf_exceptionDuringProcessing() throws Exception {
		String fileName = "resume.docx";

		Mockito.when(storageService.downloadResume(fileName)).thenThrow(new RuntimeException("Simulated failure"));

		mockMvc.perform(get("/api/employee/view/{fileName}", fileName))
				.andExpect(status().isInternalServerError())
				.andExpect(content().string("Unexpected error occurred."));
	}

	@Test
	void testTriggerResumeReminder_Success() throws Exception {

		doNothing().when(storageService).processResumeReminderCycle();

		mockMvc.perform(post("/api/employee/triggerResumeReminder"))
				.andExpect(status().isOk())
				.andExpect(content().string("Resume reminder job executed successfully."));

		verify(storageService, times(1)).processResumeReminderCycle();
	}

	@Test
	void testTriggerResumeReminder_Failure() throws Exception {
		doThrow(new RuntimeException("Something went wrong"))
				.when(storageService).processResumeReminderCycle();

		mockMvc.perform(post("/api/employee/triggerResumeReminder"))
				.andExpect(status().isInternalServerError())
				.andExpect(content().string(org.hamcrest.Matchers.startsWith("Resume reminder job failed: Something went wrong")));

		verify(storageService, times(1)).processResumeReminderCycle();
	}

//	// ==================== ADD EMAIL ====================
//	@Test
//	@DisplayName("Add excluded email: success")
//	void testAddExcludedEmail_Success() throws Exception {
//		when(excludedEmailRepository.existsByEmail("new@example.com")).thenReturn(false);
//
//		mockMvc.perform(post("/add-excluded-email")
//						.param("email", "new@example.com"))
//				.andExpect(status().isOk())
//				.andExpect(content().string("Excluded email added: new@example.com"));
//
//		ArgumentCaptor<ExcludedEmailForResume> captor = ArgumentCaptor.forClass(ExcludedEmailForResume.class);
//		verify(excludedEmailRepository).save(captor.capture());
//		assertEquals("new@example.com", captor.getValue().getEmail());
//	}
//
//	@Test
//	@DisplayName("Add excluded email: already exists")
//	void testAddExcludedEmail_AlreadyExists() throws Exception {
//		when(excludedEmailRepository.existsByEmail("test@example.com")).thenReturn(true);
//
//		mockMvc.perform(post("/add-excluded-email")
//						.param("email", "test@example.com"))
//				.andExpect(status().isBadRequest())
//				.andExpect(content().string("Email already excluded: test@example.com"));
//
//		verify(excludedEmailRepository, never()).save(any());
//	}
//
//	// ==================== DELETE EMAIL ====================
//	@Test
//	@DisplayName("Remove excluded email: success")
//	void testRemoveExcludedEmail_Success() throws Exception {
//		when(excludedEmailRepository.deleteByEmailIgnoreCase("test@example.com")).thenReturn(1);
//
//		mockMvc.perform(delete("/remove-excluded-email")
//						.param("email", "test@example.com"))
//				.andExpect(status().isOk())
//				.andExpect(content().string("Excluded email removed: test@example.com"));
//	}
//
//	@Test
//	@DisplayName("Remove excluded email: not found")
//	void testRemoveExcludedEmail_NotFound() throws Exception {
//		when(excludedEmailRepository.deleteByEmailIgnoreCase("missing@example.com")).thenReturn(0);
//
//		mockMvc.perform(delete("/remove-excluded-email")
//						.param("email", "missing@example.com"))
//				.andExpect(status().isBadRequest())
//				.andExpect(content().string("Email not found: missing@example.com"));
//	}
//
//	// ==================== GET ALL EMAILS ====================
//	@Test
//	@DisplayName("Get all excluded emails: with data")
//	void testGetAllExcludedEmails_WithData() throws Exception {
//		List<ExcludedEmailForResume> emails = Arrays.asList(
//				sampleEmail,
//				new ExcludedEmailForResume(2L, "another@example.com")
//		);
//		when(excludedEmailRepository.findAll()).thenReturn(emails);
//
//		mockMvc.perform(get("/get-all-excluded-emails"))
//				.andExpect(status().isOk())
//				.andExpect(jsonPath("$", hasSize(2)))
//				.andExpect(jsonPath("$[0].email", is("test@example.com")))
//				.andExpect(jsonPath("$[1].email", is("another@example.com")));
//	}
//
//	@Test
//	@DisplayName("Get all excluded emails: empty list")
//	void testGetAllExcludedEmails_Empty() throws Exception {
//		when(excludedEmailRepository.findAll()).thenReturn(Collections.emptyList());
//
//		mockMvc.perform(get("/get-all-excluded-emails"))
//				.andExpect(status().isOk())
//				.andExpect(jsonPath("$", hasSize(0)));
//	}

}
