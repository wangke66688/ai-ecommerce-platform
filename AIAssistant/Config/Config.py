#这个文件主要是用来提供创建模型的方法给每个Graph用
import os
from dotenv import load_dotenv
load_dotenv()
from langchain_community.embeddings import ZhipuAIEmbeddings
from langchain.chat_models import init_chat_model
def get_model():
    return init_chat_model(
        model="deepseek-chat",
        api_key=os.environ.get("DEEPSEEK_API_KEY"),
        base_url=os.environ.get("DEEPSEEK_BASE_URL")
    )
#初始化向量模型
def get_emb_model():
    return ZhipuAIEmbeddings(
        model="embedding-3",
        api_key=os.environ.get("ZHIPUAI_API_KEY"),
        dimensions=1024,  # 指定维度为1024
        metric_type="COSINE",  # 使用余弦来衡量两个向量的相似度
    )