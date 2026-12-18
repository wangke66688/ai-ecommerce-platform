#这个python文件作用是生成商品的知识库,方便用户询问商品信息
#使用向量检索和BM25混合检索的方式搜索商品数据
import os
from dotenv import load_dotenv
#从.env文件中获取配置信息
load_dotenv(override=True)
from langchain_community.embeddings import ZhipuAIEmbeddings
from langchain_community.document_loaders import TextLoader
from langchain_text_splitters import RecursiveCharacterTextSplitter
from pymilvus import MilvusClient, DataType, Function, FunctionType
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
if "Rag_Shopping1" not in client.list_databases():
    client.create_database(db_name="Rag_Shopping1")
#切换到该数据库下
client.use_database(db_name="Rag_Shopping1")
#创建一个schema用于操作collections表的字段,供BM25使用
schema = client.create_schema(auto_id=False, enable_dynamic_field=True)
#给collections表添加主键
schema.add_field(
    field_name="id",
    datatype=DataType.VARCHAR,
    is_primary=True,
    max_length=100
)
#给collections表添加text字段,并开启enable_analyzer,让BM25自动根据text生成稀疏向量
schema.add_field(
    field_name="text",
    datatype=DataType.VARCHAR,
    max_length=2000,
    enable_analyzer=True# BM25 分词必须
)
#给collections表添加vector字段,指定维度为1024维,用于存储向量模型根据text生成的稠密向量
schema.add_field(
    field_name="vector",
    datatype=DataType.FLOAT_VECTOR,
    dim=1024
)
#给collections表添加sparse字段,用于存储Bm25根据text生成的稀疏向量
schema.add_field(
    field_name="sparse",
    datatype=DataType.SPARSE_FLOAT_VECTOR
)
#给collections表添加source字段,标注Rag知识库中的数据来源于哪个文件
schema.add_field(
    field_name="source",
    datatype=DataType.VARCHAR,
    max_length=500
)
#给text字段绑定Function,让BM25自动根据text生成的稀疏向量存入sparse字段
schema.add_function(Function(
    name="bm25",
    input_field_names=["text"],
    output_field_names=["sparse"],
    function_type=FunctionType.BM25
))
#为了防止查询RAG知识库时进行全表查询,给两个检索方式分别建索引
index_params = client.prepare_index_params()
index_params.add_index(
    field_name="vector",
    index_type="AUTOINDEX",
    metric_type="COSINE"
)
index_params.add_index(
    field_name="sparse",
    index_type="SPARSE_INVERTED_INDEX",
    metric_type="BM25",
    params={"inverted_index_algo": "DAAT_MAXSCORE", "bm25_k1": 1.2, "bm25_b": 0.75}
)
#在该数据库下创建collection(类似于MySql中的表)
client.create_collection(
    collection_name="Rag_Shopping1",
    schema=schema,
    index_params=index_params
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
    collection_name="Rag_Shopping1",
    data=data
)
client.flush(collection_name="Rag_Shopping1")

