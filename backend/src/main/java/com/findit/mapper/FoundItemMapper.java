package com.findit.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.findit.entity.FoundItem;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface FoundItemMapper extends BaseMapper<FoundItem> {

    @Select("SELECT * FROM found_item WHERE id = #{id} AND deleted = 0 FOR UPDATE")
    FoundItem selectByIdForUpdate(@Param("id") Long id);
}
