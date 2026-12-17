# 这是AI查询用户订单的子图
from AIAssistant.State.State import QueryOrderState
from AIAssistant.Config.Config import get_model
from AIAssistant.Schemas.OrderSchmas import OrderListResult, OrderDetail, OrderItemDetail
from langgraph.graph import StateGraph
from langgraph.constants import START, END
from langchain_core.messages import HumanMessage, AIMessage
import requests,json
# 1. 这里不再是 tool，只是普通的查数据函数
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
            return result_data.model_dump_json()
        elif resp.status_code == 401:
            return "鉴权失败：登录已过期，请重新登录。"
        else:
            return "系统繁忙，订单查询失败。"
    except Exception as e:
        return f"网络异常，查询失败：{str(e)}"
# 2. 节点函数直接执行请求和生成回复
def query_order_state(state: QueryOrderState):
    token = state.get("user_token")
    # 直接手动去拿数据，不指望大模型调工具了
    order_json_str = fetch_orders_from_java(token)
    # 解析结构化数据存起来
    order_data = None
    #判断返回的数据中,是否以{开头,是否包含order字段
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

        2. 在最后加一句"以上就是您的订单详情"
        """

    ai_msg = model.invoke(prompt)

    return {"messages": [ai_msg], "order_data": order_data}


# 构建图
builder = StateGraph(QueryOrderState)
builder.add_node("order", query_order_state)
builder.add_edge(START, "order")
builder.add_edge("order", END)

orderGraph = builder.compile()