import os
import requests
import base64
import urllib.parse
import pandas as pd

# 配置参数
SOURCE_URL_PREFIX = "https://cdn.example.com/files/"  # 源地址前缀
PREVIEW_URL_PREFIX = "http://view.example.com/resView?url="  # 预览地址前缀
TICKET_API_URL = "http://avt.example.com/api/ticket/generate"  # 票生成接口

def get_ticket_id():
    """调用票生成接口，获取票ID"""
    try:
        response = requests.get(TICKET_API_URL)
        response.raise_for_status()
        return response.text.strip()
    except Exception as e:
        print(f"获取票ID失败: {e}")
        return None

def process_url(source_url, ticket_id):
    """处理单个URL，生成预览地址"""
    # 移除源地址前缀
    if source_url.startswith(SOURCE_URL_PREFIX):
        path = source_url[len(SOURCE_URL_PREFIX):]
    else:
        path = source_url
    
    # 组装中间结果
    intermediate = f"{path}#tt={ticket_id}"
    print(f"中间结果: {intermediate}")
    
    # Base64编码
    base64_encoded = base64.b64encode(intermediate.encode('utf-8')).decode('utf-8')
    print(f"Base64编码结果: {base64_encoded}")
    
    # URL编码
    url_encoded = urllib.parse.quote(base64_encoded)
    print(f"URL编码结果: {url_encoded}")
    
    # 组装最终预览地址
    preview_url = f"{PREVIEW_URL_PREFIX}{url_encoded}"
    
    return preview_url

def main():
    """调试主函数"""
    # 读取输入文件
    input_file = "data.xlsx"
    if not os.path.exists(input_file):
        print(f"输入文件 {input_file} 不存在，请确保文件在项目目录中")
        return
    
    try:
        # 读取Excel文件
        df = pd.read_excel(input_file, sheet_name="Sheet1", engine="openpyxl")
        
        # 检查是否存在"源地址"列
        if "源地址" not in df.columns:
            print("Excel文件中不存在'源地址'列，请检查文件格式")
            return
        
        # 获取第一条源地址
        if len(df) == 0:
            print("Excel文件中没有数据")
            return
        
        first_source_url = df["源地址"].iloc[0]
        if pd.isna(first_source_url):
            print("第一条数据为空")
            return
        
        print(f"第一条源地址: {first_source_url}")
        
        # 获取票ID
        ticket_id = get_ticket_id()
        if not ticket_id:
            print("无法获取票ID，程序退出")
            return
        
        print(f"获取到的票ID: {ticket_id}")
        
        # 处理URL
        preview_url = process_url(str(first_source_url), ticket_id)
        
        # 输出结果
        print("\n最终处理结果:")
        print(f"源地址: {first_source_url}")
        print(f"预览地址: {preview_url}")
        
    except Exception as e:
        print(f"处理过程中发生错误: {e}")

if __name__ == "__main__":
    main()
