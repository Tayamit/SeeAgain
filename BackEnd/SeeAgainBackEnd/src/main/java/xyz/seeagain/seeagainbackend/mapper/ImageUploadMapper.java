package xyz.seeagain.seeagainbackend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import xyz.seeagain.seeagainbackend.pojo.entity.ImageUpload;

/**
 * 图片上传记录Mapper接口
 */
@Mapper
public interface ImageUploadMapper extends BaseMapper<ImageUpload> {
}
