package com.oit.skillportal.service;

import static org.junit.Assert.assertThat;
import static org.junit.Assert.assertTrue;
import static org.junit.jupiter.api.TestInstance.Lifecycle.PER_CLASS;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.oit.skillportal.constants.CompetencyType;
import com.oit.skillportal.constants.EntityModificationType;
import com.oit.skillportal.entity.AuditTrail;
import com.oit.skillportal.entity.Employee;
import com.oit.skillportal.repository.AuditTrailRepository;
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
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;

import com.oit.skillportal.dto.AttributeListDto;
import com.oit.skillportal.dto.CompetencyAttributeDto;
import com.oit.skillportal.dto.CompetencyDto;
import com.oit.skillportal.dto.CompetencyListDto;
import com.oit.skillportal.dto.Competency_newDto;
import com.oit.skillportal.entity.Competency;
import com.oit.skillportal.entity.CompetencyAttribute;
import com.oit.skillportal.entity.Competency_new;
import com.oit.skillportal.enums.CommonStatus;
import com.oit.skillportal.repository.CompetencyAttributeRepository;
import com.oit.skillportal.repository.CompetencyRepository;
import com.oit.skillportal.repository.Competency_newRepository;

import static org.mockito.ArgumentMatchers.any;
import static org.junit.jupiter.api.Assertions.*;


@TestInstance(PER_CLASS)
@ExtendWith(MockitoExtension.class)
class CompetencyServiceTest {


    @InjectMocks
    CompetencyService competencyService;

    @Mock
    CompetencyRepository competencyRepository;

    @Mock
    Competency_newRepository competency_newRepository;

    @Mock
    private ModelMapper modelMapper;

    @Autowired
    private CompetencyAttributeRepository competencyAttributeRepository;

    @Mock
    private AuditTrailService auditTrailService;

    @Mock
    AuditTrailRepository auditTrailRepository;

    private String testAuEmployeeId = "E25432";
    private Employee testAuEmployee;

    private String auditTrailUUID;

    private String testAPIName;

    private AuditTrail testAuditTrail;

    private String testModifiedEntityName;

    private String testRemark;

    @BeforeAll
    public void init() {
        competencyRepository = mock(CompetencyRepository.class);
        competencyAttributeRepository = mock(CompetencyAttributeRepository.class);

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
    @DisplayName("get competency by id : success")
    void testGetCompetencyById() {
        Long id = 1L;
        Competency_new competency = new Competency_new();
        competency.setId(id);
        Competency_newDto dto = new Competency_newDto();
        dto.setId(id);
        when(competency_newRepository.findById(id)).thenReturn(Optional.of(competency));
        when(modelMapper.map(competency, Competency_newDto.class)).thenReturn(dto);
        Competency_newDto result = competencyService.getCompetencyById(id);
        assertNotNull(result);
        assertEquals(dto.getId(), result.getId());
        verify(competency_newRepository, times(1)).findById(id);
        verify(modelMapper, times(1)).map(competency, Competency_newDto.class);
    }

    @Test
    @DisplayName("get competency by id : not found")
    void testGetCompetencyByIdNotFound() {
        Long id = 1L;
        when(competency_newRepository.findById(id)).thenReturn(Optional.empty());
        Competency_newDto result = competencyService.getCompetencyById(id);
        assertNull(result);
        verify(competency_newRepository, times(1)).findById(id);
    }

    @Test
    @DisplayName("Display AllSkillNames ")
    void getAllSkillNamesTest() {
        List<String> expectedlist = buildSkillNamesArray();
        when(competencyRepository.getAllNames()).thenReturn(expectedlist);

        List<String> actuallist = competencyService.getAllSkillNames();


        Assertions.assertThat(actuallist).isNotNull().isNotEmpty().hasSizeGreaterThanOrEqualTo(1);


    }

    @Test
    @DisplayName("display AllAttributeNames ")
    void getAllAttributeNamesTest() {

        List<String> expectedlist = buildSkillNamesArray();
        when(competencyAttributeRepository.getAllNames()).thenReturn(expectedlist);

        List<String> actuallist = competencyService.getAllAttributeNames();


        Assertions.assertThat(actuallist).isNotNull().isNotEmpty().hasSizeGreaterThanOrEqualTo(1);

    }

    @Test
    @DisplayName("checkCompetency by name ")
    void checkCompetencyTest() {
        when(competencyRepository.existsByName("java")).thenReturn(true);

        boolean flag = competencyService.checkCompetency("java");

        assertTrue(flag);
    }

    @Test
    @DisplayName("checkCompetency by id ")
    void checkCompetencyIDTest() {
        when(competencyRepository.existsById(3l)).thenReturn(true);

        boolean flag = competencyService.checkCompetency(3l);

        assertTrue(flag);
    }


    @Test
    @DisplayName("checkCompetency by id ")
    void deleteCompetencyTest() {
        Optional<Competency> expectedCompetency = Optional.of(buildCompetencyObject());

        when(competencyRepository.findById(4L)).thenReturn(expectedCompetency);

        doNothing().when(competencyRepository).deleteById(4l);

        competencyService.deleteCompetency(4l, testAuEmployeeId);

        verify(competencyRepository, times(1)).deleteById(4l);

    }


    @Test
    @DisplayName(" test editCompetency ")
    void editCompetencyTest() {

        CompetencyService competencyServiceTemp = Mockito.spy(competencyService);

        Competency cObj = buildCompetencyObject();
        CompetencyDto expectedObj = buildCompetencyDtoObject();


        List<CompetencyAttribute> list = cObj.getAttribute();
        Mockito.doReturn(list).when(competencyServiceTemp).mapList(Mockito.any(), Mockito.any());
        when(modelMapper.map(Mockito.any(), Mockito.any())).thenReturn(expectedObj);
        when(competencyRepository.getById(3l)).thenReturn(cObj);
        when(competencyRepository.save(any(Competency.class))).thenReturn(cObj);

        CompetencyDto actualObj = competencyServiceTemp.editCompetency(expectedObj);

        assertNotNull(actualObj);
        assertEquals(expectedObj.getId(), actualObj.getId());

    }

    @Test
    @DisplayName("Display AllCompetency ")
    void getAllCompetencyTest() {
        CompetencyService competencyServiceTemp = Mockito.spy(competencyService);

        CompetencyDto obj = buildCompetencyDtoObject();
        List<CompetencyDto> expectedList = new ArrayList<>();
        expectedList.add(obj);

        Competency competency = buildCompetencyObject();
        List<Competency> list = new ArrayList<>();
        list.add(competency);


        Mockito.doReturn(expectedList).when(competencyServiceTemp).mapList(Mockito.any(), Mockito.any());
        when(competencyRepository.findAllByStatusOrderByCreatedOnDesc(CommonStatus.ACTIVE)).thenReturn(list);

        List<CompetencyDto> actuallist = competencyServiceTemp.getAllCompetency();


        Assertions.assertThat(actuallist).isNotNull().isNotEmpty().hasSizeGreaterThanOrEqualTo(1);


    }

    @Test
    @DisplayName("Display AllCompetencyList ")
    void getAllCompetencyListTest() {

        CompetencyService competencyServiceTemp = Mockito.spy(competencyService);

        CompetencyListDto obj = CompetencyListDto.builder().id(1l).name("java").build();
        List<CompetencyListDto> expectedList = new ArrayList<>();
        expectedList.add(obj);


        Competency competency = buildCompetencyObject();
        List<Competency> list = new ArrayList<>();
        list.add(competency);

        Mockito.doReturn(expectedList).when(competencyServiceTemp).mapList(Mockito.any(), Mockito.any());
        when(competencyRepository.findAllByStatusOrderByCreatedOnDesc(CommonStatus.ACTIVE)).thenReturn(list);

        List<CompetencyListDto> actuallist = competencyServiceTemp.getAllCompetencyList();


        Assertions.assertThat(actuallist).isNotNull().isNotEmpty().hasSizeGreaterThanOrEqualTo(1);

    }

    @Test
    @DisplayName("Display AllInactiveCompetency ")
    void getAllInactiveCompetencyTest() {
        CompetencyService competencyServiceTemp = Mockito.spy(competencyService);

        Competency_newDto obj = buildCompetency_newDtoObjectInactive();
        List<Competency_newDto> expectedList = new ArrayList<>();
        expectedList.add(obj);

        Competency_new competency = buildCompetency_newObjectInactive();
        List<Competency_new> list = new ArrayList<>();
        list.add(competency);


        Mockito.doReturn(expectedList).when(competencyServiceTemp).mapList(Mockito.any(), Mockito.any());
        when(competency_newRepository.findAllByStatusOrderByCreatedOnDesc(CommonStatus.INACTIVE)).thenReturn(list);

        List<Competency_newDto> actuallist = competencyServiceTemp.getAllInactiveCompetency();


        Assertions.assertThat(actuallist).isNotNull().isNotEmpty().hasSizeGreaterThanOrEqualTo(1);


    }

    @Test
    @DisplayName("Display AllInactiveCompetencyList ")
    void getAllInactiveCompetencyListTest() {

        CompetencyService competencyServiceTemp = Mockito.spy(competencyService);

        Competency_newDto obj = Competency_newDto.builder().id(1l).name("java").catagory("Backend")
                .competencyType(CompetencyType.TECHNICAL.toString()).status(CommonStatus.INACTIVE.toString()).build();
        List<Competency_newDto> expectedList = new ArrayList<>();
        expectedList.add(obj);


        Competency_new competency = buildCompetency_newObjectInactive();
        List<Competency_new> list = new ArrayList<>();
        list.add(competency);

        Mockito.doReturn(expectedList).when(competencyServiceTemp).mapList(Mockito.any(), Mockito.any());
        when(competency_newRepository.findAllByStatusOrderByCreatedOnDesc(CommonStatus.INACTIVE)).thenReturn(list);

        List<Competency_newDto> actuallist = competencyServiceTemp.getAllInactiveCompetency();


        Assertions.assertThat(actuallist).isNotNull().isNotEmpty().hasSizeGreaterThanOrEqualTo(1);

    }

    @Test
    @DisplayName("saveCompetency ")
    void saveCompetencyTest() {

        CompetencyService competencyServiceTemp = Mockito.spy(competencyService);
        Competency expectedCompetency = buildCompetencyObject();
        List<CompetencyAttribute> attrlist = expectedCompetency.getAttribute();
        CompetencyDto dto = buildCompetencyDtoObject();

        Mockito.doReturn(attrlist).when(competencyServiceTemp).mapList(Mockito.any(), Mockito.any());
        when(modelMapper.map(Mockito.any(CompetencyDto.class), Mockito.any())).thenReturn(expectedCompetency);
        when(competencyRepository.save(Mockito.any(Competency.class))).thenReturn(expectedCompetency);
        when(modelMapper.map(Mockito.any(Competency.class), Mockito.any())).thenReturn(dto);

        CompetencyDto actualObject = competencyServiceTemp.saveCompetency(dto);

        Assertions.assertThat(actualObject).isNotNull();
        Assertions.assertThat(dto.getName()).isEqualTo(actualObject.getName());

    }


    @Test
    @DisplayName("Display CompetencyByName ")
    void getCompetencyByNameTest() {

        Optional<Competency> expectedCompetency = Optional.of(buildCompetencyObject());
        CompetencyDto expectedDto = buildCompetencyDtoObject();
        when(competencyRepository.findByName("JAVA")).thenReturn(expectedCompetency);
        when(modelMapper.map(Mockito.any(), Mockito.any())).thenReturn(expectedDto);

        CompetencyDto actualObject = competencyService.getCompetencyByName("JAVA");

        Assertions.assertThat(actualObject).isNotNull();
        Assertions.assertThat(expectedDto.getName()).isEqualTo(actualObject.getName());


    }

    @Test
    @DisplayName("Display Competency by id ")
    void getCompetencyTest() {
        Optional<Competency> expectedCompetency = Optional.of(buildCompetencyObject());
        CompetencyDto expectedDto = buildCompetencyDtoObject();
        when(competencyRepository.findById(3l)).thenReturn(expectedCompetency);
        when(modelMapper.map(Mockito.any(), Mockito.any())).thenReturn(expectedDto);

        CompetencyDto actualObject = competencyService.getCompetency(3l);

        Assertions.assertThat(actualObject).isNotNull();
        Assertions.assertThat(expectedDto.getName()).isEqualTo(actualObject.getName());
    }


    @Test
    @DisplayName("Display AllAttributesList  ")
    void getAllAttributesListTest() {

        CompetencyService competencyServiceTemp = Mockito.spy(competencyService);


        AttributeListDto attr = AttributeListDto.builder().id(1l).name("corejava").maxScore(4.0).build();
        List<AttributeListDto> expextedAttrlist = new ArrayList<>();
        expextedAttrlist.add(attr);


        Competency competency = buildCompetencyObject();
        List<CompetencyAttribute> competencyAttributes = competency.getAttribute();


        when(competencyAttributeRepository.findAllByCompetency(competency)).thenReturn(competencyAttributes);
        when(competencyRepository.getById(3l)).thenReturn(competency);

        Mockito.doReturn(expextedAttrlist).when(competencyServiceTemp).mapList(Mockito.any(), Mockito.any());


        List<AttributeListDto> actualAttrlist = competencyServiceTemp.getAllAttributesList(3l);

        Assertions.assertThat(actualAttrlist).isNotNull().isNotEmpty().hasSizeGreaterThanOrEqualTo(1);
    }


    private CompetencyDto buildCompetencyDtoObject() {
        String attributesString = "corejava,javascript,python";
        CompetencyAttributeDto obj1 = CompetencyAttributeDto.builder().id(1l).name("corejava").build();
        CompetencyAttributeDto obj2 = CompetencyAttributeDto.builder().id(2l).name("javascript").build();
        CompetencyAttributeDto obj3 = CompetencyAttributeDto.builder().id(3l).name("python").build();
        List<CompetencyAttributeDto> attributes = new ArrayList<>();
        attributes.add(obj1);
        attributes.add(obj2);
        attributes.add(obj3);
        CompetencyDto competencyDto = CompetencyDto.builder().id(3l).name("JAVA").attribute(attributes).attributesString(attributesString).build();
        return competencyDto;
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


    private List<String> buildSkillNamesArray() {
        List<String> list = new ArrayList<>();
        list.add("java");
        list.add("UI");
        list.add("devops");
        list.add("python");
        list.add("testing");
        list.add("nodejs");
        return list;
    }

    /**
     * new Skill test case
     */
    private Competency_new buildCompetency_newObject() {
        Competency_new competency_new = Competency_new.builder().id(3l)
                .name("JAVA")
                .catagory("Backend")
                .status(CommonStatus.ACTIVE)
                .competencyType(CompetencyType.TECHNICAL)
                .build();
        return competency_new;
    }

    private Competency_new buildCompetency_newObjectInactive() {
        Competency_new competency_new = Competency_new.builder().id(3l)
                .name("JAVA")
                .catagory("Backend")
                .status(CommonStatus.INACTIVE)
                .competencyType(CompetencyType.TECHNICAL)
                .build();
        return competency_new;
    }

    private Competency_newDto buildCompetency_newDtoObject() {
        String competencyType = "Technical";
        Competency_newDto competency_newDto = Competency_newDto.builder().id(3l)
                .name("JAVA")
                .catagory("Backend")
                .status(CommonStatus.ACTIVE.toString())
                .competencyType(competencyType).build();
        return competency_newDto;
    }

    private Competency_newDto buildCompetency_newDtoObjectInactive() {
        String competencyType = "Technical";
        Competency_newDto competency_newDto = Competency_newDto.builder().id(3l)
                .name("JAVA")
                .catagory("Backend")
                .status(CommonStatus.INACTIVE.toString())
                .competencyType(competencyType).build();
        return competency_newDto;
    }

    private Competency_new buildCompetencyInactiveObject() {
        Competency_new competency_new = Competency_new.builder().id(3l)
                .name("JAVA")
                .catagory("Backend")
                .status(CommonStatus.INACTIVE)
                .competencyType(CompetencyType.TECHNICAL)
                .build();
        return competency_new;
    }

    @Test
    @DisplayName("saveCompetency ")
    void saveCompetencyNewTest() {

        CompetencyService competencyServiceTemp = Mockito.spy(competencyService);
        Competency_new expectedCompetency = buildCompetency_newObject();
        Competency_newDto dto = buildCompetency_newDtoObject();

        when(modelMapper.map(Mockito.any(Competency_newDto.class), Mockito.any())).thenReturn(expectedCompetency);
        when(competency_newRepository.save(Mockito.any(Competency_new.class))).thenReturn(expectedCompetency);
        when(modelMapper.map(Mockito.any(Competency_new.class), Mockito.any())).thenReturn(dto);

        Competency_newDto actualObject = competencyServiceTemp.saveCompetencyNew(dto);

        Assertions.assertThat(actualObject).isNotNull();
        Assertions.assertThat(dto.getName()).isEqualTo(actualObject.getName());

    }

    @Test
    @DisplayName("Display AllInactiveCompetency ")
    void getAllIactiveCompetencyNewTest() {
        CompetencyService competencyServiceTemp = Mockito.spy(competencyService);

        Competency_newDto obj = buildCompetency_newDtoObject();
        List<Competency_newDto> expectedList = new ArrayList<>();
        expectedList.add(obj);

        Competency_new competency = buildCompetency_newObject();
        List<Competency_new> list = new ArrayList<>();
        list.add(competency);


        Mockito.doReturn(expectedList).when(competencyServiceTemp).mapList(Mockito.any(), Mockito.any());
        when(competency_newRepository.findAllByStatusOrderByCreatedOnDesc(CommonStatus.ACTIVE)).thenReturn(list);

        List<Competency_newDto> actuallist = competencyServiceTemp.getAllActiveCompetency();


        Assertions.assertThat(actuallist).isNotNull().isNotEmpty().hasSizeGreaterThanOrEqualTo(1);


    }

    @Test
    @DisplayName(" test editCompetency ")
    void editCompetencyNewTest() {

        CompetencyService competencyServiceTemp = Mockito.spy(competencyService);

        Competency_new cObj = buildCompetency_newObject();
        Competency_newDto expectedObj = buildCompetency_newDtoObject();

        when(modelMapper.map(Mockito.any(), Mockito.any())).thenReturn(expectedObj);
        when(competency_newRepository.getById(3l)).thenReturn(cObj);
        when(competency_newRepository.save(any(Competency_new.class))).thenReturn(cObj);

        Competency_newDto actualObj = competencyServiceTemp.editCompetencyNew(expectedObj);

        assertNotNull(actualObj);
        assertEquals(expectedObj.getId(), actualObj.getId());

    }

    @Test
    @DisplayName(" test reactiveCompetency ")
    void reactiveCompetencyTest() {

        CompetencyService competencyServiceTemp = Mockito.spy(competencyService);

        Competency_new cObj = buildCompetency_newObject();
        Competency_newDto expectedObj = buildCompetency_newDtoObject();

        when(modelMapper.map(Mockito.any(), Mockito.any())).thenReturn(expectedObj);
        when(competency_newRepository.getById(3l)).thenReturn(cObj);
        when(competency_newRepository.save(any(Competency_new.class))).thenReturn(cObj);

        Competency_newDto actualObj = competencyServiceTemp.reactiveCompetency(expectedObj);

        assertNotNull(actualObj);
        assertEquals(expectedObj.getId(), actualObj.getId());

    }

    @Test
    @DisplayName("test deleteCompetency ")
    void deleteCompetencyNewTest() {
        CompetencyService competencyServiceTemp = Mockito.spy(competencyService);
        Competency_new competencyToDelete = Competency_new.builder().id(3l)
                .name("JAVA")
                .catagory("Backend")
                .status(CommonStatus.INACTIVE)
                .competencyType(CompetencyType.TECHNICAL)
                .build();
        Optional<Competency_new> expectedCompetency = Optional.of(buildCompetencyInactiveObject());
        when(competency_newRepository.findById(3L)).thenReturn(expectedCompetency);
        when(competency_newRepository.getById(3L)).thenReturn(competencyToDelete);

//		doNothing().when(competency_newRepository).deleteById(4l);
//		when(competency_newRepository.save(any(Competency_new.class))).thenReturn(expectedCompetency);
        when(competency_newRepository.save(any(Competency_new.class))).thenReturn(competencyToDelete);

        competencyService.deleteCompetencyNew(3l, testAuEmployeeId);

//		Competency_newDto actualObj =competencyServiceTemp.deleteCompetencyNew(3l, testAuEmployeeId);
//		
//		assertNotNull(actualObj);
//		assertEquals(expectedObj.getId(), actualObj.getId());

    }

    @Test
    @DisplayName("checkCompetency by name ")
    void checkCompetencyNewTest() {
        when(competency_newRepository.existsByNameAndStatus("java", CommonStatus.ACTIVE)).thenReturn(true);

        boolean flag = competencyService.checkCompetencyNew("java", CommonStatus.ACTIVE);

        assertTrue(flag);
    }

    @Test
    @DisplayName("checkCompetency by id ")
    void checkCompetencyNewIDTest() {
        when(competency_newRepository.existsById(3l)).thenReturn(true);

        boolean flag = competencyService.checkCompetencyNew(3l);

        assertTrue(flag);
    }


}
