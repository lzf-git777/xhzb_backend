package com.xhzb.nursing.service;

import java.util.List;
import com.xhzb.nursing.domain.CheckInConfig;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 入住配置功能Service接口
 * 
 * @author jiangyifeng
 * @date 2026-12-12
 */
public interface ICheckInConfigService extends IService<CheckInConfig>
{
    /**
     * 查询入住配置功能
     * 
     * @param id 入住配置功能主键
     * @return 入住配置功能
     */
    public CheckInConfig selectCheckInConfigById(Long id);

    /**
     * 查询入住配置功能列表
     * 
     * @param checkInConfig 入住配置功能
     * @return 入住配置功能集合
     */
    public List<CheckInConfig> selectCheckInConfigList(CheckInConfig checkInConfig);

    /**
     * 新增入住配置功能
     * 
     * @param checkInConfig 入住配置功能
     * @return 结果
     */
    public int insertCheckInConfig(CheckInConfig checkInConfig);

    /**
     * 修改入住配置功能
     * 
     * @param checkInConfig 入住配置功能
     * @return 结果
     */
    public int updateCheckInConfig(CheckInConfig checkInConfig);

    /**
     * 批量删除入住配置功能
     * 
     * @param ids 需要删除的入住配置功能主键集合
     * @return 结果
     */
    public int deleteCheckInConfigByIds(Long[] ids);

    /**
     * 删除入住配置功能信息
     * 
     * @param id 入住配置功能主键
     * @return 结果
     */
    public int deleteCheckInConfigById(Long id);
}
