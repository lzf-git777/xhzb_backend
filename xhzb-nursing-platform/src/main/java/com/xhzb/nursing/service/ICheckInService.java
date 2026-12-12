package com.xhzb.nursing.service;

import java.util.List;
import com.xhzb.nursing.domain.CheckIn;
import com.xhzb.nursing.domain.dto.CheckInApplyDto;
import com.xhzb.nursing.domain.vo.CheckInDetailVo;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 入住功能Service接口
 * 
 * @author jiangyifeng
 * @date 2026-12-12
 */
public interface ICheckInService extends IService<CheckIn>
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
     * 批量删除入住功能
     * 
     * @param ids 需要删除的入住功能主键集合
     * @return 结果
     */
    public int deleteCheckInByIds(Long[] ids);

    /**
     * 删除入住功能信息
     * 
     * @param id 入住功能主键
     * @return 结果
     */
    public int deleteCheckInById(Long id);

    /**
     * 申请入住
     *
     * @param dto 申请入住参数
     */
    public void applyCheckIn(CheckInApplyDto dto);

    /**
     * 查询入住详情
     *
     * @param id 入住ID
     * @return 入住详情
     */
    public CheckInDetailVo selectCheckInDetail(Long id);
}
