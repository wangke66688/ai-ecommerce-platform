#这是agent获取订单数据后,定义结构化输出的文件
from pydantic import BaseModel, Field
from typing import List

class OrderItemDetail(BaseModel):
    productName: str = Field(description="商品名称")
    specName: str = Field(description="商品规格")
    quantity: int = Field(description="购买数量")

class OrderDetail(BaseModel):
    orderId: str = Field(description="订单号")
    totalAmount: float = Field(description="订单总金额")
    createTime: str = Field(description="下单时间")
    items: List[OrderItemDetail] = Field(description="购买的商品列表")

class OrderListResult(BaseModel):
    orders: List[OrderDetail] = Field(description="用户的订单列表")