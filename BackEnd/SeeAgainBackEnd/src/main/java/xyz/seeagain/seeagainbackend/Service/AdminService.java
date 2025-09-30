package xyz.seeagain.seeagainbackend.Service;

import xyz.seeagain.seeagainbackend.pojo.dto.AdminDTO;
import xyz.seeagain.seeagainbackend.pojo.vo.AdminVO;

public interface AdminService {
    AdminVO login(AdminDTO adminDTO);
}
