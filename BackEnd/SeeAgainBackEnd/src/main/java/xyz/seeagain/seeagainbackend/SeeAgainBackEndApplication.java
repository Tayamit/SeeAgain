package xyz.seeagain.seeagainbackend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

@EnableWebMvc
@SpringBootApplication
@EnableTransactionManagement //开启注解方式的事务管理
public class SeeAgainBackEndApplication {

    public static void main(String[] args) {
        SpringApplication.run(SeeAgainBackEndApplication.class, args);
    }

}
