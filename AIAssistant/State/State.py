#这个文件存储的是父图的state和三个子图的state

from langgraph.graph import MessagesState
from AIAssistant.Schemas.OrderSchmas import OrderListResult
from typing import  Optional
from typing import Literal
#定义父图的state
class MainState(MessagesState):
    user_token:str#存储用户的jwt令牌
    intent:Literal["chat", "order","product","delete"]#存储用户的意向
#定义闲聊子图的state
class ChatState(MessagesState):
    pass
#定义查询订单的子图state
class QueryOrderState(MessagesState):
    user_token: str  # 存储用户的jwt令牌
    order_data:Optional[OrderListResult] #存储订单的信息,是一个自定义的OrderListResult类
#定义删除订单的子图state
class DeleteOrderState(MessagesState):
    user_token: str  # 存储用户的jwt令牌
    order_id:str#存储订单id
    isDelete: bool#用户是否删除订单
#定义查询商品信息的子图state
class ProductQueryState(MessagesState):
    user_token: str  # 存储用户的jwt令牌
    retrieved_docs: list#从Rag知识库中查出来的商品信息