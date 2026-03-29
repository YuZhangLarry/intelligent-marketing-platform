# RBAC数据库脚本说明

## 文件列表

### 1. rbac_schema.sql
- **位置**: `D:\毕业设计\sql\rbac_schema.sql`
- **类型**: 原始基础版本
- **特点**: 包含基本的5张RBAC表结构和初始数据

### 2. rbac_basic_schema.sql
- **位置**: `D:\毕业设计\sql\rbac_basic_schema.sql`
- **类型**: 精简版
- **特点**: 包含核心的5张RBAC表结构和完整的初始数据，适合基本使用

### 3. rbac_complete_schema.sql
- **位置**: `D:\毕业设计\sql\rbac_complete_schema.sql`
- **类型**: 增强版
- **特点**: 包含完整的RBAC及相关扩展表结构，包含：
  - 8张核心表（增加了部门、岗位、菜单表）
  - 2个视图（用户权限汇总、角色权限树）
  - 1个存储过程（批量分配权限）
  - 1个触发器（更新登录信息）
  - 完整的索引优化

## 使用建议

### 开发环境
推荐使用 `rbac_complete_schema.sql`，它提供了最完整的功能和扩展性。

### 生产环境
根据实际需求选择：
- 如果只需要基本的RBAC功能：使用 `rbac_basic_schema.sql`
- 如果需要完整的组织架构管理：使用 `rbac_complete_schema.sql`

### 测试环境
可以使用任一版本，建议使用 `rbac_basic_schema.sql` 进行基本功能测试。

## 默认账号

所有版本都包含相同的默认测试账号：

### 管理员账号
- **用户名**: admin
- **密码**: admin123
- **角色**: ROLE_ADMIN（超级管理员）
- **权限**: 所有权限

### 测试账号
- **用户名**: test
- **密码**: 123456
- **角色**: ROLE_USER（普通用户）
- **权限**: 基础权限

## 密码加密说明

密码使用BCrypt算法加密：
- admin123 加密后: `$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH`
- 123456 加密后: `$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36WQoeG6Lruj3vjPGga31lW`

## 表结构说明

### 核心表（所有版本都包含）
1. **user** - 用户表
2. **role** - 角色表
3. **permission** - 权限表
4. **user_role** - 用户角色关联表
5. **role_permission** - 角色权限关联表

### 扩展表（仅增强版包含）
6. **department** - 部门表
7. **position** - 岗位表
8. **menu** - 菜单表

## SQL执行命令

```bash
# 执行基础版本
mysql -u root -p < D:\毕业设计\sql\rbac_basic_schema.sql

# 执行增强版本
mysql -u root -p < D:\毕业设计\sql\rbac_complete_schema.sql
```

## 注意事项

1. 执行SQL前请确保MySQL数据库已启动
2. 建议在执行前备份现有数据
3. 生产环境使用时请修改默认密码
4. 根据实际需要调整表结构和初始数据
5. 增强版包含复杂的数据库对象（视图、存储过程、触发器），请确保MySQL版本支持

## 版本兼容性

- MySQL 5.7+ 支持所有版本
- MySQL 8.0+ 推荐使用增强版
- 建议使用 utf8mb4 字符集