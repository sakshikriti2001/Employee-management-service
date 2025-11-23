//package com.oit.skillportal.service;
//
//
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.Mockito.*;
//
//import java.io.Writer;
//import java.time.LocalDateTime;
//import java.util.HashMap;
//import java.util.Map;
//
//import com.oit.skillportal.constants.EmployeeStatus;
//import com.oit.skillportal.entity.Employee;
//import com.oit.skillportal.repository.EmployeeRepository;
//import org.junit.jupiter.api.*;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.*;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.springframework.mail.javamail.JavaMailSender;
//
//
//import freemarker.template.Configuration;
//import freemarker.template.Template;
//
//import javax.mail.Address;
//import javax.mail.internet.MimeMessage;
//
//import static org.junit.jupiter.api.TestInstance.Lifecycle.PER_CLASS;
//
//@TestInstance(PER_CLASS)
//@ExtendWith(MockitoExtension.class)
//public class SendEmailServiceTest {
//
//    @InjectMocks
//    private SendEmailService sendEmailService;
//
//    @Mock
//    private JavaMailSender mailSender;
//
//    @Mock
//    private Configuration config;
//
//    @Mock
//    private EmployeeRepository employeeRepository;
//
//    @Mock
//    private MimeMessage mimeMessage;
//
//    @Mock
//    private Template template;
//
//    @BeforeEach
//    void setUp() {
//        // default sender email
//        sendEmailService.setFromEmail("noreply@example.com");
//    }
//
//    @Test
//    @DisplayName("sendResumeReminderEmail should send first reminder email")
//    void testSendResumeReminderEmail_FirstReminder() throws Exception {
//        Employee employee = new Employee();
//        employee.setEmployeeId("E2345");
//        employee.setEmail("john.kumari@inadev.com");
//        employee.setFirstName("john");
//        employee.setLastName("Kumari");
//        employee.setStatus(EmployeeStatus.ACTIVE);
//
//        when(employeeRepository.findEmployeeAndManagerEmail("E2345"))
//                .thenReturn(Map.of("employeeEmail", "john.kumari@inadev.com"));
//
//        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
//        when(config.getTemplate("resume-reminder.ftl")).thenReturn(template);
//        doAnswer(invocation -> {
//            Writer writer = invocation.getArgument(1);
//            writer.write("<html>Mocked Template Content</html>");
//            return null;
//        }).when(template).process(any(), any());
//
//        assertDoesNotThrow(() -> sendEmailService.sendResumeReminderEmail(employee, false));
//
//        verify(mailSender).send(mimeMessage);
//        verify(employeeRepository).findEmployeeAndManagerEmail("E2345");
//    }
//
//    @Test
//    @DisplayName("sendResumeReminderEmail should skip inactive employee")
//    void testSendResumeReminderEmail_InactiveEmployee() {
//        // Arrange
//        Employee employee = new Employee();
//        employee.setEmployeeId("E2345");
//        employee.setEmail("john.kumari@inadev.com");
//        employee.setStatus(EmployeeStatus.INACTIVE);
//
//        sendEmailService.sendResumeReminderEmail(employee, false);
//
//        verify(mailSender, never()).send(any(MimeMessage.class));
//    }
//
//    @Test
//    @DisplayName("sendResumeReminderEmail should skip email not in allowlist")
//    void testSendResumeReminderEmail_EmailNotAllowed() {
//        // Arrange
//        Employee employee = new Employee();
//        employee.setEmployeeId("E2345");
//        employee.setEmail("unauthorized@example.com");
//        employee.setStatus(EmployeeStatus.ACTIVE);
//
//        sendEmailService.sendResumeReminderEmail(employee, false);
//
//        verify(mailSender, never()).send(any(MimeMessage.class));
//    }
//
//    @Test
//    @DisplayName("sendResumeReminderEmail should throw if template fails")
//    void testSendResumeReminderEmail_TemplateError() throws Exception {
//
//        Employee employee = new Employee();
//        employee.setEmployeeId("E2345");
//        employee.setEmail("john.kumari@inadev.com");
//        employee.setFirstName("john");
//        employee.setLastName("Kumari");
//        employee.setStatus(EmployeeStatus.ACTIVE);
//
//        Map<String, Object> repoResult = Map.of(
//                "employeeEmail", "john.kumari@inadev.com"
//        );
//        when(employeeRepository.findEmployeeAndManagerEmail("E2345"))
//                .thenReturn(repoResult);
//
//        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
//        when(config.getTemplate("resume-reminder.ftl"))
//                .thenThrow(new RuntimeException("Template error"));
//
//        RuntimeException ex = assertThrows(RuntimeException.class, () ->
//                sendEmailService.sendResumeReminderEmail(employee, false)
//        );
//
//        assertTrue(ex.getMessage().contains("Failed to send reminder email"));
//    }
//
//    @Test
//    @DisplayName("sendResumeReminderEmail should send email successfully")
//    void testSendResumeReminderEmail_Success() throws Exception {
//
//        // Arrange
//        Employee employee = new Employee();
//        employee.setEmployeeId("E2345");
//        employee.setEmail("john.kumari@inadev.com");
//        employee.setFirstName("john");
//        employee.setLastName("Kumari");
//        employee.setStatus(EmployeeStatus.ACTIVE);
//
//        // Set LocalDateTime fields
//        employee.setUpdateDate(LocalDateTime.now());
//        employee.setLastResumeReminderSentDate(LocalDateTime.now());
//
//        // Mock repository call
//        Map<String, Object> repoResult = Map.of(
//                "employeeEmail", "john.kumari@inadev.com"
//        );
//        when(employeeRepository.findEmployeeAndManagerEmail("E2345"))
//                .thenReturn(repoResult);
//
//        // Mock MimeMessage creation
//        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
//
//        // Mock FreeMarker template
//        when(config.getTemplate("resume-reminder.ftl")).thenReturn(template);
//        doAnswer(invocation -> {
//            Writer writer = invocation.getArgument(1);
//            writer.write("<html>Reminder</html>");
//            return null;
//        }).when(template).process(any(), any());
//
//        // Act & Assert
//        assertDoesNotThrow(() -> sendEmailService.sendResumeReminderEmail(employee, false));
//
//        // Verify mail sent
//        verify(mailSender).send(any(MimeMessage.class));
//    }
//
//
//    @Test
//    @DisplayName("sendResumeReminderEmail should send reminder email for reReminder")
//    void testSendResumeReminderEmail_ReReminder() throws Exception {
//        // Arrange
//        Employee employee = new Employee();
//        employee.setEmployeeId("E2345");
//        employee.setEmail("john.kumari@inadev.com");
//        employee.setFirstName("john");
//        employee.setLastName("Kumari");
//        employee.setStatus(EmployeeStatus.ACTIVE);
//
//        Map<String, Object> repoResult = Map.of(
//                "employeeEmail", "john.kumari@inadev.com"
//        );
//        when(employeeRepository.findEmployeeAndManagerEmail("E2345"))
//                .thenReturn(repoResult);
//
//        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
//        when(config.getTemplate("resume-remainder2.ftl")).thenReturn(template);
//
//        String processedHtml = "<html>Re-Reminder</html>";
//        assertDoesNotThrow(() -> sendEmailService.sendResumeReminderEmail(employee, true));
//
//        verify(mailSender).send(any(MimeMessage.class));
//        verify(config).getTemplate("resume-remainder2.ftl");  // Check if the correct template is selected for reReminder
//    }
//
//    @Test
//    @DisplayName("sendResumeReminderEmail should add manager's email to CC")
//    void testSendResumeReminderEmail_ManagerEmail() throws Exception {
//        // Arrange
//        Employee employee = new Employee();
//        employee.setEmployeeId("E2345");
//        employee.setEmail("john.kumari@inadev.com");
//        employee.setFirstName("john");
//        employee.setLastName("Kumari");
//        employee.setStatus(EmployeeStatus.ACTIVE);
//
//        Map<String, Object> repoResult = Map.of(
//                "employeeEmail", "john.kumari@inadev.com",
//                "managerEmail", "manager@inadev.com"
//        );
//        when(employeeRepository.findEmployeeAndManagerEmail("E2345"))
//                .thenReturn(repoResult);
//
//        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
//        when(config.getTemplate("resume-reminder.ftl")).thenReturn(template);
//
//        assertDoesNotThrow(() -> sendEmailService.sendResumeReminderEmail(employee, false));
//
//        verify(mailSender).send(any(MimeMessage.class));
//        verify(mimeMessage).setRecipients(eq(MimeMessage.RecipientType.CC), any(Address[].class));  // Check if CC was set
//    }
//
//}
