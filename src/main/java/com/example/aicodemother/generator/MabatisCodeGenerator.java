package com.example.aicodemother.generator;

import cn.hutool.core.lang.Dict;
import cn.hutool.setting.yaml.YamlUtil;
import com.mybatisflex.codegen.Generator;
import com.mybatisflex.codegen.config.ColumnConfig;
import com.mybatisflex.codegen.config.GlobalConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.util.Map;

/**
 * MyBatis-Flex 代码生成器
 */
public class MabatisCodeGenerator {
    //需要生成代码的表名
    public static final String[] TABLE_NAMES={"chat_history"};

    public static void main(String[] args) {
        //获取数据元信息
        Dict dict = YamlUtil.loadByPath("application-local.yml");
        Map<String,Object> dataSourceConfig=dict.getByPath("spring.datasource");
        String url =String.valueOf(dataSourceConfig.get("url"));
        String username =String.valueOf(dataSourceConfig.get("username"));
        String password =String.valueOf(dataSourceConfig.get("password"));
        //配置数据源
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(url);
        dataSource.setUsername(username);
        dataSource.setPassword(password);

        //创建配置内容
        GlobalConfig globalConfig = createGlobalConfig();


        //通过 datasource 和 globalConfig 创建代码生成器
        Generator generator = new Generator(dataSource, globalConfig);

        //生成代码
        generator.generate();
    }



    public static GlobalConfig createGlobalConfig() {
        //创建配置内容
        GlobalConfig globalConfig = new GlobalConfig();

        //设置根包.建议先生成到一个单独的临时目录下，生成代码后，再移动到相应的项目目录
        globalConfig.getPackageConfig()
                .setBasePackage("com.example.aicodemother.generesult");

        //设置表前缀和只生成哪些表，setGenerateTable 未配置时，生成所有表
        globalConfig.getStrategyConfig()
                .setGenerateTable(TABLE_NAMES)
                //设置逻辑删除的默认字段名称
                .setLogicDeleteColumn("isDelete");

        //设置生成 entity 并启用 Lombok
        globalConfig.enableEntity()
                .setWithLombok(true)
                .setJdkVersion(21);

        //设置生成 mapper
        globalConfig.enableMapper();
        globalConfig.enableEntity();

        //设置生成 service
        globalConfig.enableService();
        globalConfig.enableServiceImpl();

        //设置生成 controller
        globalConfig.enableController();

        // 开启 Mapper 接口生成
        globalConfig.enableMapper();
        // 开启 XML 文件生成
        globalConfig.enableMapperXml();

        //设置生成注释，比如生成的注释中包含作者和日期等信息
        globalConfig.getJavadocConfig()
                .setAuthor("<a href=\"https://github.com/shenzhou_ruofeng\">程序员若风</a>")
                .setSince("yyyy-MM-dd");


        //可以单独配置某个列
        ColumnConfig columnConfig = new ColumnConfig();
        columnConfig.setColumnName("tenant_id");
        columnConfig.setLarge(true);
        columnConfig.setVersion(true);
        globalConfig.getStrategyConfig()
                .setColumnConfig("tb_account", columnConfig);

        return globalConfig;
    }
}
