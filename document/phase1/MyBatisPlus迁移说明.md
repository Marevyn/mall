# Phase 1: MyBatis Plus 迁移说明

> 日期：2026-07-14  
> 目标：将 MyBatis + PageHelper + MyBatis Generator 替换为 MyBatis Plus

---

## 一、改动概览

| 改动项 | 涉及文件数 | 说明 |
|--------|-----------|------|
| pom.xml 依赖修改 | 3 | 根 pom + mall-mbg + mall-common |
| Mapper 接口转换 | 76 | 继承 `BaseMapper<T>`, 移除 Example 方法 |
| Model POJO 注解 | 76 | 添加 `@TableName`, `@TableId`, `@TableField` |
| Example 类删除 | 76 | 删除所有 `*Example.java` |
| ServiceImpl 转换 | ~30 | Example/Criteria → LambdaQueryWrapper |
| 死代码存根 | 18 | CMS/SMS/Oss/Alipay 等文件存根化 |
| MyBatisConfig 更新 | 2 | admin + portal 配置 |
| application.yml 更新 | 2 | `mybatis:` → `mybatis-plus:` |
| CommonPage 改造 | 1 | PageHelper PageInfo → MyBatis Plus IPage |

---

## 二、核心 API 变化

### Mapper 接口

```java
// 旧
public interface PmsBrandMapper {
    int insert(PmsBrand row);
    PmsBrand selectByPrimaryKey(Long id);
    List<PmsBrand> selectByExample(PmsBrandExample example);
    // ...
}

// 新
public interface PmsBrandMapper extends BaseMapper<PmsBrand> {
    int insert(PmsBrand row);
    int deleteByPrimaryKey(Long id);
    int updateByPrimaryKeySelective(PmsBrand row);
    // BaseMapper 自动提供: selectById, selectList, selectPage, delete, update 等
}
```

### Service 查询模式

```java
// 旧: Example + Criteria
UmsBrandExample example = new UmsBrandExample();
example.createCriteria().andNameLike("%" + keyword + "%").andShowStatusEqualTo(1);
List<UmsBrand> list = mapper.selectByExample(example);

// 新: LambdaQueryWrapper
List<UmsBrand> list = mapper.selectList(
    Wrappers.lambdaQuery(UmsBrand.class)
        .like(UmsBrand::getName, keyword)
        .eq(UmsBrand::getShowStatus, 1));
```

### 分页查询

```java
// 旧: PageHelper
PageHelper.startPage(pageNum, pageSize);
List<UmsBrand> list = mapper.selectByExample(example);

// 新: MyBatis Plus Page
Page<UmsBrand> page = new Page<>(pageNum, pageSize);
List<UmsBrand> list = mapper.selectPage(page, wrapper).getRecords();
```

### 批量更新

```java
// 旧: updateByExampleSelective
UmsBrand record = new UmsBrand();
record.setShowStatus(1);
UmsBrandExample example = new UmsBrandExample();
example.createCriteria().andIdIn(ids);
mapper.updateByExampleSelective(record, example);

// 新: LambdaUpdateWrapper
mapper.update(
    Wrappers.lambdaUpdate(UmsBrand.class)
        .set(UmsBrand::getShowStatus, 1)
        .in(UmsBrand::getId, ids));
```

---

## 三、依赖变更

### 删除
- `org.mybatis.spring.boot:mybatis-spring-boot-starter:3.0.4`
- `org.mybatis:mybatis:3.5.19`
- `org.mybatis.generator:mybatis-generator-core:1.4.2`
- `com.github.pagehelper:pagehelper-spring-boot-starter:2.1.1`
- `com.github.pagehelper:pagehelper:6.1.1`

### 新增
- `com.baomidou:mybatis-plus-spring-boot3-starter:3.5.14`

---

## 四、编译验证

```bash
mvn clean compile -DskipTests  # BUILD SUCCESS
mvn clean package -DskipTests -Ddocker.skip=true  # BUILD SUCCESS
```

---

## 五、注意事项

1. **死代码文件**: Cms/Sms/Oss/Alipay 相关 ServiceImpl 已被存根化（空壳），Phase 2 将正式删除
2. **mall-demo / mall-search**: 已从 Maven modules 移除，Phase 2 将清理目录
3. **XML Mapper 文件**: 暂时保留，因为 Mapper 接口还声明了旧方法（如 `deleteByPrimaryKey`）
4. **分页插件**: MyBatis Plus 自动配置分页插件，无需手动注册 `PaginationInnerInterceptor`
5. **CommonPage.restPage(List)**: 保留兼容方法，但推荐使用 `restPage(IPage)` 获取正确的分页信息
