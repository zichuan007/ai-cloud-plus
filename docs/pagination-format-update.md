# 分页接口格式更新说明

## 背景

前端期望的分页接口返回格式为：

```json
{
  "data": [],
  "total": 0,
  "size": 10,
  "current": 1,
  "pages": 1
}
```

而之前的后端实现使用了 `records` 字段，不符合前端期望。

## 解决方案

### 1. 创建 FrontendPageResult 类

新增 `FrontendPageResult<T>` 类，使用 `data` 字段名代替 `records`。

### 2. 实现自动转换机制

- 通过 `@FrontendPageCompatible` 注解标记需要前端兼容格式的接口
- `PageResponseHandler` 自动拦截并转换响应格式

### 3. 更新控制器

所有分页接口使用注解方式启用前端兼容格式。

## 使用方法

### 控制器层

```java
@FrontendPageCompatible  // 启用前端兼容分页格式
@GetMapping("/page")
public Result getPageData(...) {
    // 返回标准 PageResult，由框架自动转换
    return Result.success(pageResult);
}
```

### 效果

- 未使用注解的接口：返回标准格式（records 字段）
- 使用注解的接口：返回前端兼容格式（data 字段）

## 注意事项

1. 所有需要前端兼容格式的分页接口都需要添加 `@FrontendPageCompatible` 注解
2. 响应处理器会自动处理格式转换
3. 保证向后兼容性，未标注的接口不受影响
