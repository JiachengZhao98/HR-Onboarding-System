package com.beaconfire.housingservice.service;

//import com.beaconfire.housingservice.entity.Comment;
//import com.beaconfire.housingservice.entity.EmployeeAssignment;
//import com.beaconfire.housingservice.entity.FacilityReport;
//import com.beaconfire.housingservice.entity.House;
//import com.beaconfire.housingservice.repository.org.CommentRepository;
//import com.beaconfire.housingservice.repository.org.EmployeeAssignmentRepository;
//import com.beaconfire.housingservice.repository.org.FacilityReportRepository;
//import com.beaconfire.housingservice.repository.org.HouseRepository;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.*;
//import org.springframework.data.domain.*;
//
//import java.util.*;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.Mockito.*;

//@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
public class HousingServiceImplTest {
//
//    @Mock
//    private HouseRepository houseRepository;
//
//    @Mock
//    private FacilityReportRepository reportRepository;
//
//    @Mock
//    private CommentRepository commentRepository;
//
//    @Mock
//    private EmployeeAssignmentRepository employeeAssignmentRepository;
//
//    @InjectMocks
//    private HousingServiceImpl housingService;
//
//    private House testHouse;
//
//    @BeforeEach
//    public void setup() {
//        testHouse = new House();
//        testHouse.setAddress("123 Main St");
//        testHouse.setLandlordName("John Doe");
//        testHouse.setLandlordPhone("123-456-7890");
//        testHouse.setLandlordEmail("landlord@example.com");
//    }
//
//    @Test
//    public void testGetHouseDetails_Success() {
//        Long houseId = 1L;
//        when(houseRepository.findById(houseId)).thenReturn(Optional.of(testHouse));
//
//        House result = housingService.getHouseDetails(houseId);
//        assertNotNull(result);
//        assertEquals("123 Main St", result.getAddress());
//    }
//
//    @Test
//    public void testGetHouseDetails_NotFound() {
//        Long houseId = 1L;
//        when(houseRepository.findById(houseId)).thenReturn(Optional.empty());
//
//        Exception exception = assertThrows(RuntimeException.class, () -> {
//            housingService.getHouseDetails(houseId);
//        });
//        assertEquals("House not found", exception.getMessage());
//    }
//
//    @Test
//    public void testCreateFacilityReport() {
//        Long houseId = 1L;
//        FacilityReport report = new FacilityReport();
//        report.setTitle("Broken Window");
//        report.setDescription("Window is shattered");
//        report.setCreatedBy("employee1");
//
//        when(houseRepository.findById(houseId)).thenReturn(Optional.of(testHouse));
//        when(reportRepository.save(any(FacilityReport.class))).thenAnswer(invocation -> invocation.getArgument(0));
//
//        FacilityReport createdReport = housingService.createFacilityReport(houseId, report);
//
//        assertNotNull(createdReport.getReportDate());
//        assertEquals("Open", createdReport.getStatus());
//        assertEquals(testHouse, createdReport.getHouse());
//    }
//
//    @Test
//    public void testAddCommentToReport() {
//        Long reportId = 1L;
//        FacilityReport report = new FacilityReport();
//        report.setId(reportId);
//        report.setTitle("Broken Window");
//
//        Comment comment = new Comment();
//        comment.setDescription("Need to fix it ASAP");
//
//        when(reportRepository.findById(reportId)).thenReturn(Optional.of(report));
//        when(commentRepository.save(any(Comment.class))).thenAnswer(invocation -> invocation.getArgument(0));
//
//        Comment savedComment = housingService.addCommentToReport(reportId, comment);
//
//        assertNotNull(savedComment.getCreatedDate());
//        assertEquals(report, savedComment.getFacilityReport());
//    }
//
//    @Test
//    public void testUpdateComment_Success() {
//        Long reportId = 1L;
//        Long commentId = 10L;
//        String currentUser = "employee1";
//
//        FacilityReport report = new FacilityReport();
//        report.setId(reportId);
//
//        Comment comment = new Comment();
//        comment.setId(commentId);
//        comment.setCreatedBy(currentUser);
//        comment.setFacilityReport(report);
//        comment.setDescription("Old description");
//
//        Comment updatedComment = new Comment();
//        updatedComment.setDescription("Updated description");
//
//        when(commentRepository.findById(commentId)).thenReturn(Optional.of(comment));
//        when(commentRepository.save(any(Comment.class))).thenAnswer(invocation -> invocation.getArgument(0));
//
//        Comment result = housingService.updateComment(reportId, commentId, updatedComment, currentUser);
//
//        assertEquals("Updated description", result.getDescription());
//        assertNotNull(result.getLastModifiedDate());
//    }
//
//    @Test
//    public void testUpdateComment_NotAuthorized() {
//        Long reportId = 1L;
//        Long commentId = 10L;
//        String currentUser = "employee1";
//
//        FacilityReport report = new FacilityReport();
//        report.setId(reportId);
//
//        Comment comment = new Comment();
//        comment.setId(commentId);
//        comment.setCreatedBy("anotherUser"); // Different from currentUser
//        comment.setFacilityReport(report);
//        comment.setDescription("Old description");
//
//        Comment updatedComment = new Comment();
//        updatedComment.setDescription("Updated description");
//
//        when(commentRepository.findById(commentId)).thenReturn(Optional.of(comment));
//
//        Exception exception = assertThrows(RuntimeException.class, () -> {
//            housingService.updateComment(reportId, commentId, updatedComment, currentUser);
//        });
//        assertEquals("Not authorized to update this comment", exception.getMessage());
//    }
//
//    @Test
//    public void testGetFacilityReportsPaginated() {
//        Long houseId = 1L;
//        Page<FacilityReport> pagedReports = new PageImpl<>(new ArrayList<>());
//        when(houseRepository.findById(houseId)).thenReturn(Optional.of(testHouse));
//        when(reportRepository.findByHouse(eq(testHouse), any(Pageable.class))).thenReturn(pagedReports);
//
//        Pageable pageable = PageRequest.of(0, 5);
//        Page<FacilityReport> result = housingService.getFacilityReportsPaginated(houseId, pageable);
//        assertNotNull(result);
//    }
//
//    @Test
//    public void testAssignHouseToEmployee() {
//        Long houseId = 1L;
//        EmployeeAssignment assignment = new EmployeeAssignment();
//        assignment.setFirstName("Alice");
//        assignment.setPhone("123-123-1234");
//        assignment.setEmail("alice@example.com");
//
//        when(houseRepository.findById(houseId)).thenReturn(Optional.of(testHouse));
//        when(employeeAssignmentRepository.save(any(EmployeeAssignment.class))).thenAnswer(invocation -> invocation.getArgument(0));
//
//        EmployeeAssignment result = housingService.assignHouseToEmployee(houseId, assignment);
//        assertEquals(testHouse, result.getHouse());
//    }
}
