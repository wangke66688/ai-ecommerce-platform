#这个Graph的作用是,当用户提出需要删除订单时,先调用工具函数将用户的所有订单查询出来,询问用户要删除哪个订单号的订单
#询问删除哪个订单后,并不会立即调用删除订单的工具函数,而是人工介入,将该Graph挂起,前端会弹出一个界面,询问用户是否删除该订单
#用户点击确定后,agent才调用删除订单的工具函数
from langgraph.prebuilt import ToolRuntime
import json
import re
from AIAssistant.Config.Config import get_model
from AIAssistant.Schemas.OrderSchmas import OrderListResult, OrderDetail, OrderItemDetail
from langchain.tools import tool
from AIAssistant.State.State import DeleteOrderState
from langgraph.graph import StateGraph
from langgraph.constants import START, END
from langchain_core.messages import HumanMessage, AIMessage
from langgraph.types import interrupt
from langchain.agents import create_agent
from typing import Literal
import requests
#先定义查询用户订单的工具函数
#这里不再是工具tool，只是普通的查数据函数,防止AI不调用我们的工具函数,我们手动调用
def fetch_orders_from_java(token: str) -> str:
    if not token:
        return "系统提示：您还未登录，请先登录后查询订单。"
    try:
        resp = requests.get(
            "http://localhost:8080/ai/order/selectOrder",
            headers={"token": token},
            timeout=5
        )
        if resp.status_code == 200:
            data_list = resp.json().get("data")
            if not data_list:
                return "您当前没有任何订单记录。"
            #将后端返回的订单数据取出来,使用列表封装
            orders = []
            for order in data_list:
                items = []
                for item in order.get('items', []):
                    items.append(OrderItemDetail(
                        productName=item.get('productName', '未知商品'),
                        specName=item.get('specName', '默认规格'),
                        quantity=item.get('quantity', 1)
                    ))
                orders.append(OrderDetail(
                    orderId=str(order.get('orderId')),
                    totalAmount=float(order.get('totalAmount', 0)),
                    createTime=str(order.get('createTime')),
                    items=items
                ))
            result_data = OrderListResult(orders=orders)
            return result_data.model_dump_json()#将查询返回的数据转为json字符串返回
        elif resp.status_code == 401:
            return "鉴权失败：登录已过期，请重新登录。"
        else:
            return "系统繁忙，订单查询失败。"
    except Exception as e:
        return f"网络异常，查询失败：{str(e)}"
#定义根据订单号删除订单的工具函数
@tool
def delete_order_by_id(runtime:ToolRuntime,order_id:str,token:str)-> str:
    """
    这是根据订单id删除订单的工具函数,当用户要删除指定订单id对应的订单时,调用该工具函数传入订单id和用户的token删除订单
    订单id和用户token是必须传递的
    :param
    runtime: 运行时上下文
    order_id:根据用户要删除的订单id传入
    token:调用该工具函数要传入的token
    :return: 删除订单是否成功
    """
    #判断是否有token
    if not token:
        return "系统提示：您还未登录，请先登录后删除订单。"
    #在删除订单前,进行人工介入,前端会弹出弹窗询问用户是否删除,用户点击确定后,才执行下面的删除函数
    decision = interrupt({
        "action": "confirm_delete",
        "order_id": order_id,
        "tip": f"您确定要删除订单 {order_id} 吗？"
    })
    if decision == "yes":
        try:
            #向后端发送删除订单的请求
            response = requests.delete(
            "http://localhost:8080/ai/order/deleteOrder",
            headers={"token": token},
            params={"orderId": order_id},
            timeout=5
            )
            if response.status_code == 200:
            # 直接返回成功的提示文本给模型
                return f"订单 {order_id} 删除成功！"
            elif response.status_code == 401:
                return "鉴权失败：登录已过期，请重新登录。"
            else:
                return "系统繁忙，订单删除失败。"
        except Exception as e:
            return f"网络异常，查询失败：{str(e)}"
    else:
        return "已取消删除操作。"
#创建agent,并绑定删除订单的工具
agent=create_agent(
    model=get_model(),
    tools=[delete_order_by_id]
)
#创建节点,这个节点的作用是调用函数,查询用户的订单数据,询问用户要删除哪个订单
def show_order_node(state:DeleteOrderState):
    token = state.get("user_token")
    # 直接手动调用函数去拿用户订单数据，不指望大模型调工具了
    order_json_str = fetch_orders_from_java(token)
    # 解析结构化数据存起来
    order_data = None
    # 判断返回的数据中,是否以{开头,是否包含order字段
    if order_json_str.startswith("{") and "orders" in order_json_str:
        try:
            order_data = OrderListResult(**json.loads(order_json_str))
        except Exception:
            pass
    # 3. 让大模型根据真实数据生成“人话”回复
    model = get_model()
    user_text = state["messages"][-1].content

    prompt = f"""
            你是智能电商客服。用户问：{user_text}
            这是系统为你查询到的真实数据：
            {order_json_str}

            请根据上述数据，用礼貌、自然的语言回复用户。
            【格式要求】：
            1. 请务必按照以下格式列出每个订单（不要用任何星号加粗，直接纯文本）：

            为您查到最近的订单如下：
            1. 订单号：[订单号]
            商品：[商品名称] (规格：[规格名称])，数量：[数量]
            金额：[金额]元
            时间：[下单时间]

            2. 订单号：...
            ...

            2. 在最后加一句"请问要删除哪个订单"
            """
    ai_msg = model.invoke(prompt)

    return {"messages": [ai_msg]}
#定义一个节点,当用户说具体要删除哪个订单时,让agent调用删除订单的工具函数
def delete_order_node(state:DeleteOrderState):
    token = state.get("user_token")
    if not token:
        return {"messages": [AIMessage(content="登录已过期，请重新登录。")]}
    user_text = state["messages"][-1].content
    #把token拼进Prompt里，明确要求大模型传给工具作为参数
    prompt = (
        f"用户的请求是：{user_text}\n"
        f"用户的身份凭证（token）是：{token}\n"
        f"请提取用户想删除的订单号，并调用 delete_order_by_id 工具，把订单号和 token 一起传给工具。"
    )
    #传递完整的 messages 列表
    response = agent.invoke({"messages": [HumanMessage(content=prompt)]})
    #提取最后一条消息返回
    return {"messages": [response["messages"][-1]]}
# 路由函数:首先根据用户的问题,判断是去展示订单列表，还是直接去删除订单
def route_decision(state: DeleteOrderState)->Literal["show_order_node", "delete_order_node"]:
    user_text = state["messages"][-1].content
    model = get_model()
    prompt = f"""
        你是一个智能电商客服助手的意图路由器。
        请根据用户的最新问题，判断用户要进行什么操作，你只能输出以下两个单词之一：
        show_order_node：用户想要查看订单列表，或者没有提供具体的订单号。
        delete_order_node：用户明确提供了想要删除的【订单号】。

        【注意】：
        如果用户只说了纯数字（例如"订单号2吧"、"就2"），说明用户在回答上一轮的问题，意图是删除。
        不要输出任何其他解释、标点或多余的话，只输出这两个单词之一。

        用户的问题是：{user_text}
        """
    response=model.invoke(
        prompt
    )
    return response.content
#构建builder
builder=StateGraph(DeleteOrderState)
#添加node
builder.add_node("show_order_node", show_order_node)
builder.add_node("delete_order_node", delete_order_node)
# 用条件边控制走向，取代原来的 add_edge
builder.add_conditional_edges(START, route_decision)
# 两个分支跑完都直接 END，等待用户下一轮输入
builder.add_edge("show_order_node", END)
builder.add_edge("delete_order_node", END)
#构建Graph
deleteGraph=builder.compile()