# 计算机类图书网站后端 - 项目设计文档

## 系统架构

```mermaid
flowchart TD
    subgraph Client["客户端"]
        A[用户端/管理端]
    end
    
    subgraph Gateway["API网关层"]
        B[Spring Security]
        C[JWT Filter]
    end
    
    subgraph Controller["控制层"]
        D1[AuthController]
        D2[BookController]
        D3[CartController]
        D4[OrderController]
        D5[AddressController]
        D6[AdminController]
    end
    
    subgraph Service["业务层"]
        E1[AuthService]
        E2[BookService]
        E3[CartService]
        E4[OrderService]
        E5[AddressService]
        E6[UserService]
    end
    
    subgraph Mapper["数据层"]
        F1[SysUserMapper]
        F2[BookInfoMapper]
        F3[ShoppingCartMapper]
        F4[OrderInfoMapper]
        F5[UserAddressMapper]
        F6[BookCategoryMapper]
    end
    
    subgraph Database["数据库"]
        G[(MySQL 8.0)]
    end
    
    A --> B
    B --> C
    C --> D1 & D2 & D3 & D4 & D5 & D6
    D1 --> E1
    D2 --> E2
    D3 --> E3
    D4 --> E4
    D5 --> E5
    D6 --> E6
    E1 & E2 & E3 & E4 & E5 & E6 --> F1 & F2 & F3 & F4 & F5 & F6
    F1 & F2 & F3 & F4 & F5 & F6 --> G
```

## ER 图

```mermaid
erDiagram
    SYS_USER ||--o{ USER_ADDRESS : has
    SYS_USER ||--o{ SHOPPING_CART : has
    SYS_USER ||--o{ ORDER_INFO : places
    
    BOOK_CATEGORY ||--o{ BOOK_INFO : contains
    
    BOOK_INFO ||--o{ SHOPPING_CART : in
    BOOK_INFO ||--o{ ORDER_ITEM : ordered
    
    ORDER_INFO ||--o{ ORDER_ITEM : contains
    ORDER_INFO }o--|| USER_ADDRESS : ships_to
    
    SYS_USER {
        bigint id PK
        varchar username UK
        varchar password
        varchar role
        tinyint status
        datetime create_time
    }
    
    BOOK_CATEGORY {
        bigint id PK
        varchar category_name UK
        datetime create_time
    }
    
    BOOK_INFO {
        bigint id PK
        varchar book_name
        bigint category_id FK
        varchar author
        decimal price
        int stock
        text description
        tinyint status
        varchar cover_url
    }
    
    USER_ADDRESS {
        bigint id PK
        bigint user_id FK
        varchar recipient
        varchar phone
        varchar address
        tinyint is_default
    }
    
    SHOPPING_CART {
        bigint id PK
        bigint user_id FK
        bigint book_id FK
        int quantity
    }
    
    ORDER_INFO {
        bigint id PK
        varchar order_no UK
        bigint user_id FK
        bigint address_id FK
        decimal total_amount
        tinyint pay_status
        varchar order_status
        datetime pay_time
    }
    
    ORDER_ITEM {
        bigint id PK
        bigint order_id FK
        bigint book_id FK
        varchar book_name
        decimal price
        int quantity
    }
```

## 接口清单

### AuthController - 认证接口
| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| POST | /api/auth/register | 用户注册 | 公开 |
| POST | /api/auth/login | 用户登录 | 公开 |
| GET | /api/auth/info | 获取当前用户信息 | 已认证 |

### BookController - 图书接口
| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| GET | /api/books | 图书列表（分页、筛选、搜索） | VISITOR/USER/ADMIN |
| GET | /api/books/{id} | 图书详情 | VISITOR/USER/ADMIN |
| GET | /api/categories | 分类列表 | VISITOR/USER/ADMIN |

### CartController - 购物车接口
| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| GET | /api/cart | 获取购物车 | USER |
| POST | /api/cart | 添加商品 | USER |
| PUT | /api/cart/{id} | 更新数量 | USER |
| DELETE | /api/cart/{id} | 删除商品 | USER |
| DELETE | /api/cart | 清空购物车 | USER |

### OrderController - 订单接口
| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| POST | /api/orders | 创建订单 | USER |
| GET | /api/orders | 订单列表 | USER |
| GET | /api/orders/{id} | 订单详情 | USER |
| POST | /api/orders/{id}/pay | 支付订单 | USER |

### AddressController - 地址接口
| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| GET | /api/addresses | 地址列表 | USER |
| GET | /api/addresses/default | 默认地址 | USER |
| POST | /api/addresses | 新增地址 | USER |
| PUT | /api/addresses/{id} | 修改地址 | USER |
| DELETE | /api/addresses/{id} | 删除地址 | USER |
| PUT | /api/addresses/{id}/default | 设为默认 | USER |

### AdminController - 管理后台接口
| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| GET | /api/admin/users | 用户列表 | ADMIN |
| PUT | /api/admin/users/{id}/status | 修改用户状态 | ADMIN |
| GET | /api/admin/books | 图书管理列表 | ADMIN |
| POST | /api/admin/books | 新增图书 | ADMIN |
| PUT | /api/admin/books/{id} | 修改图书 | ADMIN |
| DELETE | /api/admin/books/{id} | 删除图书 | ADMIN |
| PUT | /api/admin/books/{id}/status | 上下架图书 | ADMIN |
| GET | /api/admin/categories | 分类列表 | ADMIN |
| POST | /api/admin/categories | 新增分类 | ADMIN |
| PUT | /api/admin/categories/{id} | 修改分类 | ADMIN |
| DELETE | /api/admin/categories/{id} | 删除分类 | ADMIN |
| GET | /api/admin/orders | 订单管理列表 | ADMIN |
| PUT | /api/admin/orders/{id}/status | 修改订单状态 | ADMIN |

## UI/UX 规范

| 属性 | 值 |
|------|------|
| 主色调 | #1890ff (蓝色) |
| 成功色 | #52c41a (绿色) |
| 警告色 | #faad14 (橙色) |
| 错误色 | #f5222d (红色) |
| 字体 | -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto |
| 卡片圆角 | 8px |
| 按钮圆角 | 4px |
| 阴影 | 0 2px 8px rgba(0,0,0,0.1) |

## 技术栈

| 类型 | 技术 | 版本 |
|------|------|------|
| 框架 | Spring Boot | 3.2.0 |
| 安全 | Spring Security | 6.x |
| 认证 | JWT (jjwt) | 0.12.3 |
| ORM | MyBatis Plus | 3.5.5 |
| Join查询 | MyBatis Plus Join | 1.4.8 |
| 数据库 | MySQL | 8.0 |
| 文档 | SpringDoc OpenAPI | 2.3.0 |
| 构建 | Maven | 3.9 |
| 容器 | Docker | - |
