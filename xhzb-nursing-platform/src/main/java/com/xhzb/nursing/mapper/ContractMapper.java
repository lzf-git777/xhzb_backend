package com.xhzb.nursing.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xhzb.nursing.domain.Contract;

/**
 * 合同功能Mapper接口
 * 
 * @author jiangyifeng
 * @date 2026-12-12
 */
@Mapper
public interface ContractMapper extends BaseMapper<Contract>
{
    /**
     * 查询合同功能
     * 
     * @param id 合同功能主键
     * @return 合同功能
     */
    public Contract selectContractById(Long id);

    /**
     * 查询合同功能列表
     * 
     * @param contract 合同功能
     * @return 合同功能集合
     */
    public List<Contract> selectContractList(Contract contract);

    /**
     * 新增合同功能
     * 
     * @param contract 合同功能
     * @return 结果
     */
    public int insertContract(Contract contract);

    /**
     * 修改合同功能
     * 
     * @param contract 合同功能
     * @return 结果
     */
    public int updateContract(Contract contract);

    /**
     * 删除合同功能
     * 
     * @param id 合同功能主键
     * @return 结果
     */
    public int deleteContractById(Long id);

    /**
     * 批量删除合同功能
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteContractByIds(Long[] ids);

    /**
     * 查询老人最新的一条合同
     *
     * @param elderId 老人ID
     * @return 合同
     */
    public Contract selectLatestByElderId(Long elderId);

    /**
     * 查询指定前缀下最大的合同编号
     *
     * @param prefix 合同编号前缀
     * @return 合同编号
     */
    public String selectMaxContractNumberByPrefix(String prefix);
}
