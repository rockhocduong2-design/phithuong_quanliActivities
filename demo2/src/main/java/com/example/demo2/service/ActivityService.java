package com.example.demo2.service;

import com.example.demo2.enums.ActivityType;
import com.example.demo2.model.Activity;
import com.example.demo2.model.Customer;
import com.example.demo2.repository.ActivityRepository;
import com.example.demo2.repository.CustomerRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ActivityService {

    @Autowired
    private ActivityRepository activityRepository;
    @Autowired
    private CustomerRepository customerRepository;

    public List<Activity> getFilteredActivities(Byte status, String search, ActivityType type, LocalDate fromDate,
            LocalDate toDate, Long performedBy, Long customerId) {

        LocalDateTime startDateTime = (fromDate != null) ? fromDate.atStartOfDay() : null; // 00:00:00
        LocalDateTime endDateTime = (toDate != null) ? toDate.atTime(23, 59, 59) : null; // 23:59:59

        // BƯỚC 1: Gọi Repository để lấy danh sách đã được lọc (bằng 1 câu SQL duy nhất)
        List<Activity> activities = activityRepository.filterActivities(status, search, type, startDateTime,
                endDateTime, performedBy, customerId);

        // BƯỚC 2: Lọc ra tất cả các ID của những Activity liên quan đến CUSTOMER
        List<Long> customerIds = activities.stream()
                .filter(act -> "CUSTOMER".equalsIgnoreCase(act.getRelatedToType()))
                .map(Activity::getRelatedToId)
                .distinct() // Loại bỏ các ID trùng lặp để truy vấn DB nhẹ hơn
                .collect(Collectors.toList());

        // BƯỚC 3: Gọi DB ĐÚNG 1 LẦN để lấy toàn bộ Customer có trong danh sách ID trên.
        // Sau đó chuyển kết quả thành một Map<ID, Customer> để tra cứu siêu tốc trên
        // RAM.
        Map<Long, Customer> customerMap = customerRepository.findAllById(customerIds)
                .stream()
                .collect(Collectors.toMap(Customer::getId, customer -> customer));

        // BƯỚC 4: Duyệt lại vòng lặp và đắp Tên (relatedName) vào
        for (Activity act : activities) {
            String relType = act.getRelatedToType();

            if ("CUSTOMER".equalsIgnoreCase(relType)) { // Đổi ở đây nữa
                Customer customer = customerMap.get(act.getRelatedToId());
                if (customer != null) {
                    act.setRelatedName(customer.getName());
                } else {
                    act.setRelatedName("Khách hàng không tồn tại (ID: " + act.getRelatedToId() + ")");
                }
            } else {
                act.setRelatedName("Loại không hỗ trợ: " + relType); // Và đổi ở đây
            }
        }

        return activities;
    }

    public void saveActivity(Activity activity) {
        if (activity.getRelatedToType() == null || activity.getRelatedToType().isEmpty()) {
            activity.setRelatedToType("customer");
        }
        activityRepository.save(activity);
    }

    // Lấy 1 Activity theo ID để xem chi tiết
    public Activity getActivityById(Long id) {
        Activity act = activityRepository.findById(id).orElse(null);

        if (act != null) {
            String relType = act.getRelatedToType();
            if ("CUSTOMER".equalsIgnoreCase(relType)) {
                Customer customer = customerRepository.findById(act.getRelatedToId()).orElse(null);
                act.setRelatedName(customer != null ? customer.getName() : "Khách hàng không tồn tại");
            } else {
                act.setRelatedName("Loại không hỗ trợ: " + relType);
            }
        }
        return act;
    }

    // Xóa 1 hoạt động
    public void deleteActivity(Long id) {
        activityRepository.deleteById(id);
    }

    // Xóa hàng loạt hoạt động
    public void deleteMultipleActivities(List<Long> ids) {
        activityRepository.deleteAllById(ids);
    }

}