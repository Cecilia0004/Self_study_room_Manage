// 菜单切换逻辑（仅新增，不修改原有样式）
const menuItems = document.querySelectorAll('.side-menu .menu-item');
const contentSections = document.querySelectorAll('.content-section');

menuItems.forEach(item => {
    item.addEventListener('click', function() {
        // 移除所有菜单的active类
        menuItems.forEach(mi => mi.classList.remove('active'));
        // 给当前点击的菜单添加active类
        this.classList.add('active');

        // 获取目标内容ID
        const targetId = this.getAttribute('data-target');
        // 移除所有内容的active类
        contentSections.forEach(section => section.classList.remove('active'));
        // 显示目标内容
        document.getElementById(targetId).classList.add('active');
    });
});
/* 拉 4 个数字 */
fetch('/api/admin/dash').then(r=>r.json()).then(d=>{
    document.getElementById('totalUsers').textContent   = d.totalUsers;
    document.getElementById('todayReserves').textContent= d.todayReserves;
    document.getElementById('totalRooms').textContent   = d.totalRooms;
    document.getElementById('remainSeats').textContent  = d.remainSeats;
});
/* 拉今日预约列表 */
fetch('/api/admin/todayReserve').then(r=>r.json()).then(list=>{
    const box=document.getElementById('todayReserveList');
    box.innerHTML='';
    list.forEach(v=>{
        box.insertAdjacentHTML('beforeend',
            `<tr>
                     <td>${v.id}</td>
                     <td>${v.username}</td>
                     <td>${v.roomName}</td>
                     <td>${v.seatNo}</td>
                     <td>${v.reserveDate}</td>
                     <td>${v.startTime}~${v.endTime}</td>
                     <td>${auditTag(v.auditStatus)}</td>
                     <td>
                       <button class="btn-edit"   onclick="openAudit(${v.id})">编辑</button>
                       <button class="btn-delete" onclick="deleteReserve(${v.id})">删除</button>
                     </td>
                   </tr>`);
    });
});

function auditTag(s){
    const map={1:'待审核',2:'已通过',3:'已驳回'};
    const cls={1:'pending',2:'passed',3:'rejected'};
    return `<span class="status-tag ${cls[s]}">${map[s]}</span>`;
}

// 打开弹窗并回写数据
function openAudit(id){
    fetch('/api/admin/auditDetail?id='+id)
        .then(r=>r.json())
        .then(d=>{
            document.getElementById('aId').textContent      = d.id;
            document.getElementById('aUserNo').textContent  = d.userNo;
            document.getElementById('aUsername').textContent= d.username;
            document.getElementById('aRoom').textContent    = d.roomName;
            document.getElementById('aSeat').textContent    = d.seatNo;
            document.getElementById('aTime').textContent =
                d.reserveDate+' '+d.startTime+' ~ '+d.endTime;
            document.getElementById('aStatus').textContent =
                d.auditStatus === 1 ? '待审核' :
                    d.auditStatus === 2 ? '已通过' :
                        d.auditStatus === 3 ? '已驳回' : '未知';
            document.getElementById('auditModal').style.display='flex';
        });
}
function closeAudit(){
    document.getElementById('auditModal').style.display='none';
}
/// 通过
function auditPass(id = document.getElementById('aId').innerText){
    if(!confirm('确认通过该预约？')) return;
    request(`/api/admin/auditPass?id=${id}`, {method:'POST'})
        .then(()=>{ toast('已通过'); closeAudit(); location.reload(); });
}

// 驳回
function auditReject(id = document.getElementById('aId').innerText){
    if(!confirm('确认驳回该预约？')) return;
    request(`/api/admin/auditReject?id=${id}`, {method:'POST'})
        .then(()=>{ toast('已驳回'); closeAudit(); location.reload(); });
}
// 删除
function deleteReserve(id){
    if(!confirm('确定删除该预约？')) return;
    request(`/api/admin/deleteReserve?id=${id}`, {method:'DELETE'})
        .then(()=>{ toast('已删除'); location.reload(); });
}

/* ===== 菜单切换逻辑（节选） ===== */
menuItems.forEach(item => {
    item.addEventListener('click', function () {
        // ... 原有 active 逻辑 ...

        const targetId = this.getAttribute('data-target');

        /* 只有点到“用户管理”才加载用户列表 */
        if (targetId === 'user-manage') {
            loadUsers();          // ← 放这里
        }
    });
});

/* ===== 拉取并渲染用户列表 ===== */
function loadUsers(){
    request('/user/users')        // 后端接口
        .then(list => {
            const box = document.getElementById('userTableBody');
            if (!box) return;     // 兜底：元素还没渲染就退出
            box.innerHTML = '';
            list.forEach(u => {
                box.insertAdjacentHTML('beforeend', `
                    <tr>
                        <td>${u.id}</td>
                        <td>${u.userNo}</td>
                        <td>${u.username}</td>
                        <td>${u.role === 1 ? '学生' : '管理员'}</td>
                        <td>${u.phone || '-'}</td>
                        <td>${u.status === 1 ? '正常' : '禁用'}</td>
                        <td>
                          <button class="btn-edit" onclick="editUser(${u.id})">编辑</button>
                          <button class="btn-delete" onclick="toggleUserStatus(${u.id}, ${u.status})">
                            ${u.status === 1 ? '禁用' : '启用'}
                          </button>
                        </td>
                    </tr>`);
            });
        })
        .catch(e => console.error('加载用户失败', e));
}

// 状态中文+颜色
function statusTag(s){
    const map = {1:'正常', 0:'禁用'};
    const cls = {1:'normal', 0:'disabled'};
    return `<span class="status-tag ${cls[s]}">${map[s]}</span>`;
}

/* 打开弹窗并回显 */
function editUser(id){
    request(`/user/user/${id}`).then(u => {
        document.getElementById('euId').textContent     = u.id;
        document.getElementById('euUserNo').textContent = u.userNo;
        document.getElementById('euUsername').textContent = u.username;
        document.getElementById('euRole').value   = u.role;
        document.getElementById('euPhone').value  = u.phone || '';
        document.getElementById('euEmail').value  = u.email || '';
        document.getElementById('euStatus').value = u.status;
        document.getElementById('editUserModal').style.display = 'flex';
    });
}
function closeEditUser(){
    document.getElementById('editUserModal').style.display = 'none';
}

/* 一键重置密码 */
// function resetPassword(){
//     const id = document.getElementById('euId').textContent;
//     request('/user/user/resetPwd', {method:'POST', body:{id}})
//         .then(() => { toast('密码已重置为 123456'); });
// }

/* 保存修改 */
function saveUser(){
    const user = {
        id:       document.getElementById('euId').textContent,
        role:     document.getElementById('euRole').value,
        phone:    document.getElementById('euPhone').value.trim(),
        email:    document.getElementById('euEmail').value.trim(),
        status:   document.getElementById('euStatus').value
    };
    request('/user/user/update', {method:'POST', body:user})
        .then(() => { toast('保存成功'); closeEditUser(); loadUsers(); });
}



/* 一键切换状态（禁用/启用） */
function toggleUserStatus(id, currStatus){
    const newStatus = currStatus === 1 ? 0 : 1;
    request(`/user/user/toggleStatus?id=${id}`, {method:'POST'}) // ← 拼 URL
        .then(() => {
            toast(newStatus === 1 ? '已启用' : '已禁用');
            loadUsers();           // 刷新列表
        });
}

/* 弹窗里一键重置密码 */
function resetPassword(){
    const id = document.getElementById('euId').textContent;
    if(!confirm('确定重置为默认密码 123456 ？')) return;
    request(`/user/user/resetPwd?id=${id}`, {method:'POST'})   // ← 拼 URL
        .then(() => toast('密码已重置为 123456'));
}



/* ===== 新增自习室弹窗控制 ===== */
function showAddRoomModal() {
    // 清空弹窗表单
    document.getElementById('addRoomName').value = '';
    document.getElementById('addLocation').value = '';
    document.getElementById('addTotalSeats').value = '';
    document.getElementById('addOpenTime').value = '';
    document.getElementById('addCloseTime').value = '';
    document.getElementById('addStatus').value = '1';
    document.getElementById('addRemark').value = '';
    // 显示弹窗（与编辑弹窗统一用flex）
    document.getElementById('addRoomModal').style.display = 'flex';
}
function hideAddRoomModal() {
    document.getElementById('addRoomModal').style.display = 'none';
}
/* ===== 新增自习室提交 ===== */
function addRoom() {
    // 收集表单数据
    const room = {
        roomName: document.getElementById('addRoomName').value.trim(),
        location: document.getElementById('addLocation').value.trim(),
        totalSeats: parseInt(document.getElementById('addTotalSeats').value),
        openTime: document.getElementById('addOpenTime').value,
        closeTime: document.getElementById('addCloseTime').value,
        status: parseInt(document.getElementById('addStatus').value),
        remark: document.getElementById('addRemark').value.trim()
    };

    // 表单验证
    if (!room.roomName) {
        toast('自习室名称不能为空');
        return;
    }
    if (!room.location) {
        toast('自习室位置不能为空');
        return;
    }
    if (isNaN(room.totalSeats) || room.totalSeats < 1) {
        toast('请输入有效的座位数（≥1）');
        return;
    }
    if (!room.openTime || !room.closeTime) {
        toast('请填写开放/关闭时间');
        return;
    }

    // 调用新增接口
    request('/api/room/add', {method:'POST', body:room})
        .then(() => {
            toast('新增自习室成功');
            hideAddRoomModal();
            loadRooms(); // 刷新列表
        })
        .catch(err => {
            toast('新增失败：' + err.message);
            console.error('新增自习室错误', err);
        });
}



/* ===== 打开编辑弹窗（回显）====== */
function editRoom(id){
    request(`/api/room/${id}`).then(r => {
        document.getElementById('erId').textContent      = r.id;
        document.getElementById('erName').value          = r.roomName;
        document.getElementById('erLocation').value      = r.location;
        document.getElementById('erTotalSeats').value    = r.totalSeats;
        document.getElementById('erOpenTime').value      = r.openTime;
        document.getElementById('erCloseTime').value     = r.closeTime;
        document.getElementById('erStatus').value        = r.status;
        document.getElementById('erRemark').value        = r.remark || '';
        document.getElementById('editRoomModal').style.display = 'flex';
    });
}
function closeEditRoom(){
    document.getElementById('editRoomModal').style.display = 'none';
}


/* ===== 保存编辑（含状态）====== */
function saveRoom(){
    const room = {
        id:          document.getElementById('erId').textContent,
        roomName:    document.getElementById('erName').value.trim(),
        location:    document.getElementById('erLocation').value.trim(),
        totalSeats:  parseInt(document.getElementById('erTotalSeats').value),
        openTime:    document.getElementById('erOpenTime').value,
        closeTime:   document.getElementById('erCloseTime').value,
        status:      parseInt(document.getElementById('erStatus').value),
        remark:      document.getElementById('erRemark').value.trim()
    };
    request('/api/room/update', {method:'POST', body:room})
        .then(() => { toast('保存成功'); closeEditRoom(); loadRooms(); });
}

/* ===== 一键切换状态（关闭↔开放）====== */
function toggleRoomStatus(id){
    request(`/api/room/toggleStatus?id=${id}`, {method:'POST'})
        .then(() => { toast('状态已切换'); loadRooms(); });
}

/* ===== 自习室管理：首次进入加载全部 ===== */
function loadRooms(){
    request('/api/admin/allRooms').then(list => {
        const box = document.getElementById('roomTableBody');
        box.innerHTML = '';
        list.forEach(r => {
            const isOpen = r.status === 1;
            box.insertAdjacentHTML('beforeend', `
                <tr>
                    <td>${r.id}</td>
                    <td>${r.roomName}</td>
                    <td>${r.location}</td>
                    <td>${r.totalSeats}</td>
                    <td>${r.openTime} ~ ${r.closeTime}</td>
                    <td><span class="status-tag ${isOpen?'open':'close'}">${isOpen?'开放':'维护中'}</span></td>
                    <td>
                        <button class="btn-edit" onclick="editRoom(${r.id})">编辑</button>
                        <button class="btn-delete" onclick="toggleRoomStatus(${r.id})">
                            ${isOpen?'关闭':'开放'}
                        </button>
                    </td>
                </tr>`);
        });
    });
}

// 菜单切换时加载自习室列表（保留原有逻辑）
menuItems.forEach(item => {
    item.addEventListener('click', function () {
        const targetId = this.getAttribute('data-target');
        if (targetId === 'room-manage') {
            loadRooms();
        }
    });
});


// 首次加载自习室列表（保留原有逻辑）
document.addEventListener('DOMContentLoaded', () => {
    loadRooms();
});











/* ===== 预约审核：加载全部记录 ===== */
/* 管理端：加载全部预约记录 */
function loadAllAudit(){
    request('/api/admin/allReservations').then(list=>{
        const box=document.getElementById('auditList');
        box.innerHTML='';
        list.forEach(v=> box.insertAdjacentHTML('beforeend', auditRow(v)) );
    });
}
/* 单行模板 */
function auditRow(v){
    const {id,username,roomName,seatNo,reserveDate,startTime,endTime,auditStatus}=v;
    const statusTag=auditStatusTag(auditStatus);
    const ops=auditOps(id,auditStatus);
    return `<tr>
    <td>${id}</td><td>${username}</td><td>${roomName}</td><td>${seatNo}</td>
    <td>${reserveDate}</td><td>${startTime}~${endTime}</td>
    <td>${statusTag}</td><td>${ops}</td>
  </tr>`;
}
/* 状态标签 & 操作按钮 */
function auditStatusTag(s){
    const map={1:'待审核',2:'已通过',3:'已驳回',4:'已取消'};
    const cls={1:'pending',2:'passed',3:'rejected',4:'canceled'};
    return `<span class="status-tag ${cls[s]}">${map[s]}</span>`;
}
function auditOps(id,status){
    if(status===1){
        return `<div class="btn-group-row">
              <button class="btn-pass" onclick="auditPass(${id})">通过</button>
              <button class="btn-reject" onclick="auditReject(${id})">驳回</button>
            </div>`;
    }
    if(status===2){
        return `<div class="btn-group-row">
              <button class="btn-edit" onclick="openDetail(${id})">查看详情</button>
              <button class="btn-delete" onclick="auditCancel(${id})">取消预约</button>
            </div>`;
    }
    if(status===3){
        return `<div class="btn-group-row">
              <button class="btn-edit" onclick="openDetail(${id})">查看详情</button>
              <button class="btn-reset" onclick="reAudit(${id})">重新审核</button>
            </div>`;
    }
    if(status===4){
        return `<button class="btn-edit" onclick="openDetail(${id})">查看详情</button>`;
    }
    return '';
}
/* 通过 / 驳回 / 取消 / 重新审核 */
function auditPass(id){
    if(!confirm('确认通过？'))return;
    request(`/api/admin/auditPass?id=${id}`,{method:'POST'}).then(()=>{toast('已通过');loadAllAudit();});
}
function auditReject(id){
    if(!confirm('确认驳回？'))return;
    request(`/api/admin/auditReject?id=${id}`,{method:'POST'}).then(()=>{toast('已驳回');loadAllAudit();});
}
function auditCancel(id){
    if(!confirm('确认取消？'))return;
    request(`/api/admin/cancelReserve?id=${id}`,{method:'POST'}).then(()=>{toast('已取消');loadAllAudit();});
}
function reAudit(id){
    if(!confirm('重新变为待审核？'))return;
    request(`/api/admin/reAudit?id=${id}`,{method:'POST'}).then(()=>{toast('已重新待审');loadAllAudit();});
}

/* 详情弹窗 */
function openDetail(id){
    request(`/api/admin/auditDetail?id=${id}`).then(v=>{
        document.getElementById('dId').textContent=v.id;
        document.getElementById('dUserNo').textContent=v.userNo;
        document.getElementById('dUsername').textContent=v.username;
        document.getElementById('dRoom').textContent=v.roomName;
        document.getElementById('dSeat').textContent=v.seatNo;
        document.getElementById('dTime').textContent=`${v.reserveDate} ${v.startTime}~${v.endTime}`;
        document.getElementById('dStatus').textContent={1:'待审核',2:'已通过',3:'已驳回',4:'已取消'}[v.auditStatus];
        document.getElementById('detailModal').style.display='flex';
    });
}
function closeDetail(){
    document.getElementById('detailModal').style.display='none';
}

/* 进入审核页自动加载 */
document.addEventListener('DOMContentLoaded',()=>{
    loadAllAudit();
});

/* ========== 批量 + 搜索 ========== */
let auditRaw = []; // 保存原始全部数据

function loadAllAudit() {
    request('/api/admin/allReservations').then(list => {
        auditRaw = list; // 缓存
        renderAudit(list);
    });
}

/* 渲染 + 筛选 */
function renderAudit(data) {
    const kw = document.getElementById('auditKw').value.trim().toLowerCase();
    const st = document.getElementById('auditStatusFilter').value;
    const filt = data.filter(v => {
        const m = kw === '' || v.username.toLowerCase().includes(kw) ||
            v.roomName.toLowerCase().includes(kw) ||
            String(v.id).includes(kw);
        const s = st === '' || v.auditStatus === Number(st);
        return m && s;
    });

    const box = document.getElementById('auditList');
    box.innerHTML = '';
    filt.forEach(v => box.insertAdjacentHTML('beforeend', auditRow(v)));
}

/* 搜索按钮 */
function searchAudit() {
    renderAudit(auditRaw);
}

/* 全选 / 取消全选 */
function toggleAll(src) {
    document.querySelectorAll('#auditList input[type=checkbox]').forEach(cb => cb.checked = src.checked);
}

/* 获取所有被选中的待审核ID */
function getCheckedPending() {
    return Array.from(document.querySelectorAll('#auditList input[type=checkbox]:checked'))
        .map(cb => Number(cb.value))
        .filter(id => {
            const r = auditRaw.find(i => i.id === id);
            return r && r.auditStatus === 1;
        });
}

/* 批量通过 */
function batchPass() {
    const ids = getCheckedPending();
    if (ids.length === 0) { toast('请先选择待审核记录'); return; }
    if (!confirm(`确定批量通过 ${ids.length} 条预约？`)) return;
    Promise.all(ids.map(id => request(`/api/admin/auditPass?id=${id}`, { method: 'POST' })))
        .then(() => { toast('批量通过成功'); loadAllAudit(); });
}

/* 批量驳回 */
function batchReject() {
    const ids = getCheckedPending();
    if (ids.length === 0) { toast('请先选择待审核记录'); return; }
    if (!confirm(`确定批量驳回 ${ids.length} 条预约？`)) return;
    Promise.all(ids.map(id => request(`/api/admin/auditReject?id=${id}`, { method: 'POST' })))
        .then(() => { toast('批量驳回成功'); loadAllAudit(); });
}

/* 单条渲染（加 checkbox） */
function auditRow(v) {
    const {id, username, roomName, seatNo, reserveDate, startTime, endTime, auditStatus} = v;
    const statusTag = auditStatusTag(auditStatus);
    const ops = auditOps(id, auditStatus);
    return `<tr>
    <td><input type="checkbox" value="${id}"></td>
    <td>${id}</td><td>${username}</td><td>${roomName}</td><td>${seatNo}</td>
    <td>${reserveDate}</td><td>${startTime}~${endTime}</td>
    <td>${statusTag}</td><td>${ops}</td>
  </tr>`;
}

/* 进入页面自动加载 */
document.addEventListener('DOMContentLoaded', () => {
    loadAllAudit();
});

/* 导出当前表格为 Excel */
function exportAuditExcel() {
    /* 1. 收集当前 tbody 里可见行 */
    const rows = Array.from(document.querySelectorAll('#auditList tr'));
    if (rows.length === 0) { toast('当前无数据可导出'); return; }

    /* 2. 构造表头 */
    const head = [
        ['预约ID', '用户编号', '用户名', '自习室', '座位号',
            '预约日期', '预约时段', '审核状态']
    ];

    /* 3. 逐行提取文本（跳过 checkbox 列） */
    const body = rows.map(tr => {
        const td = tr.querySelectorAll('td');
        return [
            td[1].textContent,  // 预约ID
            td[2].textContent,  // 用户名
            td[3].textContent,  // 自习室
            td[4].textContent,  // 座位号
            td[5].textContent,  // 预约日期
            td[6].textContent,  // 预约时段
            td[7].textContent   // 审核状态
        ];
    });

    /* 4. 合并表头+数据 */
    const sheet = XLSX.utils.aoa_to_workbook(head.concat(body));

    /* 5. 下载文件 */
    const fileName = `预约审核列表_${
        new Date().toLocaleString('zh-CN',{hour12:false})
            .replace(/[/:]/g,'-')
    }.xlsx`;
    XLSX.writeFile(sheet, fileName);
}

/* ========== 搜索 ========== */
function searchUser(){
    const kw  = document.getElementById('userKw').value.trim();
    const role= document.getElementById('userRoleFilter').value;
    const status=document.getElementById('userStatusFilter').value;
    const url = `/user/users/search2?kw=${kw}&role=${role}&status=${status}`;
    request(url).then(list=>{
        const box=document.getElementById('userTableBody');
        box.innerHTML='';
        list.forEach(u=>box.insertAdjacentHTML('beforeend',userRow(u)));
    });
}

/* 单行模板（复用） */
function userRow(u){
    return `
  <tr>
    <td>${u.id}</td>
    <td>${u.userNo}</td>
    <td>${u.username}</td>
    <td>${u.role===1?'学生':'管理员'}</td>
    <td>${u.phone||'-'}</td>
    <td>${u.status===1?'正常':'禁用'}</td>
    <td>
      <button class="btn-edit" onclick="editUser(${u.id})">编辑</button>
      <button class="btn-delete" onclick="toggleUserStatus(${u.id},${u.status})">${u.status===1?'禁用':'启用'}</button>
    </td>
  </tr>`;
}

/* ========== 新增用户 ========== */
function openAddUserModal(){
    document.getElementById('addUserModal').style.display='flex';
}
function closeAddUserModal(){
    document.getElementById('addUserModal').style.display='none';
    ['addUserNo','addUsername','addPhone','addEmail'].forEach(id=>document.getElementById(id).value='');
}

function saveNewUser(){
    const user={
        userNo : document.getElementById('addUserNo').value.trim(),
        username:document.getElementById('addUsername').value.trim(),
        password:'123456',
        role:document.getElementById('addRole').value,
        phone:document.getElementById('addPhone').value.trim(),
        email:document.getElementById('addEmail').value.trim(),
        status:1
    };
    if(!user.userNo||!user.username){ toast('编号和姓名不能为空');return; }
    request('/user/user/add',{method:'POST',body:user})
        .then(()=>{ toast('新增成功'); closeAddUserModal(); searchUser(); });
}

/* ===== 自习室搜索（修复：支持名称/位置/状态筛选） ===== */
function searchRoom(){
    // 1. 获取搜索框和状态筛选的值
    const kw = document.getElementById('roomKw').value.trim();
    const status = document.getElementById('roomStatusFilter').value;

    // 2. 拼接请求URL（匹配后端接口/api/admin/rooms/search）
    const url = `/api/admin/rooms/search?kw=${encodeURIComponent(kw)}&status=${status}`;

    // 3. 调用接口并渲染列表
    request(url).then(list=>{
        const box = document.getElementById('roomTableBody');
        box.innerHTML = '';
        if(list.length === 0){
            box.innerHTML = '<tr><td colspan="7" style="text-align:center; color:#9c27b0;">暂无匹配的自习室</td></tr>';
            return;
        }
        list.forEach(r=>{
            const isOpen = r.status === 1;
            box.insertAdjacentHTML('beforeend', `
              <tr>
                <td>${r.id}</td>
                <td>${r.roomName}</td>
                <td>${r.location}</td>
                <td>${r.totalSeats}</td>
                <td>${r.openTime} ~ ${r.closeTime}</td>
                <td><span class="status-tag ${isOpen?'open':'close'}">${isOpen?'开放':'维护中'}</span></td>
                <td>
                  <button class="btn-edit" onclick="editRoom(${r.id})">编辑</button>
                  <button class="btn-delete" onclick="toggleRoomStatus(${r.id})">${isOpen?'关闭':'开放'}</button>
                </td>
              </tr>`);
        });
    }).catch(err => {
        toast('搜索失败，请重试');
        console.error('自习室搜索错误：', err);
    });
}