package com.xhzb.nursing.tool;

import com.xhzb.nursing.domain.vo.NursingProjectVo;
import com.xhzb.nursing.service.INursingProjectService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class NursingProjectTool {
    @Autowired
    private INursingProjectService nursingProjectService;

    /*
    查询所有项目的工具
     */
    /*
    @Tool 指定当前方法为工具
    name 当前方法名称
    description 对当前方法的解释说明
    注意上面两个参数都是给大模型看的,不是给我们看的
     */
    @Tool(name = "find_nursing_project_tool" , description = "查询护理项目")
    public List<NursingProjectVo> findAllProject(){
        List<NursingProjectVo> nursingProjectVos = nursingProjectService.listAll();
        return nursingProjectVos;
    }
}
