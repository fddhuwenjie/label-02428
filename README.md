# 智能数据生成器

一个用于连接 MySQL 数据库并为指定表生成测试数据的全栈应用。

## How to Run

```bash
# 1. 克隆项目
git clone <repository-url>
cd smart-data-generator

# 2. 启动所有服务
docker-compose up --build -d

# 3. 访问应用
# 管理后台: http://localhost:8081
# 后端 API: http://localhost:8080
```

## Services

| 服务 | 端口 | 说明 |
|------|------|------|
| frontend-admin | 8081 | Vue 3 管理后台 |
| backend | 8080 | Spring Boot API 服务 |
| mysql | 3306 | MySQL 数据库 |

## 测试账号

| 用户名 | 密码 | 角色 |
|--------|------|------|
| admin | admin123 | 管理员 |

## 题目内容

**项目名：** 智能数据生成器

**项目内容：** 用户可以连接到不同的数据库（MySQL数据库），选择数据库的表，给表生成指定数量的记录。

**技术栈：**
- 数据库：MySQL
- 后端：Spring Boot + MyBatis-Plus
- 前端：Vue 3 + Element Plus

## 功能特性

1. **数据库连接管理**
   - 添加/编辑/删除数据库连接
   - 测试连接有效性
   - 支持多个数据库连接

2. **表结构浏览**
   - 查看数据库中的所有表
   - 查看表的字段结构
   - 显示字段类型、是否可空、默认值等信息

3. **智能数据生成**
   - 根据字段类型自动生成合适的测试数据
   - 支持自定义生成数量
   - 支持批量生成

4. **数据生成规则**
   - VARCHAR/CHAR: 随机字符串
   - INT/BIGINT: 随机数字
   - DATETIME/TIMESTAMP: 随机日期时间
   - DECIMAL/DOUBLE: 随机小数
   - TEXT: 随机文本段落
   - ENUM: 从枚举值中随机选择

## 测试流程

1. 启动项目后访问 http://localhost:8081
2. 使用测试账号登录
3. 添加数据库连接（可使用项目自带的 MySQL）
   - 主机: mysql (Docker 内部) 或 localhost:3306 (外部访问)
   - 用户名: root
   - 密码: root123456
   - 数据库: test_db
4. 选择要生成数据的表
5. 设置生成数量并执行生成

## 项目结构

```
smart-data-generator/
├── backend/                 # Spring Boot 后端
│   ├── src/
│   ├── pom.xml
│   └── Dockerfile
├── frontend-admin/          # Vue 3 管理后台
│   ├── src/
│   ├── package.json
│   └── Dockerfile
├── docker-compose.yml
├── .gitignore
└── README.md
```
