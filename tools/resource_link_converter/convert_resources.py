import os
import requests
import base64
import urllib.parse
import pandas as pd
from datetime import datetime

# 配置参数
SOURCE_URL_PREFIX = "https://cdn.example.com/files/"  # 源地址前缀，需要根据实际情况修改
PREVIEW_URL_PREFIX = "http://view.example.com/resView?url="  # 预览地址前缀
TICKET_API_URL = "http://avt.example.com/api/ticket/generate"  # 票生成接口

# 获取当前日期，用于创建输出目录
today = datetime.now().strftime("%Y%m%d")
output_dir = f"{today}_out"

# 确保输出目录存在
if not os.path.exists(output_dir):
    os.makedirs(output_dir)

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
    
    # Base64编码
    base64_encoded = base64.b64encode(intermediate.encode('utf-8')).decode('utf-8')
    
    # URL编码
    url_encoded = urllib.parse.quote(base64_encoded)
    
    # 组装最终预览地址
    preview_url = f"{PREVIEW_URL_PREFIX}{url_encoded}"
    
    return preview_url

def main():
    """主函数"""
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
        
        # 获取票ID
        ticket_id = get_ticket_id()
        if not ticket_id:
            print("无法获取票ID，程序退出")
            return
        
        print(f"获取到的票ID: {ticket_id}")
        
        # 处理每个源地址
        results = []
        for source_url in df["源地址"]:
            if pd.notna(source_url):
                preview_url = process_url(str(source_url), ticket_id)
                results.append([source_url, preview_url])
            else:
                results.append(["", ""])
        
        # 创建输出DataFrame
        output_df = pd.DataFrame(results, columns=["源地址", "预览地址"])
        
        # 保存到输出文件
        output_file = os.path.join(output_dir, "处理结果.xlsx")
        output_df.to_excel(output_file, index=False)
        
        print(f"处理完成，结果已保存到: {output_file}")
        print(f"共处理 {len(results)} 个链接")
        
    except Exception as e:
        print(f"处理过程中发生错误: {e}")

if __name__ == "__main__":
    main()
