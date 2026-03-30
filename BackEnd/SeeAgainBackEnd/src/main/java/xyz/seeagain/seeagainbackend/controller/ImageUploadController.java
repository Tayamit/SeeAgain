package xyz.seeagain.seeagainbackend.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import xyz.seeagain.seeagainbackend.Service.ImageUploadService;
import xyz.seeagain.seeagainbackend.common.result.Result;
import xyz.seeagain.seeagainbackend.pojo.vo.ImageUploadVO;

import java.util.List;

/**
 * 图片上传Controller - 提供图像转盲文功能
 */
@RestController
@RequestMapping("/image")
@Slf4j
public class ImageUploadController {

    @Autowired
    private ImageUploadService imageUploadService;

    /**
     * 上传图片并自动处理（转盲文）
     *
     * @param file 上传的图片文件（支持 .jpg, .jpe, .jpeg, .png）
     * @param userId 用户ID（可选，从请求参数传入）
     * @return 处理结果
     */
    @PostMapping("/upload")
    public Result<ImageUploadVO> uploadImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "userId", required = false) Long userId) {
        log.info("收到图片上传请求: originalFilename={}, userId={}, size={}",
                file.getOriginalFilename(), userId, file.getSize());
        ImageUploadVO result = imageUploadService.uploadAndProcess(file, userId);
        return Result.success(result);
    }

    /**
     * 查询单个上传记录
     *
     * @param uploadId 上传记录ID
     * @return 上传记录详情
     */
    @GetMapping("/detail")
    public Result<ImageUploadVO> getDetail(@RequestParam Long uploadId) {
        log.info("查询上传记录详情: uploadId={}", uploadId);
        ImageUploadVO result = imageUploadService.getById(uploadId);
        return Result.success(result);
    }

    /**
     * 查询用户的上传记录列表
     *
     * @param userId 用户ID
     * @return 上传记录列表
     */
    @GetMapping("/list")
    public Result<List<ImageUploadVO>> getList(@RequestParam Long userId) {
        log.info("查询用户上传列表: userId={}", userId);
        List<ImageUploadVO> result = imageUploadService.getListByUserId(userId);
        return Result.success(result);
    }

    /**
     * 删除上传记录（同时删除物理文件）
     *
     * @param uploadId 上传记录ID
     * @param userId 用户ID（用于权限校验）
     * @return 操作结果
     */
    @DeleteMapping("/delete")
    public Result<Void> delete(@RequestParam Long uploadId, @RequestParam Long userId) {
        log.info("删除上传记录: uploadId={}, userId={}", uploadId, userId);
        imageUploadService.delete(uploadId, userId);
        return Result.success();
    }
}
