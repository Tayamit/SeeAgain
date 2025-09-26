package xyz.seeagain.seeagainbackend.Service;

import xyz.seeagain.seeagainbackend.pojo.dto.AdminDTO;
import xyz.seeagain.seeagainbackend.pojo.entity.Admin;

public interface AdminService {
    Admin login(AdminDTO adminDTO);
}
