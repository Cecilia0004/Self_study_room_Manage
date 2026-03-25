// 角色标识（1-学生 2-管理员，默认学生）
let role = 1;
const studentRole = document.getElementById("studentRole");
const adminRole = document.getElementById("adminRole");

// 绑定角色选择事件
studentRole.addEventListener("click", function() {
    role = 1;
    studentRole.classList.add("active");
    adminRole.classList.remove("active");
});

adminRole.addEventListener("click", function() {
    role = 2;
    adminRole.classList.add("active");
    studentRole.classList.remove("active");
});

// 核心注册方法
function register() {
    // 1. 获取输入值
    const userNo = document.getElementById("userNoInput").value.trim();
    const username = document.getElementById("usernameInput").value.trim();
    const password = document.getElementById("passwordInput").value.trim();
    const confirmPwd = document.getElementById("confirmPwdInput").value.trim();
    const phone = document.getElementById("phoneInput").value.trim();
    const email = document.getElementById("emailInput").value.trim();
    const msgDom = document.getElementById("msg");

    // 2. 表单验证
    if (!userNo) {
        msgDom.style.color = "#e57373";
        msgDom.innerText = "请输入用户编号！";
        return;
    }
    if (!username) {
        msgDom.style.color = "#e57373";
        msgDom.innerText = "请输入用户名！";
        return;
    }
    if (!password) {
        msgDom.style.color = "#e57373";
        msgDom.innerText = "请输入密码！";
        return;
    }
    if (password.length < 6) {
        msgDom.style.color = "#e57373";
        msgDom.innerText = "密码长度不能少于6位！";
        return;
    }
    if (password !== confirmPwd) {
        msgDom.style.color = "#e57373";
        msgDom.innerText = "两次输入的密码不一致！";
        return;
    }

    // 3. 构造请求数据
    const registerData = {
        userNo: userNo,
        username: username,
        password: password,
        role: role,
        phone: phone || null,
        email: email || null
    };

    // 4. 发送注册请求
    fetch('http://localhost:8080/api/register', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'Accept': 'application/json'
        },
        body: JSON.stringify(registerData),
        timeout: 5000
    })
        .then(response => {
            if (!response.ok) {
                throw new Error(`请求失败：${response.status}`);
            }
            return response.json();
        })
        .then(data => {
            if (data.code === 200) {
                msgDom.style.color = "#81c784";
                msgDom.innerText = "注册成功！即将跳转到登录页...";
                // 跳转登录页
                setTimeout(() => {
                    window.location.href = '/page/login.html';
                }, 1200);
            } else {
                msgDom.style.color = "#e57373";
                msgDom.innerText = data.msg || "注册失败，请重试";
            }
        })
        .catch(error => {
            msgDom.style.color = "#e57373";
            if (error.message.includes("timeout")) {
                msgDom.innerText = "请求超时，请检查网络";
            } else if (error.message.includes("404")) {
                msgDom.innerText = "接口不存在，请检查后端地址";
            } else {
                msgDom.innerText = "网络错误，请重试";
            }
            console.error("注册请求异常：", error);
        });
}