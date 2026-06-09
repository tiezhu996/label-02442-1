# 日常开销记录系统 - 设计规范

## 1. 设计风格

### 1.1 风格定位

| 属性 | 描述 |
|------|------|
| 风格名称 | 清新治愈风 (Bento / Notion Style) |
| 适用场景 | 个人记账、生活方式类应用、年轻用户群体 |
| 设计理念 | 像 Notion 或苹果备忘录一样，低饱和度，大圆角，给人"记账是一件轻松的事"的感觉 |
| 参考产品 | Notion、Apple Notes、Bento Grid 设计 |

### 1.2 设计原则

1. **轻量感**: 避免视觉压迫，大量留白
2. **温暖感**: 使用暖白色背景，营造纸张质感
3. **柔和感**: 所有颜色低饱和度，边缘大圆角
4. **呼吸感**: 元素之间保持充足间距

---

## 2. 色彩系统

### 2.1 主色调 (Primary)

| 用途 | 色值 | 预览 | Tailwind |
|------|------|------|----------|
| 标题/按钮 | `#2C2C2C` | 莫兰迪深灰 | `text-neutral-800` |
| 正文文字 | `#525252` | 中性灰 | `text-neutral-600` |
| 辅助文字 | `#A3A3A3` | 浅灰 | `text-neutral-400` |

> ⚠️ 禁止使用纯黑 `#000000`，始终使用深灰代替

### 2.2 背景色 (Background)

| 用途 | 色值 | 预览 | Tailwind |
|------|------|------|----------|
| 页面背景 | `#FAFAF9` | 暖白/纸张质感 | `bg-stone-50` |
| 卡片背景 | `#FFFFFF` | 纯白 | `bg-white` |
| 悬浮背景 | `#F5F5F4` | 浅石色 | `bg-stone-100` |

### 2.3 消费类别色 (Category Accents)

马卡龙色系，低饱和度柔和色彩：

| 类别 | 色值 | 预览 | Tailwind |
|------|------|------|----------|
| 餐饮 FOOD | `#FECACA` | 淡红/樱花粉 | `bg-red-200` |
| 交通 TRANSPORT | `#BFDBFE` | 淡蓝/天空蓝 | `bg-blue-200` |
| 购物 SHOPPING | `#DDD6FE` | 淡紫/薰衣草 | `bg-violet-200` |
| 娱乐 ENTERTAINMENT | `#FDE68A` | 淡黄/柠檬黄 | `bg-amber-200` |
| 居住 HOUSING | `#BBF7D0` | 淡绿/薄荷绿 | `bg-green-200` |
| 医疗 MEDICAL | `#FBCFE8` | 淡粉/玫瑰粉 | `bg-pink-200` |
| 教育 EDUCATION | `#A5F3FC` | 淡青/水蓝 | `bg-cyan-200` |
| 其他 OTHER | `#E5E5E5` | 中性灰 | `bg-neutral-200` |

### 2.4 语义色 (Semantic Colors)

| 用途 | 色值 | 预览 | Tailwind |
|------|------|------|----------|
| 收入/正向 | `#86EFAC` | 柔和薄荷绿 | `text-green-300` |
| 支出/负向 | `#FCA5A5` | 柔和珊瑚红 | `text-red-300` |
| 成功 | `#86EFAC` | 薄荷绿 | `bg-green-300` |
| 警告 | `#FDE047` | 柔和黄 | `bg-yellow-300` |
| 错误 | `#FCA5A5` | 珊瑚红 | `bg-red-300` |

---

## 3. 字体系统

### 3.1 字体家族

```css
font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", "PingFang SC", 
             "Hiragino Sans GB", "Microsoft YaHei", sans-serif;
```

### 3.2 字体大小

| 层级 | 大小 | 行高 | 用途 | Tailwind |
|------|------|------|------|----------|
| Display | 36px | 1.2 | 页面标题 | `text-4xl` |
| H1 | 30px | 1.3 | 主标题 | `text-3xl` |
| H2 | 24px | 1.4 | 次标题 | `text-2xl` |
| H3 | 20px | 1.5 | 小标题 | `text-xl` |
| Body | 16px | 1.6 | 正文 | `text-base` |
| Small | 14px | 1.5 | 辅助文字 | `text-sm` |
| Caption | 12px | 1.4 | 标签/时间戳 | `text-xs` |

### 3.3 字重

| 层级 | 字重 | Tailwind |
|------|------|----------|
| 标题 | 600 | `font-semibold` |
| 正文 | 400 | `font-normal` |
| 强调 | 500 | `font-medium` |

---

## 4. 间距系统

### 4.1 基础间距

基于 4px 网格系统：

| 层级 | 大小 | 用途 | Tailwind |
|------|------|------|----------|
| xs | 4px | 紧凑间距 | `p-1` / `gap-1` |
| sm | 8px | 元素内部 | `p-2` / `gap-2` |
| md | 16px | 卡片内部 | `p-4` / `gap-4` |
| lg | 24px | 区块间距 | `p-6` / `gap-6` |
| xl | 32px | 大区块 | `p-8` / `gap-8` |
| 2xl | 48px | 页面边距 | `p-12` / `gap-12` |

### 4.2 留白原则

- 页面边距：`px-6 py-8` (移动端) / `px-12 py-10` (桌面端)
- 卡片内边距：`p-6`
- 列表项间距：`gap-4`
- 表单字段间距：`space-y-4`

---

## 5. 圆角系统

### 5.1 圆角规范

| 层级 | 大小 | 用途 | Tailwind |
|------|------|------|----------|
| sm | 8px | 小按钮/标签 | `rounded-lg` |
| md | 12px | 输入框 | `rounded-xl` |
| lg | 16px | 卡片 | `rounded-2xl` |
| xl | 24px | 大卡片/弹窗 | `rounded-3xl` |
| full | 9999px | 圆形按钮/头像 | `rounded-full` |

> 🎯 设计要点：使用**超大圆角**，优先使用 `rounded-xl` 及以上

---

## 6. 阴影系统

### 6.1 阴影规范

使用柔和阴影，避免强烈对比：

| 层级 | 用途 | Tailwind |
|------|------|----------|
| 无阴影 | 普通元素 | `shadow-none` |
| 轻微 | 卡片静态 | `shadow-sm` |
| 标准 | 卡片悬浮 | `shadow-md` |
| 弹出 | 模态框/下拉 | `shadow-lg` |

```css
/* 自定义柔和阴影 */
.shadow-soft {
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.04);
}
```

---

## 7. 组件规范

### 7.1 按钮

```html
<!-- 主按钮 -->
<button class="bg-neutral-800 text-white px-6 py-3 rounded-xl 
               font-medium hover:bg-neutral-700 transition-colors">
  新增记录
</button>

<!-- 次按钮 -->
<button class="bg-stone-100 text-neutral-700 px-6 py-3 rounded-xl 
               font-medium hover:bg-stone-200 transition-colors">
  取消
</button>

<!-- 危险按钮 -->
<button class="bg-red-100 text-red-600 px-6 py-3 rounded-xl 
               font-medium hover:bg-red-200 transition-colors">
  删除
</button>
```

### 7.2 卡片

```html
<div class="bg-white rounded-2xl p-6 shadow-sm">
  <!-- 卡片内容 -->
</div>
```

### 7.3 输入框

```html
<input type="text" 
       class="w-full px-4 py-3 rounded-xl border border-stone-200 
              bg-white text-neutral-800 placeholder-neutral-400
              focus:outline-none focus:ring-2 focus:ring-neutral-200
              transition-all" 
       placeholder="请输入...">
```

### 7.4 类别标签

```html
<!-- 餐饮标签 -->
<span class="inline-flex items-center px-3 py-1 rounded-full 
             bg-red-200 text-red-700 text-sm font-medium">
  餐饮
</span>
```

### 7.5 金额显示

```html
<!-- 支出 -->
<span class="text-2xl font-semibold text-red-400">-¥128.00</span>

<!-- 收入 -->
<span class="text-2xl font-semibold text-green-400">+¥5,000.00</span>
```

---

## 8. 布局规范

### 8.1 页面结构

```
┌─────────────────────────────────────────┐
│              Header (固定)               │
│         Logo    统计摘要    新增按钮      │
├─────────────────────────────────────────┤
│                                         │
│              筛选工具栏                  │
│         日期范围  类别筛选  搜索         │
│                                         │
├─────────────────────────────────────────┤
│                                         │
│              开销列表                    │
│         ┌─────────────────┐            │
│         │   开销卡片 1     │            │
│         └─────────────────┘            │
│         ┌─────────────────┐            │
│         │   开销卡片 2     │            │
│         └─────────────────┘            │
│                 ...                     │
│                                         │
└─────────────────────────────────────────┘
```

### 8.2 响应式断点

| 断点 | 宽度 | 布局 |
|------|------|------|
| Mobile | < 640px | 单列，全宽卡片 |
| Tablet | 640px - 1024px | 双列网格 |
| Desktop | > 1024px | 居中容器，最大宽度 800px |

---

## 9. 交互规范

### 9.1 过渡动画

所有交互元素使用 `transition-all duration-200`

### 9.2 悬浮状态

- 按钮：背景色加深一级
- 卡片：轻微上浮 + 阴影增强
- 链接：透明度变化

### 9.3 空状态

使用柔和插图 + 引导性文案：

```html
<div class="text-center py-16">
  <div class="text-6xl mb-4">📝</div>
  <h3 class="text-xl text-neutral-600 mb-2">还没有记录</h3>
  <p class="text-neutral-400">点击右上角按钮添加第一笔开销吧</p>
</div>
```

---

## 10. 图标规范

使用 Emoji 作为类别图标，保持轻松氛围：

| 类别 | 图标 |
|------|------|
| 餐饮 | 🍜 |
| 交通 | 🚗 |
| 购物 | 🛍️ |
| 娱乐 | 🎮 |
| 居住 | 🏠 |
| 医疗 | 💊 |
| 教育 | 📚 |
| 其他 | 📌 |

---

## 11. 设计检查清单

- [ ] 无纯黑色 (#000000) 使用
- [ ] 所有卡片使用 `rounded-2xl` 或更大圆角
- [ ] 页面留白充足，不拥挤
- [ ] 类别使用马卡龙配色
- [ ] 金额使用语义色（红色支出/绿色收入）
- [ ] 所有交互有过渡动画
- [ ] 响应式适配完善
