package com.example.demo2.controller;

import com.example.demo2.enums.ActivityType;
import com.example.demo2.model.Activity;
import com.example.demo2.model.Note;
import com.example.demo2.model.User;
import com.example.demo2.repository.CustomerRepository;
import com.example.demo2.repository.NoteRepository;
import com.example.demo2.repository.UserRepository;
import com.example.demo2.service.ActivityService;
import com.example.demo2.service.NoteService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.time.LocalDate;
import java.util.List;

// Bắt buộc dùng @Controller (không dùng @RestController) để có thể trả về file giao diện HTML
@Controller
@RequestMapping("/activities")
public class ActivityController {

    @Autowired
    private ActivityService activityService;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private NoteRepository noteRepository;

    @Autowired
    private NoteService noteService;

    // Hàm này sẽ bắt các Request gửi đến đường dẫn:
    // http://localhost:8080/activities
    @GetMapping
    public String listActivities(
            @RequestParam(required = false) Byte status,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) ActivityType type,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(required = false) Long performedBy,
            @RequestParam(required = false) Long customerId,
            Model model) {

        // 1. Lấy dữ liệu từ database lên (tạm thời lấy tất cả, phần search tính sau)
        List<Activity> activityList = activityService.getFilteredActivities(status, search, type, fromDate, toDate,
                performedBy, customerId);

        // 2. Đóng gói dữ liệu vào "model" với cái tên là "activities"
        // (Từ khóa "activities" này phải khớp chính xác với th:each="act :
        // ${activities}" trong file HTML)
        model.addAttribute("activities", activityList);
        model.addAttribute("status", status);
        model.addAttribute("search", search);
        model.addAttribute("type", type);
        model.addAttribute("fromDate", fromDate);
        model.addAttribute("toDate", toDate);
        model.addAttribute("performedBy", performedBy);
        model.addAttribute("customerId", customerId);

        // 3. Gửi danh sách để làm Menu Dropdown (Dùng chung Repository đã khai báo lúc
        // trước)
        model.addAttribute("users", userRepository.findAll());
        model.addAttribute("customers", customerRepository.findAll());

        return "activities-list";
    }

    // 1. Mở trang Form Thêm Mới
    @GetMapping("/create")
    public String showCreateForm(Model model) {
        // Tạo một đối tượng Activity rỗng và gửi sang HTML để nó "hứng" dữ liệu nhập
        // vào
        model.addAttribute("activity", new Activity());

        model.addAttribute("customers", customerRepository.findAll());
        model.addAttribute("users", userRepository.findAll());
        return "activity-form";
    }

    // 2. Hứng dữ liệu từ Form và Lưu xuống Database
    @PostMapping("/save")
    public String saveActivity(@ModelAttribute("activity") Activity activity) {
        activityService.saveActivity(activity);
        // Lưu xong thì quay xe (redirect) thẳng về trang danh sách
        return "redirect:/activities";
    }

    // Xem chi tiết một Hoạt động
    @GetMapping("/view/{id}")
    public String viewActivity(@PathVariable("id") Long id, Model model) {
        Activity activity = activityService.getActivityById(id);
        if (activity == null) {
            return "redirect:/activities"; // Nếu ID không tồn tại thì quay về danh sách
        }
        model.addAttribute("activity", activity);

        List<Note> notes = noteRepository.findByNotableTypeAndNotableIdOrderByCreatedDateDesc("Activity", id);
        model.addAttribute("notes", notes);

        return "activity-view";
    }

    // Mở trang Form để CHỈNH SỬA
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") Long id, Model model) {
        // 1. Lấy dữ liệu cũ từ DB lên
        Activity activity = activityService.getActivityById(id);
        if (activity == null) {
            return "redirect:/activities"; // Không tìm thấy thì đá về trang chủ
        }

        // 2. Gửi dữ liệu cũ sang Form để nó tự điền vào các ô
        model.addAttribute("activity", activity);

        // 3. Vẫn phải gửi kèm danh sách Khách hàng & Nhân viên để hiển thị Dropdown
        model.addAttribute("customers", customerRepository.findAll());
        model.addAttribute("users", userRepository.findAll());

        return "activity-form";
    }

    // Xóa 1 hoạt động (Dùng cho nút Xóa trong trang View chi tiết)
    @PostMapping("/delete/{id}")
    public String deleteOne(@PathVariable Long id) {
        activityService.deleteActivity(id);
        return "redirect:/activities";
    }

    // Xóa nhiều hoạt động (Dùng cho các ô tick chọn bên ngoài danh sách)
    @PostMapping("/delete-multiple")
    public String deleteMultiple(@RequestParam("ids") List<Long> ids) {
        if (ids != null && !ids.isEmpty()) {
            activityService.deleteMultipleActivities(ids);
        }
        return "redirect:/activities";
    }


    // API: Nhận dữ liệu AJAX và lưu Note
    @PostMapping("/view/{id}/add-note")
    @ResponseBody
    public ResponseEntity<Note> addNoteToActivity(@PathVariable("id") Long id, @RequestBody Note noteRequest) {
        
        // 1. Gắn "Móc câu" Đa hình
        noteRequest.setNotableType("Activity");
        noteRequest.setNotableId(id);
        
        User currentUser = userRepository.findById(1L).orElse(null);
        noteRequest.setCreatedBy(currentUser); 

        // 2. Lưu xuống DB
        Note savedNote = noteService.saveNote(noteRequest);
        
        // 3. Trả về đúng cái Note vừa lưu (dưới dạng JSON) cho Javascript xử lý
        return ResponseEntity.ok(savedNote);
    }
}