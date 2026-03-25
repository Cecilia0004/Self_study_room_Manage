
    // 登录类型标识（默认用户）
    let loginRole = "user";
    const userType = document.getElementById("userType");
    const adminType = document.getElementById("adminType");

    // 绑定登录类型选择事件
    userType.addEventListener("click", function() {
    loginRole = "user";
    userType.classList.add("active");
    adminType.classList.remove("active");
});

    adminType.addEventListener("click", function() {
    loginRole = "admin";
    adminType.classList.add("active");
    userType.classList.remove("active");
});

    // 核心登录方法
    function login() {
    // 1. 获取输入框值（修复：绑定正确的输入框ID）
    let userNo = document.getElementById("userNoInput").value.trim();
    let password = document.getElementById("passwordInput").value.trim();
    const msgDom = document.getElementById("msg");

    // 2. 严格空值校验
    if (!userNo) {
    msgDom.style.color = "#e57373";
    msgDom.innerText = "请输入账号！";
    return;
}
    if (!password) {
    msgDom.style.color = "#e57373";
    msgDom.innerText = "请输入密码！";
    return;
}

    // 3. 发送登录请求（增加超时、跨域处理）
    fetch('http://localhost:8080/user/login', {
    method: 'POST',
    headers: {
    'Content-Type': 'application/json',
    'Accept': 'application/json'
},
    credentials: 'include', // 关键：携带Session（解决登录状态丢失）
    body: JSON.stringify({
    userNo: userNo,
    password: password,
    role: loginRole
}),
    timeout: 5000 // 超时时间5秒
})
    .then(response => {
    // 处理HTTP状态码异常
    if (!response.ok) {
    throw new Error(`请求失败：${response.status}`);
}
    return response.json();
})
    .then(data => {
    // 4. 处理后端返回结果
    if (data.code === 200) {
    msgDom.style.color = "#81c784";
    msgDom.innerText = `登录成功！欢迎${data.data.username}`;

    // 延迟跳转（提升体验）
    setTimeout(() => {
    if (loginRole === "user") {
    window.location.href = "/page/user";
} else {
    window.location.href = "/page/admin";
}
}, 1000);
} else {
    msgDom.style.color = "#e57373";
    msgDom.innerText = data.msg || "登录失败，请重试";
}
})
    .catch(error => {
    // 5. 处理网络/超时错误
    msgDom.style.color = "#e57373";
    if (error.message.includes("timeout")) {
    msgDom.innerText = "请求超时，请检查网络";
} else if (error.message.includes("404")) {
    msgDom.innerText = "接口不存在，请检查后端地址";
} else if (error.message.includes("403")) {
    msgDom.innerText = "权限不足，被Spring Security拦截";
} else {
    msgDom.innerText = "网络错误，请重试";
}
    console.error("登录请求异常：", error);
});
}
