package com.findit.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.findit.entity.ClaimRecord;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface ClaimRecordMapper extends BaseMapper<ClaimRecord> {

    @Select("SELECT * FROM claim_record WHERE id = #{id} FOR UPDATE")
    ClaimRecord selectByIdForUpdate(@Param("id") Long id);
}
