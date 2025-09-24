package xyz.seeagain.seeagainbackend.controller.admin;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import xyz.seeagain.seeagainbackend.mapper.AdminMapper;

@RestController
@RequestMapping("/login")
@Slf4j
public class LoginController {

    @Autowired
    AdminMapper adminMapper;

    @GetMapping
    public boolean Login(String username,String password){
        Integer login = adminMapper.login(username, password);
        log.info("login:{},{}",username,password);
        if(login==1){
            return true;
        } else
            return false;
    }
}
