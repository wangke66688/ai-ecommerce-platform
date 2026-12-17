# 闲聊的Graph
from AIAssistant.State.State import ChatState
from AIAssistant.Config.Config import get_model
from langgraph.graph import StateGraph
from langgraph.constants import START,END
# 创建闲聊的节点
def chat_node(state: ChatState):
    #获取模型
    model=get_model()
    #将用户输入的问题传给AI
    response=model.invoke(f"你现在是一个智能的电商客服,以下是用户闲聊的问题,请你根据用户的提问作出回答,要求在两句话以内"
                 f"用户的问题是{state["messages"]}")
    return {"messages":[response]}
#创建Edge并构建Graph
builder = StateGraph(ChatState)
builder.add_node("chat", chat_node)
builder.add_edge(START, "chat")
builder.add_edge("chat", END)

chatGraph = builder.compile()
