#!/bin/bash
# 测试轮播图API的脚本

echo "=== 测试轮播图API ==="

# 测试获取活跃轮播图
echo "1. 测试获取活跃轮播图:"
curl -X GET "http://localhost:9999/api/marketing/banners/active" \
  -H "Content-Type: application/json" \
  | jq '.'

echo -e "\n=== 测试完成 ==="