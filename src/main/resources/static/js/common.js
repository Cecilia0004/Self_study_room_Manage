// 统一 fetch 封装 + toast + confirm
const BASE_URL='http://localhost:8080';

function request(url,option={}){
    const ops={
        credentials:'include',
        headers:{
            'Content-Type':'application/json',
            'Accept':'application/json'
        },
        ...option
    };
    if(ops.body && typeof ops.body === 'object') ops.body=JSON.stringify(ops.body);
    return fetch(BASE_URL+url,ops)
        .then(r=>{
            if(!r.ok) throw new Error(`请求失败 ${r.status}`);
            return r.json();
        });
}

function toast(msg,color='#81c784'){
    const dom=document.createElement('div');
    dom.style.cssText=`position:fixed;top:20px;left:50%;transform:translateX(-50%);
    background:${color};color:#fff;padding:8px 16px;border-radius:4px;z-index:9999`;
    dom.textContent=msg;
    document.body.appendChild(dom);
    setTimeout(()=>dom.remove(),1500);
}

function confirmModal(msg){
    return new Promise(res=>{
        const d=confirm(msg);
        res(d);
    });
}