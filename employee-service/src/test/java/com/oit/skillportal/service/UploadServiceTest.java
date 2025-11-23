package com.oit.skillportal.service;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.TestInstance.Lifecycle.PER_CLASS;
import static org.mockito.Mockito.*;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.time.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.oit.skillportal.constants.EmployeeStatus;
import com.oit.skillportal.entity.Employee;
import com.oit.skillportal.repository.EmployeeRepository;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mock.web.MockMultipartFile;
import com.amazonaws.services.s3.AmazonS3;
import com.oit.skillportal.config.AwsS3Config;
import com.oit.skillportal.utility.CommonUtils;
import java.time.LocalDate;
import java.time.ZoneId;


@TestInstance(PER_CLASS)
@ExtendWith(MockitoExtension.class)
class UploadServiceTest {

	
	@InjectMocks
	UploadService  uploadService;
	
	@Mock
	private AwsS3Config awsS3Config;
	@Mock
	private AmazonS3 amazonS3;

	@Value("${application.name.aws.upload}")
	private String applicationName;

	@Value("${aws.s3.bucketName}")
	private String bucketName; 
	
	@Value("${aws.s3.accesskey}")
	private String accessKey;

	@Value("${aws.s3.secretKey}")
	private String secretKey;

	@Mock
	private AmazonS3 s3client;
	@Mock
	EmployeeRepository employeeRepository;

//	@Mock
//	SendEmailService emailService;


	
	@BeforeAll
	
	public void init() {
		awsS3Config = mock(AwsS3Config.class);
		
	}





	@Test
    @DisplayName("upload uploadPofileImage  ") 
	void uploadPofileImageTest() throws Throwable
	{
		String suffix="jpeg";
		String dfile = "sampleFile.jpeg";
		 MockMultipartFile sampleFile = new MockMultipartFile(
		      "file",
		      dfile, 
		      "image/jpeg",
		      "This is the file content".getBytes()
		    );	
		  
		    File file = new File(sampleFile.getOriginalFilename());
		
		    AmazonS3 client = Mockito.mock(AmazonS3.class);
  
		    
		    
			String directory = applicationName + "/profileimg/";
			
			
			String fileName = directory +sampleFile.getOriginalFilename();
					
			
		 String actualurl=uploadService.uploadPofileImage(suffix, sampleFile).replace(" ", "_");
		
		 Assertions.assertThat(fileName).isNotNull().isNotEmpty();
		 
	}

	@Test
    @DisplayName("upload resume  ") 
	void uploadResumeTest()
	{

		String suffix="pdf";
		String file = "sampleFile.pdf";
		 MockMultipartFile sampleFile = new MockMultipartFile(
		      "file",
		      file, 
		      "text/plain",
		      "This is the file content".getBytes()
		    );	
		 
		 String expurl =  applicationName + "/resume/";
		 String fileName = expurl + sampleFile.getOriginalFilename().replace(" ", "_");
		
		 String actualurl=uploadService.uploadResume(suffix, sampleFile);
		
		 Assertions.assertThat(expurl).isNotNull().isNotEmpty();
	}
	@Test
  @DisplayName("generate fileNameRandom") 
	void generateFileNameRandomTest()
	{
		

		String suffix="pdf";
		
	
		 
		CommonUtils.getUUID();
		 
		 uploadService.generateFileNameRandom(suffix);
		 
		 
		 
	}
	
	
	@Test
    @DisplayName("delete Image Test") 
	void deleteImageTest()
	{
		String file="abc";
		
		
		try {
			uploadService.deleteImage(file);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		
	}
	
	
	@Test
    @DisplayName("delete Resume Test")
	void deleteResumeTest()
	{
		String file="abc";


		try {
			uploadService.deleteResume(file);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}


	@EnabledIfSystemProperty(named = "runLibreOfficeTests", matches = "true")
	@Test
	void testConvertDocxToPdf_success() throws Exception {
		// Create a valid in-memory .docx file
		XWPFDocument docx = new XWPFDocument();
		XWPFParagraph paragraph = docx.createParagraph();
		paragraph.createRun().setText("This is a sample DOCX content.");

		ByteArrayOutputStream out = new ByteArrayOutputStream();
		docx.write(out);
		docx.close();

		byte[] dummyDocx = out.toByteArray();
		String fileName = "test.docx";

		// Call the actual service
		byte[] result = uploadService.convertDocToPdf(dummyDocx, fileName);

		// Assertions
		assertNotNull(result, "Expected PDF bytes from valid DOCX");
		assertTrue(result.length > 0, "PDF content should not be empty");
	}


	@Test
	void testConvertDocToPdf_invalidFile_throwsException() {
		byte[] invalidBytes = null;
		String fileName = "corrupt.docx";

		byte[] result = uploadService.convertDocToPdf(invalidBytes, fileName);

		assertNull(result);
	}


//prod
	@EnabledIfSystemProperty(named = "runLibreOfficeTests", matches = "true")
	@Test
	void testConvertDocToPdf_withDocExtension() throws Exception {
		byte[] dummyDoc = "Dummy .doc content".getBytes();
		String fileName = "testdoc.doc";

		byte[] result = uploadService.convertDocToPdf(dummyDoc, fileName);

		assertNull(result);
	}
//
//	@Test
//	void testSkipWhenResumeUploadedRecently() {
//		Employee emp = createEmployee(daysAgo(100), null);
//
//		when(employeeRepository.findAll()).thenReturn(List.of(emp));
//
//		uploadService.processResumeReminderCycle();
//
//		verify(emailService, never()).sendResumeReminderEmail(any(), anyBoolean());
//		verify(employeeRepository, never()).save(any());
//	}
//	// Utility to create Employee with given dates
//	private Employee createEmployee(LocalDateTime updateDate, LocalDateTime reminderDate) {
//		Employee emp = new Employee();
//		emp.setEmail("test@example.com");
//		emp.setUpdateDate(updateDate);                      // use the passed updateDate
//		emp.setLastResumeReminderSentDate(reminderDate);   // use the passed reminderDate
//		emp.setEmployeeId("E123");
//		emp.setStatus(EmployeeStatus.ACTIVE);
//		return emp;
//	}
//
//	// Utility to create LocalDateTime N days ago
//	private LocalDateTime daysAgo(int days) {
//		return LocalDate.now().minusDays(days).atStartOfDay();
//	}
//
//	@Test
//	void testSendFirstReminderWhenNoLastReminder() {
//		Employee emp = createEmployee(daysAgo(181), null); // last reminder null
//
//		when(employeeRepository.findAll()).thenReturn(List.of(emp));
//
//		uploadService.processResumeReminderCycle();
//
//		verify(emailService).sendResumeReminderEmail(eq(emp), eq(false)); // first reminder
//		verify(employeeRepository).save(emp);
//	}
//
//	@Test
//	void testSendFirstReminderWhenLastReminderBeforeUpload() {
//		Employee emp = createEmployee(daysAgo(181), daysAgo(200)); // last reminder before upload
//
//		when(employeeRepository.findAll()).thenReturn(List.of(emp));
//
//		uploadService.processResumeReminderCycle();
//
//		verify(emailService).sendResumeReminderEmail(eq(emp), eq(false)); // first reminder
//		verify(employeeRepository).save(emp);
//	}
//
//	@Test
//	void testSkipWhenReminderSentRecently() {
//		Employee emp = createEmployee(daysAgo(181), daysAgo(1));
//
//		when(employeeRepository.findAll()).thenReturn(List.of(emp));
//
//		uploadService.processResumeReminderCycle();
//
//		verify(emailService, never()).sendResumeReminderEmail(any(), anyBoolean());
//		verify(employeeRepository, never()).save(any());
//	}@Test
//	void testSendReReminder() {
//		// Employee updated 181 days ago, last reminder 5 days ago
//		Employee emp = createEmployee(daysAgo(181), daysAgo(5));
//
//		// Ensure employee is active and has an ID
//		emp.setStatus(EmployeeStatus.ACTIVE);
//		emp.setEmployeeId("E123");
//
//		when(employeeRepository.findAll()).thenReturn(List.of(emp));
//
//		uploadService.processResumeReminderCycle();
//
//		// Verify re-reminder email was sent
//		verify(emailService).sendResumeReminderEmail(eq(emp), eq(true));
//		verify(employeeRepository).save(emp);
//	}
//
//	@Test
//	void testExceptionDuringReReminder() {
//		Employee emp = createEmployee(daysAgo(181), daysAgo(5));
//		emp.setStatus(EmployeeStatus.ACTIVE);
//		emp.setEmployeeId("E123");
//
//		when(employeeRepository.findAll()).thenReturn(List.of(emp));
//
//		// Simulate email sending failure
//		doThrow(new RuntimeException("Email send failure"))
//				.when(emailService).sendResumeReminderEmail(emp, true);
//
//		uploadService.processResumeReminderCycle();
//
//		// Email attempted but save should not happen due to exception
//		verify(emailService).sendResumeReminderEmail(eq(emp), eq(true));
//		verify(employeeRepository, never()).save(any());
//	}

//	@Test
//	void testSkipWhenResumeUploadedExactly180DaysAgo() {
//		Employee emp = createEmployee(daysAgo(180), null);
//
//		when(employeeRepository.findAll()).thenReturn(List.of(emp));
//
//		uploadService.processResumeReminderCycle();
//
//		verify(emailService, never()).sendResumeReminderEmail(any(), anyBoolean());

//	}
//
//	@Test
//	void testSkipWhenResumeUploadedExactly180DaysAgo() {
//		// Given
//		Employee emp = new Employee();
//		emp.setEmail("test@example.com");
//		emp.setResumeReminderActive(true);
//
//		// Resume uploaded exactly 180 days ago
//		LocalDate resumeUploadDate = LocalDate.now().minusDays(180);
//		Instant resumeUploadInstant = resumeUploadDate.atStartOfDay(ZoneId.systemDefault()).toInstant();
//		Date resumeUploadUtilDate = Date.from(resumeUploadInstant);
//		emp.setUpdateDate(resumeUploadUtilDate.toInstant()
//				.atZone(ZoneId.systemDefault())
//				.toLocalDateTime());
//
//		// Last reminder sent 2 days ago (less than 3 days)
//		LocalDate reminderDate = LocalDate.now().minusDays(2);
//		Instant reminderInstant = reminderDate.atStartOfDay(ZoneId.systemDefault()).toInstant();
//		Date reminderUtilDate = Date.from(reminderInstant);
//		emp.setLastResumeReminderSentDate(reminderUtilDate.toInstant()
//				.atZone(ZoneId.systemDefault())
//				.toLocalDateTime());
//
//		when(employeeRepository.findAll()).thenReturn(List.of(emp));
//
//		// When
//		uploadService.processResumeReminderCycle();
//
//		// Then
//		verify(emailService, never()).sendResumeReminderEmail(any(), anyBoolean());
//	}
//
//
//
//
//	@Test
//	void testProcessWithLargeDataset() {
//		List<Employee> employees = new ArrayList<>();
//		for (int i = 0; i < 1000; i++) {
//			Employee emp = createEmployee(daysAgo(181), null);
//			emp.setStatus(EmployeeStatus.ACTIVE);
//			emp.setEmployeeId("E" + i);
//			employees.add(emp);
//		}
//
//		when(employeeRepository.findAll()).thenReturn(employees);
//
//		uploadService.processResumeReminderCycle();
//
//		// Expect 1000 first reminders sent
//		verify(emailService, times(1000)).sendResumeReminderEmail(any(Employee.class), eq(false));
//		verify(employeeRepository, times(1000)).save(any(Employee.class));
//	}
//
//	@Test
//	void testSendReminderWhenNoUploadAndNoReminder() {
//		Employee emp = createEmployee(null, null);
//		emp.setStatus(EmployeeStatus.ACTIVE);
//		emp.setEmployeeId("E100");
//
//		when(employeeRepository.findAll()).thenReturn(List.of(emp));
//
//		uploadService.processResumeReminderCycle();
//
//		// Should trigger first reminder
//		verify(emailService).sendResumeReminderEmail(eq(emp), eq(false));
//		verify(employeeRepository).save(emp);
//	}

	@Test
	void testUploadResumeWithEmptyFile() {
		String suffix = "pdf";
		MockMultipartFile sampleFile = new MockMultipartFile(
				"file", "empty.pdf", "text/plain", new byte[0]
		);

		String result = uploadService.uploadResume(suffix, sampleFile);

		assertNotNull(result);
	}
}
