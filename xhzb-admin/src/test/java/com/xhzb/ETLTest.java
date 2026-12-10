package com.xhzb;

import org.apache.poi.wp.usermodel.Paragraph;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.ExtractedTextFormatter;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.ParagraphPdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.InputStreamResource;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.List;

@SpringBootTest
public class ETLTest {
    @Autowired
    private VectorStore vectorStore;

    @Test
    public void readTxt() throws FileNotFoundException {
        //1.读取txt文件
        InputStreamResource inputStreamResource = new InputStreamResource(
                new FileInputStream("D:\\abc.txt")
        );
        //2.创建TextReader
        TextReader textReader = new TextReader(inputStreamResource);

        //3.可以在里面追加信息
        textReader.getCustomMetadata().put("filename" , "abc.txt");
        textReader.getCustomMetadata().put("type" , "txt");

        //4.输出内容打印操作
        List<Document> documentList = textReader.read();
        documentList.forEach(System.out::println);
        //5.上传redis中
        vectorStore.add(documentList);
    }

    // 注意使用 InputStreamResource
    @Test
    public void testPdfPage() throws FileNotFoundException {
        //1.读取txt文件
        InputStreamResource inputStreamResource = new InputStreamResource(
                new FileInputStream("D:\\护理员工工作手册.pdf"));

//        FileSystemResource resource = new FileSystemResource("D:\\护理员工工作手册.pdf");

//        String filename = inputStreamResource.getFilename();

        // 新建对象
        PagePdfDocumentReader reader = new PagePdfDocumentReader(
                inputStreamResource,
                // 默认配置,如果有需要直接使用即可
                PdfDocumentReaderConfig.builder()
                        // 设置页面顶部边距(页眉) 默认是0,一般用于过滤页眉
                        .withPageTopMargin(0)
                        .withPageExtractedTextFormatter(ExtractedTextFormatter.builder()
                                // 删除顶部页眉的文本行数 默认也是0
                                .withNumberOfTopTextLinesToDelete(0)
                                .build())
                        // 指定多少页变成document对象 默认
                        .withPagesPerDocument(1)
                        .build()
        );

        // 直接读取
        List<Document> read = reader.read();
        read.forEach(System.out::println);

        vectorStore.add(read);
    }

    // 注意使用 InputStreamResource
    @Test
    public void testPdfparagragh() throws FileNotFoundException {
        //1.读取txt文件
        InputStreamResource inputStreamResource = new InputStreamResource(
                new FileInputStream("D:\\护理员工工作手册.pdf"));
//        FileSystemResource resource = new FileSystemResource("D:\\护理员工工作手册.pdf");

//        String filename = inputStreamResource.getFilename();

        // 新建对象
        ParagraphPdfDocumentReader reader = new ParagraphPdfDocumentReader(
                inputStreamResource,
                // 默认配置,如果有需要直接使用即可
                PdfDocumentReaderConfig.builder()
                        // 设置页面顶部边距(页眉) 默认是0,一般用于过滤页眉
                        .withPageTopMargin(0)
                        .withPageExtractedTextFormatter(ExtractedTextFormatter.builder()
                                // 删除顶部页眉的文本行数 默认也是0
                                .withNumberOfTopTextLinesToDelete(0)
                                .build())
                        // 指定多少页变成document对象 默认
                        .withPagesPerDocument(1)
                        .build()
        );

        // 直接读取
        List<Document> read = reader.read();
        read.forEach(System.out::println);

//        vectorStore.add(read);
    }

    // 注意使用 InputStreamResource
    @Test
    public void testPdfPageSplitter() throws FileNotFoundException {
        //1.读取txt文件
        InputStreamResource inputStreamResource = new InputStreamResource(
                new FileInputStream("D:\\护理员工工作手册.pdf"));
//        FileSystemResource resource = new FileSystemResource("D:\\护理员工工作手册.pdf");

//        String filename = inputStreamResource.getFilename();

        // 新建对象
        PagePdfDocumentReader reader = new PagePdfDocumentReader(
                inputStreamResource,
                // 默认配置,如果有需要直接使用即可
                PdfDocumentReaderConfig.builder()
                        // 设置页面顶部边距(页眉) 默认是0,一般用于过滤页眉
                        .withPageTopMargin(0)
                        .withPageExtractedTextFormatter(ExtractedTextFormatter.builder()
                                // 删除顶部页眉的文本行数 默认也是0
                                .withNumberOfTopTextLinesToDelete(0)
                                .build())
                        // 指定多少页变成document对象 默认
                        .withPagesPerDocument(1)
                        .build()
        );

        // 直接读取
        List<Document> read = reader.read();
        read.forEach(System.out::println);

        // 切割操作
        // 创建一个TextSplitter
        /**
         * public TokenTextSplitter(){
         *     this(800,350,5,10000,true)
         * }
         *
         * - chunkSize：每个文本块的目标大小（以标记为单位）（默认值：800）。单位是token
         * - minChunkSizeChars：每个文本块的最小长度（以字符为单位）（默认值：350）。单位字符
         * - minChunkLengthToEmbed：要包含的数据块的最小长度（默认值：5）。
         * - maxNumChunks：从文本生成的最大块数（默认值：10000）。单位 是字符
         * - keepSeparator是否在数据块中保留分隔符（如换行符）（默认值：true）。
         */
        TokenTextSplitter tokenTextSplitter = new TokenTextSplitter();
        System.out.println("切割前的文本数:" + read.size());
        List<Document> apply = tokenTextSplitter.apply(read);
        System.out.println("切割后的文本数:" + apply.size());

        // 写入向量库
        vectorStore.add(apply);
    }
}
