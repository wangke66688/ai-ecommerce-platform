# 🛒 AI-Ecommerce-Platform（全栈智能电商平台）

> 基于 **Spring Boot 3 + LangGraph + FastAPI + Vue3/uni-app** 的全栈智能电商系统。  
> 传统电商交易底座 + 多智能体 AI 智能客服，实现从“人找信息”到“自然语言交互”的智能化升级。

## 📖 项目简介

本项目采用 **Java + Python 混合微服务架构**：

- **Java 后端**：负责高并发交易链路（商品、购物车、订单、优惠券秒杀、用户鉴权等），基于 Spring Boot 3、MyBatis-Plus、MySQL、Redis、RocketMQ。
- **Python AI 服务**：负责多智能体编排与 RAG 检索，基于 FastAPI、LangGraph、LangChain、Milvus、PostgreSQL。
- **前端**：基于 uni-app + Vue3 构建移动端商城页面，并集成 AI 智能客服聊天界面。

## ✨ 核心功能

### 🤖 AI 智能客服（AIAssistant）

- **多智能体路由**：父 Graph 负责意图识别，分发至闲聊、查订单、商品导购、删除订单四个子 Graph。
- **长期记忆**：使用 PostgreSQL 作为 LangGraph Checkpointer，结合 `thread_id` 实现多轮会话隔离与记忆持久化。
- **RAG 商品导购**：将商品知识库切分、向量化存入 Milvus，基于语义相似度检索实现智能推荐。
- **Human-in-the-loop 安全审批**：删除订单等高风险操作通过 `interrupt()` 挂起图状态，前端弹窗二次确认后再恢复执行。
- **确定性兜底**：针对大模型不调用工具的问题，采用“代码强推业务请求 + 模型总结”的方案，保障核心业务 100% 稳定。

### ⚡ 高并发交易底座（backend-java）

- **秒杀防超卖**：Redis + Lua 脚本原子完成库存扣减与“一人一单”校验。
- **异步削峰**：RocketMQ 异步下单，数据库落库使用乐观锁兜底。
- **缓存高可用**：旁路缓存、ZSet 滚动分页、缓存穿透/雪崩防护。
- **无状态鉴权**：Redis 存储 Token，双拦截器 + ThreadLocal 实现用户上下文隔离。

### 📱 前端商城（frontend-vue）

- 首页轮播、分类、搜索、商品滚动分页
- 商品详情、规格选择、购物车、确认订单、订单列表
- 优惠券抢购与我的优惠券
- 智能客服聊天页面，支持订单卡片渲染与人工确认弹窗

## 🛠️ 技术栈

| 模块 | 技术 |
| :--- | :--- |
| AI 服务 | Python、FastAPI、LangChain、LangGraph、Milvus、PostgreSQL |
| Java 后端 | Spring Boot 3、MyBatis-Plus、MySQL、Redis、RocketMQ、Redisson |
| 前端 | uni-app、Vue 3、Vite |
| 基础设施 | Docker、Docker Compose（Milvus / RocketMQ / PostgreSQL） |

## 📂 项目结构

```text
ai-ecommerce-platform/
├── AIAssistant/          # Python AI 智能客服服务
│   ├── Config/           # 模型与向量模型配置
│   ├── FastAPI/          # API 接口
│   ├── Graphs/           # LangGraph 主图与子图
│   ├── Rag/              # 商品知识库构建
│   ├── Schemas/          # Pydantic 结构化输出
│   └── State/            # 图状态定义
├── backend-java/         # Java 高并发电商后端
│   ├── dianshang-main/   # 核心业务模块
│   └── aliyun-oss-*/     # OSS 自动配置模块
├── frontend-vue/         # uni-app + Vue3 前端商城
└── README.md
```

## 🚀 快速启动

### 1. 基础设施（Docker）

```bash
# Milvus
cd milvus-docker && docker compose up -d

# RocketMQ
docker run -d --name rmqnamesrv --network rocketmq -p 9876:9876 apache/rocketmq:5.3.2 sh mqnamesrv
docker run -d --name rmqbroker --network rocketmq -p 10909:10909 -p 10911:10911 -p 10912:10912 -e "NAMESRV_ADDR=rmqnamesrv:9876" apache/rocketmq:5.3.2 sh mqbroker -n rmqnamesrv:9876

# PostgreSQL
docker start my-postgres
```

### 2. 启动 Java 后端

确保 `application.yaml` 中的环境变量已配置，然后：

```bash
cd backend-java
mvn clean install
cd dianshang-main
mvn spring-boot:run
```

### 3. 启动 Python AI 服务

```bash
cd AIAssistant
# 配置 .env：DEEPSEEK_API_KEY、ZHIPUAI_API_KEY 等
python Rag/Rag.py          # 首次运行，构建商品向量知识库
uvicorn FastAPI.API:app --host 0.0.0.0 --port 8000 --reload
```

### 4. 启动前端

```bash
cd frontend-vue
npm install
npm run dev:h5
```

## 🔐 环境变量说明

| 变量 | 说明 |
| :--- | :--- |
| `MYSQL_HOST` / `MYSQL_USER` / `MYSQL_PASSWORD` | MySQL 连接配置 |
| `REDIS_HOST` / `REDIS_PORT` | Redis 连接配置 |
| `OSS_ENDPOINT` / `OSS_BUCKET` / `OSS_REGION` | 阿里云 OSS 配置 |
| `ROCKETMQ_NAMESERVER` | RocketMQ NameServer 地址 |
| `DEEPSEEK_API_KEY` | DeepSeek 大模型 API Key |
| `ZHIPUAI_API_KEY` | 智谱 Embedding API Key |

> ⚠️ 仓库中不包含任何真实密钥，本地运行请通过 `.env` 或环境变量注入。

## 📌 说明

- `backend-java/aliyun-oss-spring-boot-starter` 为本地自定义 starter，首次构建需先执行父工程 `mvn install`。
- 该项目用于学习与作品展示，生产部署请进一步加固鉴权、限流、监控与密钥管理。

---

**作者**：王科  
**GitHub**：https://github.com/wangke66688
