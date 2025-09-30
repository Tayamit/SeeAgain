package xyz.seeagain.seeagainbackend.controller.admin;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import xyz.seeagain.seeagainbackend.Service.AdminService;
import xyz.seeagain.seeagainbackend.common.result.Result;
import xyz.seeagain.seeagainbackend.pojo.dto.AdminDTO;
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
    @PostMapping
    public Result<AdminVO> Login(@RequestBody AdminDTO adminDTO) {
        log.info("login:{}",adminDTO);
        AdminVO adminVO = adminService.login(adminDTO);
        return Result.success(adminVO);
    }
}
