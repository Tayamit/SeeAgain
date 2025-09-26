package xyz.seeagain.seeagainbackend.pojo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
public class AdminDTO {
    private Integer adminId;
    private String name;
    private String username;
    private String password;
    private Integer permissionLevel;
}
