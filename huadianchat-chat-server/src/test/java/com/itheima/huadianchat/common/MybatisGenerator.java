package com.itheima.huadianchat.common;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.core.exceptions.MybatisPlusException;
import com.baomidou.mybatisplus.generator.AutoGenerator;
import com.baomidou.mybatisplus.generator.FastAutoGenerator;
import com.baomidou.mybatisplus.generator.config.*;
import com.baomidou.mybatisplus.generator.config.rules.NamingStrategy;
import com.baomidou.mybatisplus.generator.engine.FreemarkerTemplateEngine;
import org.apache.commons.lang3.StringUtils;

import java.util.Collections;
import java.util.Scanner;

/**
 * ClassName: MybatisGenerator
 * Package: com.itheima.huadianchat.common
 * Description:
 *
 * @Author 看到风
 * @Create 2025/2/13 19:03
 * @Version 1.0
 */
public class MybatisGenerator {
    public static void Generation(String databaseName, String... tableName) {
        FastAutoGenerator.create("jdbc:mysql://192.168.150.125:3306/" + databaseName + "?&useSSL=true&useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai", "root", "123456")
                .globalConfig(builder -> {
                    builder.author("魏贺")
                            // 启用 swagger
                            //.enableSwagger()
                            // 直接写路径，不使用 System.getProperty
                            .outputDir("E:\\MavenProject\\huadianchat\\huadianchat-chat-server\\src\\main\\java");
                })
                .packageConfig(builder -> {
                    builder.entity("dao") // 实体类包名
                            .parent("com.itheima.huadianchat.common.user") // 父包名
                            .controller("controller") // 控制层包名
                            .mapper("mapper") // mapper 层包名
                            //.other("dto") // 生成 dto 目录（可选）
                            .service("service") // service 层包名
                            .serviceImpl("service.impl") // service 实现类包名
                            // 直接写路径，避免 null 问题
                            .pathInfo(Collections.singletonMap(OutputFile.mapperXml, "E:\\MavenProject\\huadianchat\\huadianchat-chat-server\\src\\main\\resources\\mapper"));
                })
                .strategyConfig(builder -> {
                    builder.addInclude(tableName)
                            //.addTablePrefix("sys_") // 设置表前缀过滤
                            .entityBuilder()
                            .enableLombok()
                            .enableChainModel()
                            .naming(NamingStrategy.underline_to_camel) // 下划线转驼峰
                            .columnNaming(NamingStrategy.underline_to_camel)
                            .idType(IdType.AUTO) // ID 主键自增
                            .formatFileName("%s") // 格式化实体名称
                            .mapperBuilder()
                            .enableMapperAnnotation() // 启用 @Mapper 注解
                            .enableBaseResultMap()
                            .enableBaseColumnList()
                            .formatMapperFileName("%sMapper")
                            .formatXmlFileName("%sMapper")
                            .serviceBuilder()
                            .formatServiceFileName("%sService")
                            .formatServiceImplFileName("%sServiceImpl")
                            .controllerBuilder()
                            .enableRestStyle();
                })
                .execute();
    }

    public static void main(String[] args) {
        Generation("mallchat", "item_config");
    }

}
