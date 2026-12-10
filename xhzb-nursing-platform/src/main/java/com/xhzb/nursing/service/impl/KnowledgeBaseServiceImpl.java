package com.xhzb.nursing.service.impl;

import java.io.InputStream;
import java.util.Date;
import java.util.List;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.json.JSONUtil;
import com.xhzb.common.utils.DateUtils;
import com.xhzb.oss.client.OSSAliyunFileStorageService;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.stereotype.Service;
import com.xhzb.nursing.mapper.KnowledgeBaseMapper;
import com.xhzb.nursing.domain.KnowledgeBase;
import com.xhzb.nursing.service.IKnowledgeBaseService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.util.Arrays;

/**
 * 知识库Service业务层处理
 * 
 * @author jiangyifeng
 * @date 2026-12-09
 */
@Service
public class KnowledgeBaseServiceImpl extends ServiceImpl<KnowledgeBaseMapper, KnowledgeBase> implements IKnowledgeBaseService
{
    @Autowired
    private KnowledgeBaseMapper knowledgeBaseMapper;
    @Autowired
    private OSSAliyunFileStorageService ossAliyunFileStorageService;
    @Autowired
    private VectorStore vectorStore;

    /**
     * 查询知识库
     * 
     * @param id 知识库主键
     * @return 知识库
     */
    @Override
    public KnowledgeBase selectKnowledgeBaseById(Long id)
    {
        return getById(id);
    }

    /**
     * 查询知识库列表
     * 
     * @param knowledgeBase 知识库
     * @return 知识库
     */
    @Override
    public List<KnowledgeBase> selectKnowledgeBaseList(KnowledgeBase knowledgeBase)
    {
        return knowledgeBaseMapper.selectKnowledgeBaseList(knowledgeBase);
    }

    /**
     * 新增知识库
     * 
     * @param knowledgeBase 知识库
     * @return 结果
     */
    @Override
    public int insertKnowledgeBase(KnowledgeBase knowledgeBase){
        //1.下载文件
        InputStream inputStream = ossAliyunFileStorageService.download(knowledgeBase.getDocumentUrl());
        InputStreamResource inputStreamResource = new InputStreamResource(inputStream);
        //2.读取文件
        PagePdfDocumentReader reader = new PagePdfDocumentReader(inputStreamResource
                , PdfDocumentReaderConfig.defaultConfig());
        List<Document> documentList = reader.read();
        //3.拆分文件
        TokenTextSplitter tokenTextSplitter = TokenTextSplitter.builder()
                .withChunkSize(500) // 目标块大小 token数
                .withMinChunkSizeChars(200) // 最小块字符数
                .withMinChunkLengthToEmbed(10) // 最小的文本字符长度
                .withMaxNumChunks(10000) // 文档最大块数
                .withKeepSeparator(true) // 保留换行符
                .build();
        List<Document> documentListNew = tokenTextSplitter.apply(documentList);
        //4.写入向量库
        vectorStore.add(documentListNew);

        //5.写入数据库
        knowledgeBase.setCreateTime(new Date());
        List<String> docIds = documentListNew.stream().map(Document::getId).toList();
        String jsonStr = JSONUtil.toJsonStr(docIds);
        knowledgeBase.setRemark(jsonStr);
        int num = knowledgeBaseMapper.insert(knowledgeBase);

        return num;
    }

    /**
     * 修改知识库
     * 
     * @param knowledgeBase 知识库
     * @return 结果
     */
    @Override
    public int updateKnowledgeBase(KnowledgeBase knowledgeBase)
    {
        return updateById(knowledgeBase)? 1 : 0;
    }

    /**
     * 批量删除知识库
     * 
     * @param ids 需要删除的知识库主键
     * @return 结果
     */
    @Override
    public int deleteKnowledgeBaseByIds(Long[] ids){
        //1.查询我的知识库的数据库信息
        List<KnowledgeBase> knowledgeBases = knowledgeBaseMapper.selectBatchIds(Arrays.asList(ids));
        //2.判断数据是否有误
        if (CollUtil.isEmpty(knowledgeBases)) {
            return 0;
        }
        //3.遍历数据库信息
        for (KnowledgeBase knowledgeBase : knowledgeBases) {

            //4.根据documentUrl字段删除oss数据
            String documentUrl = knowledgeBase.getDocumentUrl();
            ossAliyunFileStorageService.delete(documentUrl);

            //5.根据remark 删除向量数据库的数据
            String remark = knowledgeBase.getRemark();
            List<String> idList = JSONUtil.toList(remark, String.class);
            vectorStore.delete(idList);
        }
        //6.删除数据库的数据
        int num = knowledgeBaseMapper.deleteByIds(Arrays.asList(ids));
        //7.返回
        return num;
    }

    /**
     * 删除知识库信息
     * 
     * @param id 知识库主键
     * @return 结果
     */
    @Override
    public int deleteKnowledgeBaseById(Long id)
    {
        return removeById(id)? 1 : 0;
    }
}
