package com.ai.cloud.common.generator;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.generator.AutoGenerator;
import com.baomidou.mybatisplus.generator.InjectionConfig;
import com.baomidou.mybatisplus.generator.config.*;
import com.baomidou.mybatisplus.generator.config.po.TableInfo;
import com.baomidou.mybatisplus.generator.config.rules.DateType;
import com.baomidou.mybatisplus.generator.config.rules.NamingStrategy;
import com.baomidou.mybatisplus.generator.engine.VelocityTemplateEngine;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * MyBatis-Plus 代码生成器
 * 一键生成 Entity, Mapper, Service, Controller 代码
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-12
 */
public class CodeGenerator {

    /**
     * 运行此方法生成代码
     * 修改下方配置参数后直接运行
     */
    public static void main(String[] args) {
        // ========== 基础配置 ==========
        String author = "libin";                     // 作者
        String outputDir = "F:/giteeProject/ai-cloud-plus/generated-code"; // 输出目录
        String parentPackage = "com.ai.cloud";       // 父包名
        
        // 数据库配置
        String dbUrl = "jdbc:mysql://localhost:3306/rbac_system?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai";
        String dbUser = "root";
        String dbPassword = "root";
        String driverName = "com.mysql.cj.jdbc.Driver";
        
        // 模块配置 (如 rbac, workflow)
        String moduleName = "rbac";
        String[] tableNames = {"sys_user", "sys_role"}; // 要生成的表名
        
        // ========== 执行生成 ==========
        generate(author, outputDir, parentPackage, moduleName, 
                dbUrl, dbUser, dbPassword, driverName, tableNames);
    }

    private static void generate(String author, String outputDir, String parentPackage,
                                 String moduleName, String dbUrl, String dbUser, 
                                 String dbPassword, String driverName, String[] tableNames) {
        
        // 1. 全局配置
        GlobalConfig gc = new GlobalConfig();
        gc.setOutputDir(outputDir + "/src/main/java");
        gc.setAuthor(author);
        gc.setOpen(false); // 生成后不打开文件夹
        gc.setSwagger2(true); // 实体属性 Swagger2 注解
        gc.setDateType(DateType.ONLY_DATE);
        gc.setIdType(IdType.AUTO);
        gc.setBaseResultMap(true);
        gc.setBaseColumnList(true);
        gc.setFileOverride(true); // 覆盖已有文件
        
        // 自定义文件命名
        gc.setEntityName("%s");
        gc.setMapperName("%sMapper");
        gc.setServiceName("I%sService");
        gc.setServiceImplName("%sServiceImpl");
        gc.setControllerName("%sController");

        // 2. 数据源配置
        DataSourceConfig dsc = new DataSourceConfig();
        dsc.setUrl(dbUrl);
        dsc.setDriverName(driverName);
        dsc.setUsername(dbUser);
        dsc.setPassword(dbPassword);

        // 3. 包配置
        PackageConfig pc = new PackageConfig();
        pc.setModuleName(moduleName);
        pc.setParent(parentPackage);
        pc.setEntity("dao.entity");
        pc.setMapper("dao.mapper");
        pc.setService("service");
        pc.setServiceImpl("service.impl");
        pc.setController("controller");

        // 4. 策略配置
        StrategyConfig strategy = new StrategyConfig();
        strategy.setInclude(tableNames);
        strategy.setNaming(NamingStrategy.underline_to_camel);
        strategy.setColumnNaming(NamingStrategy.underline_to_camel);
        strategy.setEntityLombokModel(true);
        strategy.setRestControllerStyle(true);
        strategy.setControllerMappingHyphenStyle(true);
        strategy.setTablePrefix(pc.getModuleName() + "_"); // 去除表前缀
        strategy.setLogicDeleteFieldName("deleted"); // 逻辑删除字段
        strategy.setVersionFieldName("version"); // 乐观锁字段

        // 5. 模板配置 (使用自定义模板)
        TemplateConfig tc = new TemplateConfig();
        // 可以自定义模板路径
        // tc.setEntity("/templates/entity.java");

        // 6. 执行生成
        AutoGenerator mpg = new AutoGenerator();
        mpg.setGlobalConfig(gc);
        mpg.setDataSource(dsc);
        mpg.setPackageInfo(pc);
        mpg.setStrategy(strategy);
        mpg.setTemplate(tc);
        mpg.setTemplateEngine(new VelocityTemplateEngine());
        
        // 自定义属性 (可用于模板中)
        InjectionConfig cfg = new InjectionConfig() {
            @Override
            public void initMap() {
                Map<String, Object> map = new HashMap<>();
                map.put("parentPackage", parentPackage);
                map.put("moduleName", moduleName);
                this.setMap(map);
            }
        };
        mpg.setCfg(cfg);
        
        mpg.execute();
        
        System.out.println("✅ 代码生成完毕，输出目录: " + outputDir);
    }
}
