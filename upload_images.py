#!/usr/bin/env python3
# -*- coding: utf-8 -*-

"""
无人机电商平台图片上传脚本
用于将本地图片上传到素材库服务，并生成相应的SQL更新语句
"""

import os
import requests
import json
import time

# 配置
MEDIA_LIBRARY_URL = "http://localhost:8085/api/media/upload"
UPLOAD_FOLDER = "E:/Book"  # 您存放图片的文件夹路径
CATEGORY_MAPPING = {
    ".jpg": "product",
    ".jpeg": "product",
    ".png": "product",
    ".gif": "product",
    ".mp4": "video",
    ".mov": "video",
    ".avi": "video"
}

def upload_file(filepath, category="default"):
    """
    上传单个文件到素材库
    """
    try:
        with open(filepath, 'rb') as f:
            files = {'file': f}
            data = {
                'category': category,
                'uploaderId': '1'
            }
            response = requests.post(MEDIA_LIBRARY_URL, files=files, data=data)
            
        if response.status_code == 200:
            result = response.json()
            print(f"成功上传: {os.path.basename(filepath)} -> {result['fileUrl']}")
            return result
        else:
            print(f"上传失败: {filepath}, 状态码: {response.status_code}")
            return None
    except Exception as e:
        print(f"上传异常: {filepath}, 错误: {str(e)}")
        return None

def process_folder(folder_path):
    """
    处理文件夹中的所有文件
    """
    if not os.path.exists(folder_path):
        print(f"文件夹不存在: {folder_path}")
        return
    
    uploaded_files = []
    
    for filename in os.listdir(folder_path):
        filepath = os.path.join(folder_path, filename)
        if os.path.isfile(filepath):
            # 根据文件扩展名确定分类
            _, ext = os.path.splitext(filename.lower())
            category = CATEGORY_MAPPING.get(ext, "other")
            
            # 上传文件
            result = upload_file(filepath, category)
            if result:
                uploaded_files.append({
                    'local_path': filepath,
                    'filename': filename,
                    'fileUrl': result['fileUrl'],
                    'fileType': result['fileType'],
                    'fileSize': result['fileSize'],
                    'category': category,
                    'id': result['id']
                })
            
            # 添加延迟避免请求过于频繁
            time.sleep(0.5)
    
    return uploaded_files

def generate_sql_updates(uploaded_files):
    """
    生成SQL更新语句
    """
    print("\n=== 生成的SQL更新语句 ===")
    
    # 生成INSERT语句用于素材库表
    print("\n-- 插入素材库数据")
    for file_info in uploaded_files:
        print(f"INSERT INTO drone_media_library (file_name, file_url, file_type, file_size, category, uploader_id) VALUES")
        print(f"('{file_info['filename']}', '{file_info['fileUrl']}', {file_info['fileType']}, {file_info['fileSize']}, '{file_info['category']}', 1);")
    
    print("\n-- 更新商品表中的图片路径（示例）")
    print("-- 您需要根据实际情况修改以下语句:")
    for i, file_info in enumerate(uploaded_files[:5]):  # 只显示前5个示例
        print(f"-- UPDATE drone_spu SET pictures = REPLACE(pictures, 'old_path_{i+1}.jpg', '{file_info['fileUrl']}') WHERE id = {i+1};")

def main():
    print("开始上传图片到素材库...")
    print(f"上传文件夹: {UPLOAD_FOLDER}")
    print(f"素材库服务地址: {MEDIA_LIBRARY_URL}")
    
    uploaded_files = process_folder(UPLOAD_FOLDER)
    
    print(f"\n总共上传了 {len(uploaded_files)} 个文件")
    
    if uploaded_files:
        generate_sql_updates(uploaded_files)
    else:
        print("没有文件被成功上传")

if __name__ == "__main__":
    main()