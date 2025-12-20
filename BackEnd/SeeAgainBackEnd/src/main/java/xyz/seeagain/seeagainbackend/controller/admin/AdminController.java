//package xyz.seeagain.seeagainbackend.controller.admin;
//
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.web.bind.annotation.*;
//import xyz.seeagain.seeagainbackend.Service.AdminService;
//import xyz.seeagain.seeagainbackend.common.result.PageResult;
//import xyz.seeagain.seeagainbackend.common.result.Result;
//import xyz.seeagain.seeagainbackend.pojo.dto.AdminDTO;
//import xyz.seeagain.seeagainbackend.pojo.dto.AdminPageQueryDTO;
//import xyz.seeagain.seeagainbackend.pojo.vo.AdminVO;
//
//import java.util.List;
//
//@RestController
//@RequestMapping("/admin/admin/")    // 前一个admin代表管理员端，后一个admin代表修改的是admin表
//@Slf4j
//public class AdminController {
//
//    @Autowired
//    AdminService adminService;
//
//    /**
//     * 管理员登录
//     * @param adminDTO
//     * @return
//     */
//    @PostMapping("/login")
//    public Result<AdminVO> Login(@RequestBody AdminDTO adminDTO) {
//        log.info("login: {}",adminDTO);
//        AdminVO adminVO = adminService.login(adminDTO);
//        return Result.success(adminVO);
//    }
//
//    /**
//     * 批量删除管理员，需要权限
//     * @return
//     */
//    @DeleteMapping("/delete")
//    public Result deleteAdmin(@RequestParam List<Integer> deleteAdminIds) {
//        log.info("批量删除管理员, id:{}",deleteAdminIds);
//        adminService.deleteBatch(deleteAdminIds);
//        return Result.success();
//    }
//
//    /**
//     * 添加管理员用户
//     * @param adminDTO
//     * @return
//     */
//    @PostMapping("/add")
//    public Result addAdmin(@RequestBody AdminDTO adminDTO) {
//        log.info("添加管理员信息: {}",adminDTO);
//        adminService.addAdmin(adminDTO);
//        return Result.success();
//    }
//
//    /**
//     * 修改管理员用户信息
//     * @param adminDTO
//     * @return
//     */
//    @PutMapping("/edit")
//    public Result editAdmin(@RequestBody AdminDTO adminDTO) {
//        log.info("修改管理员信息: {}",adminDTO);
//        adminService.editAdmin(adminDTO);
//        return Result.success();
//    }
//
//    /**
//     * 管理员分页查询
//     * @param adminPageQueryDTO
//     * @return
//     */
//    @GetMapping("/list")
//    public Result<PageResult> getAllAdmins(AdminPageQueryDTO adminPageQueryDTO) {
//        log.info("管理员分页查询:{}",adminPageQueryDTO);
//        PageResult pageResult = adminService.pageQuery(adminPageQueryDTO);
//        return Result.success(pageResult);
//    }
//}
