package com.oit.skillportal.service;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import com.fasterxml.jackson.databind.util.ArrayBuilders.LongBuilder;
import com.oit.skillportal.constants.*;
import com.oit.skillportal.dao.EmployeeSearchDao;
import com.oit.skillportal.dto.*;
import com.oit.skillportal.entity.*;
import com.oit.skillportal.repository.*;
import com.oit.skillportal.utility.CommonUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.oit.skillportal.enums.CommonStatus;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@AllArgsConstructor
@NoArgsConstructor
@Slf4j
@Service
public class EmployeeService {

    @Autowired
    EmployeeRepository employeeRepository;

    @Autowired
    UserRoleRepository userRoleRepository;

    @Autowired
    CompetencyRepository competencyRepository;

    @Autowired
    Competency_newRepository competency_newRepository;

    @Autowired
    CertificateRepository certificateRepository;

    @Autowired
    UserService userService;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private DesignationRepository designationRepository;

    @Autowired
    private LocationRepository locationRepository;

    @Autowired
    RemarkRepository remarkRepository;

    @Autowired
    private EducationRepository educationRepository;

    @Autowired(required = true)
    private RoleRepository roleRepository;

    @Autowired
    EmployeeCompetencyRepository employeeCompetencyRepository;

    @Autowired
    EmployeeCompetency_NewRepository employeeCompetency_NewRepository;

    @Autowired
    EmployeeCompetencyAttributeRepository employeeCompetencyAttributeRepository;

    @Autowired
    CompetencyAttributeRepository competencyAttributeRepository;
    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private UploadService uploadService;

    @Autowired
    private ResourceAllocationRepository resourceAllocationRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private EmployeeTypeRepository employeeTypeRepository;

    @Autowired
    private AllocationHistoryRepository allocationHistoryRepository;

    @Autowired
    private AuditTrailService auditTrailService;

    @Autowired
    private AuthUserRepository authUserRepository;

    @Autowired
    private EmployeeSearchDao employeeSearchDao;

    @Autowired
    VisaDetailsRepository visaDetailsRepository;



    /**
     * @param employeeDto
     * @return
     * @throws Throwable
     */
    @Transactional
    public EmployeeDto saveEmpolyee(EmployeeDto employeeDto)  {

        log.info("EmployeeService :saveEmpolyee()  {} ", employeeDto.getEmployeeId());
        //Audit Trail UniqueId
        String auditTrailUUID = UUID.randomUUID().toString();
        Date date=new Date();
        Date dateNull=null;


        List<CertificateDto> certificateDtoList = employeeDto.getCertificates();
        List<EmployeeCompetencyDto> skillsDtoList = employeeDto.getCompetencies();
        List<EmployeeCompetency_NewDto> skillsDtoList1 = employeeDto.getCompetenciesNew();
        List<VisaDetailsDto> visaDetailsDtoList = employeeDto.getVisas();
        Employee newEmployee = null;

        // map employee
        Employee employee = modelMapper.map(employeeDto, Employee.class);
        employee.setRoleId(employeeDto.getRoleId());
        employee.setFirstName(CommonUtils.capitalizeFirstLetter(employee.getFirstName()));

        employee.setMiddleName(CommonUtils.capitalizeFirstLetter(employee.getMiddleName()));
        employee.setLastName(CommonUtils.capitalizeFirstLetter(employee.getLastName()));
        employee.setDeployable(100l);
        if (Boolean.TRUE.equals(employeeDto.getResumeUploaded())) {
            employee.setUpdateDate(LocalDateTime.now());
        } else {
            employee.setUpdateDate(null);
        }

        if (!employee.getOfficeLocation().equalsIgnoreCase("J&K"))
            employee.setOfficeLocation(CommonUtils.capitalizeFirstLetter(employee.getOfficeLocation()));

        employee.setDepartmentName(employee.getDepartmentName());
        // check if employee already exists in DB. exit operation if found
        // require custom exception thrown

        // set Certificates
        setCertificates(employee, certificateDtoList);

        // adjust employee experience to current date
        setExperiance(employee);

        //set VisaDetails
        setVisaDetails(employee, visaDetailsDtoList);

        try {

            // save employee
            newEmployee = employeeRepository.save(employee);

            //Create OAuthUser
            AuthUser authUser = authUserTransfer(newEmployee);
            authUserRepository.save(authUser);

            log.info("emplyee saved ");

            //Audit Trail
            auditTrailService.createAuditTrailForEntity(null, newEmployee, Employee.class, employeeDto.getAuEmployeeId(), employeeDto.getRemark(), "/createEmployee", EntityModificationType.CreateEmployee, auditTrailUUID);
        } catch (Exception ex) {
            log.error("EmployeeService :saveEmpolyee() : error: ", ex.fillInStackTrace());

        }
        EmployeeDto newEmployeeDto = null;
        if (newEmployee != null) {

            saveSkills(newEmployee, skillsDtoList, employeeDto.getAuEmployeeId(), employeeDto.getRemark(), "/createEmployee", auditTrailUUID);
            saveSkillsNew(newEmployee, skillsDtoList1, employeeDto.getAuEmployeeId(), employeeDto.getRemark(), "/createEmployee", auditTrailUUID);

            userService.saveUserWithAuditTrail(employee, employeeDto.getAuEmployeeId(), employeeDto.getRemark(), "/createEmployee", auditTrailUUID);
            newEmployeeDto = modelMapper.map(newEmployee, EmployeeDto.class);

            log.info("EmployeeService :saveEmpolyee() : success");
        }
        //
        return newEmployeeDto;

    }

    /**
     * @param //deployable
     * @param //ga
     * @param //oh
     * @param //effectiveDate
     */

    public void saveAllocationDetails(Employee employee, String auEmployeeId, String remark, String apiName, String auditTrailUUID) {
        log.info("EmployeeService : saveAllocationDetails()");

        AllocationHistory allocation = new AllocationHistory();

        Project project = projectRepository.findFirstByShortName("Corporate Bench");


        if (project != null) {

            if (employee.getDateOfJoin().after(project.getActualStartDate())) {
                allocation.setDeployable(employee.getDeployable());
                allocation.setOh(employee.getOh());
                allocation.setGa(employee.getGa());
                allocation.setEmployeeId(employee.getEmployeeId());
                allocation.setEffectiveDate(employee.getEffectiveDate());
                allocation.setStartDate(employee.getDateOfJoin());
                allocation.setEndDate(project.getActualEndDate());

            }

            if (employee.getDateOfJoin().before(project.getActualStartDate())) {

                allocation.setStartDate(project.getActualStartDate());
                allocation.setEndDate(project.getActualEndDate());
                allocation.setDeployable(employee.getDeployable());
                allocation.setOh(employee.getOh());
                allocation.setGa(employee.getGa());
                allocation.setEmployeeId(employee.getEmployeeId());
                allocation.setEffectiveDate(employee.getEffectiveDate());


            }


            allocationHistoryRepository.save(allocation);

            auditTrailService.createAuditTrailForEntity(
                    null,
                    allocation,
                    AllocationHistory.class,
                    auEmployeeId,
                    remark,
                    apiName,
                    EntityModificationType.CreateAllocationHistory,
                    auditTrailUUID
            );

        }
    }


    public void editAllocationDetails(Employee employee, String auEmployeeId, String remark, String apiName, String auditTrailUUID) throws ParseException {
        log.info("EmployeeService : editAllocationDetails()");

        AllocationHistory allocation = new AllocationHistory();

        Project project = projectRepository.findFirstByShortName("Corporate Bench");

        AllocationHistory history = allocationHistoryRepository.findFirstByEmployeeIdOrderByCreatedOnDesc(employee.getEmployeeId());
        String historyBeforeEdit = auditTrailService.getJsonFromEntity(history, AllocationHistory.class);

        if (project != null) {
            if (!employee.getEffectiveDate().equals(history.getEffectiveDate())) {

                Date previousDate = CommonUtils.getPreviousDate(employee.getEffectiveDate());
                history.setEndDate(previousDate);

                allocation.setStartDate(employee.getEffectiveDate());
                allocation.setEndDate(project.getActualEndDate());
                allocation.setDeployable(employee.getDeployable());
                allocation.setOh(employee.getOh());
                allocation.setGa(employee.getGa());
                allocation.setEmployeeId(employee.getEmployeeId());
                allocation.setEffectiveDate(employee.getEffectiveDate());
                AllocationHistory savedAllocation = allocationHistoryRepository.save(allocation);
                //Audit Trail
                auditTrailService.createAuditTrailForEntity(null, savedAllocation, AllocationHistory.class, auEmployeeId, remark, apiName, EntityModificationType.CreateAllocationHistory, auditTrailUUID);
            }

            if (employee.getEffectiveDate().equals(history.getEffectiveDate())) {


                history.setDeployable(employee.getDeployable());
                history.setGa(employee.getGa());
                history.setOh(employee.getOh());

                AllocationHistory historySaved = allocationHistoryRepository.save(history);

                //Audit Trail
                String historyAfterEdit = auditTrailService.getJsonFromEntity(historySaved, AllocationHistory.class);
                auditTrailService.createAuditTrailForEntity(historyBeforeEdit, historyAfterEdit, AllocationHistory.class.getSimpleName(), auEmployeeId, remark, apiName, EntityModificationType.EditAllocationHistory, auditTrailUUID);
            }


        }
    }

    /**
     * @param employeeId
     * @return
     */
    public List<AllocationHistory> getAllocationHistory(String employeeId) {
        //fetch data from allocaition_history table

        return allocationHistoryRepository.findAllByEmployeeId(employeeId);


    }

    /**
     * @param newEmployee
     * @throws Throwable
     */
    public void saveBenchAllocation(Employee newEmployee, String auEmployeeId, String remark, String apiName, String auditTrailUUID) throws Throwable {

        log.info("EmployeeService : saveBenchAllocation()");
        ResourceAllocation allocation = new ResourceAllocation();
        //read this date from .properties file.

        Project project = projectRepository.findFirstByShortName("Corporate Bench");


        if (project != null) {
            /** get Central bench project details. **/

            allocation.setProject(project);

            if (newEmployee.getDateOfJoin().before(project.getActualStartDate()) || !newEmployee.getDateOfJoin().after(project.getActualStartDate())) {
                allocation.setAllocationStartDate(project.getActualStartDate());

            }
            if (newEmployee.getDateOfJoin().after(project.getActualStartDate())) {
                allocation.setAllocationStartDate(newEmployee.getDateOfJoin());
            }

            allocation.setAllocationEndDate(project.getPlannedEndDate());
            allocation.setEmployee(newEmployee);
            allocation.setPercentageOfAllocation(newEmployee.getDeployable());
            if (newEmployee.getDeployable() == 0) {
                allocation.setRemainingHrsAvailable(Long.valueOf(0));
            } else
                allocation.setRemainingHrsAvailable(8 - (newEmployee.getDeployable() * 8 / 100));

            allocation.setAllocationType(AllocationType.NONBILLABLE);
            allocation.setSubAllocationType(SubAllocationType.CENTRALBENCH);
            allocation.setAllocationStatus(AllocationStatus.BENCH);

        }
        log.info("EmployeeService : saveBenchAllocation() saving allocation {}", allocation);
        try {
            resourceAllocationRepository.save(allocation);

            //Audit Trail
            auditTrailService.createAuditTrailForEntity(
                    null,
                    allocation,
                    ResourceAllocation.class,
                    auEmployeeId,
                    remark,
                    apiName,
                    EntityModificationType.CreateResourceAllocation,
                    auditTrailUUID
            );

        } catch (Exception e) {
            log.error("EmployeeService : saveBenchAllocation() :error", e.fillInStackTrace());
        }
        log.info("EmployeeService : saveBenchAllocation() :success");
    }


    public void editBenchAllocation(Employee newEmployee) throws Throwable {

        log.info("EmployeeService : editBenchAllocation()");
        ResourceAllocation allocation = new ResourceAllocation();
        //read this date from .properties file.


        Project project = projectRepository.findFirstByShortName("Corporate Bench");


        ResourceAllocation benchAllocation = resourceAllocationRepository
                .findFirstByEmployeeAndSubAllocationTypeOrderByCreatedOnDesc(newEmployee, SubAllocationType.CENTRALBENCH);
        Date previousDate = CommonUtils.getPreviousDate(newEmployee.getEffectiveDate());
        benchAllocation.setAllocationEndDate(previousDate);

        if (project != null) {
            /** get Central bench project details. **/

            allocation.setProject(project);

            if (newEmployee.getDateOfJoin().before(project.getActualStartDate()) || !newEmployee.getDateOfJoin().after(project.getActualStartDate())) {
                allocation.setAllocationStartDate(project.getActualStartDate());

            }
            if (newEmployee.getDateOfJoin().after(project.getActualStartDate())) {
                allocation.setAllocationStartDate(newEmployee.getEffectiveDate());
            }

            allocation.setAllocationEndDate(project.getPlannedEndDate());
            allocation.setEmployee(newEmployee);
            allocation.setPercentageOfAllocation(newEmployee.getDeployable());
            if (newEmployee.getDeployable() == 0) {
                allocation.setRemainingHrsAvailable(Long.valueOf(0));
            } else
                allocation.setRemainingHrsAvailable(8 - (newEmployee.getDeployable() * 8 / 100));

            allocation.setAllocationType(AllocationType.NONBILLABLE);
            allocation.setSubAllocationType(SubAllocationType.CENTRALBENCH);
            allocation.setAllocationStatus(AllocationStatus.BENCH);

        }
        log.info("EmployeeService : saveBenchAllocation() saving allocation {}", allocation);
        try {

            resourceAllocationRepository.save(allocation);


        } catch (Exception e) {
            log.error("EmployeeService : saveBenchAllocation() :error", e.fillInStackTrace());
        }
        log.info("EmployeeService : saveBenchAllocation() :success");
    }


    /**
     * @param employee
     * @param certificateDtoList
     */
    private void setCertificates(Employee employee, List<CertificateDto> certificateDtoList) {
        log.info("EmployeeService :setCertificates() ");
        List<EmployeeCertificate> employeeCertificateList = new ArrayList<>();

        if (certificateDtoList != null && !certificateDtoList.isEmpty()) {

            employeeCertificateList = mapList(certificateDtoList, EmployeeCertificate.class);

            log.info(" input certificates list size is {}", employeeCertificateList.size());
        }

        employee.getCertificates().clear();
        employee.setCertificates(employeeCertificateList);

    }

    /**
     * to save input skills of employee
     *
     * @param employee
     * @param //CompetencyDto
     */
    private void saveSkills(Employee employee, List<EmployeeCompetencyDto> skillsDtoList, String auEmployeeId, String remark, String apiName, String auditTrailUUID) {
        // save skills

        log.info("EmployeeService :saveSkills() :start:");
        if (skillsDtoList != null && !skillsDtoList.isEmpty()) {
            log.info("EmployeeService :saveSkills() :start: input total: {} ", skillsDtoList.size());

            for (EmployeeCompetencyDto competencyDto : skillsDtoList) {

                log.info("saving comptency ===== {}", competencyDto.getId());

                EmployeeCompetency employeeCompetency = new EmployeeCompetency();

                employeeCompetency.setCompetencyId(competencyDto.getId());
                employeeCompetency.setEmployeeId(employee.getEmployeeId());
                employeeCompetency.setName(competencyDto.getName());

                EmployeeCompetency savedEmployeeCompetency = employeeCompetencyRepository.save(employeeCompetency);
                //Audit Trail
                auditTrailService.createAuditTrailForEntity(
                        null,
                        savedEmployeeCompetency,
                        EmployeeCompetency.class,
                        auEmployeeId,
                        remark,
                        apiName,
                        EntityModificationType.CreateEmployeeCompetency,
                        auditTrailUUID
                );

                log.info("saved comptency ==== {}", savedEmployeeCompetency.getId());

                log.info("saving attributes =====");
                List<AttributeDto> attributes = competencyDto.getAttributes();
                if (attributes != null && !attributes.isEmpty()) {
                    log.info("saving attributes total: ===== {}", attributes.size());

                    for (AttributeDto attr : attributes) {

                        EmployeeCompetencyAttribute employeeCompetencyAttribute = new EmployeeCompetencyAttribute();

                        employeeCompetencyAttribute.setEmployeeCompetency(savedEmployeeCompetency.getId());
                        employeeCompetencyAttribute.setCompetencyAttributeId(attr.getId());
                        employeeCompetencyAttribute.setName(attr.getName());
                        employeeCompetencyAttribute.setMaxScore(attr.getMaxScore());

                        employeeCompetencyAttributeRepository.save(employeeCompetencyAttribute);
                        //Audit Trail
                        auditTrailService.createAuditTrailForEntity(
                                null,
                                employeeCompetencyAttribute,
                                EmployeeCompetencyAttribute.class,
                                auEmployeeId,
                                remark,
                                apiName,
                                EntityModificationType.CreateEmployeeCompetencyAttribute,
                                auditTrailUUID
                        );

                    }

                }

            }

            log.info("EmployeeService :setSkills() : completed:");
        }
    }


    private void saveSkillsNew(Employee employee, List<EmployeeCompetency_NewDto> inputCompetencyList, String auEmployeeId, String remark, String apiName, String auditTrailUUID) {
        log.info("EmployeeService :editSkills() :start:...............");
        // add new data
        for (EmployeeCompetency_NewDto competencyDto : inputCompetencyList) {
            EmployeeCompetency_new employeeCompetency = buildEmployeeCompetencyObjectNew(competencyDto, employee);
            Long Count=employeeCompetency_NewRepository.countByEmployeeIdAndCompetencySet(employee.getEmployeeId(), CompetencySet.valueOf(CommonUtils.capitalizeStringRemoveSpace(competencyDto.getCompetencySet())));
            if(Count<=4) {
                EmployeeCompetency_new savedEmployeeCompetencyNew = employeeCompetency_NewRepository.save(employeeCompetency);

                log.info("saved comptency ==== {}" + savedEmployeeCompetencyNew.getId());
                //Audit Trail
                auditTrailService.createAuditTrailForEntity(null, savedEmployeeCompetencyNew, EmployeeCompetency_new.class, auEmployeeId, remark, apiName, EntityModificationType.CreateEmployeeCompetency, auditTrailUUID);
                log.info("EmployeeService :editSkills() : done:....................");
            } }
    }

    /**
     * @param employee
     */
    private void setExperiance(Employee employee) {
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

        employee.setExpAsOfInYears(expInyrs);
        employee.setExpAsOfInMonths(expInMonths);

    }

    /**
     * @param <S>
     * @param <T>
     * @param source
     * @param targetClass
     * @return
     */
    <S, T> List<T> mapList(List<S> source, Class<T> targetClass) {
        return source.stream().map(element -> modelMapper.map(element, targetClass)).collect(Collectors.toList());
    }

    @Transactional
    public Employee justUpdateEmployee(String employeeId, String newResumeFileName) {
        if (employeeId == null || newResumeFileName == null) {
            throw new RuntimeException("Employee ID or resume file name cannot be null!");
        }

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found!"));

        employee.setUploadResume(newResumeFileName);
        employee.setResumeUploaded(true);
        employee.setUpdateDate(LocalDateTime.now());
        employee.setSkipUpdatedOn(true);

        return employee; // will be automatically persisted due to @Transactional
    }



    /**
     * @param employeeDto
     * @return
     * @throws Throwable
     */
    public Employee editEmpolyee(EmployeeDto employeeDto) throws Throwable {
        log.info("EmployeeService :editEmpolyee()");
        //Audit Trail UniqueId
        String auditTrailUUID = UUID.randomUUID().toString();
        Date date=new Date();
        Date dateNull=null;
        Employee employee = modelMapper.map(employeeDto, Employee.class);

        // emp from DB
        Optional<Employee> employeeObject = employeeRepository.findById(employeeDto.getEmployeeId());

        List<CertificateDto> certificateDtoList = employeeDto.getCertificates();
        List<EmployeeCompetencyDto> skillsDtoList = employeeDto.getCompetencies();

        List<EmployeeCompetency_NewDto> skillsDtoList1 = employeeDto.getCompetenciesNew();
        List<VisaDetailsDto> visaDetailsDtoList = employeeDto.getVisas();


        Role dbRole = roleRepository.getById(employeeDto.getRoleId());

        Employee newEmployee = null;

        employee.setRoleId(dbRole.getId());
        employee.setFirstName(CommonUtils.capitalizeFirstLetter(employeeDto.getFirstName()));
        employee.setMiddleName(CommonUtils.capitalizeFirstLetter(employeeDto.getMiddleName()));
        employee.setLastName(CommonUtils.capitalizeFirstLetter(employeeDto.getLastName()));
        employee.setDeployable(100l);
        if(employeeDto.getResumeUploaded()==true) {
          
            if(employeeObject.get().getUploadResume().equalsIgnoreCase(employeeDto.getUploadResume())){
                employee.setUpdateDate(employeeObject.get().getUpdateDate());
            }
            else{
                employee.setUpdateDate(LocalDateTime.now());
            }
        }
        else {
            employee.setUpdateDate(null);

        }
        // set Certificates
        setCertificates(employee, certificateDtoList);

        // adjust employee experience to current date
        setExperiance(employee);

        //set VisaDetails
        setVisaDetails(employee, visaDetailsDtoList);


        if (employeeObject.isPresent()) {
            String entityBeforeModification = auditTrailService.getJsonFromEntity(employeeObject.get(), Employee.class);
            newEmployee = employeeRepository.save(employee);
            String entityAfterModification = auditTrailService.getJsonFromEntity(newEmployee, Employee.class);

            log.info("EmployeeService :editEmpolyee() : success");
            //Audit Trail
            auditTrailService.createAuditTrailForEntity(entityBeforeModification, entityAfterModification, Employee.class.getSimpleName(), employeeDto.getAuEmployeeId(), employeeDto.getRemark(), "/editEmployee", EntityModificationType.EditEmployee, auditTrailUUID);
        }

        if (newEmployee != null) {


            userService.editUserWithAuditTrail(newEmployee, employeeDto.getAuEmployeeId(), employeeDto.getRemark(), "/editEmployee", auditTrailUUID);


//            editSkills(newEmployee, skillsDtoList, employeeDto.getAuEmployeeId(), employeeDto.getRemark(), "/editEmployee", auditTrailUUID);
            editSkillsNew(newEmployee, skillsDtoList1, employeeDto.getAuEmployeeId(), employeeDto.getRemark(), "/editEmployee", auditTrailUUID);

            //editBenchAllocation(newEmployee);


            if (!newEmployee.getRemark().isBlank() && newEmployee.getRemark()!=null) {
                saveRemarks(employee.getEmployeeId(), employeeDto.getRemark(), employeeDto.getRemarkMadeBy(), employeeDto.getRemarkDesignation());
            }

            log.info("EmployeeService :editEmpolyee() : success");
        }

        return newEmployee;
    }

//    public Employee editEmpolyeeNew(EmployeeDto employeeDto) throws Throwable {
//        log.info("EmployeeService :editEmpolyeeNew()");
//        //Audit Trail UniqueId
//        String auditTrailUUID = UUID.randomUUID().toString();
//
//        Employee employee = modelMapper.map(employeeDto, Employee.class);
//
//        // emp from DB
//        Optional<Employee> employeeObject = employeeRepository.findById(employeeDto.getEmployeeId());
//
//        List<CertificateDto> certificateDtoList = employeeDto.getCertificates();
//        List<EmployeeCompetency_NewDto> skillsDtoList = employeeDto.getCompetenciesNew();
//
//        Role dbRole = roleRepository.getById(employeeDto.getRoleId());
//
//        Employee newEmployee = null;
//
//        employee.setRoleId(dbRole.getId());
//        employee.setFirstName(CommonUtils.capitalizeFirstLetter(employeeDto.getFirstName()));
//        employee.setMiddleName(CommonUtils.capitalizeFirstLetter(employeeDto.getMiddleName()));
//        employee.setLastName(CommonUtils.capitalizeFirstLetter(employeeDto.getLastName()));
//
//        // set Certificates
//        setCertificates(employee, certificateDtoList);
//
//        // adjust employee experience to current date
//        setExperiance(employee);
//
//
//        if (employeeObject.isPresent()) {
//            String entityBeforeModification = auditTrailService.getJsonFromEntity(employeeObject.get(), Employee.class);
//            newEmployee = employeeRepository.save(employee);
//            String entityAfterModification = auditTrailService.getJsonFromEntity(newEmployee, Employee.class);
//
//            log.info("EmployeeService :editEmpolyee() : success");
//            //Audit Trail
//            auditTrailService.createAuditTrailForEntity(entityBeforeModification, entityAfterModification, Employee.class.getSimpleName(), employeeDto.getAuEmployeeId(), employeeDto.getRemark(), "/editEmployee", EntityModificationType.EditEmployee, auditTrailUUID);
//        }
//
//        if (newEmployee != null) {
//
//
//            userService.editUserWithAuditTrail(newEmployee, employeeDto.getAuEmployeeId(), employeeDto.getRemark(), "/editEmployee", auditTrailUUID);
//
//
//            editSkillsNew(newEmployee, skillsDtoList, employeeDto.getAuEmployeeId(), employeeDto.getRemark(), "/editEmployee", auditTrailUUID);
//
//
//            //editBenchAllocation(newEmployee);
//           
//
//            if (!newEmployee.getRemark().isBlank()) {
//                saveRemarks(employee.getEmployeeId(), employeeDto.getRemark(), employeeDto.getRemarkMadeBy(), employeeDto.getRemarkDesignation());
//            }
//
//            log.info("EmployeeService :editEmpolyee() : success");
//        }
//
//        return newEmployee;
//    }


    private void saveRemarks(String employeeId, String remarkText, String remarkMadeBy, String remarkDesignation) {

        Remark remark = buildRemarkForEditing(employeeId, remarkText, RemarkType.EmployeeEdited, remarkMadeBy, remarkDesignation);
        remarkRepository.save(remark);
    }

    /**
     * @return List<EmployeeDto>
     */
    public List<EmployeeDto> findAllEmployeeByStatus() {
        log.info("EmployeeService :findAllEmployeeByStatus()");

        List<Employee> list = employeeRepository.findAllByStatus();
        List<EmployeeDto> dtolist = null;
        if (list != null && !list.isEmpty()) {

            dtolist = mapList(list, EmployeeDto.class);
            log.info("EmployeeService :findAllEmployeeByStatus(): success");
        }

        return dtolist;
    }

    /**
     * @param id
     * @return
     * @throws ParseException
     */
    public EmployeeDto findEmployeeById(String id) throws ParseException {
        log.info("EmployeeService :findEmployeeById()", id);

        EmployeeDto employeeDto = null;

        Optional<Employee> employee = employeeRepository.findById(id);
        EmployeeDto employeeDto1 = modelMapper.map(employee, EmployeeDto.class);
        if (employee.isPresent()) {
            List<EmployeeCompetencyDto> competencies = loadEmployeeCompetencies(id);
            List<EmployeeCompetency_NewDto> competenciesNew = loadEmployeeCompetenciesNew(id);
            List<VisaDetailsDto> visaDetails = loadVisaDetails(id);
            employeeDto = modelMapper.map(employee.get(), EmployeeDto.class);
            employeeDto.setOfficeLocation(employeeDto.getOfficeLocation().toUpperCase());
            employeeDto.setReportingManager(findReportingManager(employeeDto.getReportingTo()));
            employeeDto.setCompetencies(competencies);
            employeeDto.setCompetenciesNew(competenciesNew);
            employeeDto.setVisas(visaDetails);
//            employeeDto.setPrimarySkill(findEmployeePrimarySkill(id));
            employeeDto.setPrimarySkill(findEmployeePrimarySkillNew(id));
            employeeDto.setSecondarySkill(findEmployeeSecondarySkillNew(id));
            String url = "";

            if (employee.get().getUploadPicture()!=null)
                url = uploadService.getPofileImageURL(employee.get().getUploadPicture());

            employeeDto.setProfilePictureURL(url);
            employeeDto.setUploadResume(employee.get().getUploadResume());
            employeeDto.setResumeUploaded(employee.get().getResumeUploaded());
            employeeDto.setUpdateDate(employee.get().getUpdateDate());
            employeeDto.setLastUpdated(employee.get().getUpdatedOn());

            List<ResourceAllocation> presentlist = findPresentAllocations(employee.get());



            Map<Integer, List<PresentAllocationDto>> map1 = loadEmployeePresentAllocations(employee.get(), presentlist);
            for (Map.Entry<Integer, List<PresentAllocationDto>> entry : map1.entrySet()) {
                Integer key = entry.getKey();
                employeeDto.setOnGoingProjects(key);
                List<PresentAllocationDto> presentAllocations = entry.getValue();
                employeeDto.setPresentAllocation(presentAllocations);
            }

            List<ResourceAllocation> completedList = findCompletedAllocations(employee.get());
            Map<Integer, List<ProjectHistoryDto>> map2 = loadEmployeeCompletedAllocations(employee.get(),
                    completedList);

            for (Map.Entry<Integer, List<ProjectHistoryDto>> entry : map2.entrySet()) {
                Integer key = entry.getKey();
                employeeDto.setCompletedProjects(key);
                List<ProjectHistoryDto> projectHistory = entry.getValue();

                List<RemarkDto> list = getRemarksHistory(RemarkType.EmployeeEdited, id);
                employeeDto.setRemarksTrail(list);
                employeeDto.setProjectHistory(projectHistory);
            }

            List<ResourceAllocation> futureList = findFutureAllocations(employee.get());
            List<ProjectHistoryDto> futureAllocations = loadEmployeeFutureAllocations(employee.get(), futureList);
            employeeDto.setFutureAllocation(futureAllocations);
            employeeDto.setNoOfFutureAllocations(futureAllocations.size());
            long ohAllocationPercent = ohAllocatedPercent(employee.get());
            long projectBenchPercent=projectBenchPercent(employee.get());

            long gAAllocationPercent = gAAllocatedPercent(employee.get());
            long benchAllocation = findBenchAllocation(employee.get());

            long projectAllocatedPercent = projectAllocatedPercent(employee.get());


            ChartDataDto chartData = new ChartDataDto();

            chartData.setGa(gAAllocationPercent);


            chartData.setOh(ohAllocationPercent);
            chartData.setProjectBench(projectBenchPercent);


            chartData.setDeployable(benchAllocation);

            chartData.setPercentageOfAllocation(projectAllocatedPercent);

            employeeDto.setChartData(chartData);

            EmployeeAllocationDataDto allocationdata = findAllocationByEmployee(employee.get());

            employeeDto.setDeployable(employee.get().getDeployable());
            employeeDto.setPercentageOfAllocation(allocationdata.getPercentageOfAllocation());

            // ResourceAllocation benchAllocation=findBenchAllocation(employee.get());

            List<AllocationHistory> allocationHistory = getAllocationHistory(employee.get().getEmployeeId());
            employeeDto.setAllocationHistory(allocationHistory);
        }

        return employeeDto;

    }

    public List<VisaDetailsDto> loadVisaDetails(String id)
    {
        List<VisaDetailsDto> visaDetailsDtoList = new ArrayList<>();
        List<VisaDetails> visaDetailsList = visaDetailsRepository.findByEmpId(id);

        for (VisaDetails visaDetails : visaDetailsList) {
            VisaDetailsDto visaDetailsDto = modelMapper.map(visaDetails, VisaDetailsDto.class);

            visaDetailsDtoList.add(visaDetailsDto);
        }
        return visaDetailsDtoList;
    }



    public long findBenchAllocation(Employee employee) throws ParseException {

        Date d1 = new Date();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        String date = dateFormat.format(d1);
        Date currentDate = dateFormat.parse(date);


        SubAllocationType benchProject=SubAllocationType.CENTRALBENCH;
        long deployed = 0L;
        List<ResourceAllocation> list = resourceAllocationRepository.findBySubAllocationTypeAndEmployeeAndPercentageOfAllocationNotAndAllocationStartDateLessThanEqualAndAllocationEndDateGreaterThanEqual(benchProject, employee, 0l, currentDate, currentDate);
        if (list != null && !list.isEmpty()) {

            for (ResourceAllocation allocation : list) {

                System.out.println("---loop------: " + allocation.getPercentageOfAllocation());

                deployed = deployed + allocation.getPercentageOfAllocation();

                // deployed = deployed + allocation.getPercentageOfAllocation();
            }
        }
        log.info("EmployeeService : gAAllocatedPercent() employee is  {}% deployed ", deployed);
        return deployed;
    }




    public long projectAllocatedPercent(Employee employee) throws ParseException {


        Date d1 = new Date();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        String date = dateFormat.format(d1);
        Date currentDate = dateFormat.parse(date);
        // currentDate between allocation.startDate and allocation.endDate
        List<SubAllocationType> projects = new ArrayList<>();

        projects.add(SubAllocationType.CENTRALBENCH);
        projects.add(SubAllocationType.GA);
        projects.add(SubAllocationType.OH);
        projects.add(SubAllocationType.PROJECTBENCH);

        //types.add(SubAllocationType.PROJECTBENCH);
        long deployed = 0L;
        List<ResourceAllocation> list = resourceAllocationRepository.findByEmployeeAndSubAllocationTypeNotInAndAllocationStartDateLessThanEqualAndAllocationEndDateGreaterThanEqual(employee, projects, currentDate, currentDate);
        if (list != null && !list.isEmpty()) {

            for (ResourceAllocation allocation : list) {

                System.out.println("---loop------: " + allocation.getPercentageOfAllocation());


                deployed = deployed + allocation.getPercentageOfAllocation();


                //deployed = deployed + allocation.getPercentageOfAllocation();
            }
        }
        log.info("EmployeeService : findEmployeeAllocatedPercent() employee is  {}% deployed ", deployed);
        return deployed;
    }



    public long projectBenchPercent(Employee employee) throws ParseException {

        Date d1 = new Date();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        String date = dateFormat.format(d1);
        Date currentDate = dateFormat.parse(date);


        SubAllocationType oh= SubAllocationType.PROJECTBENCH;
        long deployed = 0L;
        List<ResourceAllocation> list = resourceAllocationRepository
                .findByEmployeeAndSubAllocationTypeAndAllocationStartDateLessThanEqualAndAllocationEndDateGreaterThanEqual(employee,
                        oh, currentDate, currentDate);
        if (list != null && !list.isEmpty()) {

            for (ResourceAllocation allocation : list) {

                System.out.println("---loop------: " + allocation.getPercentageOfAllocation());

                deployed = deployed + allocation.getPercentageOfAllocation();

                // deployed = deployed + allocation.getPercentageOfAllocation();
            }
        }
        log.info("EmployeeService : ohAllocatedPercent() employee is  {}% deployed ", deployed);
        return deployed;
    }








    public long ohAllocatedPercent(Employee employee) throws ParseException {

        Date d1 = new Date();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        String date = dateFormat.format(d1);
        Date currentDate = dateFormat.parse(date);


        SubAllocationType oh= SubAllocationType.OH;
        long deployed = 0L;
        List<ResourceAllocation> list = resourceAllocationRepository
                .findByEmployeeAndSubAllocationTypeAndAllocationStartDateLessThanEqualAndAllocationEndDateGreaterThanEqual(employee,
                        oh, currentDate, currentDate);
        if (list != null && !list.isEmpty()) {

            for (ResourceAllocation allocation : list) {

                System.out.println("---loop------: " + allocation.getPercentageOfAllocation());

                deployed = deployed + allocation.getPercentageOfAllocation();

                // deployed = deployed + allocation.getPercentageOfAllocation();
            }
        }
        log.info("EmployeeService : ohAllocatedPercent() employee is  {}% deployed ", deployed);
        return deployed;
    }

    public long gAAllocatedPercent(Employee employee) throws ParseException {

        Date d1 = new Date();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        String date = dateFormat.format(d1);
        Date currentDate = dateFormat.parse(date);
        // currentDate between allocation.startDate and allocation.endDate

        //  Project ga = projectRepository.findByShortName("G&A");
        SubAllocationType ga=SubAllocationType.GA;
        // types.add(SubAllocationType.PROJECTBENCH);
        long deployed = 0L;
        List<ResourceAllocation> list = resourceAllocationRepository
                .findByEmployeeAndSubAllocationTypeAndAllocationStartDateLessThanEqualAndAllocationEndDateGreaterThanEqual(employee,
                        ga, currentDate, currentDate);
        if (list != null && !list.isEmpty()) {

            for (ResourceAllocation allocation : list) {

                System.out.println("---loop------: " + allocation.getPercentageOfAllocation());

                deployed = deployed + allocation.getPercentageOfAllocation();

                // deployed = deployed + allocation.getPercentageOfAllocation();
            }
        }
        log.info("EmployeeService : gAAllocatedPercent() employee is  {}% deployed ", deployed);
        return deployed;
    }


    private List<ResourceAllocation> findFutureAllocations(Employee employee) throws ParseException {

        log.info("EmployeeService : findFutureAllocations() ");
        Date d1 = new Date();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        String date = dateFormat.format(d1);
        Date currentDate = dateFormat.parse(date);
        // currentDate between allocation.startDate and allocation.endDate

        return resourceAllocationRepository.findByEmployeeAndAllocationStartDateAfterOrderByCreatedOnDesc(employee,
                currentDate);


    }

    private List<ResourceAllocation> findCompletedAllocations(Employee employee) throws ParseException {

        log.info("EmployeeService : findCompletedAllocations() ");
        Date d1 = new Date();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        String date = dateFormat.format(d1);
        Date currentDate = dateFormat.parse(date);
        // currentDate between allocation.startDate and allocation.endDate

        List<AllocationStatus> statuslist = new ArrayList<>();
        //statuslist.add(AllocationStatus.INACTIVE);
        statuslist.add(AllocationStatus.INACTIVEBENCH);
        return resourceAllocationRepository
                .findByEmployeeAndAllocationEndDateBeforeAndAllocationStatusNotInOrderByCreatedOnDesc(employee,
                        currentDate, statuslist);

    }

    /**
     * @param employee
     * @return
     * @throws ParseException
     */
    public List<ResourceAllocation> findPresentAllocations(Employee employee) throws ParseException {
        log.info("EmployeeService : findPresentAllocations() ");
        Date d1 = new Date();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        String date = dateFormat.format(d1);
        Date currentDate = dateFormat.parse(date);

        return resourceAllocationRepository
                .findByEmployeeAndAllocationStartDateLessThanEqualAndAllocationEndDateGreaterThanEqualOrderByCreatedOnDesc(
                        employee, currentDate, currentDate);




    }

    /**
     * @param employee
     * @return
     * @throws ParseException
     */


    public EmployeeAllocationDataDto findAllocationByEmployee(Employee employee) throws ParseException {
        log.info("EmployeeService : findAllocationByEmployeeId() {} ");

        Date d1 = new Date();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        String date = dateFormat.format(d1);
        Date currentDate = dateFormat.parse(date);

        EmployeeAllocationDataDto employeeAllocationDataDto = new EmployeeAllocationDataDto();

        //AllocationHistory presentDeployable=allocationHistoryRepository.findByEmployeeIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(employee.getEmployeeId(), currentDate,currentDate);


        if (employee != null) {
            employeeAllocationDataDto.setEmployeeName(employee.getFirstName() + " " + employee.getLastName());
            employeeAllocationDataDto.setEmployeeId(employee.getEmployeeId());
            long employeeAllocatedPecent = findEmployeeAllocatedPercent(employee);


            log.info("ResourceAllocationService : deployable is  {} ", employeeAllocatedPecent);

            if (employeeAllocatedPecent == 0) {
                employeeAllocationDataDto.setAllocatedTimeHrs(Long.valueOf(0));
                employeeAllocationDataDto.setAvailableTimeHrs(Long.valueOf(8));
                employeeAllocationDataDto.setPercentageOfAllocation(Long.valueOf(0));

            } else {
                employeeAllocationDataDto.setAllocatedTimeHrs(employeeAllocatedPecent * 8 / 100);
                employeeAllocationDataDto.setAvailableTimeHrs(8 - (employeeAllocatedPecent * 8 / 100));
                employeeAllocationDataDto.setPercentageOfAllocation(employeeAllocatedPecent);

            }

            employeeAllocationDataDto.setReportingToId(employee.getReportingTo());
            employeeAllocationDataDto.setReportingToName(findReportingManager(employee.getReportingTo()));

        }
        return employeeAllocationDataDto;

    }

    /**
     *
     */
    public List<ProjectHistoryDto> loadEmployeeFutureAllocations(Employee employee, List<ResourceAllocation> list) {
        log.info("EmployeeService :loadEmployeeFutureAllocations() {} ", employee);

        List<ProjectHistoryDto> alist = new ArrayList<>();
        if (list != null && !list.isEmpty()) {
            log.info("EmployeeService : future allocations size= {} ", list.size());
            for (ResourceAllocation allocation : list) {
                if (allocation.getPercentageOfAllocation() != 0 && allocation.getPercentageOfAllocation() > 0  && !allocation.getIs_active().equals("D")) {

                    ProjectHistoryDto obj = buildProjectHistoryDto(allocation);


                    Project cbProject=projectRepository.findByShortName("Corporate bench");

                    if (allocation.getProject().getProjectId()==cbProject.getProjectId())
                    {


                        if (allocation.getAllocationType() != null)
                            obj.setAllocationType(allocation.getAllocationType().getTypeName());


                        obj.setAllocationType(AllocationType.NONBILLABLE.getTypeName());

                        obj.setSubAllocationType(allocation.getSubAllocationType().getTypeName());

                        obj.setRole("NA");
                    } else {
                        //onCompletedProjects = onCompletedProjects + 1;
                        obj.setRole(allocation.getProjectRole());
                        obj.setAllocationType(allocation.getAllocationType().getTypeName());
                        //Map<String, String> skillmap = findEmployeePrimarySkill(employee.getEmployeeId());
                        // obj.setPrimarySkills(skillmap);
                    }


                    alist.add(obj);
                }
            }

        }
        return alist;
    }

    /**
     * @param employee
     * @return
     */
    public Map<Integer, List<ProjectHistoryDto>> loadEmployeeCompletedAllocations(Employee employee,
                                                                                  List<ResourceAllocation> list) {
        log.info("EmployeeService :loadEmployeeCompletedAllocations() {} ", employee);


        int onCompletedProjects = 0;
        List<ProjectHistoryDto> alist = new ArrayList<>();
        if (list != null && !list.isEmpty()) {
            log.info("EmployeeService :completed allocatoins size()= {} ", list.size());

            for (ResourceAllocation allocation : list) {
                if (allocation.getPercentageOfAllocation() != 0 && allocation.getPercentageOfAllocation() > 0  && !allocation.getIs_active().equals("D")) {

                    ProjectHistoryDto obj = buildProjectHistoryDto(allocation);

                    Project cbProject=projectRepository.findByShortName("Corporate bench");

                    if (allocation.getProject().getProjectId()==cbProject.getProjectId())
                    {

                        if (allocation.getAllocationType() != null)
                            obj.setAllocationType(allocation.getAllocationType().getTypeName());


                        obj.setAllocationType(AllocationType.NONBILLABLE.getTypeName());

                        obj.setSubAllocationType(allocation.getSubAllocationType().getTypeName());

                        obj.setRole("NA");
                    } else {
                        onCompletedProjects = onCompletedProjects + 1;
                        obj.setRole(allocation.getProjectRole());
                        obj.setAllocationType(allocation.getAllocationType().getTypeName());
                        //Map<String, String> skillmap = findEmployeePrimarySkill(employee.getEmployeeId());
                        // obj.setPrimarySkills(skillmap);
                    }


                    alist.add(obj);
                }
            }

        }

        Integer total = Integer.valueOf(onCompletedProjects);
        Map<Integer, List<ProjectHistoryDto>> map = new HashMap<>();
        map.put(total, alist);
        return map;
    }

    private ProjectHistoryDto buildProjectHistoryDto(ResourceAllocation allocation) {
        ProjectHistoryDto obj = new ProjectHistoryDto();
        obj.setId(allocation.getId());
        obj.setProjectName(allocation.getProject().getShortName());
        obj.setProjectId(allocation.getProject().getProjectId());
        obj.setAccountId(allocation.getProject().getAccount().getAccountId());
        obj.setAccountName(allocation.getProject().getAccount().getName());
        obj.setSubAllocationType(allocation.getSubAllocationType().getTypeName());

        obj.setActualStartDate(allocation.getAllocationStartDate());
        obj.setActualEndDate(allocation.getAllocationEndDate());
        obj.setPrimarySkill("null");
        obj.setPercentOfAllocation(allocation.getPercentageOfAllocation());

        // Fix: Ensure allocation percentage does not exceed 100% for future allocations
        if (allocation.getPercentageOfAllocation() > 100) {
            obj.setPercentOfAllocation(100L);
        }
        if (allocation.getSubAllocationType() == SubAllocationType.CENTRALBENCH
                || allocation.getSubAllocationType() == SubAllocationType.PROJECTBENCH) {

            obj.setRole("NA");

            if (allocation.getAllocationType() != null)
                obj.setAllocationType(allocation.getAllocationType().getTypeName());

            obj.setAllocationType(AllocationType.NONBILLABLE.getTypeName());

        }
        return obj;

    }

    /**
     * @param //employeeId
     * @return
     */

    public Map<Integer, List<PresentAllocationDto>> loadEmployeePresentAllocations(Employee employee,
                                                                                   List<ResourceAllocation> list) {
        log.info("EmployeeService : loadEmployeePresentAllocations() {} ", employee.getEmployeeId());

        int onGoingProjects = 0;
        List<PresentAllocationDto> alist = new ArrayList<>();

        if (list != null && !list.isEmpty()) {
            log.info("EmployeeService : present allocations size()= {} ", list.size());


            for (ResourceAllocation allocation : list) {

                if (allocation.getPercentageOfAllocation() != 0 && allocation.getPercentageOfAllocation() > 0 && !allocation.getIs_active().equals("D")) {
                    PresentAllocationDto obj = new PresentAllocationDto();


                    obj.setId(allocation.getId());
                    obj.setProjectName(allocation.getProject().getShortName());
                    obj.setProjectId(allocation.getProject().getProjectId());
                    obj.setAccountId(allocation.getProject().getAccount().getAccountId());
                    obj.setAccountName(allocation.getProject().getAccount().getName());
                    obj.setAllocationType(allocation.getAllocationType().getTypeName());
                    obj.setSubAllocationType(allocation.getSubAllocationType().getTypeName());

                    obj.setStartDate(allocation.getAllocationStartDate());
                    obj.setEndDate(allocation.getAllocationEndDate());
                    obj.setPercentOfAllocation(allocation.getPercentageOfAllocation());


                    Project cbProject=projectRepository.findByShortName("Corporate bench");

                    if (allocation.getProject().getProjectId()==cbProject.getProjectId()) {


                        if (allocation.getAllocationType() != null)
                            obj.setAllocationType(allocation.getAllocationType().getTypeName());


                        obj.setAllocationType(AllocationType.NONBILLABLE.getTypeName());

                        obj.setSubAllocationType(allocation.getSubAllocationType().getTypeName());

                        obj.setRole("NA");
                    } else {
                        onGoingProjects = onGoingProjects + 1;
                        obj.setRole(allocation.getProjectRole());
                        Map<String, String> skillmap = findEmployeePrimarySkillNew(employee.getEmployeeId());
                        obj.setPrimarySkills(skillmap);
                    }

                    alist.add(obj);
                }
            }

        }
        Integer on = Integer.valueOf(onGoingProjects);
        Map<Integer, List<PresentAllocationDto>> map = new HashMap<>();
        map.put(on, alist);
        return map;
    }


    /**
     * @param employeeId
     * @return
     */
//    private Map<String, String> findEmployeePrimarySkill(String employeeId) {
//
//        log.info("EmployeeService :findEmployeePrimarySkill() :{}", employeeId);
//        Map<String, String> map = new HashMap<>();
//        List<EmployeeCompetency> list = employeeCompetencyRepository
//                .findAllByEmployeeIdOrderByCreatedOnAsc(employeeId);
//        if (list != null && !list.isEmpty()) {
//            StringBuilder attributes = new StringBuilder();
//            StringBuilder skills = new StringBuilder();
//            for (EmployeeCompetency competency : list) {
//
//                skills.append(competency.getName()).append(",");
//
//                List<EmployeeCompetencyAttribute> alist = employeeCompetencyAttributeRepository
//                        .findAllByEmployeeCompetency(competency.getId());
//
//                if (alist != null && !alist.isEmpty()) {
//                    for (EmployeeCompetencyAttribute attriube : alist) {
//                        attributes.append(attriube.getName()).append(",");
//                    }
//
//                }
//
//            }
//
//            log.info("skills are : {}", skills);
//            log.info("attributes are : {}", attributes);
//
//            map.put("skills", CommonUtils.removeLastCommaFromString(skills));
//            map.put("attributes", CommonUtils.removeLastCommaFromString(attributes));
//
//        }
//
//        return map;
//    }
    public Map<String, String> findEmployeePrimarySkillNew(String employeeId) {

        log.info("EmployeeService :findEmployeePrimarySkill() :{}", employeeId);
        Map<String, String> map = new HashMap<>();
        List<EmployeeCompetency_new> list = employeeCompetency_NewRepository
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

            log.info("skills are : {}", skills);
            log.info("subskills are : {}", subskill);

            map.put("skills", CommonUtils.removeLastCommaFromString(skills));
            map.put("subskills", CommonUtils.removeLastCommaFromString(subskill));

        }

        return map;
    }

    public Map<String, String> findEmployeeSecondarySkillNew(String employeeId) {

        log.info("EmployeeService :findEmployeeSecondarySkill() :{}", employeeId);
        Map<String, String> map = new HashMap<>();
        List<EmployeeCompetency_new> list = employeeCompetency_NewRepository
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

            log.info("skills are : {}", skills);
            log.info("subskills are : {}", subskill);

            map.put("skills", CommonUtils.removeLastCommaFromString(skills));
            map.put("subskills", CommonUtils.removeLastCommaFromString(subskill));

        }

        return map;
    }


    public Map<String, String> findEmployeePrimarySkillNew(List<EmployeeCompetency_new> list) {
        Map<String, String> map = new HashMap<>();
        if (list != null && !list.isEmpty()) {
            StringBuilder subskill = new StringBuilder();
            StringBuilder skills = new StringBuilder();
            for (EmployeeCompetency_new competency : list) {
                if(competency.getCompetencySet().equals(CompetencySet.PRIMARY)) {
                    skills.append(competency.getName()).append(",");
                    subskill.append(competency.getSubskill()).append(",");
                }
            }

            log.info("skills are : {}", skills);
            log.info("subskills are : {}", subskill);

            map.put("skills", CommonUtils.removeLastCommaFromString(skills));
            map.put("subskills", CommonUtils.removeLastCommaFromString(subskill));

        }

        return map;
    }



    private List<PresentAllocationDto> findAllBillableAllocation(String employeeId) throws ParseException {

        log.info("EmployeeService :findEmployeePrimarySkill() :{}", employeeId);
        Map<String, String> map = new HashMap<>();
        Date d1=new Date();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        String date = dateFormat.format(d1);
        Date currentDate=dateFormat.parse(date);
        List<ResourceAllocation> list1 =resourceAllocationRepository.getBillableSubAllocationByEmpid(employeeId,currentDate);
        List<PresentAllocationDto> alist = new ArrayList<>();
        if (list1 != null && !list1.isEmpty()) {
            log.info("ResourceAllocationService : findEmployeePrimary1Skill() {} ", list1.size());
            for (ResourceAllocation allocation : list1) {
                if(allocation.getPercentageOfAllocation()!=0) {

                    PresentAllocationDto obj = buildPresentAllocationObject(allocation);
                    alist.add(obj);

                }

            }

        }
        return alist;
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
        List<PresentAllocationDto> alist = new ArrayList<>();
        if (list1 != null && !list1.isEmpty()) {
            log.info("ResourceAllocationService : findEmployeePrimary1Skill() {} ", list1.size());
            for (ResourceAllocation allocation : list1) {
                if(allocation.getPercentageOfAllocation()!=0) {

                    PresentAllocationDto obj = buildPresentAllocationObject(allocation);
                    //   				Long percent=allocation.getPercentageOfAllocation();
                    alist.add(obj);

                }
                Long percent=allocation.getPercentageOfAllocation();
                total_Percentage_of_Allocation+=percent;
            }

        }

        return total_Percentage_of_Allocation;
    }
    public PresentAllocationDto buildPresentAllocationObject(ResourceAllocation allocation) {

        PresentAllocationDto obj = new PresentAllocationDto();

        obj.setId(allocation.getId());

        obj.setProjectName(allocation.getProject().getShortName());
        obj.setProjectId(allocation.getProject().getProjectId());
        obj.setAccountName(allocation.getProject().getAccount().getName());
        obj.setAccountId(allocation.getProject().getAccount().getAccountId());

        obj.setStartDate(allocation.getAllocationStartDate());
        obj.setEndDate(allocation.getAllocationEndDate());

//		obj.setPrimarySkill("null");

        obj.setPercentOfAllocation(allocation.getPercentageOfAllocation());

        if (allocation.getSubAllocationType() == SubAllocationType.CENTRALBENCH
                || allocation.getSubAllocationType() == SubAllocationType.PROJECTBENCH) {

            if (allocation.getAllocationType() != null)
                obj.setAllocationType(allocation.getAllocationType().getTypeName());

            obj.setAllocationType(AllocationType.NONBILLABLE.getTypeName());

            obj.setSubAllocationType(allocation.getSubAllocationType().getTypeName());
            obj.setRole(allocation.getProjectRole());

        } else {
            obj.setAllocationType(allocation.getAllocationType().getTypeName());
            obj.setSubAllocationType(allocation.getSubAllocationType().getTypeName());
            obj.setRole(allocation.getProjectRole());

        }

        return obj;

    }



    /**
     * @param employeeId
     * @return
     */
    public String findReportingManager(String employeeId) {
        log.info("EmployeeService : findReportingManager()");
        Employee empObj = null;
        if (!employeeId.equals("NA")) {
            empObj = employeeRepository.getById(employeeId);
        }
        if (empObj != null) {
            return empObj.getFirstName() + " " + empObj.getLastName() + " (" + empObj.getEmployeeId() + ")";
        } else
            return "";
    }

    /**
     * @param id
     * @return
     */
    public List<EmployeeCompetencyDto> loadEmployeeCompetencies(String id) {

        log.info("EmployeeService : loadEmployeeCompetencies() {}", id);
        List<EmployeeCompetency> competencyList = employeeCompetencyRepository
                .findAllByEmployeeIdOrderByCreatedOnAsc(id);

        List<EmployeeCompetencyDto> employeeCompetencyDtoList = new ArrayList<>();

        if (competencyList != null && !competencyList.isEmpty()) {

            log.info(" total competencies for employee {}", competencyList.size());

            for (EmployeeCompetency employeeCompetency : competencyList) {
                EmployeeCompetencyDto employeeCompetencyDto = modelMapper.map(employeeCompetency,
                        EmployeeCompetencyDto.class);

                Optional<Competency> competency = competencyRepository.findByName(employeeCompetency.getName());
                if (competency.isPresent()) {

                    employeeCompetencyDto.setId(competency.get().getId());
                    employeeCompetencyDto.setEmpComId(employeeCompetency.getId());
                }
                List<AttributeDto> attributes = new ArrayList<>();
                List<EmployeeCompetencyAttribute> attributesList = employeeCompetencyAttributeRepository
                        .findAllByEmployeeCompetency(employeeCompetency.getId());
                log.info("total attributes for" + employeeCompetency.getId() + " are " + attributesList.size());
                if (!attributesList.isEmpty()) {
                    log.info(" setting attributes ===");
                    for (EmployeeCompetencyAttribute employeeCompetencyAttribute : attributesList) {
                        log.info(" attributes is=== {}", employeeCompetencyAttribute.getId());
                        AttributeDto attributeDto = new AttributeDto();

                        attributeDto.setId(employeeCompetencyAttribute.getCompetencyAttributeId());
                        attributeDto.setAttributeId(employeeCompetencyAttribute.getId());
                        attributeDto.setName(employeeCompetencyAttribute.getName());
                        attributeDto.setMaxScore(employeeCompetencyAttribute.getMaxScore());
                        attributes.add(attributeDto);
                    }

                }

                log.info(" attributes dto list size === {}", attributes.size());
                employeeCompetencyDto.setAttributes(attributes);
                employeeCompetencyDtoList.add(employeeCompetencyDto);
            }

            log.info("competency to view is ******* {}", employeeCompetencyDtoList);
        }

        return employeeCompetencyDtoList;
    }


    /**
     * @param id
     * @return
     */
    public boolean checkEmployeeId(String id) {
        log.info("EmployeeService : checkEmployeeId(){}", id);
        return employeeRepository.existsById(id);
    }

    /**
     * @param email
     * @return
     */
    public boolean checkEmployeeEmail(String email) {
        log.info("EmployeeService : checkEmployeeEmail()");
        return employeeRepository.existsByEmail(email);
    }

    /**
     * for soft delete of employee record
     *
     * @param id
     * @param status
     * @return
     */
    private boolean changeStatus(String id, CommonStatus status, String auEmployeeId, String remark, String apiName, String auditTrailUUID) {
        log.info("EmployeeService : changeStatus()");
        Optional<Employee> employee = employeeRepository.findById(id);
        if (employee.isPresent()) {
            Employee emp = employee.get();
            String entityBeforeModification = auditTrailService.getJsonFromEntity(emp, Employee.class);

            emp.setDbStatus(status);
            Employee empAfterDelete = employeeRepository.save(emp);
            String entityAfterModification = auditTrailService.getJsonFromEntity(empAfterDelete, Employee.class);

            //Audit Trail
            EntityModificationType modificationType = EntityModificationType.ActiveEmployee;
            if(status == CommonStatus.INACTIVE) {
                modificationType = EntityModificationType.InActiveEmployee;
            } else if (status == CommonStatus.DELETED) {
                modificationType = EntityModificationType.DeleteEmployee;
            }

            auditTrailService.createAuditTrailForEntity(entityBeforeModification, entityAfterModification, Employee.class.getSimpleName(), auEmployeeId, remark, apiName, modificationType, auditTrailUUID);
            return true;

        }

        return false;
    }

    /**
     * @param id
     * @return
     */
    public boolean deleteEmployee(String id, String auEmployeeId) {
        String auditTrailUUID = UUID.randomUUID().toString();

        return changeStatus(id, CommonStatus.DELETED, auEmployeeId, "", "/deleteEmployee", auditTrailUUID);
    }

    /**
     * @return
     * @throws ParseException
     */
    public List<EmployeeListProjection> findAllEmployee() throws ParseException {
        log.info("EmployeeService :findAllEmployee()");



        List<Employee> list = employeeRepository.findAllByDbStatusOrderByCreatedOnDesc(CommonStatus.ACTIVE);


        List<EmployeeListProjection> dtolist = new ArrayList<>();

        if (list != null && !list.isEmpty()) {


            for (Employee employee : list) {

                EmployeeListProjection employeeListProjection = modelMapper.map(employee, EmployeeListProjection.class);


                employeeListProjection.setProjectList(findEmployeePresentProjectList(employee));
                employeeListProjection.setPrimarySkill(findEmployeePrimarySkillNew(employee.getEmployeeId()));
                employeeListProjection.setReportingTo(findReportingManager(employee.getReportingTo()));
                employeeListProjection.setStatus(employee.getStatus().getTypeName());
                employeeListProjection.setExperience(setTotalExperiance(employee.getEmployeeId()));
                try {
                    employeeListProjection.setTotalPercentAllocation(findEmployeeTotalPercentageAllocation(employee.getEmployeeId()));
                    employeeListProjection.setBillableAllocation(findAllBillableAllocation(employee.getEmployeeId()));
                } catch (ParseException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
                dtolist.add(employeeListProjection);
            }
            log.info("no of employees from DB = {}", list.size());

        }
        log.info("EmployeeService :findAllEmployee(): success");
        return dtolist;
    }



    public Map<String, String> findEmployeePresentProjectList(Employee employee) throws ParseException {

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


            map.put("projects", CommonUtils.removeLastCommaFromString(projects));
            map.put("percentOfAllocation", CommonUtils.removeLastCommaFromString(percentOfProject));



        }

        return map;
    }




    /**
     * @param roleIds
     * @return
     */
    public List<EmployeesRoleDto> findAllRoleNames(List<Long> roleIds) {
        log.info("EmployeeService : findAllRoleAndStatus");

        List<Employee> employeeList = employeeRepository.findAllByRoleNameAndStatusOrderByCreatedOnDesc(roleIds,
                EmployeeStatus.ACTIVE);

        log.info("output employeeList {}  ", employeeList.size());

        return mapList(employeeList, EmployeesRoleDto.class);

    }

    /**
     * @return
     */
    public EmployeeDataDto findAllSaticEmployeeData() {
        log.info("ProjectService : findAllSaticEmployeeData");

        EmployeeDataDto employeeDataDto = new EmployeeDataDto();

        // EMPLOYEE status
        List<EmployeeStatusDto> statusList = new ArrayList<>();
        statusList.add(new EmployeeStatusDto(EmployeeStatus.ACTIVE.ordinal(), EmployeeStatus.ACTIVE.name()));
        statusList.add(new EmployeeStatusDto(EmployeeStatus.INACTIVE.ordinal(), EmployeeStatus.INACTIVE.name()));

        statusList.add(new EmployeeStatusDto(EmployeeStatus.ONNOTICE.ordinal(), EmployeeStatus.ONNOTICE.name()));
        statusList.add(new EmployeeStatusDto(EmployeeStatus.SABBATICAL.ordinal(), EmployeeStatus.SABBATICAL.name()));
        employeeDataDto.setStatus(statusList);

        // EMPLOYEE TYPE
        List<EmployeeType> employeeTypelist = employeeTypeRepository.findAll();
        List<String> employeeTypeDtoList = new ArrayList<>();
        for (EmployeeType type : employeeTypelist) {
            employeeTypeDtoList.add(type.getType()+ " - "+type.getOrganizationName());

        }
        Collections.sort(employeeTypeDtoList);
        employeeDataDto.setEmployeeTypes(employeeTypeDtoList);

        // DEPARTMENT NAME.
        List<Department> list = departmentRepository.findAllByOrderByName();
        List<String> departmentNamesDtoList = new ArrayList<>();
        for (Department department : list) {
            departmentNamesDtoList.add(department.getName());
        }
        employeeDataDto.setDepartments(departmentNamesDtoList);
        // EDUCATION NAME
        List<Education> educationList = educationRepository.findAllByOrderByName();
        List<String> educationDtoList = new ArrayList<>();
        for (Education education : educationList) {
            educationDtoList.add(education.getName());
        }
        employeeDataDto.setEducations(educationDtoList);
        // LOCATIONNAME
        List<Location> locationList = locationRepository.findAllByOrderByName();
        List<String> locationDtoList = new ArrayList<>();
        for (Location location : locationList) {
            locationDtoList.add(location.getName());
        }
        employeeDataDto.setLocations(locationDtoList);
        // DESIGNATION. NAME
        List<Designation> designationsList = designationRepository.findAllByOrderByName();
        List<String> designationDtoList = new ArrayList<>();
        for (Designation designation : designationsList) {
            designationDtoList.add(designation.getName());
        }
        employeeDataDto.setDesignations(designationDtoList);
        // ROLENAME
        List<Role> rolesList = roleRepository.findAllByOrderByName();
        List<RoleDto> roleDtoList = mapList(rolesList, RoleDto.class);

        employeeDataDto.setRoles(roleDtoList);

        // allocation values 0 - 100 in steps of 25%

        List<Long> allocationValues = new ArrayList<>();

        allocationValues.add(Long.valueOf(0));
        allocationValues.add(Long.valueOf(25));
        allocationValues.add(Long.valueOf(50));
        allocationValues.add(Long.valueOf(75));
        allocationValues.add(Long.valueOf(100));

        employeeDataDto.setAllocationValues(allocationValues);

        // return final object
        return employeeDataDto;
    }

    /**
     * @param employee
     * @return
     */
    private long findEmployeeAllocatedPercent(Employee employee) {
        // find total hours allocated for employee
        log.info("EmployeeService : findEmployeeAllocatedPercent() ");
        Date currentDate = new Date();
        // currentDate between allocation.startDate and allocation.endDate
        List<SubAllocationType> types = new ArrayList<>();
        types.add(SubAllocationType.CENTRALBENCH);
        types.add(SubAllocationType.PROJECTBENCH);
        long deployed = 0L;

        List<ResourceAllocation> list = resourceAllocationRepository
                .findByEmployeeAndSubAllocationTypeNotInAndAllocationEndDateAfterOrderByCreatedOnDesc(employee, types,
                        currentDate);


        if (list != null && !list.isEmpty()) {

            for (ResourceAllocation allocation : list) {
                deployed = deployed + allocation.getPercentageOfAllocation();
            }
        }
        log.info("ResourceAllocationService : findEmployeeAllocatedPercent() employee is  {}% deployed ", deployed);
        return deployed;
    }

    /**
     *
     */


    private String setTotalExperiance(String employeeId) {
        log.info("EmployeeService :setExperiance() ");
        Employee employee=employeeRepository.getById(employeeId);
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

        return (expInyrs+"."+expInMonths);
    }



//    private void editSkills(Employee employee, List<EmployeeCompetencyDto> inputCompetencyList, String auEmployeeId, String remark, String apiName, String auditTrailUUID) {
//        log.info("EmployeeService :editSkills() :start:...............");
//        // get previous competency of employee
//        deletePreviousSkills(employee, inputCompetencyList, auEmployeeId, remark, apiName, auditTrailUUID);
//        // add new data
//        for (EmployeeCompetencyDto competencyDto : inputCompetencyList) {
//            EmployeeCompetency employeeCompetency = buildEmployeeCompetencyObject(competencyDto, employee);
//            EmployeeCompetency savedEmployeeCompetency = employeeCompetencyRepository.save(employeeCompetency);
//            log.info("saved comptency ==== {}" + savedEmployeeCompetency.getId());
//            log.info(
//                    "saving attributes ===== \n attributes already present " + employeeCompetencyAttributeRepository
//                            .existsByEmployeeCompetency(savedEmployeeCompetency.getId()));
//            //Audit Trail
//            auditTrailService.createAuditTrailForEntity(null, savedEmployeeCompetency, EmployeeCompetency.class, auEmployeeId, remark, apiName, EntityModificationType.CreateEmployeeCompetency, auditTrailUUID);
//            // delete all old attributes for saved competency and add new
//            deletePreviousAttributes(savedEmployeeCompetency, auEmployeeId, remark, apiName, auditTrailUUID);
//            /** insert all attributes from request **/
//            List<AttributeDto> attributes = competencyDto.getAttributes();
//            saveNewAttributes(attributes, savedEmployeeCompetency, auEmployeeId, remark, apiName, auditTrailUUID);
//            log.info("EmployeeService :editSkills() : done:....................");
//        } // end for loop for competency
//    } // end if


    public void editSkillsNew(Employee employee, List<EmployeeCompetency_NewDto> inputCompetencyList, String auEmployeeId, String remark, String apiName, String auditTrailUUID) {
        log.info("EmployeeService :editSkills() :start:...............");
        // add new data
        for (EmployeeCompetency_NewDto competencyDto : inputCompetencyList) {
            EmployeeCompetency_new employeeCompetency = buildEmployeeCompetencyObjectNew(competencyDto, employee);
            Long Count=employeeCompetency_NewRepository.countByEmployeeIdAndCompetencySet(employee.getEmployeeId(), CompetencySet.valueOf(CommonUtils.capitalizeStringRemoveSpace(competencyDto.getCompetencySet())));
            if(Count<=4) {
                EmployeeCompetency_new savedEmployeeCompetency = employeeCompetency_NewRepository.save(employeeCompetency);

                log.info("saved comptency ==== {}" + savedEmployeeCompetency.getId());
                //Audit Trail
                auditTrailService.createAuditTrailForEntity(null, savedEmployeeCompetency, EmployeeCompetency_new.class, auEmployeeId, remark, apiName, EntityModificationType.CreateEmployeeCompetency, auditTrailUUID);
                log.info("EmployeeService :editSkills() : done:....................");
            } }
    }

//    private void saveNewAttributes(List<AttributeDto> attributes, EmployeeCompetency savedEmployeeCompetency, String auEmployeeId, String remark, String apiName, String auditTrailUUID) {
//
//        if (attributes != null && !attributes.isEmpty()) {
//            log.info("saving attributes total: =====", attributes.size());
//            for (AttributeDto attr : attributes) {
//
//                EmployeeCompetencyAttribute employeeCompetencyAttribute = new EmployeeCompetencyAttribute();
//
//                employeeCompetencyAttribute.setEmployeeCompetency(savedEmployeeCompetency.getId());
//                employeeCompetencyAttribute.setCompetencyAttributeId(attr.getId());
//                employeeCompetencyAttribute.setName(attr.getName());
//                employeeCompetencyAttribute.setMaxScore(attr.getMaxScore());
//
//                employeeCompetencyAttributeRepository.save(employeeCompetencyAttribute);
//                auditTrailService.createAuditTrailForEntity(null, employeeCompetencyAttribute, EmployeeCompetencyAttribute.class, auEmployeeId, remark, apiName, EntityModificationType.CreateEmployeeCompetencyAttribute, auditTrailUUID);
//
//            }
//
//        }
//
//    }

    /**
     * @param savedEmployeeCompetency
     */
    public void deletePreviousAttributes(EmployeeCompetency savedEmployeeCompetency, String auEmployeeId, String remark, String apiName, String auditTrailUUID) {

        boolean check = employeeCompetencyAttributeRepository
                .existsByEmployeeCompetency(savedEmployeeCompetency.getId());
        if (check) {
            List<EmployeeCompetencyAttribute> oldList = employeeCompetencyAttributeRepository
                    .findAllByEmployeeCompetency(savedEmployeeCompetency.getId());
            log.info("deletig attributes.....", oldList.size());
            employeeCompetencyAttributeRepository.deleteAll(oldList);

            for(EmployeeCompetencyAttribute employeeCompetencyAttribute: oldList) {
                auditTrailService.createAuditTrailForEntity(employeeCompetencyAttribute, null, EmployeeCompetencyAttribute.class, auEmployeeId, remark, apiName, EntityModificationType.DeleteEmployeeCompetencyAttribute, auditTrailUUID);
            }
        }

    }

    /**
     * @param competencyDto
     * @param employee
     * @return
     */
    public EmployeeCompetency buildEmployeeCompetencyObject(EmployeeCompetencyDto competencyDto, Employee employee) {

        EmployeeCompetency employeeCompetency = null;
        if (employeeCompetencyRepository.existsByNameAndEmployeeId(competencyDto.getName(), employee.getEmployeeId())) {


            employeeCompetency = employeeCompetencyRepository.findByNameAndEmployeeId(competencyDto.getName(), employee.getEmployeeId());

        } else {
            log.info("in else.......");
            employeeCompetency = new EmployeeCompetency();
            employeeCompetency.setCompetencyId(competencyDto.getId());
            employeeCompetency.setEmployeeId(employee.getEmployeeId());
            employeeCompetency.setName(competencyDto.getName());
        }

        return employeeCompetency;

    }

    public EmployeeCompetency_new buildEmployeeCompetencyObjectNew(EmployeeCompetency_NewDto competencyDto, Employee employee) {

        EmployeeCompetency_new employeeCompetency = null;
        Competency_new competency_new=competency_newRepository.getById(competencyDto.getId());
        if (employeeCompetency_NewRepository.existsByIdAndEmployeeId(competencyDto.getEmpComId(), employee.getEmployeeId())) {


            employeeCompetency = employeeCompetency_NewRepository.findByIdAndEmployeeId(competencyDto.getEmpComId(), employee.getEmployeeId());

            //if present then edit 
            employeeCompetency.setExperience_Months(competencyDto.getExperienceMonths());
            employeeCompetency.setExperience_Years(competencyDto.getExperienceYears());
            employeeCompetency.setName(competency_new.getName());
            employeeCompetency.setCompetencyId(competencyDto.getId());
            employeeCompetency.setCompetencySet(CompetencySet.valueOf(CommonUtils.capitalizeStringRemoveSpace(competencyDto.getCompetencySet())));
            employeeCompetency.setCompetencyType(CompetencyType.valueOf(CommonUtils.capitalizeStringRemoveSpace(competencyDto.getCompetencyType())));
            employeeCompetency.setCatagory(competency_new.getCatagory());
            employeeCompetency.setSubskill(competencyDto.getSubskill());
            employeeCompetency_NewRepository.save(employeeCompetency);
        }
        else {
            Long Count=employeeCompetency_NewRepository.countByEmployeeIdAndCompetencySet(employee.getEmployeeId(), CompetencySet.valueOf(CommonUtils.capitalizeStringRemoveSpace(competencyDto.getCompetencySet())));
            if(Count<=4) { //use jpa count to check primary to 5 and secondary to 5

                employeeCompetency=EmployeeCompetency_new.builder()
                        .competencyId(competencyDto.getId())
                        .employeeId(employee.getEmployeeId())
                        .name(competencyDto.getName())
                        .Experience_Years(competencyDto.getExperienceYears())
                        .Experience_Months(competencyDto.getExperienceMonths())
                        .competencySet(CompetencySet.valueOf(CommonUtils.capitalizeStringRemoveSpace(competencyDto.getCompetencySet())))
                        .competencyType(CompetencyType.valueOf(CommonUtils.capitalizeStringRemoveSpace(competencyDto.getCompetencyType())))
                        .catagory(competency_new.getCatagory())
                        .subskill(competencyDto.getSubskill())
                        .build();

                employeeCompetency_NewRepository.save(employeeCompetency);

            }
            else {
                employeeCompetency=EmployeeCompetency_new.builder()
                        .competencyId(competencyDto.getId())
                        .employeeId(employee.getEmployeeId())
                        .name(competencyDto.getName())
                        .Experience_Years(competencyDto.getExperienceYears())
                        .Experience_Months(competencyDto.getExperienceMonths())
                        .competencySet(CompetencySet.valueOf(CommonUtils.capitalizeStringRemoveSpace(competencyDto.getCompetencySet())))
                        .competencyType(CompetencyType.valueOf(CommonUtils.capitalizeStringRemoveSpace(competencyDto.getCompetencyType())))
                        .catagory(competency_new.getCatagory())
                        .subskill(competencyDto.getSubskill())
                        .build();
            }
        }
        return employeeCompetency;
    }


    //    private void deletePreviousSkills(Employee employee, List<EmployeeCompetencyDto> inputCompetencyList, String auEmployeeId, String remark, String apiName, String auditTrailUUID) {
//
//        log.info("ProjectApplicationService : deletePreviousSkills()");
//        if (inputCompetencyList == null || inputCompetencyList.isEmpty()) {
//            List<EmployeeCompetency> oldlist = employeeCompetencyRepository
//                    .findAllByEmployeeIdOrderByCreatedOnDesc(employee.getEmployeeId());
//            for (EmployeeCompetency oldskill : oldlist) {
//                List<EmployeeCompetencyAttribute> oldAttrList = employeeCompetencyAttributeRepository
//                        .findAllByEmployeeCompetency(oldskill.getId());
//
//                employeeCompetencyAttributeRepository.deleteAll(oldAttrList);
//
//                //Audit Trail
//                for(EmployeeCompetencyAttribute oldAttr : oldAttrList) {
//                    auditTrailService.createAuditTrailForEntity(oldAttr, null, EmployeeCompetencyAttribute.class, auEmployeeId, remark, apiName, EntityModificationType.DeleteEmployeeCompetencyAttribute, auditTrailUUID);
//                }
//                auditTrailService.createAuditTrailForEntity(oldskill, null, EmployeeCompetency.class, auEmployeeId, remark, apiName, EntityModificationType.DeleteEmployeeCompetency, auditTrailUUID);
//
//
//            }
//            employeeCompetencyRepository.deleteAll(oldlist);
//
//        }
//
//    }
    public boolean checkEmployeeCompetencyNew(Long id) {

        return employeeCompetency_NewRepository.existsById(id);

    }

    public void deleteCompetencyNew(Long id, String auEmployeeId) {
        String auditTrailUUID = UUID.randomUUID().toString();

        Optional<EmployeeCompetency_new> employeeCompetencyToDelete = employeeCompetency_NewRepository.findById(id);
        if(employeeCompetencyToDelete.isPresent()) {
            employeeCompetency_NewRepository.deleteById(id);
            auditTrailService.createAuditTrailForEntity(employeeCompetencyToDelete.get(), null, EmployeeCompetency_new.class, auEmployeeId, "","/deleteEmployeeCompetency", EntityModificationType.DeleteEmployeeCompetency, auditTrailUUID);
        }
        log.info("EmployeeService : deleteEmployeeCompetency(): success");
    }
    /**
     * @param remarkType
     * @param id
     * @return
     */
    public List<RemarkDto> getRemarksHistory(RemarkType remarkType, String id) {

        log.info("ProjectApplicationService : getRemarksHistory()");
        List<Remark> remarksList = remarkRepository.findAllByReferenceEntityAndRemarkTypeOrderByCreatedOnDesc(id,
                remarkType);
        return mapList(remarksList, RemarkDto.class);

    }

    /**
     * @param employeeId
     * @param remarkText
     * @param type
     * @return
     */
    private Remark buildRemarkForEditing(String employeeId, String remarkText, RemarkType type, String remarkMadeBy, String remarkDesignation) {
        log.info("AccountService : buildRemarkForAccount() ");

        DateFormat timeformat = new SimpleDateFormat("hh.mm aa");

        DateTimeFormatter dateformat = DateTimeFormatter.ofPattern("MMMM dd, yyyy");
        LocalDate localDate = LocalDate.now();

        Remark remark = new Remark();
        remark.setRemarkDate(localDate.format(dateformat));
        remark.setRemarkTime(timeformat.format(new Date()));
        remark.setRemarkText(remarkText);
        remark.setRemarkMadeBy(remarkMadeBy);
        remark.setRemarksDesignation(remarkDesignation);
        remark.setRemarkType(type);

        remark.setReferenceEntity(employeeId);
        return remark;
    }


    public boolean checkEmployeeCompetency(Long id) {

        return employeeCompetencyRepository.existsById(id);

    }


    public void deleteCompetency(Long id, String auEmployeeId) {
        String auditTrailUUID = UUID.randomUUID().toString();
        List<EmployeeCompetencyAttribute> attribute = employeeCompetencyAttributeRepository.findAllByEmployeeCompetency(id);

        for (EmployeeCompetencyAttribute attr : attribute) {
            employeeCompetencyAttributeRepository.deleteById(attr.getId());
            auditTrailService.createAuditTrailForEntity(attr, null, EmployeeCompetencyAttribute.class, auEmployeeId, "", "/deleteEmployeeCompetency", EntityModificationType.DeleteEmployeeCompetencyAttribute, auditTrailUUID);
        }

        Optional<EmployeeCompetency> employeeCompetencyToDelete = employeeCompetencyRepository.findById(id);
        if(employeeCompetencyToDelete.isPresent()) {
            employeeCompetencyRepository.deleteById(id);
            auditTrailService.createAuditTrailForEntity(employeeCompetencyToDelete.get(), null, EmployeeCompetency.class, auEmployeeId, "","/deleteEmployeeCompetency", EntityModificationType.DeleteEmployeeCompetency, auditTrailUUID);
        }


        log.info("EmployeeService : deleteCompetency(): success");
    }


    public EmployeeCompetencyDto getEmployeeCompetency(Long id) {
        log.info("EmployeeService : getEmployeeCompetency() :{} ", id);


        Optional<EmployeeCompetency> competency = employeeCompetencyRepository.findById(id);
        EmployeeCompetencyDto dto = null;
        if (competency.isPresent()) {
            dto = modelMapper.map(competency.get(), EmployeeCompetencyDto.class);
        }

        List<AttributeDto> attributes = new ArrayList<>();
        List<EmployeeCompetencyAttribute> attributesList = employeeCompetencyAttributeRepository
                .findAllByEmployeeCompetency(id);
        log.info("total attributes for" + id + " are " + attributesList.size());
        if (!attributesList.isEmpty()) {
            for (EmployeeCompetencyAttribute employeeCompetencyAttribute : attributesList) {
                AttributeDto attributeDto = new AttributeDto();

                attributeDto.setId(employeeCompetencyAttribute.getCompetencyAttributeId());
                attributeDto.setName(employeeCompetencyAttribute.getName());
                attributeDto.setMaxScore(employeeCompetencyAttribute.getMaxScore());
                attributes.add(attributeDto);
            }

            dto.setAttributes(attributes);

        }

        return dto;

    }
    /**
     * author: Nilobroto Sarkar
     *
     *
     */
    public List<EmployeeCompetency_NewDto> getEmployeeCompetencyNewById(String id) {
        log.info("EmployeeService : getEmployeeCompetency() :{} ", id);
        List<EmployeeCompetency_new>  employeeCompetency_new = employeeCompetency_NewRepository.findByEmployeeId(id);
        List<EmployeeCompetency_NewDto> dto = null;
        if (employeeCompetency_new!=null && !employeeCompetency_new.isEmpty()) {

            dto = mapList(employeeCompetency_new, EmployeeCompetency_NewDto.class);

        }
        return dto;

    }
    /**
     * author: Nilobroto Sarkar
     *
     *
     */
    public List<EmployeeCompetency_NewDto> loadEmployeeCompetenciesNew(String id) {

        log.info("EmployeeService : loadEmployeeCompetenciesNew() {}", id);
        List<EmployeeCompetency_new> competencyList = employeeCompetency_NewRepository
                .findAllByEmployeeIdOrderByCreatedOnAsc(id);

        List<EmployeeCompetency_NewDto> employeeCompetencyDtoList = new ArrayList<>();

        if (competencyList != null && !competencyList.isEmpty()) {

            log.info(" total competencies for employee {}", competencyList.size());

            for (EmployeeCompetency_new employeeCompetency : competencyList) {
                EmployeeCompetency_NewDto employeeCompetencyDto = modelMapper.map(employeeCompetency,
                        EmployeeCompetency_NewDto.class);

                Optional<Competency_new> competency = competency_newRepository.findByName(employeeCompetency.getName());
                if (competency.isPresent()) {

                    employeeCompetencyDto.setId(competency.get().getId());
                    employeeCompetencyDto.setEmpComId(employeeCompetency.getId());
                }
                employeeCompetencyDtoList.add(employeeCompetencyDto);
            }

            log.info("competency to view is ******* {}", employeeCompetencyDtoList);
        }

        return employeeCompetencyDtoList;
    }

    /**
     * author: Abdul Hamid
     * This function paginated Employee List
     * @param inactiveEmployee
     * @param offset
     * @param pageSize
     * @return
     * @throws Exception
     */
    public Page<EmployeeListProjection> findAllEmployeeWithPagination(Integer inactiveEmployee, Integer offset, Integer pageSize) throws Exception {
        log.info("EmployeeService :findAllEmployeeWithPagination()");

        try {

            Pageable pageable = PageRequest.of(offset, pageSize);
            Page<Employee> employees;
            if(inactiveEmployee == 1){
                employees = employeeRepository.findAllEmployeePaginated(CommonStatus.ACTIVE, pageable);
            } else {
                employees = employeeRepository.findActiveEmployeePaginated(CommonStatus.ACTIVE, pageable);
            }

            return employees.map(employee -> {
                try {
                    return employeeListProjectionTransfer(employee);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });
        } catch (Exception ex) {
            throw new Exception(ex.getMessage());
        }
    }

    /**
     * author: Abdul Hamid
     * This function search Employee, with Pagination
     * @param employeeSearchPaginatedDto
     * @return
     * @throws Exception
     */
    public Page<EmployeeListProjection> searchEmployeeWithPagination(EmployeeSearchPaginatedDto employeeSearchPaginatedDto) throws Exception {
        log.info("EmployeeService :searchEmployeeWithPagination()");
        try {
            String keyWord = employeeSearchPaginatedDto.getKeyWord();
            Integer offset = employeeSearchPaginatedDto.getOffset();
            Integer pageSize = employeeSearchPaginatedDto.getPageSize();
            Pageable pageable = PageRequest.of(offset, pageSize);
            Page<Employee> employees = employeeRepository.searchEmployees(EmployeeStatus.ACTIVE, keyWord, pageable);
            return employees.map(employee -> {
                try {
                    return employeeListProjectionTransfer(employee);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });
        } catch (Exception ex) {
            throw new Exception(ex.getMessage());
        }
    }

    /**
     * author: Abdul hamid
     * Helper Function to map Employee to EmployeeListProjection
     * @param employee
     * @return
     * @throws Exception
     */
    private EmployeeListProjection employeeListProjectionTransfer(Employee employee) throws Exception{

        try {
            EmployeeListProjection employeeListProjection = modelMapper.map(employee, EmployeeListProjection.class);
            employeeListProjection.setProjectList(findEmployeePresentProjectList(employee));
            employeeListProjection.setPrimarySkill(findEmployeePrimarySkillNew( employee.getPrimarySkill()));
            employeeListProjection.setReportingTo(findReportingManager(employee.getReportingTo()));
            employeeListProjection.setStatus(employee.getStatus().getTypeName());
            employeeListProjection.setExperience(setTotalExperiance(employee.getEmployeeId()));

            employeeListProjection.setTotalPercentAllocation(findEmployeeTotalPercentageAllocation(employee.getEmployeeId()));
            employeeListProjection.setBillableAllocation(findAllBillableAllocation(employee.getEmployeeId()));
            return employeeListProjection;
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    public List<EmployeeListProjection> filterEmployeeByStatus(Integer inactiveEmployee) throws Exception {
        try {
            List<Employee> filteredEmployee = new ArrayList<>();
            if (inactiveEmployee == 1) {
                filteredEmployee = employeeSearchDao.findEmployeeByStatus(EmployeeStatus.INACTIVE);
            } else {
                filteredEmployee = employeeSearchDao.findEmployeeByStatus(EmployeeStatus.ACTIVE);
            }

            return filteredEmployee.stream().map(employee -> {
                try {
                    return employeeListProjectionTransfer(employee);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }).collect(Collectors.toList());

        } catch (Exception ex) {
            throw new Exception(ex.getMessage());
        }
    }

    private AuthUser authUserTransfer(Employee employee) {
        String encodedPassword = createDefaultOAuthUserPassword(employee.getEmail());
        return AuthUser.builder()
                .username(employee.getEmail())
                .password(encodedPassword)
                .employee(employee)
                .accountNonExpired(true)
                .accountNonLocked(true)
                .credentialsNonExpired(true)
                .enabled(true)
                .build();
    }

    /**
     * author: Abdul hamid
     * @param email
     * @return
     */
    private String createDefaultOAuthUserPassword(String email) {
        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        int index = email.lastIndexOf("@");
        StringBuilder passWordBuilder = new StringBuilder();
        passWordBuilder.append(email.substring(0, index + 1));
        passWordBuilder.append("123");
        String passFirstLetterCapitalized = CommonUtils.capitalizeFirstLetter(passWordBuilder.toString());
        String encodedPassword = "{bcrypt}" + passwordEncoder.encode(passFirstLetterCapitalized);
        return encodedPassword;
    }

    /**
     * @param employee
     * @param visaDetailsDtoList
     */
    private void setVisaDetails(Employee employee, List<VisaDetailsDto> visaDetailsDtoList) {
        log.info("EmployeeService :setVisaDetails() ");
        List<VisaDetails> visaDetailsList = new ArrayList<>();

        if (visaDetailsDtoList != null && !visaDetailsDtoList.isEmpty()) {

            visaDetailsList = mapList(visaDetailsDtoList, VisaDetails.class);

            log.info(" input visa list size is {}", visaDetailsList.size());
        }

        employee.getVisaDetails().clear();
        employee.setVisaDetails(visaDetailsList);

    }
}
