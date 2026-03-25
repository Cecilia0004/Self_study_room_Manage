// 菜单切换逻辑（无修改）
const menuItems = document.querySelectorAll('.side-menu .menu-item');
const contentSections = document.querySelectorAll('.content-section');

menuItems.forEach(item => {
    item.addEventListener('click', function() {
        menuItems.forEach(mi => mi.classList.remove('active'));
        this.classList.add('active');
        const targetId = this.getAttribute('data-target');
        contentSections.forEach(section => section.classList.remove('active'));
        document.getElementById(targetId).classList.add('active');
        // 切换到我的预约时加载数据
        if (targetId === 'my-reservation') {
            loadMyReservations();
        }
    });
});

// 初始化页面：加载自习室列表 + 设置预约日期最小值为今天
window.onload = function() {
    loadStudyRooms();
    // 设置预约日期最小为今天
    const today = new Date().toISOString().split('T')[0];
    document.getElementById('reserveDate').min = today;
    document.getElementById('reserveDate').value = today;
};

// 1. 加载自习室列表（适配数据库bigint类型）
function loadStudyRooms() {
    fetch('/api/getStudyRoomsWithRemainSeats')
        .then(response => response.json())
        .then(rooms => {
            const cardList = document.getElementById('roomCardList');
            cardList.innerHTML = '';

            rooms.forEach(room => {
                const roomName = room.roomName || '未知名称';
                const location = room.location || '未知位置';
                const totalSeats = room.totalSeats || 0;
                const availableSeats = room.availableSeats || 0;

                const card = document.createElement('div');
                card.className = 'card';
                card.innerHTML = `
            <h3>${roomName}</h3>
            <div class="location">位置：${location}</div>
            <p>剩余座位：${availableSeats}/${totalSeats}</p>
            <button onclick="openReserveModal(${room.id}, '${roomName}')">立即预约</button>
          `;
                cardList.appendChild(card);
            });
        })
        .catch(error => {
            console.error('加载自习室数据失败:', error);
            document.getElementById('roomCardList').innerHTML =
                '<div style="text-align:center;padding:40px;color:#7b1fa2;">加载失败，请刷新重试</div>';
        });
}

// 2. 打开预约弹窗
function openReserveModal(roomId, roomName) {
    // 设置弹窗标题和隐藏字段
    document.getElementById('modalRoomName').innerText = `${roomName} - 座位预约`;
    document.getElementById('roomId').value = roomId;
    // 清空选中的座位
    document.getElementById('selectedSeatId').value = '';
    document.getElementById('confirmReserveBtn').disabled = true;
    // 加载该自习室的座位列表
    loadSeatsByRoomId(roomId);
    // 显示弹窗
    document.getElementById('reserveModal').style.display = 'flex';
}

// 3. 关闭预约弹窗
function closeModal() {
    document.getElementById('reserveModal').style.display = 'none';
}

// 4. 加载指定自习室的座位列表（适配bigint类型）
function loadSeatsByRoomId(roomId) {
    fetch(`/api/getSeatsByRoomId?roomId=${roomId}`)
        .then(response => response.json())
        .then(seats => {
            const seatList = document.getElementById('seatList');
            seatList.innerHTML = '';

            seats.forEach(seat => {
                const seatItem = document.createElement('div');
                // 根据座位状态设置样式：status=0不可选，status=1可选
                const seatClass = seat.status === 0 ? 'seat-item unavailable' : 'seat-item available';
                seatItem.className = seatClass;
                seatItem.innerText = seat.seatNo;
                seatItem.setAttribute('data-seat-id', seat.id);

                // 只有可用座位可点击
                if (seat.status === 1) {
                    seatItem.onclick = function() {
                        // 取消其他座位选中状态
                        document.querySelectorAll('.seat-item.selected').forEach(item => {
                            item.classList.remove('selected');
                        });
                        // 选中当前座位
                        this.classList.add('selected');
                        document.getElementById('selectedSeatId').value = seat.id;
                        // 启用确认按钮
                        document.getElementById('confirmReserveBtn').disabled = false;
                    };
                }
                seatList.appendChild(seatItem);
            });
        })
        .catch(error => {
            console.error('加载座位列表失败:', error);
            document.getElementById('seatList').innerHTML = '<div style="color:#e57373;">加载座位失败</div>';
        });
}

// 5. 提交预约请求（新增：预约成功后重新加载自习室列表）
function submitReservation() {
    const reservationData = {
        userId: Number(document.getElementById('userId').value),
        roomId: Number(document.getElementById('roomId').value),
        seatId: Number(document.getElementById('selectedSeatId').value),
        reserveDate: document.getElementById('reserveDate').value,
        startTime: document.getElementById('startTime').value,
        endTime: document.getElementById('endTime').value,
        reserveStatus: 1
    };

    fetch('/api/submitReservation', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        },
        body: JSON.stringify(reservationData)
    })
        .then(response => response.json())
        .then(result => {
            if (result.success) {
                alert('预约成功！');
                closeModal();
                loadMyReservations();
                // 核心新增：重新加载自习室列表，更新availableSeats
                loadStudyRooms();
            } else {
                alert('预约失败：' + result.message);
            }
        })
        .catch(error => {
            console.error('提交预约失败:', error);
            alert('预约失败，请重试');
        });
}

// 6. 加载我的预约记录（适配bigint类型）
function loadMyReservations() {
    const userId = document.getElementById('userId').value;
    const userNo = document.getElementById('userNo').innerText;
    const username = document.getElementById('username').innerText;
    fetch(`/api/getMyReservations?userId=${userId}`)
        .then(response => response.json())
        .then(reservations => {
            const reservationList = document.getElementById('myReservationList');
            reservationList.innerHTML = '';

            if (reservations.length === 0) {
                reservationList.innerHTML = `
            <tr>
              <td colspan="7" style="text-align:center; color:#999;">暂无预约记录</td>
            </tr>
          `;
                return;
            }

            reservations.forEach(res => {
                // 状态标签样式（严格匹配你的5种状态）
                let statusTag = '';
                let statusText = '';
                switch (res.reserveStatus) {
                    case 1:
                        statusTag = '<span class="status-tag pending">待签到</span>';
                        statusText = '待签到';
                        break;
                    case 2:
                        statusTag = '<span class="status-tag checked">已签到</span>';
                        statusText = '已签到';
                        break;
                    case 3:
                        statusTag = '<span class="status-tag canceled">已取消</span>';
                        statusText = '已取消';
                        break;
                    case 4:
                        statusTag = '<span class="status-tag completed">已完成</span>';
                        statusText = '已完成';
                        break;
                    case 5:
                        statusTag = '<span class="status-tag violation">违约</span>';
                        statusText = '违约';
                        break;
                    default:
                        statusTag = '<span class="status-tag">未知</span>';
                        statusText = '未知';
                }

                // 操作按钮（严格匹配你的要求）
                let operateBtn = '';
                if (res.reserveStatus === 1) { // 待签到：仅显示“签到”
                    operateBtn = `<button style="background:#81c784; border:none; border-radius:6px; padding:5px 10px; color:white; cursor:pointer; font-size:12px;" onclick="signIn(${res.id})">签到</button>`;
                } else if (res.reserveStatus === 2) { // 已签到：仅显示“签退”
                    operateBtn = `<button style="background:#e57373; border:none; border-radius:6px; padding:5px 10px; color:white; cursor:pointer; font-size:12px;" onclick="signOut(${res.id})">签退</button>`;
                } else { // 其他状态：仅显示“查看详情”
                    operateBtn = `<button style="background:#9575cd; border:none; border-radius:6px; padding:5px 10px; color:white; cursor:pointer; font-size:12px;" onclick="openDetailModal('${userNo}', '${username}', '${res.roomName}', '${res.seatNo}', '${res.reserveDate}', '${res.startTime}-${res.endTime}', '${statusText}')">查看详情</button>`;
                }

                const tr = document.createElement('tr');
                tr.innerHTML = `
            <td>${res.id}</td>
            <td>${res.roomName}</td>
            <td>${res.seatNo}</td>
            <td>${res.reserveDate}</td>
            <td>${res.startTime}-${res.endTime}</td>
            <td>${statusTag}</td>
            <td>${operateBtn}</td>
          `;
                reservationList.appendChild(tr);
            });
        })
        .catch(error => {
            console.error('加载我的预约失败:', error);
            document.getElementById('myReservationList').innerHTML = `
          <tr>
            <td colspan="7" style="text-align:center; color:#e57373;">加载预约记录失败</td>
          </tr>
        `;
        });
}

// 7. 取消预约（新增：取消成功后重新加载自习室列表）
function cancelReservation(reserveId) {
    if (confirm('确定要取消该预约吗？')) {
        fetch(`/api/cancelReservation?reserveId=${reserveId}`, {
            method: 'POST'
        })
            .then(response => response.json())
            .then(result => {
                if (result.success) {
                    alert('取消成功！');
                    loadMyReservations();
                    // 核心新增：重新加载自习室列表，更新availableSeats
                    loadStudyRooms();
                } else {
                    alert('取消失败：' + result.message);
                }
            })
            .catch(error => {
                console.error('取消预约失败:', error);
                alert('取消失败，请重试');
            });
    }
}

// 新增：签到功能（状态改为2-已签到）
function signIn(reserveId) {
    fetch(`/api/signIn?reserveId=${reserveId}`, {
        method: 'POST'
    })
        .then(response => response.json())
        .then(result => {
            if (result.success) {
                alert('签到成功！');
                loadMyReservations();
            } else {
                alert('签到失败：' + result.message);
            }
        })
        .catch(error => {
            console.error('签到失败:', error);
            alert('签到失败，请重试');
        });
}

// 新增：签退功能（状态改为4-已完成）
function signOut(reserveId) {
    fetch(`/api/signOut?reserveId=${reserveId}`, {
        method: 'POST'
    })
        .then(response => response.json())
        .then(result => {
            if (result.success) {
                alert('签退成功！');
                loadMyReservations();
                // 签退后解锁座位
                loadStudyRooms();
            } else {
                alert('签退失败：' + result.message);
            }
        })
        .catch(error => {
            console.error('签退失败:', error);
            alert('签退失败，请重试');
        });
}

// 新增：打开详情弹窗
function openDetailModal(userNo, username, roomName, seatNo, reserveDate, timeRange, status) {
    document.getElementById('detailUserNo').innerText = userNo;
    document.getElementById('detailUsername').innerText = username;
    document.getElementById('detailRoomName').innerText = roomName;
    document.getElementById('detailSeatNo').innerText = seatNo;
    document.getElementById('detailReserveDate').innerText = reserveDate;
    document.getElementById('detailTimeRange').innerText = timeRange;
    document.getElementById('detailStatus').innerText = status;
    document.getElementById('detailModal').style.display = 'flex';
}

// 新增：关闭详情弹窗
function closeDetailModal() {
    document.getElementById('detailModal').style.display = 'none';
}

function saveUserInfo() {
    // 1. 获取表单数据
    const oldPwd = document.getElementById('oldPwd').value;
    const newPwd = document.getElementById('newPwd').value;
    const confirmPwd = document.getElementById('confirmPwd').value;
    const phone = document.getElementById('phone').value;
    const email = document.getElementById('email').value;
    const userId = document.getElementById('userId').value; // 从隐藏字段获取当前用户ID

    // 2. 表单验证
    if (oldPwd === '') {
        alert('请输入原密码！');
        return;
    }
    if (newPwd === '') {
        alert('请输入新密码！');
        return;
    }
    if (newPwd !== confirmPwd) {
        alert('两次输入的新密码不一致！');
        return;
    }
    if (newPwd.length < 6) {
        alert('新密码长度不能少于6位！');
        return;
    }

    // 3. 构造请求数据
    const userData = {
        userId: Number(userId),
        oldPwd: oldPwd,
        newPwd: newPwd,
        phone: phone,
        email: email
    };

    // 4. 提交修改请求
    fetch('/api/updateUserInfo', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        },
        body: JSON.stringify(userData)
    })
        .then(response => response.json())
        .then(result => {
            if (result.success) {
                // 5. 修改成功：提示并跳转登录页（替换原有逻辑，新增用户编号参数）
                const userNo = document.getElementById('userNo').value; // 获取用户编号
                alert('密码修改成功！请使用新密码重新登录。');
                // 跳转登录页并携带用户编号参数（encodeURIComponent处理特殊字符）
                window.location.href = `/login.html?userNo=${encodeURIComponent(userNo)}`;
            } else {
                alert('修改失败：' + result.message);
            }
        })
        .catch(error => {
            console.error('修改信息失败:', error);
            alert('修改失败，请重试！');
        });
}