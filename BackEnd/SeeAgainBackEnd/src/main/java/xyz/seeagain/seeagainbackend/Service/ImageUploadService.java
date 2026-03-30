package xyz.seeagain.seeagainbackend.Service;

import xyz.seeagain.seeagainbackend.pojo.vo.ImageUploadVO;

import java.util.List;

/**
 * 图片上传Service接口
 */
public interface ImageUploadService {

    /**
     * 上传图片并处理（转盲文）
     *
     * @param file 上传的文件
     * @param userId 用户ID（可选）
     * @return 上传结果VO
     */
    ImageUploadVO uploadAndProcess(org.springframework.web.multipart.MultipartFile file, Long userId);

    /**
     * 根据ID查询上传记录
     *
     * @param uploadId 上传记录ID
     * @return 上传结果VO
     */
    ImageUploadVO getById(Long uploadId);

    /**
     * 查询用户的上传记录列表
     *
     * @param userId 用户ID
     * @return 上传记录列表
     */
    List<ImageUploadVO> getListByUserId(Long userId);

    /**
     * 删除上传记录（同时删除文件）
     *
     * @param uploadId 上传记录ID
     * @param userId 用户ID（用于权限校验）
     */
    void delete(Long uploadId, Long userId);
}
