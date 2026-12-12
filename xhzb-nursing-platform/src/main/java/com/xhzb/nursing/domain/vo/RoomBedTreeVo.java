package com.xhzb.nursing.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 楼层-房间-床位树形VO
 *
 * @author jiangyifeng
 * @date 2026-12-12
 */
@Data
@Schema(description = "楼层-房间-床位树形数据")
public class RoomBedTreeVo {

    /** 节点值 */
    @Schema(title = "节点值")
    private String value;

    /** 节点名称 */
    @Schema(title = "节点名称")
    private String label;

    /** 子节点 */
    @Schema(title = "子节点")
    private List<RoomBedTreeVo> children;
}
