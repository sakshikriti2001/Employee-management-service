package com.oit.skillportal.service;

import java.io.Writer;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
//import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
//import org.springframework.data.elasticsearch.core.SearchHitSupport;
//import org.springframework.data.elasticsearch.core.SearchHits;
//import org.springframework.data.elasticsearch.core.SearchPage;
//import org.springframework.data.elasticsearch.core.query.Criteria;
//import org.springframework.data.elasticsearch.core.query.CriteriaQuery;
import org.springframework.stereotype.Service;
import org.supercsv.io.CsvBeanWriter;
import org.supercsv.io.ICsvBeanWriter;
import org.supercsv.prefs.CsvPreference;

import com.oit.skillportal.constants.CompetencySet;
import com.oit.skillportal.constants.EmployeeStatus;
import com.oit.skillportal.dto.EmployeeEsExportDto;
import com.oit.skillportal.dto.EmployeeEsSearchPaginatedDto;
import com.oit.skillportal.entity.Employee;
import com.oit.skillportal.entity.EmployeeCertificate;
import com.oit.skillportal.entity.EmployeeCompetency_new;
import com.oit.skillportal.entity.EmployeeES;
import com.oit.skillportal.entity.ResourceAllocation;
import com.oit.skillportal.entity.VisaDetails;
import com.oit.skillportal.enums.CommonStatus;
import com.oit.skillportal.repository.CertificateRepository;
import com.oit.skillportal.repository.EmployeeCompetency_NewRepository;
import com.oit.skillportal.repository.EmployeeESRepository;
import com.oit.skillportal.repository.EmployeeRepository;
import com.oit.skillportal.repository.ResourceAllocationRepository;
import com.oit.skillportal.repository.VisaDetailsRepository;
import com.oit.skillportal.utility.CommonUtils;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class EmployeeESService {

//    @Autowired
//    private ElasticsearchOperations esTemplate;

    @Autowired
    private EmployeeESRepository employeeESRepository;

    @Autowired
    private ResourceAllocationRepository resourceAllocationRepository;

    @Autowired
    private EmployeeCompetency_NewRepository employeeCompetencyRepository;

    @Autowired
    private EmployeeRepository employeeRepository;
    
    @Autowired
    private VisaDetailsRepository visaDetailsRepository;
    
    @Autowired
    CertificateRepository certificateRepository;


    private static final CsvPreference PREFS = CsvPreference.STANDARD_PREFERENCE;

    public List<EmployeeES> findAllEmployeeES(Integer inactiveEmployee) throws Exception {
        log.info("EmployeeESService :findAllEmployeeES()");

        try {
            if(inactiveEmployee == 1) {
                return employeeESRepository.findAllEmployee(CommonStatus.ACTIVE);
            } else {
                return employeeESRepository.findAllActiveEmployee(CommonStatus.ACTIVE);
            }

        } catch (Exception ex) {
            throw new Exception(ex.getMessage());
        }
    }

    public Page<EmployeeES> findAllEmployeeESWithPagination(Integer inactiveEmployee, Integer offset, Integer pageSize) throws Exception {
        log.info("EmployeeESService :findAllEmployeeESWithPagination()");

        try {
            Pageable pageable = PageRequest.of(offset, pageSize);
            if(inactiveEmployee == 1) {
                return employeeESRepository.findAllEmployeePaginated(CommonStatus.ACTIVE, pageable);
            } else {
                return employeeESRepository.findActiveEmployeePaginated(CommonStatus.ACTIVE, pageable);
            }

        } catch (Exception ex) {
            throw new Exception(ex.getMessage());
        }
    }

    public Page<EmployeeES> searchEmployeeEsWithPagination(EmployeeEsSearchPaginatedDto employeeEsSearchPaginatedDto) throws Exception {
        log.info("EmployeeService :searchEmployeeEsWithPagination()");
        try {
            String keyWord = employeeEsSearchPaginatedDto.getKeyWord();
            Integer offset = employeeEsSearchPaginatedDto.getOffset();
            Integer pageSize = employeeEsSearchPaginatedDto.getPageSize();
            Pageable pageable = PageRequest.of(offset, pageSize);
            return buildQueryAndSearch(employeeEsSearchPaginatedDto, keyWord, pageable);

        } catch (Exception ex) {
            throw new Exception(ex.getMessage());
        }
    }

    private Page<EmployeeES> buildQueryAndSearch(EmployeeEsSearchPaginatedDto employeeEsSearchPaginatedDto, String keyWord, Pageable pageable) {
        String idKeyWord = "";
        String nameKeyWord = "";
        String designationKeyWord = "";
        String primarySkillKeyWord = "";
        String department_nameKeyWord = "";
        String educationKeyWord = "";
        String office_locationKeyWord = "";
        String projectsKeyWord = "";
        String statusKeyWord = "";
        String visaCountryKeyWord="";
        String visaTypeKeyWord ="";
        String secondarySkillKeyWord="";
        String certificationKeyWord="";
        String lastUpdatedKeyWord="";
        String presentCityKeyWord="";
        String permanentCityKeyWord="";
        String departmentHeadKeyWord="";

        if(employeeEsSearchPaginatedDto.getIsEmployeeId()){
            idKeyWord = keyWord; //1
        }

        if(employeeEsSearchPaginatedDto.getIsName()) {
        	nameKeyWord= keyWord; //2
        }

        if(employeeEsSearchPaginatedDto.getIsDesignation()) {
            designationKeyWord = keyWord; //3
        }

        if(employeeEsSearchPaginatedDto.getIsPrimarySkill()) {
            primarySkillKeyWord = keyWord; //4
        }

        if(employeeEsSearchPaginatedDto.getIsDepartmentName()) {
            department_nameKeyWord = keyWord; //5
        }

        if(employeeEsSearchPaginatedDto.getIsEducation()) {
            educationKeyWord = keyWord; //6
        }

        if(employeeEsSearchPaginatedDto.getIsOfficeLocation()) {
            office_locationKeyWord = keyWord; //7
        }

        if(employeeEsSearchPaginatedDto.getIsProject()) {
            projectsKeyWord = keyWord; //8
        }
        
        if(employeeEsSearchPaginatedDto.getIsStatus()) {
            statusKeyWord = keyWord; //9
        }
        
        if(employeeEsSearchPaginatedDto.getIsVisaCountry()) {
        	visaCountryKeyWord = keyWord; //10
        }
        
        if(employeeEsSearchPaginatedDto.getIsVisaType()) {
        	visaTypeKeyWord = keyWord; //11
        }
        
        if(employeeEsSearchPaginatedDto.getIsSecondarySkill()) {
        	secondarySkillKeyWord = keyWord; //12
        }
        
        if(employeeEsSearchPaginatedDto.getIsCertification()) {
        	certificationKeyWord = keyWord; //13
        }
        
        if(employeeEsSearchPaginatedDto.getIsLastUpdated()) {
        	lastUpdatedKeyWord = keyWord; //14
        }

        if(employeeEsSearchPaginatedDto.getIsPresentCity()) {
            presentCityKeyWord = keyWord; //15
        }

        if(employeeEsSearchPaginatedDto.getIsPermanentCity()) {
            permanentCityKeyWord = keyWord; //16
        }
        if(employeeEsSearchPaginatedDto.getIsDepartmentHead()) {
            departmentHeadKeyWord = keyWord; //17
        }

        if(employeeEsSearchPaginatedDto.getInactiveEmployee() == 1) {
            return employeeESRepository.searchAllEmployeesPaginated(
                    idKeyWord,
                    nameKeyWord,
                    designationKeyWord,
                    primarySkillKeyWord,
                    department_nameKeyWord,
                    educationKeyWord,
                    office_locationKeyWord,
                    projectsKeyWord,
                    statusKeyWord,
                    visaCountryKeyWord,
                    visaTypeKeyWord,
                    secondarySkillKeyWord,
                    certificationKeyWord,
                    lastUpdatedKeyWord,
                    presentCityKeyWord,
                    permanentCityKeyWord,
                    departmentHeadKeyWord,
                    pageable
            );
        } else {
            return employeeESRepository.searchActiveEmployeesPaginated(
                    idKeyWord,
                    nameKeyWord,
                    designationKeyWord,
                    primarySkillKeyWord,
                    department_nameKeyWord,
                    educationKeyWord,
                    office_locationKeyWord,
                    projectsKeyWord,
                    statusKeyWord,
                    visaCountryKeyWord,
                    visaTypeKeyWord,
                    secondarySkillKeyWord,
                    certificationKeyWord,
                    lastUpdatedKeyWord,
                    presentCityKeyWord,
                    permanentCityKeyWord,
                    departmentHeadKeyWord,
                    pageable
            );
        }


    }

    public void saveEmployeeToElasticSearch(String employeeId) throws Exception {
        try {
            Optional<Employee> employeeOptional = employeeRepository.findById(employeeId);
            
            if(employeeOptional.isPresent()) {
                Employee employee = employeeOptional.get();
                EmployeeES employeeES = employeeESTransfer(employee);
                employeeESRepository.save(employeeES);
            } else {
                throw new Exception("Failed to create employee cache at Elastic Search");
            }

        } catch (Exception ex) {
            log.error("Error saving Employee to Elastic Search: {}", ex.getMessage());
            throw new Exception(String.format("Error saving Employee to Elastic Search: %s", ex.getMessage()));
        }
    }


    private EmployeeES employeeESTransfer(Employee employee) throws Exception {
        EmployeeES employeeES = new EmployeeES();

        employeeES.setId(employee.getEmployeeId());
        String name = String.format("%s %s", employee.getFirstName().trim(), employee.getLastName().trim());
        employeeES.setName(name);
        employeeES.setEmail(employee.getEmail());
        employeeES.setEducation(employee.getEducation());
        employeeES.setPhone_no(employee.getPhoneNumber());
        employeeES.setDesignation(employee.getDesignation());
        employeeES.setReporting_to(getReportingManager(employee.getReportingTo()));
        employeeES.setDepartment_name(employee.getDepartmentName());
        employeeES.setExpAsOfInYears(employee.getExpAsOfInYears());
        employeeES.setExpAsOfInMonths(employee.getExpAsOfInMonths());

        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
        Date dateOfJoin = employee.getDateOfJoin();
        employeeES.setDate_of_join(simpleDateFormat.format(dateOfJoin));

        Date dateOfExit = employee.getDateOfExit();
        if(dateOfExit != null){
            employeeES.setDate_of_exit(simpleDateFormat.format(dateOfExit));
        }else {
            employeeES.setDate_of_exit("");
        }

        employeeES.setStart_date("");
        employeeES.setResource_type(employee.getResourceType());
        employeeES.setOffice_location(employee.getOfficeLocation());
        employeeES.setRoleId(String.format("%d", employee.getRoleId()));

        employeeES.setDbStatus(employee.getDbStatus());

        EmployeeStatus status = employee.getStatus();
        employeeES.setStatus(status);
        employeeES.setStatusName(status.getDisplayName());

        employeeES.setLastUpdated(simpleDateFormat.format(employee.getUpdatedOn()));
        findEmployeePresentProjectList(employee, employeeES);
        findEmployeePrimarySkillNew(employee.getEmployeeId(), employeeES);
        findEmployeeSecondarySkillNew(employee.getEmployeeId(), employeeES);
        getTotalExperience(employee, employeeES);
        findEmployeeVisaCountry(employee.getEmployeeId(),employeeES);
        findEmployeeVisaType(employee.getEmployeeId(),employeeES);
        findEmployeeCertificate(employee.getEmployeeId(),employeeES);
        
        Long totalPercentageOfAllocation = findEmployeeTotalPercentageAllocation(employee.getEmployeeId());
        employeeES.setTotalPercentageOfAllocation(totalPercentageOfAllocation);
        employeeES.setPresent_address_city(employee.getPresent_address_city());
        employeeES.setPermanent_address_city(employee.getPermanent_address_city());
        employeeES.setPresent_address_state(employee.getPresent_address_state());
        employeeES.setPermanent_address_state(employee.getPermanent_address_state());
        employeeES.setDepartment_head(employee.getDepartment_head());
        employeeES.setBillablePercentage(0.0);

        return employeeES;
    }

    private String getReportingManager(String reportingManagerId) {
        try {
            if(reportingManagerId.equalsIgnoreCase("NA")) return "NA";
            Optional<Employee> reportingManagerOptional = employeeRepository
                    .findById(reportingManagerId);
            if(reportingManagerOptional.isPresent()){
                Employee reportingManager = reportingManagerOptional.get();
                String firstName = reportingManager.getFirstName();
                String secondName = reportingManager.getLastName();
                return String.format(String.format("%s %s (%s)", firstName, secondName, reportingManagerId));
            }

        } catch (Exception ex) {
            log.error("Error while processing Employee while Bulk Upload: {}", ex.getMessage());

        }
        return "NA";

    }

    public void findEmployeePresentProjectList(Employee employee, EmployeeES employeeES) throws ParseException {
        log.info("EmployeeService :findEmployeePresentProjectList() :{}", employee);

        List<ResourceAllocation> list = findPresentAllocations(employee);
        Map<String, String> map = new HashMap<>();

        if (list != null && !list.isEmpty()) {
            StringBuilder projects = new StringBuilder();
            StringBuilder percentOfProject=new StringBuilder();
            for (ResourceAllocation allocation : list) {

                if (allocation.getPercentageOfAllocation() != 0 && !allocation.getIs_active().equals("D")) {
                    projects.append(allocation.getProject().getShortName()).append(",");
                    percentOfProject.append(allocation.getPercentageOfAllocation()).append(",");
                }
            }

            log.info("skills are : {}", projects);
            employeeES.setProjects(CommonUtils.removeLastCommaFromString(projects));
            employeeES.setPercentOfAllocation(CommonUtils.removeLastCommaFromString(percentOfProject));

        }

    }

    private List<ResourceAllocation> findPresentAllocations(Employee employee) throws ParseException {
        log.info("EmployeeService : findPresentAllocations() ");
        Date d1 = new Date();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        String date = dateFormat.format(d1);
        Date currentDate = dateFormat.parse(date);

        return resourceAllocationRepository
                .findByEmployeeAndAllocationStartDateLessThanEqualAndAllocationEndDateGreaterThanEqualOrderByCreatedOnDesc(
                        employee, currentDate, currentDate);
    }

    public void findEmployeePrimarySkillNew(String employeeId, EmployeeES employeeES) throws Exception {

        log.info("EmployeeService :findEmployeePrimarySkill() :{}", employeeId);
        Map<String, String> map = new HashMap<>();
        List<EmployeeCompetency_new> list = employeeCompetencyRepository
                .findAllByEmployeeIdOrderByCreatedOnAsc(employeeId);
        if (list != null && !list.isEmpty()) {
            StringBuilder subskill = new StringBuilder();
            StringBuilder skills = new StringBuilder();
            for (EmployeeCompetency_new competency : list) {
                if(competency.getCompetencySet().equals(CompetencySet.PRIMARY)) {
                    skills.append(competency.getName()).append(",");
                    subskill.append(competency.getSubskill()).append(",");
                }
            }

            employeeES.setPrimarySkill(CommonUtils.removeLastCommaFromString(skills));

        }
    }

    public void findEmployeeSecondarySkillNew(String employeeId, EmployeeES employeeES) throws Exception {

        log.info("EmployeeService :findEmployeeSecondarySkill() :{}", employeeId);
        Map<String, String> map = new HashMap<>();
        List<EmployeeCompetency_new> list = employeeCompetencyRepository
                .findAllByEmployeeIdOrderByCreatedOnAsc(employeeId);
        if (list != null && !list.isEmpty()) {
            StringBuilder subskill = new StringBuilder();
            StringBuilder skills = new StringBuilder();
            for (EmployeeCompetency_new competency : list) {
                if(competency.getCompetencySet().equals(CompetencySet.SECONDARY)) {
                    skills.append(competency.getName()).append(",");
                    subskill.append(competency.getSubskill()).append(",");
                }
            }

            employeeES.setSecondarySkill(CommonUtils.removeLastCommaFromString(skills));

        }
    }

    
    private void getTotalExperience(Employee employee, EmployeeES employeeES) {
        log.info("EmployeeService :setExperiance() ");
        Date dateOfJoining = employee.getDateOfJoin();
        Date currentDate = new Date();

        LocalDate startDate = dateOfJoining.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

        LocalDate today = currentDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

        Period period = Period.between(startDate, today);

        // add to experience before joining
        int expBeforeJoingingYrs = employee.getExpAtJoiningYears();
        int expBeforeJoingingMonths = employee.getExpAtjoiningMonths();

        int expInyrs = period.getYears() + expBeforeJoingingYrs;
        int expInMonths = period.getMonths() + expBeforeJoingingMonths;

        if(expInMonths>=12)
        {
            int year=expInMonths/12;  //div 13/12=1   15/12=1
            int remainMonths=expInMonths%12;  //mod  13%12=1 remained   15%12=3
            expInyrs+=year;
            expInMonths=remainMonths;

            employee.setExpAsOfInYears(expInyrs);
            employee.setExpAsOfInMonths(expInMonths);
        }
        else {
            employee.setExpAsOfInYears(expInyrs);
            employee.setExpAsOfInMonths(expInMonths);
        }

        employeeES.setExperience(expInyrs+"."+expInMonths);

    }

    private Long findEmployeeTotalPercentageAllocation(String employeeId) throws ParseException {

        log.info("EmployeeService :findEmployeePrimarySkill() :{}", employeeId);
        Map<String, String> map = new HashMap<>();
        Date d1=new Date();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        String date = dateFormat.format(d1);
        Date currentDate=dateFormat.parse(date);
        Long total_Percentage_of_Allocation=0l;
        List<ResourceAllocation> list1 =resourceAllocationRepository.getBillableSubAllocationByEmpid(employeeId,currentDate);
        if (list1 != null && !list1.isEmpty()) {
            log.info("ResourceAllocationService : findEmployeePrimary1Skill() {} ", list1.size());
            for (ResourceAllocation allocation : list1) {
                Long percent=allocation.getPercentageOfAllocation();
                total_Percentage_of_Allocation+=percent;
            }

        }

        return total_Percentage_of_Allocation;
    }

    public void exportEmployeeDataAsCSV(Writer writer, EmployeeEsExportDto employeeEsExportDto) throws Exception {
        ICsvBeanWriter csvWriter = new CsvBeanWriter(writer, CsvPreference.STANDARD_PREFERENCE);
        try {

            Integer inactiveEmployee = employeeEsExportDto.getInactiveEmployee();
            List<EmployeeES> lstEmployeeES = findAllEmployeeES(inactiveEmployee);
            
            for(EmployeeES ls: lstEmployeeES)
            {
            	String totalExperience=ls.getExperience();
            	String[] experience = totalExperience.split("\\.");
            	String expYears = experience[0];
            	String expMonths = experience[1];
            	ls.setExpAsOfInYears(Integer.parseInt(expYears));
            	ls.setExpAsOfInMonths(Integer.parseInt(expMonths));
            }
            

            List<String> headerList = new ArrayList<>();
            List<String> namesList = new ArrayList<>();

            if(employeeEsExportDto.getIsEmployeeId()){
                headerList.add("Employee ID");
                namesList.add("id");
            }

            if(employeeEsExportDto.getIsName()) {
                headerList.add("Full Name");
                namesList.add("name");

            }

            if(employeeEsExportDto.getIsDtOfJoining()) {
                headerList.add("Date of Join");
                namesList.add("date_of_join");
            }

            if(employeeEsExportDto.getIsDepartmentName()) {
                headerList.add("Department Name");
                namesList.add("department_name");
            }

            if(employeeEsExportDto.getIsPrimarySkill()) {
                headerList.add("Primary Skill");
                namesList.add("primarySkill");
            }
            
            if(employeeEsExportDto.getIsSecondarySkill()) {
                headerList.add("Secondary Skill");
                namesList.add("secondarySkill");
            }

            if(employeeEsExportDto.getIsDesignation()) {
                headerList.add("Designation");
                namesList.add("designation");
            }

            if(employeeEsExportDto.getIsEducation()) {
                headerList.add("Education");
                namesList.add("education");
            }

            if(employeeEsExportDto.getIsEmail()) {
                headerList.add("Email");
                namesList.add("email");
            }

            if(employeeEsExportDto.getIsOfficeLocation()) {
                headerList.add("Office Location");
                namesList.add("office_location");
            }

            if(employeeEsExportDto.getIsReportingTo()) {
                headerList.add("Reporting To");
                namesList.add("reporting_to");
            }

            if(employeeEsExportDto.getIsStatus()) {
                headerList.add("Employee Status");
                namesList.add("statusName");
            }

            if(employeeEsExportDto.getIsExpInYears()) {
                headerList.add("Exp Years");
                namesList.add("expAsOfInYears");
            }

            if(employeeEsExportDto.getIsExpInMonths()) {
                headerList.add("Exp Months");
                namesList.add("expAsOfInMonths");
            }

            if(employeeEsExportDto.getIsBillablePercentage()) {
                headerList.add("Billable %");
                namesList.add("totalPercentageOfAllocation");
            }

            if(employeeEsExportDto.getIsProject()) {
                headerList.add("Projects");
                namesList.add("projects");
            }
            
            if(employeeEsExportDto.getIsVisaCountry()) {
                headerList.add("Visa Country");
                namesList.add("visaCountry");
            }
            
            if(employeeEsExportDto.getIsVisaType()) {
                headerList.add("Visa Type");
                namesList.add("visaType");
            }
            
            if(employeeEsExportDto.getIsCertification()) {
                headerList.add("Certification");
                namesList.add("certificates");
            }
            
            if(employeeEsExportDto.getIsLastUpdated()) {
                headerList.add("Last Updated");
                namesList.add("lastUpdated");
            }
                if(employeeEsExportDto.getIsPresentCity()) {
                    headerList.add("Present City");
                    namesList.add("present_address_city");
                }
                if(employeeEsExportDto.getIsPermanentCity()) {
                    headerList.add("Permanent City");
                    namesList.add("permanent_address_city");
                }
                if(employeeEsExportDto.getIsDepartmentHead()) {
                    headerList.add("Department Head");
                    namesList.add("department_head");
                }

            String[] csvHeader = headerList.toArray(new String[0]);
            String[] nameMapping = namesList.toArray(new String[0]);

            csvWriter.writeHeader(csvHeader);

            for (EmployeeES employeeES : lstEmployeeES) {
                csvWriter.write(employeeES, nameMapping);
            }
        } catch (Exception ex) {
            throw new Exception(String.format("Error while export of Employee: %s", ex.getMessage()));
        }

        finally {
            csvWriter.close();
        }
    }
    
    public void findEmployeeVisaCountry(String employeeId, EmployeeES employeeES) throws Exception {

        log.info("EmployeeService :findEmployeeVisaCountry() :{}", employeeId);
      
        List<VisaDetails> list = visaDetailsRepository.findByEmpId(employeeId);
        if (list != null && !list.isEmpty()) {
            StringBuilder countryList = new StringBuilder();
            
            for (VisaDetails visaDetails : list) {
            	countryList.append(visaDetails.getVisaCountry()).append(",");
            }

            employeeES.setVisaCountry(CommonUtils.removeLastCommaFromString(countryList));

        }
    }
    
    public void findEmployeeVisaType(String employeeId, EmployeeES employeeES) throws Exception {

        log.info("EmployeeService :findEmployeeVisaType() :{}", employeeId);
      
        List<VisaDetails> list = visaDetailsRepository.findByEmpId(employeeId);
        if (list != null && !list.isEmpty()) {
            StringBuilder visaList = new StringBuilder();
            
            for (VisaDetails visaDetails : list) {
            	visaList.append(visaDetails.getVisaType()).append(",");
            }

            employeeES.setVisaType(CommonUtils.removeLastCommaFromString(visaList));

        }
    }
    
    public void findEmployeeCertificate(String employeeId, EmployeeES employeeES) throws Exception {

        log.info("EmployeeService :findEmployeeCertificate() :{}", employeeId);
      
        List<EmployeeCertificate> list = certificateRepository.findByEmpId(employeeId);
        if (list != null && !list.isEmpty()) {
            StringBuilder certificateList = new StringBuilder();
            
            for (EmployeeCertificate employeeCertificate : list) {
            	certificateList.append(employeeCertificate.getCertificateName()).append(",");
            }
           
            employeeES.setCertificates(CommonUtils.removeLastCommaFromString(certificateList));

        }
    }
}
