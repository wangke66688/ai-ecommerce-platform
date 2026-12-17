#这个python文件作用是生成商品的知识库,方便用户询问商品信息
import os
from dotenv import load_dotenv
#从.env文件中获取配置信息
load_dotenv(override=True)
from pymilvus import MilvusClient
from langchain_community.embeddings import ZhipuAIEmbeddings
from langchain_community.document_loaders import TextLoader
from langchain_text_splitters import RecursiveCharacterTextSplitter
from langchain.chat_models import init_chat_model
from langchain_core.messages import HumanMessage
#初始化向量模型
embeddings = ZhipuAIEmbeddings(
    model="embedding-3",
    api_key=os.environ.get("ZHIPUAI_API_KEY"),
    dimensions=1024, #指定维度为1024
    metric_type="COSINE",#使用余弦来衡量两个向量的相似度
)
#创建Milvus客户端
client=MilvusClient("http://localhost:19530")
#创建数据库
if "Rag_Shopping" not in client.list_databases():
    client.create_database(db_name="Rag_Shopping")
#切换到该数据库下
client.use_database(db_name="Rag_Shopping")
#在该数据库下创建collection(类似于MySql中的表)
client.create_collection(
    collection_name="Rag_Shopping",
    dimension=1024,#指定维度为1024
    metric_type="COSINE",#使用余弦来衡量两个向量的相似度
    id_type="string",#指定id为string类型
    max_length=100#主键长度最大不超过100字符
)
#使用文件加载器将文件加载到内存的Document列表中
loader=TextLoader("/Users/wangke/PycharmProjects/PythonProject/AIAssistant/商品知识库.txt", encoding="utf-8")
loadResult=loader.load()
#使用切分器将加载后的文件切分成一段一段
text_splitter=RecursiveCharacterTextSplitter(
    chunk_size=150,#每段的大小
    chunk_overlap=20,#相邻两段之间重叠的字符数
    separators=[
        "\n\n",          # 1. 最高优先级：按段落切（比如“第一章”和“第二章”之间）
        "\n",            # 2. 次优先级：按换行切（比如“1.1 上下班时间”和“1.2 迟到与旷工”之间）
        "。",            # 3. 第三优先级：按中文句号切（保证一句话的完整）
        "；",            # 4. 第四优先级：按分号切（比如列出了一堆物品，或者几个条件）
        "，",            # 5. 第五优先级：按逗号切（实在太长，只能按短句切）
        " ",             # 6. 第六优先级：按空格切
        ""               # 7. 最后底线：按单字硬切（兜底）
    ]
)
#将文件加载并切分
chunks=text_splitter.split_documents(loadResult)
texts=[chunk.page_content for chunk in chunks]
#切分完成之后使用向量模型将切分好的文本数据进行向量化
vectors=embeddings.embed_documents(texts)
#构建能存入Milvus的数据格式
data=[
    {
        "id": str(i),#主键id
        "vector":vectors[i],#向量数据
        "text":texts[i],#向量对应的文本数据
        "source":"/Users/wangke/PycharmProjects/PythonProject/AIAssistant/商品知识库.txt"
    }for i in range(len(vectors))
]
#将数据存入Milvus
client.upsert(
    collection_name="Rag_Shopping",
    data=data
)
client.flush(collection_name="Rag_Shopping")

