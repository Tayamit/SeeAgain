package xyz.seeagain.seeagainbackend.Service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import xyz.seeagain.seeagainbackend.Service.ImageUploadService;
import xyz.seeagain.seeagainbackend.Service.PlayWrightResult;
import xyz.seeagain.seeagainbackend.Service.PlayWrightService;
import xyz.seeagain.seeagainbackend.common.properties.UploadProperties;
import xyz.seeagain.seeagainbackend.mapper.ImageUploadMapper;
import xyz.seeagain.seeagainbackend.pojo.entity.ImageUpload;
import xyz.seeagain.seeagainbackend.pojo.vo.ImageUploadVO;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 图片上传Service实现类
 */
@Service
@Slf4j
public class ImageUploadServiceImpl implements ImageUploadService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList(".jpg", ".jpe", ".jpeg", ".png");

    @Autowired
    private ImageUploadMapper imageUploadMapper;

    @Autowired
    private PlayWrightService playWrightService;

    @Autowired
    private UploadProperties uploadProperties;

    @Override
    public ImageUploadVO uploadAndProcess(MultipartFile file, Long userId) {
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("上传文件不能为空");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            throw new RuntimeException("上传文件名称无效");
        }

        String extension = getFileExtension(originalFilename).toLowerCase();
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new RuntimeException("不支持的文件类型，仅支持: " + String.join(", ", ALLOWED_EXTENSIONS));
        }

        String storedFilename = generateUniqueFilename(extension);
        String dateStr = LocalDateTime.now().format(DATE_FORMATTER);

        String imagesDir = Paths.get(uploadProperties.getBasePath(), "images", dateStr).toString();
        String resultsDir = Paths.get(uploadProperties.getBasePath(), "results", dateStr).toString();

        ensureDirectoryExists(imagesDir);
        ensureDirectoryExists(resultsDir);

        String imagePath = Paths.get(imagesDir, storedFilename).toString();
        String resultFilename = "result_" + storedFilename;
        String resultImagePath = Paths.get(resultsDir, resultFilename).toString();

        try {
            file.transferTo(new File(imagePath));
            log.info("文件已保存: {}", imagePath);

            ImageUpload record = ImageUpload.builder()
                    .originalFilename(originalFilename)
                    .storedFilename(storedFilename)
                    .filePath(imagePath)
                    .userId(userId)
                    .status(0)
                    .createTime(LocalDateTime.now())
                    .updateTime(LocalDateTime.now())
                    .build();
            imageUploadMapper.insert(record);
            log.info("数据库记录已创建, uploadId: {}", record.getUploadId());

            PlayWrightResult processResult = playWrightService.processImage(imagePath, resultImagePath);

            if (processResult.isSuccess()) {
                record.setResultImagePath(processResult.getResultImagePath());
                record.setResultText(processResult.getTextResult());
                record.setResultBraille(processResult.getBrailleResult());
                record.setStatus(1);
                record.setUpdateTime(LocalDateTime.now());
                imageUploadMapper.updateById(record);
                log.info("图片处理成功, uploadId: {}", record.getUploadId());
            } else {
                record.setStatus(2);
                record.setErrorMessage(processResult.getErrorMessage());
                record.setUpdateTime(LocalDateTime.now());
                imageUploadMapper.updateById(record);
                log.error("图片处理失败, uploadId: {}, error: {}", record.getUploadId(), processResult.getErrorMessage());
            }

            return convertToVO(record);

        } catch (Exception e) {
            log.error("文件上传处理异常: {}", e.getMessage(), e);

            ImageUpload errorRecord = ImageUpload.builder()
                    .originalFilename(originalFilename)
                    .storedFilename(storedFilename)
                    .filePath(imagePath)
                    .userId(userId)
                    .status(2)
                    .errorMessage("上传或处理异常: " + e.getMessage())
                    .createTime(LocalDateTime.now())
                    .updateTime(LocalDateTime.now())
                    .build();

            try {
                imageUploadMapper.insert(errorRecord);
            } catch (Exception ex) {
                log.error("保存错误记录失败: {}", ex.getMessage());
            }

            throw new RuntimeException("文件处理失败: " + e.getMessage());
        }
    }

    @Override
    public ImageUploadVO getById(Long uploadId) {
        ImageUpload record = imageUploadMapper.selectById(uploadId);
        if (record == null) {
            throw new RuntimeException("上传记录不存在");
        }
        return convertToVO(record);
    }

    @Override
    public List<ImageUploadVO> getListByUserId(Long userId) {
        LambdaQueryWrapper<ImageUpload> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ImageUpload::getUserId, userId)
                .orderByDesc(ImageUpload::getCreateTime);
        List<ImageUpload> records = imageUploadMapper.selectList(wrapper);
        return records.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    @Override
    public void delete(Long uploadId, Long userId) {
        ImageUpload record = imageUploadMapper.selectById(uploadId);
        if (record == null) {
            throw new RuntimeException("上传记录不存在");
        }

        if (userId != null && !userId.equals(record.getUserId())) {
            throw new RuntimeException("无权删除此记录");
        }

        try {
            if (record.getFilePath() != null) {
                Files.deleteIfExists(Paths.get(record.getFilePath()));
            }
            if (record.getResultImagePath() != null) {
                Files.deleteIfExists(Paths.get(record.getResultImagePath()));
            }
        } catch (Exception e) {
            log.warn("删除物理文件失败: {}", e.getMessage());
        }

        imageUploadMapper.deleteById(uploadId);
        log.info("已删除上传记录: {}, userId: {}", uploadId, userId);
    }

    private String generateUniqueFilename(String extension) {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HHmmss"));
        String uuid = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        return dateStr + "_" + uuid + extension;
    }

    private void ensureDirectoryExists(String dirPath) {
        Path path = Paths.get(dirPath);
        if (!Files.exists(path)) {
            try {
                Files.createDirectories(path);
                log.info("目录已创建: {}", dirPath);
            } catch (Exception e) {
                throw new RuntimeException("无法创建上传目录: " + dirPath);
            }
        }
    }

    private String getFileExtension(String filename) {
        if (filename == null || filename.lastIndexOf(".") == -1) {
            return "";
        }
        return filename.substring(filename.lastIndexOf("."));
    }

    private ImageUploadVO convertToVO(ImageUpload record) {
        ImageUploadVO vo = new ImageUploadVO();
        BeanUtils.copyProperties(record, vo);

        if (record.getFilePath() != null) {
            String imageUrl = convertToHttpUrl(record.getFilePath(), uploadProperties.getImagePath());
            vo.setImageUrl(imageUrl);
        }

        if (record.getResultImagePath() != null) {
            String resultUrl = convertToHttpUrl(record.getResultImagePath(), uploadProperties.getResultPath());
            vo.setResultImageUrl(resultUrl);
        }

        return vo;
    }

    private String convertToHttpUrl(String filePath, String pathPrefix) {
        String basePath = uploadProperties.getBasePath().replace("\\", "/");
        String normalizedFilePath = filePath.replace("\\", "/");
        if (normalizedFilePath.startsWith(basePath)) {
            String relativePath = normalizedFilePath.substring(basePath.length());
            if (relativePath.startsWith("/")) {
                relativePath = relativePath.substring(1);
            }
            // relativePath 形如 "images/20260331/xxx.png" 或 "results/20260331/result_xxx.png"
            // 去掉顶层目录（images/ 或 results/），只保留日期及文件名部分
            int firstSlash = relativePath.indexOf('/');
            String remainder = firstSlash >= 0 ? relativePath.substring(firstSlash + 1) : "";
            return pathPrefix + "/" + remainder;
        }
        return filePath;
    }
}
