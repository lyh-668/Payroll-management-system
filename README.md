# 工资管理系统（Vue3 + Spring Boot）

一个小体量、无数据库的工资管理系统。后端使用内存存储数据，重启后数据会重置。

## 技术栈

- 前端：Vue3 + Vite
- 后端：Spring Boot（Java 8 兼容）
- 数据存储：ConcurrentHashMap（内存）

## 功能

- 工资记录新增、编辑、删除、列表查询
- 按部门筛选
- 实发工资自动计算（基本工资 + 奖金 - 扣款）
- 汇总统计（员工数、总工资、平均工资）

## 启动方式

### 1. 启动后端

```bash
cd backend
mvn spring-boot:run
```

后端地址：`http://localhost:8080`

### 2. 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端地址：`http://localhost:5173`

## 接口说明

- `GET /api/salaries`：查询工资列表
- `GET /api/salaries?department=研发部`：按部门查询
- `POST /api/salaries`：新增工资记录
- `PUT /api/salaries/{id}`：更新工资记录
- `DELETE /api/salaries/{id}`：删除工资记录
- `GET /api/salaries/summary`：获取工资汇总
