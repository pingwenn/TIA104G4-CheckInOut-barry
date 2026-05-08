package com.admin.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.admin.model.Admin;
import com.admin.model.AdminService;
import com.admin.model.AdminActionLog;
import com.admin.model.AdminActionLogService;
import com.hotel.model.HotelService;
import com.hotel.model.HotelVO;
import com.hotelImg.model.HotelImgVO;
import com.member.model.MemberService;
import com.member.model.MemberVO;
import com.order.model.OrderService;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin")
public class AdminController {
    
    @Autowired
    private AdminService adminService;
    
    @Autowired
    private HotelService hotelService;
    
    @Autowired
    private MemberService memberService;
    
    @Autowired
    private AdminActionLogService adminActionLogService;
    
    // 列出所有管理員
    @GetMapping("/list")
    public String list(@RequestParam(defaultValue = "1") Integer page, Model model) {
    	List<Admin> admins = adminService.getAll(page);
        model.addAttribute("admins", admins);
        return "admin/list";
    }
    
    // 管理員狀態切換
    @PostMapping("/updateStatus")
    @ResponseBody
    public ResponseEntity<?> updateStatus(@RequestBody Map<String, Object> request, HttpSession session) {
        Integer adminId = (Integer) request.get("adminId");
        Byte status = ((Integer) request.get("status")).byteValue();
        
        Admin admin = adminService.getById(adminId);
        if (admin != null) {
            admin.setStatus(status);
            adminService.update(admin);
            
            // 記錄操作日誌
            Integer currentAdminId = (Integer) session.getAttribute("adminId");
            if (currentAdminId != null) {
                adminActionLogService.logAction(currentAdminId, "UPDATE_STATUS", 
                    "Update admin ID: " + adminId + " status to: " + status);
            }
            
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
    
    // 獲取管理員列表的 API 端點
    @GetMapping("/list/api")
    @ResponseBody
    public List<Admin> listApi(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false) Byte status,
        @RequestParam(required = false) Byte permissions) {
    	
    	if (keyword == null && status == null && permissions == null) {
            return adminService.getAll(0);
        }
        
        return adminService.searchAdmins(keyword, status, permissions);
    }

    // 顯示新增表單
    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("admin", new Admin());
        return "admin/add";
    }

    // 處理新增請求
    @PostMapping("/add")
    @ResponseBody
    public ResponseEntity<?> add(@RequestBody Admin admin, HttpSession session) {
    	try {
    		Admin saved = adminService.insert(admin);
    		
    		// 記錄操作日誌
    		Integer currentAdminId = (Integer) session.getAttribute("adminId");
            if (currentAdminId != null) {
                adminActionLogService.logAction(currentAdminId, "ADD_ADMIN", 
                    "Add admin ID: " + saved.getAdminId() + " account: " + saved.getAdminAccount());
            }
            
            return ResponseEntity.ok().build();
    	} catch (Exception e) {
    		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "新增失敗：" + e.getMessage()));
    	}
    }

    // 顯示編輯表單
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Integer id, Model model) {
    	Admin admin = adminService.getById(id);
        model.addAttribute("admin", admin);
        return "admin/edit";
    }

    // 處理編輯請求 
    @PostMapping("/edit")
    @ResponseBody
    public ResponseEntity<?> edit(@RequestBody Admin admin, HttpSession session) {
        
        try {
            Admin existingAdmin = adminService.getById(admin.getAdminId());
            if (existingAdmin == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Admin not found"));
            }
            
            // 更新允許修改的欄位
            existingAdmin.setPhoneNumber(admin.getPhoneNumber());
            existingAdmin.setEmail(admin.getEmail());
            existingAdmin.setPermissions(admin.getPermissions());
            
            Admin updatedAdmin = adminService.update(existingAdmin);
            
            // 記錄操作日誌
            Integer currentAdminId = (Integer) session.getAttribute("adminId");
            if (currentAdminId != null) {
                adminActionLogService.logAction(currentAdminId, "EDIT_ADMIN", 
                    "Edit admin ID: " + admin.getAdminId());
            }
            
            return ResponseEntity.ok()
                    .body(Map.of(
                            "success", true,
                            "message", "更新成功",
                            "data", updatedAdmin
                        ));
        } catch (Exception e) {
        	e.printStackTrace();
        	return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                            "error", true,
                            "message", "更新失敗：" + e.getMessage()
                        ));
        }
    }

    // 處理刪除請求
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Integer id, HttpSession session) {
        adminService.delete(id);
        
        // 記錄操作日誌
        Integer currentAdminId = (Integer) session.getAttribute("adminId");
        if (currentAdminId != null) {
            adminActionLogService.logAction(currentAdminId, "DELETE_ADMIN", 
                "Delete admin ID: " + id);
        }
        
        return "redirect:/admin/list";
    }
    
    @GetMapping("appealManagement")
    public String showAppealManagement() {
    	return "admin/appeal-management";
    }
    
    @GetMapping("latestNews")
    public String showLatestNews() {
    	return "admin/latest-news";
    }
    
    @GetMapping("editNews")
    public String showEditNews() {
    	return "admin/edit-news";
    }
    
    @GetMapping("/reviewBackend")
    public String showReviewBackend() {
    	return "admin/review-backend";
    }
    
    @GetMapping("/adminBackend")
    public String showAdminBackend(
    		@RequestParam(defaultValue = "0") int page,
    		Model model, HttpSession session) {
    	List<Admin> admins = adminService.getAll(page);
    	model.addAttribute("admins", admins);
    	
    	// 獲取當前登入的管理員資訊
    	String email = (String) session.getAttribute("adminEmail");
    	if (email != null) {
    		Admin currentAdmin = adminService.getByEmail(email);
    		model.addAttribute("currentAdmin", currentAdmin);
    	}
    	
    	return "admin/admin-backend";
    }
    
    @GetMapping("/userBackend")
    public String showUserBackend(Model model) {
    	List<HotelVO> hotels = hotelService.findAll();
        List<MemberVO> members = memberService.getAll();
        
        model.addAttribute("hotels", hotels);
        model.addAttribute("activeTab", "business");
        model.addAttribute("members", members);
        
        return "admin/user-backend";
    }
    
    @GetMapping("/login")
    public String showAdminLoginPage() {
        return "admin/adminlogin";
    }
    
    // 登出處理（由 Spring Security 處理，此為備用）
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        SecurityContextHolder.clearContext();
        session.invalidate();
        return "redirect:/admin/login?logout";
    }
    
    @GetMapping("/industryBackend")
    public String showIndustryBackend(@RequestParam(required = false) Integer id,
        Model model) {
        if (id == null) {
            return "redirect:/admin/userBackend";
        }

        Optional<HotelVO> hotelOpt = hotelService.findById(id);
        if (hotelOpt == null || !hotelOpt.isPresent()) {
            return "redirect:/admin/userBackend";
        }

        HotelVO hotel = hotelOpt.get();
        model.addAttribute("hotelId", hotel.getHotelId());
        model.addAttribute("name", hotel.getName());
        model.addAttribute("taxId", hotel.getTaxId());
        model.addAttribute("district", hotel.getDistrict());
        model.addAttribute("city", hotel.getCity());
        model.addAttribute("address", hotel.getAddress());
        model.addAttribute("phoneNumber", hotel.getPhoneNumber());
        model.addAttribute("email", hotel.getEmail());
        model.addAttribute("owner", hotel.getOwner());
        model.addAttribute("status", hotel.getStatus());
        model.addAttribute("industry", hotel);
        
        List<HotelImgVO> hotelImages = hotel.getHotelImgs();
        if (hotelImages != null && !hotelImages.isEmpty()) {
            model.addAttribute("hotelImages", hotelImages);
        }

        return "admin/industry-backend";
    }

    @GetMapping("/industryReview")
    public String showIndustryReview(@RequestParam(required = false) Integer id,
    	    Model model) {
        if (id != null) {
            Optional<HotelVO> hotelVO = hotelService.findById(id);
            if (hotelVO.isPresent()) {
            	HotelVO hotel = hotelVO.get();
                model.addAttribute("name", hotel.getName());
                model.addAttribute("taxId", hotel.getTaxId());
                model.addAttribute("district", hotel.getDistrict());
                model.addAttribute("city", hotel.getCity());
                model.addAttribute("address", hotel.getAddress());
                model.addAttribute("phoneNumber", hotel.getPhoneNumber());
                model.addAttribute("email", hotel.getEmail());
            }
        }
        return "admin/industry-review";
    }
    
    @GetMapping("/memberBackend")
    public String showMemberBackend(@RequestParam("id") Integer memberId, Model model) {
        if (memberId != null) {
            Optional<MemberVO> memberVO = Optional.ofNullable(memberService.findByMemberId(memberId));
            if (memberVO.isPresent()) {
                MemberVO member = memberVO.get();
                model.addAttribute("avatar", member.getAvatar());
                model.addAttribute("account", member.getAccount());
                model.addAttribute("gender", member.getGender());
                model.addAttribute("firstName", member.getFirstName());
                model.addAttribute("lastName", member.getLastName());
                model.addAttribute("birthday", member.getBirthday());
                model.addAttribute("phoneNumber", member.getPhoneNumber());
                model.addAttribute("email", member.getAccount());
            }
        }
        return "admin/member-backend";
    }
    
    // 顯示操作日誌頁面
    @GetMapping("/actionLogs")
    public String showActionLogs(Model model) {
        model.addAttribute("logs", adminActionLogService.getAllLogs());
        return "admin/admin-action-log";
    }
    
    // API: 查詢日誌
    @GetMapping("/logs/api")
    @ResponseBody
    public List<AdminActionLog> getLogsApi(
        @RequestParam(required = false) Integer adminId,
        @RequestParam(required = false) String action) {
        
        if (adminId != null) {
            return adminActionLogService.getLogsByAdminId(adminId);
        }
        return adminActionLogService.getAllLogs();
    }
}
