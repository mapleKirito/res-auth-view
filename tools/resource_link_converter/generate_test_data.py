import pandas as pd

# 创建测试数据
data = {
    "源地址": [
        "http://aaa.bbb.com/ccc/fff.pdf",
        "http://aaa.bbb.com/ccc/documents/report.docx",
        "http://aaa.bbb.com/ccc/images/picture.jpg",
        "http://aaa.bbb.com/ccc/videos/demo.mp4"
    ]
}

# 创建DataFrame
df = pd.DataFrame(data)

# 保存为Excel文件
df.to_excel("data.xlsx", index=False)
print("测试数据文件 data.xlsx 已生成")
