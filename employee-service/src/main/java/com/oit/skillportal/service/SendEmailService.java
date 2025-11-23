package com.oit.skillportal.service;

import javax.mail.internet.MimeMessage;

import com.oit.skillportal.constants.EmployeeStatus;
import com.oit.skillportal.entity.Employee;
import com.oit.skillportal.repository.EmployeeRepository;
import com.oit.skillportal.repository.ExcludedEmailRepository;
import freemarker.template.Configuration;
import freemarker.template.Template;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Value;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.PropertySource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.ui.freemarker.FreeMarkerTemplateUtils;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@NoArgsConstructor
@Slf4j
@Service
@Setter
@PropertySource("classpath:application.properties")
public class SendEmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private Configuration config;
    @Autowired
    EmployeeRepository employeeRepository;

    @Autowired
    ExcludedEmailRepository excludedEmailRepository;

    @Value("${spring.mail.from}")
    private String fromEmail;

    @Async


    public void sendResumeReminderEmail(Employee employee, boolean isReReminder) {
        try {
            log.info("EmailService : sendResumeReminderEmail() : start");

            //Employee status check
            if (employee.getStatus() != EmployeeStatus.ACTIVE) {
                log.info("EmailService : Skipping email. EmployeeId={} Email={} is not active (status={})",
                        employee.getEmployeeId(), employee.getEmail(), employee.getStatus());
                return;
            }

            Map<String, Object> result = employeeRepository.findEmployeeAndManagerEmail(employee.getEmployeeId());
            String employeeEmail = (String) result.get("employeeEmail");
            String managerEmail = (String) result.get("managerEmail");
            //  Exclude employee
            if (excludedEmailRepository.existsByEmail(employeeEmail)) {
                log.info("Skipping email. EmployeeId={} Email={} is in exclusion list",
                        employee.getEmployeeId(), employeeEmail);
                return;
            }
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(
                    message,
                    MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
                    StandardCharsets.UTF_8.name()
            );

            Map<String, Object> model = new HashMap<>();
            model.put("employeeName", employee.getFirstName() + " " + employee.getLastName());
            model.put("resumePortalUrl", "https://skill-portal-auth.inadev.net/api/employee/getEmployee/" + employee.getEmployeeId());


            if (!isReReminder) {
                LocalDate completionDeadline = LocalDate.now().plusDays(3);
                model.put("completionDate", completionDeadline.format(DateTimeFormatter.ofPattern("dd MMM yyyy")));
            }

            String templateName = isReReminder ? "resume-remainder2.ftl" : "resume-reminder.ftl";
            Template template = config.getTemplate(templateName);

            String htmlBody = FreeMarkerTemplateUtils.processTemplateIntoString(template, model);

            helper.setFrom(fromEmail);
            helper.setTo(employeeEmail);
            helper.setSubject(isReReminder
                    ? "Reminder: Upload Your Updated Resume"
                    : "Upload Your Updated Resume");

            helper.setText(htmlBody, true);


            List<String> ccList = new ArrayList<>();
            ccList.add("subhojyoti.sinha@inadev.com");
            if (managerEmail != null && !managerEmail.isBlank()) {
                ccList.add(managerEmail);
            }
            helper.setCc(ccList.toArray(new String[0]));

            mailSender.send(message);

            log.info("EmailService : sendResumeReminderEmail() : SUCCESS : Email sent to EmployeeId={} Email={}",
                    employee.getEmployeeId(), employeeEmail);

        } catch (Exception e) {
            log.error("EmailService : sendResumeReminderEmail() : error", e.fillInStackTrace());
            throw new RuntimeException("Failed to send reminder email", e);
        }
    }
}





//
//test code for local
//
//    public void sendResumeReminderEmail(Employee employee, boolean isReReminder) {
//        try {
//            log.info("EmailService : sendResumeReminderEmail() : start");
//
//            if (employee.getStatus() != EmployeeStatus.ACTIVE) {
//                log.info("EmailService : Skipping email. EmployeeId={} Email={} is not active (status={})",
//                        employee.getEmployeeId(), employee.getEmail(), employee.getStatus());
//                return;
//            }
//
////just for testing email correctly going or not
//
////            List<String> allowedTestEmails =schedulerRepo.findAllEmails();
//
//            List<String> allowedTestEmails = List.of(
//
//
//                    "sakshi.kumari@inadev.com",
//                    "urvashi.sharma@inadev.com",
//                    "garima.kapoor@inadev.com",
//                    "abhishek.kumar@inadev.com",
//                    "aashish.soni@inadev.com",
//                    "sitarta.chatterjee@inadev.com",
//                    "mayur.bhaiswar@inadev.com",
//                    "adarsh.rai@inadev.com",
//                    "riya.gupta@inadev.com",
//                    "uday.patil@inadev.com",
//                    "keshav.upadhyay@inadev.com"
//
//
//
//            );
//            if (!allowedTestEmails.contains(employee.getEmail())) {
//                log.info("EmailService : Skipped. EmployeeId={} Email={} not in test allowlist",
//                        employee.getEmployeeId(), employee.getEmail());
//                return;
//            }
//
//            Map<String, Object> result = employeeRepository.findEmployeeAndManagerEmail(employee.getEmployeeId());
//            String employeeEmail = (String) result.get("employeeEmail");
//            // Exclude employee
//            if (excludedEmailRepository.existsByEmail(employeeEmail)) {
//                log.info("Skipping email. EmployeeId={} Email={} is in exclusion list",
//                        employee.getEmployeeId(), employeeEmail);
//                return;
//            }
//            MimeMessage message = mailSender.createMimeMessage();
//            MimeMessageHelper helper = new MimeMessageHelper(
//                    message,
//                    MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
//                    StandardCharsets.UTF_8.name()
//            );
//
//            Map<String, Object> model = new HashMap<>();
//            model.put("employeeName", employee.getFirstName() + " " + employee.getLastName());
//            model.put("resumePortalUrl", "https://skill-portal-dev.inadev.net/api/employee/getEmployee/" + employee.getEmployeeId());
//
//            if (!isReReminder) {
//                LocalDate completionDeadline = LocalDate.now().plusDays(3);
//                model.put("completionDate", completionDeadline.format(DateTimeFormatter.ofPattern("dd MMM yyyy")));
//            }
//
//            String templateName = isReReminder ? "resume-remainder2.ftl" : "resume-reminder.ftl";  //resume-remainder-2
//            Template template = config.getTemplate(templateName);
//
//            String htmlBody = FreeMarkerTemplateUtils.processTemplateIntoString(template, model);
//
//            helper.setFrom(fromEmail);
////            helper.setFrom("sakshi.kumari@inadev.com");
//            helper.setTo(employeeEmail);
//            helper.setSubject(isReReminder
//                    ? "Reminder: Upload Your Updated Resume"
//                    : "Upload Your Updated Resume");
//
//            helper.setText(htmlBody, true);
//
//            List<String> ccList = new ArrayList<>();
//            ccList.add("sakshi.kumari@inadev.com");
//            helper.setCc(ccList.toArray(new String[0]));
////            helper.setCc(List.of("garima.kapoor@inadev.com", "sakshi.kumari@inadev.com").toArray(new String[0]));
////            helper.setBcc("garima.kapoor@inadev.com");
//
//            mailSender.send(message);
//            log.info("EmailService : sendResumeReminderEmail() : SUCCESS : Email sent to EmployeeId={} Email={}",
//                    employee.getEmployeeId(), employeeEmail);
//
//
//        } catch (Exception e) {
//            log.error("EmailService : sendResumeReminderEmail() : error", e.fillInStackTrace());
//            throw new RuntimeException("Failed to send reminder email", e);
//        }
//    }

