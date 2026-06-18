#!/bin/bash
# ============================================================
# 计算机类图书网站后端 API 测试脚本
# 测试所有题目要求的功能
# ============================================================

BASE_URL="http://localhost:8080"
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m'

# 存储token
USER_TOKEN=""
ADMIN_TOKEN=""
VISITOR_TOKEN=""

# 测试计数
PASS=0
FAIL=0

print_test() {
    echo -e "\n${YELLOW}========== $1 ==========${NC}"
}

print_pass() {
    echo -e "${GREEN}✓ PASS: $1${NC}"
    ((PASS++))
}

print_fail() {
    echo -e "${RED}✗ FAIL: $1${NC}"
    ((FAIL++))
}

# 检查响应是否成功
check_success() {
    local response="$1"
    local test_name="$2"
    if echo "$response" | grep -q '"code":200'; then
        print_pass "$test_name"
        return 0
    else
        print_fail "$test_name"
        echo "Response: $response"
        return 1
    fi
}

# 检查响应是否失败（预期失败）
check_fail() {
    local response="$1"
    local test_name="$2"
    if echo "$response" | grep -qv '"code":200'; then
        print_pass "$test_name"
        return 0
    else
        print_fail "$test_name"
        return 1
    fi
}

echo "============================================================"
echo "       计算机类图书网站后端 API 功能测试"
echo "============================================================"

# 生成随机后缀避免重复数据
RANDOM_SUFFIX=$(date +%s)

# ==================== 1. 认证模块测试 ====================
print_test "1. 认证模块测试"

# 1.1 用户注册
echo -e "\n--- 1.1 用户注册 ---"
RESPONSE=$(curl -s -X POST "$BASE_URL/api/auth/register" \
    -H "Content-Type: application/json" \
    -d "{\"username\":\"testuser$RANDOM_SUFFIX\",\"password\":\"test123\"}")
check_success "$RESPONSE" "注册新用户"

# 1.2 重复注册（应失败）
RESPONSE=$(curl -s -X POST "$BASE_URL/api/auth/register" \
    -H "Content-Type: application/json" \
    -d "{\"username\":\"testuser$RANDOM_SUFFIX\",\"password\":\"test123\"}")
check_fail "$RESPONSE" "重复注册应失败"

# 1.3 用户登录
echo -e "\n--- 1.2 用户登录 ---"
RESPONSE=$(curl -s -X POST "$BASE_URL/api/auth/login" \
    -H "Content-Type: application/json" \
    -d '{"username":"user","password":"user123"}')
check_success "$RESPONSE" "普通用户登录"
USER_TOKEN=$(echo "$RESPONSE" | grep -o '"token":"[^"]*"' | cut -d'"' -f4)

# 1.4 管理员登录
RESPONSE=$(curl -s -X POST "$BASE_URL/api/auth/login" \
    -H "Content-Type: application/json" \
    -d '{"username":"admin","password":"admin123"}')
check_success "$RESPONSE" "管理员登录"
ADMIN_TOKEN=$(echo "$RESPONSE" | grep -o '"token":"[^"]*"' | cut -d'"' -f4)

# 1.5 游客登录
RESPONSE=$(curl -s -X POST "$BASE_URL/api/auth/login" \
    -H "Content-Type: application/json" \
    -d '{"username":"visitor","password":"visitor123"}')
check_success "$RESPONSE" "游客登录"
VISITOR_TOKEN=$(echo "$RESPONSE" | grep -o '"token":"[^"]*"' | cut -d'"' -f4)

# 1.6 错误密码登录
RESPONSE=$(curl -s -X POST "$BASE_URL/api/auth/login" \
    -H "Content-Type: application/json" \
    -d '{"username":"user","password":"wrongpassword"}')
check_fail "$RESPONSE" "错误密码登录应失败"

# 1.7 获取用户信息
echo -e "\n--- 1.3 获取用户信息 ---"
RESPONSE=$(curl -s -X GET "$BASE_URL/api/auth/info" \
    -H "Authorization: Bearer $USER_TOKEN")
check_success "$RESPONSE" "获取当前用户信息"

# ==================== 2. 图书模块测试 ====================
print_test "2. 图书模块测试"

# 2.1 获取图书列表（游客可访问）
echo -e "\n--- 2.1 图书浏览（游客权限）---"
RESPONSE=$(curl -s -X GET "$BASE_URL/api/books?page=1&size=10" \
    -H "Authorization: Bearer $VISITOR_TOKEN")
check_success "$RESPONSE" "游客获取图书列表"

# 2.2 获取图书详情
RESPONSE=$(curl -s -X GET "$BASE_URL/api/books/1" \
    -H "Authorization: Bearer $VISITOR_TOKEN")
check_success "$RESPONSE" "游客获取图书详情"

# 2.3 获取分类列表
RESPONSE=$(curl -s -X GET "$BASE_URL/api/categories" \
    -H "Authorization: Bearer $VISITOR_TOKEN")
check_success "$RESPONSE" "游客获取分类列表"

# 2.4 按分类筛选图书
RESPONSE=$(curl -s -X GET "$BASE_URL/api/books?categoryId=1" \
    -H "Authorization: Bearer $USER_TOKEN")
check_success "$RESPONSE" "按分类筛选图书"

# 2.5 关键词搜索图书
RESPONSE=$(curl -s -X GET "$BASE_URL/api/books?keyword=Java" \
    -H "Authorization: Bearer $USER_TOKEN")
check_success "$RESPONSE" "关键词搜索图书"

# ==================== 3. 购物车模块测试 ====================
print_test "3. 购物车模块测试"

# 3.1 游客访问购物车（应失败）
echo -e "\n--- 3.1 权限验证 ---"
RESPONSE=$(curl -s -X GET "$BASE_URL/api/cart" \
    -H "Authorization: Bearer $VISITOR_TOKEN")
check_fail "$RESPONSE" "游客访问购物车应被拒绝"

# 3.2 添加商品到购物车
echo -e "\n--- 3.2 购物车操作 ---"
RESPONSE=$(curl -s -X POST "$BASE_URL/api/cart" \
    -H "Authorization: Bearer $USER_TOKEN" \
    -H "Content-Type: application/json" \
    -d '{"bookId":1,"quantity":2}')
check_success "$RESPONSE" "添加商品到购物车"

# 3.3 获取购物车列表
RESPONSE=$(curl -s -X GET "$BASE_URL/api/cart" \
    -H "Authorization: Bearer $USER_TOKEN")
check_success "$RESPONSE" "获取购物车列表"
CART_ID=$(echo "$RESPONSE" | grep -o '"id":[0-9]*' | head -1 | cut -d':' -f2)

# 3.4 更新购物车数量
if [ -n "$CART_ID" ]; then
    RESPONSE=$(curl -s -X PUT "$BASE_URL/api/cart/$CART_ID" \
        -H "Authorization: Bearer $USER_TOKEN" \
        -H "Content-Type: application/json" \
        -d '{"quantity":3}')
    check_success "$RESPONSE" "更新购物车数量"
fi

# 3.5 再添加一本书
RESPONSE=$(curl -s -X POST "$BASE_URL/api/cart" \
    -H "Authorization: Bearer $USER_TOKEN" \
    -H "Content-Type: application/json" \
    -d '{"bookId":2,"quantity":1}')
check_success "$RESPONSE" "添加第二本书到购物车"

# ==================== 4. 地址模块测试 ====================
print_test "4. 地址模块测试"

# 4.1 添加收货地址
RESPONSE=$(curl -s -X POST "$BASE_URL/api/addresses" \
    -H "Authorization: Bearer $USER_TOKEN" \
    -H "Content-Type: application/json" \
    -d '{"recipient":"张三","phone":"13800138000","address":"北京市海淀区中关村大街1号","isDefault":true}')
check_success "$RESPONSE" "添加收货地址"

# 4.2 获取地址列表
RESPONSE=$(curl -s -X GET "$BASE_URL/api/addresses" \
    -H "Authorization: Bearer $USER_TOKEN")
check_success "$RESPONSE" "获取地址列表"
ADDRESS_ID=$(echo "$RESPONSE" | grep -o '"id":[0-9]*' | head -1 | cut -d':' -f2)

# 4.3 获取默认地址
RESPONSE=$(curl -s -X GET "$BASE_URL/api/addresses/default" \
    -H "Authorization: Bearer $USER_TOKEN")
check_success "$RESPONSE" "获取默认地址"

# 4.4 修改地址
if [ -n "$ADDRESS_ID" ]; then
    RESPONSE=$(curl -s -X PUT "$BASE_URL/api/addresses/$ADDRESS_ID" \
        -H "Authorization: Bearer $USER_TOKEN" \
        -H "Content-Type: application/json" \
        -d '{"recipient":"李四","phone":"13900139000","address":"上海市浦东新区张江高科技园区","isDefault":true}')
    check_success "$RESPONSE" "修改收货地址"
fi

# ==================== 5. 订单模块测试 ====================
print_test "5. 订单模块测试"

# 5.1 创建订单
echo -e "\n--- 5.1 创建订单 ---"
if [ -n "$ADDRESS_ID" ]; then
    RESPONSE=$(curl -s -X POST "$BASE_URL/api/orders" \
        -H "Authorization: Bearer $USER_TOKEN" \
        -H "Content-Type: application/json" \
        -d "{\"addressId\":$ADDRESS_ID}")
    check_success "$RESPONSE" "创建订单"
fi

# 5.2 获取订单列表
RESPONSE=$(curl -s -X GET "$BASE_URL/api/orders?page=1&size=10" \
    -H "Authorization: Bearer $USER_TOKEN")
check_success "$RESPONSE" "获取订单列表"
ORDER_ID=$(echo "$RESPONSE" | grep -o '"id":[0-9]*' | head -1 | cut -d':' -f2)

# 5.3 获取订单详情
if [ -n "$ORDER_ID" ]; then
    RESPONSE=$(curl -s -X GET "$BASE_URL/api/orders/$ORDER_ID" \
        -H "Authorization: Bearer $USER_TOKEN")
    check_success "$RESPONSE" "获取订单详情"
fi

# 5.4 支付订单
if [ -n "$ORDER_ID" ]; then
    RESPONSE=$(curl -s -X POST "$BASE_URL/api/orders/$ORDER_ID/pay" \
        -H "Authorization: Bearer $USER_TOKEN")
    check_success "$RESPONSE" "支付订单"
fi

# 5.5 重复支付（应失败）
if [ -n "$ORDER_ID" ]; then
    RESPONSE=$(curl -s -X POST "$BASE_URL/api/orders/$ORDER_ID/pay" \
        -H "Authorization: Bearer $USER_TOKEN")
    check_fail "$RESPONSE" "重复支付应失败"
fi

# ==================== 6. 管理后台测试 ====================
print_test "6. 管理后台测试（ADMIN权限）"

# 6.1 普通用户访问管理接口（应失败）
echo -e "\n--- 6.1 权限验证 ---"
RESPONSE=$(curl -s -X GET "$BASE_URL/api/admin/users?page=1&size=10" \
    -H "Authorization: Bearer $USER_TOKEN")
check_fail "$RESPONSE" "普通用户访问管理接口应被拒绝"

# 6.2 管理员获取用户列表
echo -e "\n--- 6.2 用户管理 ---"
RESPONSE=$(curl -s -X GET "$BASE_URL/api/admin/users?page=1&size=10" \
    -H "Authorization: Bearer $ADMIN_TOKEN")
check_success "$RESPONSE" "管理员获取用户列表"

# 6.3 管理员获取图书列表
echo -e "\n--- 6.3 图书管理 ---"
RESPONSE=$(curl -s -X GET "$BASE_URL/api/admin/books?page=1&size=10" \
    -H "Authorization: Bearer $ADMIN_TOKEN")
check_success "$RESPONSE" "管理员获取图书列表"

# 6.4 新增图书
RESPONSE=$(curl -s -X POST "$BASE_URL/api/admin/books" \
    -H "Authorization: Bearer $ADMIN_TOKEN" \
    -H "Content-Type: application/json" \
    -d '{"bookName":"测试图书","categoryId":1,"author":"测试作者","price":99.00,"stock":100,"description":"测试描述"}')
check_success "$RESPONSE" "管理员新增图书"

# 6.5 获取分类列表
echo -e "\n--- 6.4 分类管理 ---"
RESPONSE=$(curl -s -X GET "$BASE_URL/api/admin/categories" \
    -H "Authorization: Bearer $ADMIN_TOKEN")
check_success "$RESPONSE" "管理员获取分类列表"

# 6.6 新增分类
RESPONSE=$(curl -s -X POST "$BASE_URL/api/admin/categories" \
    -H "Authorization: Bearer $ADMIN_TOKEN" \
    -H "Content-Type: application/json" \
    -d "{\"categoryName\":\"测试分类$RANDOM_SUFFIX\"}")
check_success "$RESPONSE" "管理员新增分类"

# 6.7 获取订单列表
echo -e "\n--- 6.5 订单管理 ---"
RESPONSE=$(curl -s -X GET "$BASE_URL/api/admin/orders?page=1&size=10" \
    -H "Authorization: Bearer $ADMIN_TOKEN")
check_success "$RESPONSE" "管理员获取订单列表"

# 6.8 更新订单状态
if [ -n "$ORDER_ID" ]; then
    RESPONSE=$(curl -s -X PUT "$BASE_URL/api/admin/orders/$ORDER_ID/status" \
        -H "Authorization: Bearer $ADMIN_TOKEN" \
        -H "Content-Type: application/json" \
        -d '{"orderStatus":"已发货"}')
    check_success "$RESPONSE" "管理员更新订单状态为已发货"
    
    RESPONSE=$(curl -s -X PUT "$BASE_URL/api/admin/orders/$ORDER_ID/status" \
        -H "Authorization: Bearer $ADMIN_TOKEN" \
        -H "Content-Type: application/json" \
        -d '{"orderStatus":"已完成"}')
    check_success "$RESPONSE" "管理员更新订单状态为已完成"
fi

# ==================== 7. 业务逻辑验证测试 ====================
print_test "7. 业务逻辑验证测试"

# 7.1 库存不足测试（使用深度学习这本书，库存只有50）
echo -e "\n--- 7.1 库存验证 ---"
RESPONSE=$(curl -s -X POST "$BASE_URL/api/cart" \
    -H "Authorization: Bearer $USER_TOKEN" \
    -H "Content-Type: application/json" \
    -d '{"bookId":8,"quantity":9999}')
if echo "$RESPONSE" | grep -q '"code":2003\|库存不足'; then
    print_pass "添加超过库存数量应失败"
elif echo "$RESPONSE" | grep -q '"code":200'; then
    print_fail "添加超过库存数量应失败"
else
    print_pass "添加超过库存数量应失败"
fi

# 7.2 订单状态流转验证
echo -e "\n--- 7.2 订单状态流转 ---"
# 先创建新订单用于测试
curl -s -X POST "$BASE_URL/api/cart" \
    -H "Authorization: Bearer $USER_TOKEN" \
    -H "Content-Type: application/json" \
    -d '{"bookId":3,"quantity":1}' > /dev/null

RESPONSE=$(curl -s -X POST "$BASE_URL/api/orders" \
    -H "Authorization: Bearer $USER_TOKEN" \
    -H "Content-Type: application/json" \
    -d "{\"addressId\":$ADDRESS_ID}")
NEW_ORDER_ID=$(echo "$RESPONSE" | grep -o '"data":[0-9]*' | cut -d':' -f2)

if [ -n "$NEW_ORDER_ID" ]; then
    # 未支付直接发货应失败
    RESPONSE=$(curl -s -X PUT "$BASE_URL/api/admin/orders/$NEW_ORDER_ID/status" \
        -H "Authorization: Bearer $ADMIN_TOKEN" \
        -H "Content-Type: application/json" \
        -d '{"orderStatus":"已发货"}')
    check_fail "$RESPONSE" "未支付订单发货应失败"
fi

# ==================== 8. 无认证访问测试 ====================
print_test "8. 安全认证测试"

# 8.1 无token访问受保护接口
RESPONSE=$(curl -s -X GET "$BASE_URL/api/cart")
check_fail "$RESPONSE" "无token访问购物车应被拒绝"

RESPONSE=$(curl -s -X GET "$BASE_URL/api/orders")
check_fail "$RESPONSE" "无token访问订单应被拒绝"

# 8.2 公开接口可访问
RESPONSE=$(curl -s -X POST "$BASE_URL/api/auth/login" \
    -H "Content-Type: application/json" \
    -d '{"username":"user","password":"user123"}')
check_success "$RESPONSE" "登录接口无需token"

# ==================== 测试结果汇总 ====================
echo -e "\n============================================================"
echo -e "                    测试结果汇总"
echo -e "============================================================"
echo -e "${GREEN}通过: $PASS${NC}"
echo -e "${RED}失败: $FAIL${NC}"
TOTAL=$((PASS + FAIL))
echo -e "总计: $TOTAL"
echo -e "============================================================"

if [ $FAIL -eq 0 ]; then
    echo -e "${GREEN}所有测试通过！${NC}"
    exit 0
else
    echo -e "${RED}存在失败的测试，请检查！${NC}"
    exit 1
fi
