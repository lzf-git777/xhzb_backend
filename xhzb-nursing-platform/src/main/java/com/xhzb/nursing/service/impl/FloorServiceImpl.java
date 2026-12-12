package com.xhzb.nursing.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xhzb.nursing.domain.Floor;
import com.xhzb.nursing.mapper.FloorMapper;
import com.xhzb.nursing.service.IFloorService;
import com.xhzb.nursing.domain.vo.FloorRoomBedVo;
import com.xhzb.nursing.domain.vo.FloorVo;
import com.xhzb.nursing.domain.vo.RoomBedTreeVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 楼层Service业务层处理
 * 
 * @author ruoyi
 * @date 2025-03-28
 */
@Service
public class FloorServiceImpl extends ServiceImpl<FloorMapper, Floor> implements IFloorService
{
    @Autowired
    private FloorMapper floorMapper;

    /**
     * 查询楼层
     * 
     * @param id 楼层主键
     * @return 楼层
     */
    @Override
    public Floor selectFloorById(Long id)
    {
        return getById(id);
    }

    /**
     * 新增楼层
     * 
     * @param floor 楼层
     * @return 结果
     */
    @Override
    public int insertFloor(Floor floor)
    {
        return save(floor) ? 1 : 0;
    }

    /**
     * 修改楼层
     * 
     * @param floor 楼层
     * @return 结果
     */
    @Override
    public int updateFloor(Floor floor)
    {
        return updateById(floor) ? 1 : 0;
    }

    /**
     * 批量删除楼层
     * 
     * @param ids 需要删除的楼层主键
     * @return 结果
     */
    @Override
    public int deleteFloorByIds(Long[] ids)
    {
        return removeByIds(Arrays.asList(ids)) ? 1 : 0;
    }

    /**
     * 删除楼层信息
     * 
     * @param id 楼层主键
     * @return 结果
     */
    @Override
    public int deleteFloorById(Long id)
    {
        return removeById(id) ? 1 : 0;
    }


    /**
     * 查询负责老人楼层
     * @return
     */
    @Override
    public List<Floor> selectAllByNur() {
        return floorMapper.selectAllByNur();
    }

    /**
     * 根据床位状态查询楼层、房间、床位树形数据
     *
     * @param status 床位状态，0：未入住，1：已入住
     * @return 楼层、房间、床位树形数据
     */
    @Override
    public List<RoomBedTreeVo> getRoomAndBedByBedStatus(Integer status) {
        List<FloorRoomBedVo> rows = floorMapper.selectRoomAndBedByBedStatus(status);
        // 楼层保持 SQL 的排序，房间与床位按楼层分组挂到对应父节点下
        Map<Long, RoomBedTreeVo> floorMap = new LinkedHashMap<>();
        Map<Long, Map<Long, RoomBedTreeVo>> roomMap = new HashMap<>();
        for (FloorRoomBedVo row : rows) {
            RoomBedTreeVo floorNode = floorMap.computeIfAbsent(row.getFloorId(), key -> {
                RoomBedTreeVo node = new RoomBedTreeVo();
                node.setValue(String.valueOf(row.getFloorId()));
                node.setLabel(row.getFloorName());
                node.setChildren(new ArrayList<>());
                return node;
            });

            Map<Long, RoomBedTreeVo> roomNodes = roomMap.computeIfAbsent(row.getFloorId(), key -> new HashMap<>());
            RoomBedTreeVo roomNode = roomNodes.computeIfAbsent(row.getRoomId(), key -> {
                RoomBedTreeVo node = new RoomBedTreeVo();
                node.setValue(String.valueOf(row.getRoomId()));
                node.setLabel(row.getRoomCode());
                node.setChildren(new ArrayList<>());
                floorNode.getChildren().add(node);
                return node;
            });

            RoomBedTreeVo bedNode = new RoomBedTreeVo();
            bedNode.setValue(String.valueOf(row.getBedId()));
            bedNode.setLabel(row.getBedNumber());
            roomNode.getChildren().add(bedNode);
        }
        return new ArrayList<>(floorMap.values());
    }
}
