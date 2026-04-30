import tkinter as tk
from tkinter import ttk
import requests
import base64
import urllib.parse
import json
import os

# 配置文件路径
CONFIG_FILE = "config.json"

# 默认配置
DEFAULT_CONFIG = {
    "source_url_prefix": "https://cdn.example.com/files/",
    "preview_url_prefix": "http://view.example.com/resView?url=",
    "ticket_api_url": "http://avt.example.com/api/ticket/generate"
}

def load_config():
    """加载配置文件"""
    if os.path.exists(CONFIG_FILE):
        try:
            with open(CONFIG_FILE, 'r', encoding='utf-8') as f:
                return json.load(f)
        except Exception as e:
            print(f"加载配置文件失败: {e}")
            return DEFAULT_CONFIG
    else:
        return DEFAULT_CONFIG

def save_config(config):
    """保存配置文件"""
    try:
        with open(CONFIG_FILE, 'w', encoding='utf-8') as f:
            json.dump(config, f, indent=2, ensure_ascii=False)
    except Exception as e:
        print(f"保存配置文件失败: {e}")

def get_ticket_id(ticket_api_url):
    """调用票生成接口，获取票ID"""
    try:
        response = requests.get(ticket_api_url)
        response.raise_for_status()
        return response.text.strip()
    except Exception as e:
        print(f"获取票ID失败: {e}")
        return None

def generate_preview_url(source_url_prefix, preview_url_prefix, resource_url, url_encode, ticket_api_url, one_time_link):
    """生成预览地址"""
    if one_time_link:
        # 获取票ID
        ticket_id = get_ticket_id(ticket_api_url)
        if not ticket_id:
            return "获取票ID失败"
        
        # 移除源地址前缀
        if resource_url.startswith(source_url_prefix):
            path = resource_url[len(source_url_prefix):]
        else:
            path = resource_url
        
        # 组装中间结果
        intermediate = f"{path}#tt={ticket_id}"
    else:
        # 直接使用资源完整地址
        intermediate = resource_url
    
    # Base64编码
    base64_encoded = base64.b64encode(intermediate.encode('utf-8')).decode('utf-8')
    
    # URL编码
    if url_encode:
        url_encoded = urllib.parse.quote(base64_encoded)
    else:
        url_encoded = base64_encoded
    
    # 组装最终预览地址
    preview_url = f"{preview_url_prefix}{url_encoded}"
    
    return preview_url

class PreviewGeneratorApp:
    def __init__(self, root):
        self.root = root
        self.root.title("资源预览地址生成器")
        self.root.geometry("600x400")
        
        # 加载配置
        self.config = load_config()
        
        # 创建主框架
        self.main_frame = ttk.Frame(root, padding="20")
        self.main_frame.pack(fill=tk.BOTH, expand=True)
        
        # 创建输入区域
        self.create_input_section()
        
        # 创建生成按钮
        self.create_generate_button()
        
        # 创建输出区域
        self.create_output_section()
    
    def create_input_section(self):
        """创建输入区域"""
        input_frame = ttk.LabelFrame(self.main_frame, text="配置信息", padding="10")
        input_frame.pack(fill=tk.X, pady=(0, 20))
        
        # 源地址前缀
        ttk.Label(input_frame, text="源地址前缀:").grid(row=0, column=0, sticky=tk.W, pady=5)
        self.source_prefix_var = tk.StringVar(value=self.config.get("source_url_prefix", DEFAULT_CONFIG["source_url_prefix"]))
        ttk.Entry(input_frame, textvariable=self.source_prefix_var, width=60).grid(row=0, column=1, sticky=tk.W, pady=5)
        
        # 预览地址前缀
        ttk.Label(input_frame, text="预览地址前缀:").grid(row=1, column=0, sticky=tk.W, pady=5)
        self.preview_prefix_var = tk.StringVar(value=self.config.get("preview_url_prefix", DEFAULT_CONFIG["preview_url_prefix"]))
        ttk.Entry(input_frame, textvariable=self.preview_prefix_var, width=60).grid(row=1, column=1, sticky=tk.W, pady=5)
        
        # 资源完整预览地址
        ttk.Label(input_frame, text="资源完整地址:").grid(row=2, column=0, sticky=tk.W, pady=5)
        self.resource_url_var = tk.StringVar()
        ttk.Entry(input_frame, textvariable=self.resource_url_var, width=60).grid(row=2, column=1, sticky=tk.W, pady=5)
        
        # 是否URL编码
        self.url_encode_var = tk.BooleanVar(value=True)
        ttk.Checkbutton(input_frame, text="是否URL编码", variable=self.url_encode_var).grid(row=3, column=1, sticky=tk.W, pady=5)
        
        # 是否一次性链接
        self.one_time_link_var = tk.BooleanVar(value=True)
        ttk.Checkbutton(input_frame, text="是否一次性链接", variable=self.one_time_link_var).grid(row=4, column=1, sticky=tk.W, pady=5)
    
    def create_generate_button(self):
        """创建生成按钮"""
        button_frame = ttk.Frame(self.main_frame)
        button_frame.pack(fill=tk.X, pady=(0, 20))
        
        ttk.Button(button_frame, text="生成预览地址", command=self.generate).pack(side=tk.RIGHT)
    
    def create_output_section(self):
        """创建输出区域"""
        output_frame = ttk.LabelFrame(self.main_frame, text="生成结果", padding="10")
        output_frame.pack(fill=tk.BOTH, expand=True)
        
        ttk.Label(output_frame, text="预览地址:").pack(anchor=tk.W, pady=(0, 5))
        
        # 输出文本框
        self.output_var = tk.StringVar()
        output_entry = ttk.Entry(output_frame, textvariable=self.output_var, width=80, state="readonly")
        output_entry.pack(fill=tk.X, pady=(0, 10))
        
        # 复制按钮
        ttk.Button(output_frame, text="复制到剪贴板", command=self.copy_to_clipboard).pack(side=tk.RIGHT)
    
    def generate(self):
        """生成预览地址"""
        # 获取输入值
        source_prefix = self.source_prefix_var.get().strip()
        preview_prefix = self.preview_prefix_var.get().strip()
        resource_url = self.resource_url_var.get().strip()
        url_encode = self.url_encode_var.get()
        one_time_link = self.one_time_link_var.get()
        ticket_api_url = self.config.get("ticket_api_url", DEFAULT_CONFIG["ticket_api_url"])
        
        # 验证输入
        if not resource_url:
            self.output_var.set("请输入资源完整地址")
            return
        
        # 生成预览地址
        preview_url = generate_preview_url(source_prefix, preview_prefix, resource_url, url_encode, ticket_api_url, one_time_link)
        
        # 显示结果
        self.output_var.set(preview_url)
        
        # 保存配置
        self.config["source_url_prefix"] = source_prefix
        self.config["preview_url_prefix"] = preview_prefix
        save_config(self.config)
    
    def copy_to_clipboard(self):
        """复制到剪贴板"""
        preview_url = self.output_var.get()
        if preview_url:
            self.root.clipboard_clear()
            self.root.clipboard_append(preview_url)
            self.root.update()  # 保持剪贴板内容

def main():
    root = tk.Tk()
    app = PreviewGeneratorApp(root)
    root.mainloop()

if __name__ == "__main__":
    main()
