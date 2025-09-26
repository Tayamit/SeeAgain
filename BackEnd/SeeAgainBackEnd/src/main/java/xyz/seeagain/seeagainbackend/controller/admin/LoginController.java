package xyz.seeagain.seeagainbackend.controller.admin;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import xyz.seeagain.seeagainbackend.Service.AdminService;
import xyz.seeagain.seeagainbackend.common.result.Result;
import xyz.seeagain.seeagainbackend.pojo.dto.AdminDTO;
import xyz.seeagain.seeagainbackend.pojo.entity.Admin;
import xyz.seeagain.seeagainbackend.pojo.vo.AdminVO;

@RestController
@RequestMapping("/login")
@Slf4j
public class LoginController {

    @Autowired
    AdminService adminService;

    /**
     * 管理员登录
     * @param adminDTO
     * @return
     */
    @GetMapping
    public Result<AdminVO> Login(@RequestBody AdminDTO adminDTO) {
        log.info("login:{}",adminDTO);
        Admin admin = adminService.login(adminDTO);
        AdminVO adminVO = new AdminVO();
        return Result.success(adminVO);
    }
}
