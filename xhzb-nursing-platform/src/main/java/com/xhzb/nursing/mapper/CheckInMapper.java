package com.xhzb.nursing.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xhzb.nursing.domain.CheckIn;

/**
 * 入住功能Mapper接口
 * 
 * @author jiangyifeng
 * @date 2026-12-12
 */
@Mapper
public interface CheckInMapper extends BaseMapper<CheckIn>
{
    /**
     * 查询入住功能
     * 
     * @param id 入住功能主键
     * @return 入住功能
     */
    public CheckIn selectCheckInById(Long id);

    /**
     * 查询入住功能列表
     * 
     * @param checkIn 入住功能
     * @return 入住功能集合
     */
    public List<CheckIn> selectCheckInList(CheckIn checkIn);

    /**
     * 新增入住功能
     * 
     * @param checkIn 入住功能
     * @return 结果
     */
    public int insertCheckIn(CheckIn checkIn);

    /**
     * 修改入住功能
     * 
     * @param checkIn 入住功能
     * @return 结果
     */
    public int updateCheckIn(CheckIn checkIn);

    /**
     * 删除入住功能
     * 
     * @param id 入住功能主键
     * @return 结果
     */
    public int deleteCheckInById(Long id);

    /**
     * 批量删除入住功能
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCheckInByIds(Long[] ids);
}
