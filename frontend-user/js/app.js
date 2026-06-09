/**
 * 日常开销记录系统 - 前端应用
 * 清新治愈风 (Bento / Notion Style)
 */

// API 基础路径
const API_BASE = '/api/expenses';

// 消费类型数据（从后端加载）
let expenseTypes = [];

// 当前编辑的记录ID
let currentEditId = null;

// 待删除的记录ID
let pendingDeleteId = null;

// 搜索防抖定时器
let searchTimer = null;

// 类型对应的 Tailwind 样式类
const typeStyles = {
    'FOOD': 'bg-red-200 text-red-700',
    'TRANSPORT': 'bg-blue-200 text-blue-700',
    'SHOPPING': 'bg-violet-200 text-violet-700',
    'ENTERTAINMENT': 'bg-amber-200 text-amber-700',
    'HOUSING': 'bg-green-200 text-green-700',
    'MEDICAL': 'bg-pink-200 text-pink-700',
    'EDUCATION': 'bg-cyan-200 text-cyan-700',
    'OTHER': 'bg-neutral-200 text-neutral-700'
};

/**
 * 页面初始化
 */
document.addEventListener('DOMContentLoaded', async () => {
    await loadTypes();
    await loadExpenses();
    initForm();
});

/**
 * 加载消费类型
 */
async function loadTypes() {
    try {
        const response = await fetch(`${API_BASE}/types`);
        const result = await response.json();
        
        if (result.code === 200) {
            expenseTypes = result.data;
            renderTypeFilter();
            renderTypeSelector();
        }
    } catch (error) {
        console.error('加载类型失败:', error);
        showToast('加载类型失败');
    }
}

/**
 * 渲染类型筛选下拉框
 */
function renderTypeFilter() {
    const select = document.getElementById('filterType');
    select.innerHTML = '<option value="">全部类型</option>';
    
    expenseTypes.forEach(type => {
        const option = document.createElement('option');
        option.value = type.code;
        option.textContent = `${type.icon} ${type.name}`;
        select.appendChild(option);
    });
}

/**
 * 渲染类型选择器（弹窗内）
 */
function renderTypeSelector() {
    const container = document.getElementById('typeSelector');
    container.innerHTML = '';
    
    expenseTypes.forEach(type => {
        const btn = document.createElement('button');
        btn.type = 'button';
        btn.dataset.type = type.code;
        btn.className = `px-3 py-1.5 rounded-full text-sm font-medium transition-all duration-200
                         border-2 border-transparent hover:scale-105 ${typeStyles[type.code] || 'bg-neutral-200 text-neutral-700'}`;
        btn.innerHTML = `${type.icon} ${type.name}`;
        btn.onclick = () => selectType(type.code);
        container.appendChild(btn);
    });
}

/**
 * 选择类型
 */
function selectType(typeCode) {
    document.getElementById('expenseType').value = typeCode;
    
    // 更新按钮样式
    document.querySelectorAll('#typeSelector button').forEach(btn => {
        if (btn.dataset.type === typeCode) {
            btn.classList.add('ring-2', 'ring-offset-2', 'ring-neutral-400');
        } else {
            btn.classList.remove('ring-2', 'ring-offset-2', 'ring-neutral-400');
        }
    });
}

/**
 * 加载开销列表
 */
async function loadExpenses() {
    showLoading(true);
    
    try {
        const type = document.getElementById('filterType').value;
        const keyword = document.getElementById('filterKeyword').value;
        
        let url = API_BASE;
        const params = new URLSearchParams();
        if (type) params.append('type', type);
        if (keyword) params.append('keyword', keyword);
        if (params.toString()) url += '?' + params.toString();
        
        const response = await fetch(url);
        const result = await response.json();
        
        if (result.code === 200) {
            renderExpenseList(result.data);
            updateStatistics(result.data);
        } else {
            showToast(result.message || '加载失败');
        }
    } catch (error) {
        console.error('加载开销失败:', error);
        showToast('网络错误，请稍后重试');
    } finally {
        showLoading(false);
    }
}

/**
 * 渲染开销列表
 */
function renderExpenseList(expenses) {
    const container = document.getElementById('expenseList');
    const emptyState = document.getElementById('emptyState');
    
    if (expenses.length === 0) {
        container.innerHTML = '';
        emptyState.classList.remove('hidden');
        return;
    }
    
    emptyState.classList.add('hidden');
    
    // 按日期分组
    const groups = groupByDate(expenses);
    
    container.innerHTML = Object.entries(groups).map(([date, items]) => `
        <div class="space-y-3">
            <h3 class="text-sm font-medium text-neutral-400 px-1">${formatDateLabel(date)}</h3>
            ${items.map(item => renderExpenseCard(item)).join('')}
        </div>
    `).join('');
}

/**
 * 按日期分组
 */
function groupByDate(expenses) {
    const groups = {};
    
    expenses.forEach(expense => {
        const date = expense.time.split(' ')[0];
        if (!groups[date]) {
            groups[date] = [];
        }
        groups[date].push(expense);
    });
    
    return groups;
}

/**
 * 格式化日期标签
 */
function formatDateLabel(dateStr) {
    const date = new Date(dateStr);
    const today = new Date();
    const yesterday = new Date(today);
    yesterday.setDate(yesterday.getDate() - 1);
    
    if (dateStr === today.toISOString().split('T')[0]) {
        return '今天';
    } else if (dateStr === yesterday.toISOString().split('T')[0]) {
        return '昨天';
    }
    
    const month = date.getMonth() + 1;
    const day = date.getDate();
    const weekDays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六'];
    
    return `${month}月${day}日 ${weekDays[date.getDay()]}`;
}

/**
 * 渲染单个开销卡片
 */
function renderExpenseCard(expense) {
    const styleClass = typeStyles[expense.type] || 'bg-neutral-200 text-neutral-700';
    const time = expense.time.split(' ')[1].substring(0, 5);
    
    return `
        <div class="bg-white rounded-2xl p-4 shadow-soft hover:shadow-md transition-all duration-200 
                    group cursor-pointer" onclick="editExpense(${expense.id})">
            <div class="flex items-center justify-between">
                <div class="flex items-center gap-3">
                    <span class="text-2xl">${expense.typeIcon}</span>
                    <div>
                        <p class="font-medium text-neutral-800">${escapeHtml(expense.purpose)}</p>
                        <div class="flex items-center gap-2 mt-0.5">
                            <span class="inline-flex items-center px-2 py-0.5 rounded-full text-xs font-medium ${styleClass}">
                                ${expense.typeName}
                            </span>
                            <span class="text-xs text-neutral-400">${time}</span>
                        </div>
                    </div>
                </div>
                <div class="flex items-center gap-3">
                    <span class="text-lg font-semibold text-red-400">-¥${formatMoney(expense.amount)}</span>
                    <button onclick="event.stopPropagation(); deleteExpense(${expense.id})" 
                            class="opacity-0 group-hover:opacity-100 text-neutral-400 hover:text-red-500 
                                   transition-all duration-200 p-1">
                        🗑️
                    </button>
                </div>
            </div>
            ${expense.remark ? `
                <p class="text-sm text-neutral-400 mt-2 pl-9">${escapeHtml(expense.remark)}</p>
            ` : ''}
        </div>
    `;
}

/**
 * 更新统计数据
 */
function updateStatistics(expenses) {
    const today = new Date().toISOString().split('T')[0];
    const currentMonth = today.substring(0, 7);
    
    let monthTotal = 0;
    let monthCount = 0;
    let todayTotal = 0;
    
    expenses.forEach(expense => {
        const expenseDate = expense.time.split(' ')[0];
        const expenseMonth = expenseDate.substring(0, 7);
        
        if (expenseMonth === currentMonth) {
            monthTotal += parseFloat(expense.amount);
            monthCount++;
        }
        
        if (expenseDate === today) {
            todayTotal += parseFloat(expense.amount);
        }
    });
    
    document.getElementById('monthTotal').textContent = `¥${formatMoney(monthTotal)}`;
    document.getElementById('monthCount').textContent = monthCount;
    document.getElementById('todayTotal').textContent = `¥${formatMoney(todayTotal)}`;
}

/**
 * 格式化金额
 */
function formatMoney(amount) {
    return parseFloat(amount).toFixed(2).replace(/\B(?=(\d{3})+(?!\d))/g, ',');
}

/**
 * HTML 转义
 */
function escapeHtml(text) {
    if (!text) return '';
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

/**
 * 打开新增弹窗
 */
function openModal() {
    currentEditId = null;
    document.getElementById('modalTitle').textContent = '新增开销';
    document.getElementById('expenseForm').reset();
    document.getElementById('expenseType').value = '';
    
    // 设置默认时间为当前时间
    const now = new Date();
    now.setMinutes(now.getMinutes() - now.getTimezoneOffset());
    document.getElementById('expenseTime').value = now.toISOString().slice(0, 16);
    
    // 清除类型选择状态
    document.querySelectorAll('#typeSelector button').forEach(btn => {
        btn.classList.remove('ring-2', 'ring-offset-2', 'ring-neutral-400');
    });
    
    showModal('modal');
}

/**
 * 编辑开销
 */
async function editExpense(id) {
    try {
        const response = await fetch(`${API_BASE}/${id}`);
        const result = await response.json();
        
        if (result.code === 200) {
            const expense = result.data;
            currentEditId = id;
            
            document.getElementById('modalTitle').textContent = '编辑开销';
            document.getElementById('expenseId').value = id;
            
            // 转换时间格式（截取到分钟，兼容控制台创建的带秒数记录）
            const time = expense.time.replace(' ', 'T').substring(0, 16);
            document.getElementById('expenseTime').value = time;
            
            document.getElementById('expenseAmount').value = expense.amount;
            document.getElementById('expensePurpose').value = expense.purpose;
            document.getElementById('expenseRemark').value = expense.remark || '';
            
            // 选中类型
            selectType(expense.type);
            
            showModal('modal');
        } else {
            showToast(result.message || '获取记录失败');
        }
    } catch (error) {
        console.error('获取开销详情失败:', error);
        showToast('网络错误');
    }
}

/**
 * 关闭新增/编辑弹窗
 */
function closeModal() {
    hideModal('modal');
}

/**
 * 删除开销
 */
function deleteExpense(id) {
    pendingDeleteId = id;
    showModal('deleteModal');
}

/**
 * 确认删除
 */
async function confirmDelete() {
    if (!pendingDeleteId) return;
    
    try {
        const response = await fetch(`${API_BASE}/${pendingDeleteId}`, {
            method: 'DELETE'
        });
        const result = await response.json();
        
        if (result.code === 200) {
            showToast('删除成功');
            closeDeleteModal();
            loadExpenses();
        } else {
            showToast(result.message || '删除失败');
        }
    } catch (error) {
        console.error('删除失败:', error);
        showToast('网络错误');
    }
}

/**
 * 关闭删除确认弹窗
 */
function closeDeleteModal() {
    pendingDeleteId = null;
    hideModal('deleteModal');
}

/**
 * 初始化表单提交
 */
function initForm() {
    document.getElementById('expenseForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        
        const type = document.getElementById('expenseType').value;
        if (!type) {
            showToast('请选择消费类型');
            return;
        }
        
        const timeInput = document.getElementById('expenseTime').value;
        const time = timeInput.replace('T', ' ') + ':00';
        
        const data = {
            time: time,
            amount: parseFloat(document.getElementById('expenseAmount').value),
            purpose: document.getElementById('expensePurpose').value.trim(),
            type: type,
            remark: document.getElementById('expenseRemark').value.trim() || null
        };
        
        try {
            const url = currentEditId ? `${API_BASE}/${currentEditId}` : API_BASE;
            const method = currentEditId ? 'PUT' : 'POST';
            
            const response = await fetch(url, {
                method: method,
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(data)
            });
            
            const result = await response.json();
            
            if (result.code === 200) {
                showToast(currentEditId ? '修改成功' : '新增成功');
                closeModal();
                loadExpenses();
            } else {
                showToast(result.message || '操作失败');
            }
        } catch (error) {
            console.error('保存失败:', error);
            showToast('网络错误');
        }
    });
}

/**
 * 搜索防抖
 */
function debounceSearch() {
    clearTimeout(searchTimer);
    searchTimer = setTimeout(() => {
        loadExpenses();
    }, 300);
}

/**
 * 显示/隐藏加载状态
 */
function showLoading(show) {
    const loading = document.getElementById('loadingState');
    const list = document.getElementById('expenseList');
    const empty = document.getElementById('emptyState');
    
    if (show) {
        loading.classList.remove('hidden');
        list.classList.add('hidden');
        empty.classList.add('hidden');
    } else {
        loading.classList.add('hidden');
        list.classList.remove('hidden');
    }
}

/**
 * 显示弹窗
 */
function showModal(modalId) {
    const modal = document.getElementById(modalId);
    modal.classList.remove('hidden');
    modal.classList.add('flex');
    document.body.style.overflow = 'hidden';
}

/**
 * 隐藏弹窗
 */
function hideModal(modalId) {
    const modal = document.getElementById(modalId);
    modal.classList.add('hidden');
    modal.classList.remove('flex');
    document.body.style.overflow = '';
}

/**
 * 显示 Toast 提示
 */
function showToast(message) {
    const toast = document.getElementById('toast');
    const toastMessage = document.getElementById('toastMessage');
    
    toastMessage.textContent = message;
    toast.classList.remove('translate-y-20', 'opacity-0');
    toast.classList.add('translate-y-0', 'opacity-100');
    
    setTimeout(() => {
        toast.classList.add('translate-y-20', 'opacity-0');
        toast.classList.remove('translate-y-0', 'opacity-100');
    }, 2500);
}
