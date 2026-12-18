#用户查询商品信息的Graph,将用户的问题向量化后,去Milvus中查找匹配的商品信息
from typing import cast

from langchain_core.tools import tool
from langgraph.prebuilt import ToolRuntime
from AIAssistant.Config.Config import get_emb_model,get_model
from pymilvus import MilvusClient
from AIAssistant.State.State import ProductQueryState
from langchain.agents import create_agent
from langchain_core.messages import HumanMessage,ToolMessage
from langgraph.graph import StateGraph
from langgraph.constants import START, END
from pymilvus import MilvusClient, AnnSearchRequest, RRFRanker
#创建一个工具函数,用于大模型去向量数据库中搜索匹配的商品数据
@tool
def search_products(runtime: ToolRuntime,product:str,limit:int=5) ->str:
    """
    这是一个工具函数,当用户想要了解某个商品的信息时,可以调用该工具函数,传入用户要查询的商品名
    :param
    runtime: 运行时上下文
    product:要查询的商品名
    limit:单次查询返回的相似商品信息
    :return:
    """
    #首先获取向量模型
    emb_model=get_emb_model()
    #使用向量模型对用户查询的商品进行向量化
    user_question=emb_model.embed_query(product)
    #创建Milvus客户端
    client = MilvusClient("http://localhost:19530")
    #切换到对应数据库下
    client.use_database(db_name="Rag_Shopping1")
    #创建稠密向量请求,也就是向量检索,传递的是向量数据
    dense_req = AnnSearchRequest(
        data=[user_question],
        anns_field="vector",
        param={"metric_type": "COSINE"},
        limit=limit * 2
    )
    #创建稀疏请求,也就是BM25,直接传递原始的数据
    sparse_req = AnnSearchRequest(
        data=[product],
        anns_field="sparse",
        param={"metric_type": "BM25"},
        limit=limit * 2
    )
    #混合检索+RRF融合
    search_result = client.hybrid_search(
        collection_name="Rag_Shopping1",
        reqs=[dense_req, sparse_req],
        ranker=RRFRanker(k=60),
        limit=limit,
        output_fields=["text"]
    )
    #因为从向量数据库查询出来的结果是一个字典,而ToolMessage的content字段只接收字符串
    #所以要将向量数据库查询出来的结果查询出来的结果转成一个字符串
    if not search_result or not search_result[0]:
        return "未找到相关的商品信息。"
    docs_text = ""
    #向量数据库查询出来的结果search_result是一个二维数组,所以search_result[0]才是查询出来的数据
    for hit in search_result[0]:
        #向量数据库中存放文本内容的键是entity,将每一个entity对应的text内容用换行符拼接成一个字符串
        docs_text += hit["entity"]["text"] + "\n\n"
    return docs_text
#获取大模型
model=get_model()
#创建agent
agent=create_agent(
    model=model,
    tools=[search_products]
)
#定义一个节点,将用户输入的问题传给大模型,让大模型分析用户要查的商品名
def get_product_data(state: ProductQueryState):
    #将用户问题传给大模型
    prompt=(f"你是一名商品查询助手,用于识别用户要查询的商品名,并调用相关的工具函数查询商品信息"
            f"例如:用户说想查询一下耳机的商品信息,你识别出关键字耳机,将关键字耳机作为参数传递给工具函数用来查询商品信息"
            f"用户的问题是{state['messages'][-1].content}")
    response=agent.invoke(
        {"messages": [HumanMessage(content=prompt)]}
    )
    #定义存储查询出来的商品数据的列表
    retrieved_docs = []
    #遍历response
    for msg in response["messages"]:
        #如果遍历出来的message是ToolMessage,并且这个ToolMessage的名字是查询商品数据的工具函数
        #那么该ToolMessage的content里面存的就是工具函数执行返回的商品数据
        if isinstance(msg,ToolMessage) and msg.name=="search_products":
            #将商品数据存放起来
            retrieved_docs.append(msg.content)
    return {"messages":[response["messages"][-1]],
            "retrieved_docs":retrieved_docs}
#创建Edge和Graph
builder=StateGraph(ProductQueryState)
#添加节点
builder.add_node("product",get_product_data)
#构建边
builder.add_edge(START,"product")
builder.add_edge("product",END)
#构建Graph
productGraph=builder.compile()
