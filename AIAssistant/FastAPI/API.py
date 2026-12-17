from fastapi import FastAPI
from pydantic import BaseModel
from langchain_core.messages import HumanMessage
from AIAssistant.Graphs.MainGraph import mainGraph
from fastapi.middleware.cors import CORSMiddleware
from langgraph.types import Command  #导入 Command 用于恢复中断
import uvicorn

app = FastAPI()

# 允许跨域请求
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)


class ChatRequest(BaseModel):
    user_id: str
    token: str
    message: str


# ⭐ 新增：用于恢复中断的请求体
class ResumeRequest(BaseModel):
    user_id: str
    decision: str  # "yes" 或 "no"


# ==========================================
# 1. 普通聊天与触发中断的接口
# ==========================================
@app.post("/api/chat")
async def chat(request: ChatRequest):
    try:
        config = {"configurable": {"thread_id": request.user_id}}

        result = mainGraph.invoke(
            {
                "messages": [HumanMessage(content=request.message)],
                "user_token": request.token
            },
            config=config
        )

        # ⭐ 核心修改：检查图是否被 interrupt 挂起了！
        if "__interrupt__" in result:
            interrupt_data = result["__interrupt__"][0].value
            return {
                "code": 200,
                "type": "interrupt",  # 告诉前端这是个特殊信号
                "interrupt_data": interrupt_data,
                "reply": "请确认您的操作。"
            }

        # 如果没有中断，正常返回
        response_text = result["messages"][-1].content
        order_data = result.get("order_data")
        retrieved_docs = result.get("retrieved_docs", [])

        return {
            "code": 200,
            "type": "normal",
            "reply": response_text,
            "order_data": order_data.model_dump() if order_data else None,
            "retrieved_docs": retrieved_docs
        }
    except Exception as e:
        import traceback
        traceback.print_exc()
        return {"code": 500, "msg": f"AI 服务异常: {str(e)}"}


# ==========================================
# 2. 恢复图运行的接口（前端弹窗点击后调用）
# ==========================================
@app.post("/api/resume")
async def resume_chat(request: ResumeRequest):
    try:
        config = {"configurable": {"thread_id": request.user_id}}

        # ⭐ 核心：使用 Command(resume=...) 唤醒之前被挂起的图
        result = mainGraph.invoke(
            Command(resume=request.decision),
            config=config
        )

        # 恢复执行后，可能还会再次中断（比如图里有多处 interrupt），所以再判断一次
        if "__interrupt__" in result:
            interrupt_data = result["__interrupt__"][0].value
            return {
                "code": 200,
                "type": "interrupt",
                "interrupt_data": interrupt_data,
                "reply": "请确认您的操作。"
            }

        response_text = result["messages"][-1].content
        return {
            "code": 200,
            "type": "normal",
            "reply": response_text,
            "order_data": None,  # 删除操作通常不需要返回订单卡片
            "retrieved_docs": []
        }
    except Exception as e:
        import traceback
        traceback.print_exc()
        return {"code": 500, "msg": f"恢复执行异常: {str(e)}"}


if __name__ == "__main__":
    uvicorn.run(app, host="0.0.0.0", port=8000)