# 分页实现最佳实践

## 概述

本项目采用直接的分页实现方案，基于 MyBatis Plus 的 IPage 并直接转换为 MultiResponse 以提供前端友好的数据格式。

## 核心组件

### 1. 直接使用 IPage 和 MultiResponse (推荐使用)

提供最简洁的分页操作方法，不使用任何中间工具类：

```java
// 在Controller中直接使用
@GetMapping("/page")
public MultiResponse<Dto> getPageData(@RequestParam(defaultValue = "1") Integer page,
                                      @RequestParam(defaultValue = "10") Integer size) {
    Page<Entity> pageObj = new Page<>(page, size);
    IPage<Entity> result = service.page(pageObj, wrapper);

    // 直接将IPage转换为DTO列表
    List<Dto> dtoList = result.getRecords().stream()
            .map(Dto::fromEntity)
            .collect(Collectors.toList());

    // 直接返回MultiResponse格式
    return MultiResponse.success(dtoList, result.getTotal(),
                               (int) result.getSize(), (int) result.getCurrent());
}
```

### 2. 前端兼容格式

返回标准的前端期望格式：

```json
{
  "code": 200,
  "message": "success",
  "data": [...],        // 数据列表
  "total": 100,         // 总记录数
  "size": 10,           // 每页大小
  "current": 1,         // 当前页码
  "pages": 10           // 总页数
}
```

## 使用方式

### 1. 简单分页查询（推荐）

```java
@RestController
@RequestMapping("/entities")
public class EntityController {

    @Autowired
    private EntityService entityService;

    @GetMapping("/page")
    public MultiResponse<Entity> getEntityPage(@RequestParam(defaultValue = "1") Integer page,
                                               @RequestParam(defaultValue = "10") Integer size) {
        Page<Entity> pageObj = new Page<>(page, size);
        IPage<Entity> result = entityService.page(pageObj, new QueryWrapper<>());

        return MultiResponse.success(result.getRecords(), result.getTotal(),
                                   (int) result.getSize(), (int) result.getCurrent());
    }
}
```

### 2. 复杂数据转换分页

当需要转换实体为DTO时：

```java
@GetMapping("/page")
public MultiResponse<Dto> getEntityPage(@RequestParam(defaultValue = "1") Integer page,
                                        @RequestParam(defaultValue = "10") Integer size) {
    Page<Entity> pageObj = new Page<>(page, size);
    IPage<Entity> result = entityService.page(pageObj, new QueryWrapper<>());

    // 转换为DTO
    List<Dto> dtoList = result.getRecords().stream()
        .map(Dto::fromEntity)
        .collect(Collectors.toList());

    // 直接返回MultiResponse，不使用任何中间工具类
    return MultiResponse.success(dtoList, result.getTotal(),
                               (int) result.getSize(), (int) result.getCurrent());
}
```

### 3. 不使用中间工具类的优势

直接使用 IPage 和 MultiResponse 有以下优势：

```java
@GetMapping("/page")
public MultiResponse<Entity> getEntityPage(@RequestParam(defaultValue = "1") Integer page,
                                           @RequestParam(defaultValue = "10") Integer size) {
    Page<Entity> pageObj = new Page<>(page, size);
    IPage<Entity> result = entityService.page(pageObj, new QueryWrapper<>());

    // 直接使用IPage的数据创建MultiResponse，避免额外的转换层
    return MultiResponse.success(result.getRecords(), result.getTotal(),
                               (int) result.getSize(), (int) result.getCurrent());
}
```

## 迁移指南

### 旧代码迁移

将原来的复杂转换方式：

```java
IPage<Entity> result = service.page(pageObj, wrapper);
PageResult<Entity> pageResult = PageUtils.convertToPageResult(result);
return Result.success(pageResult);
```

或者使用IPageUtil的方式：

```java
IPage<Entity> result = service.page(pageObj, wrapper);
return IPageUtil.toFrontendPageResult(result);
```

替换为直接方式（推荐）：

```java
IPage<Entity> result = service.page(pageObj, wrapper);

return MultiResponse.success(result.getRecords(), result.getTotal(),
                           (int) result.getSize(), (int) result.getCurrent());
```

## 注意事项

1. **废弃的工具类**：`IPageUtil` 和 `PageUtils` 已经被废弃，建议直接使用 IPage 和 MultiResponse
2. **简化架构**：新方案消除了中间转换层，使代码更加直观和易于理解
3. **性能优化**：减少了不必要的中间对象创建，提高性能
4. **一致性**：所有分页接口应遵循相同的模式，直接从 IPage 获取数据并创建 MultiResponse
5. **可维护性**：代码更简洁，更容易维护和调试
