#父Graph,主要做意图识别,同时连接每个子Graph

from AIAssistant.Config.Config import get_model
from AIAssistant.State.State import MainState
from typing import Literal
from langgraph.graph import StateGraph
from langgraph.constants import START,END
from .OrderGraph import orderGraph
from .ChatGraph import chatGraph
from .ProductGraph import productGraph
from .DeleteGraph import deleteGraph
from langgraph.checkpoint.memory import InMemorySaver
#先获取模型
model=get_model()
#创建一个做用户意图识别的节点
def route(state:MainState):
    #将用户输入的问题传递给大模型做意图识别
    response=model.invoke(
        f"你是一名用户意图识别的高手,可以通过用户的问题识别出用户的意图"
        f"识别出来的用户意图只能有一下四种,第一种为chat,代表用户只是想闲聊,识别出来后只返回chat单词"
        f"第二种为order,代表用户想查询订单信息,识别出来后,只返回order单词"
        f"第三种为product,代表用户想了解商品信息,识别出来后,只返回product单词"
        f"第四种为delete,代表用户想删除订单,识别出来后,只返回delete单词"
        f"用户的问题是{state["messages"][-1].content}"
    )
    intent_str = response.content.strip().lower()
    print(f"================ 意图识别结果: {intent_str} ================")
    return {"intent": intent_str}

#创建一个条件边,根据意图分配对应的子图
def condition(state:MainState)->Literal["chat","order","product","delete"]:
    #从state中获取用户的意向返回
    return state["intent"]
#创建Edge并构建Graph
builder=StateGraph(MainState)
#添加路由节点
builder.add_node("route",route)
#将子图作为节点传入构建Edge
builder.add_node("chat", chatGraph)
builder.add_node("order",orderGraph)
builder.add_node("product",productGraph)
builder.add_node("delete",deleteGraph)
#构建边
builder.add_edge(START,"route")
#添加条件边
builder.add_conditional_edges("route",condition)
#将所有子图连接到END
builder.add_edge("chat",END)
builder.add_edge("order",END)
builder.add_edge("product",END)
builder.add_edge("delete",END)
#给父图加上短期记忆
mainGraph=builder.compile(checkpointer=InMemorySaver())




