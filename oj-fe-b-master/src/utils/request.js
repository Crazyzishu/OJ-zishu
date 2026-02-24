import axios from 'axios'
import { getToken, removeToken } from './cookie'
import router from '@/router';

//不同的功能，通过axios请求的是不同接口的地址
//127.0.0.1:19090
axios.defaults.headers["Content-Type"] = "application/json;charset=utf-8";

const service = axios.create({
  baseURL:"/dev-api",
  timeout:5000,
})

//请求拦截器
service.interceptors.request.use(
  (config) => {
    if (getToken()) {
      config.headers["Authorization"] = "Bearer " + getToken();
    }
    return config;
  },
  (error) => {
    console.log(error)
    Promise.reject(error);
  }
);

//响应拦截器
service.interceptors.response.use(
  (res) => {  //res : 响应数据
    console.log('API响应:', res.config.url, res.data);
    // 未设置状态码则默认成功状态
    const code = res.data.code;
    const msg = res.data.msg;
    if (code === 3001) {
      // token过期或无效
      console.warn('Token已过期或无效，需要重新登录');
      ElMessage.error('登录已过期，请重新登录');
      removeToken();
      router.push('/oj/login');
      return Promise.reject(new Error('登录已过期'));
    } else if (code === 3000) {
      // 业务操作失败
      console.error('API调用失败:', res.config.url, res.data);
      // 特殊处理退出登录失败的情况
      if (res.config.url.includes('/logout')) {
        console.warn('退出登录接口调用失败，可能是因为token已失效');
        // 即使退出失败，也清除本地token并跳转
        removeToken();
        router.push('/oj/login');
        return Promise.resolve({code: 1000, msg: '退出成功'});
      }
      ElMessage.error(msg || '操作失败');
      return Promise.reject(new Error(msg || '操作失败'));
    } else if (code !== 1000) {
      console.error('API调用失败:', res.config.url, res.data);
      ElMessage.error(msg || '操作失败');
      return Promise.reject(new Error(msg || '操作失败'));
    } else {
      return Promise.resolve(res.data);
    }
  },
  (error) => {
    console.error('网络请求错误:', error.config?.url, error.message);
    if (error.response) {
      // 服务器返回错误状态码
      const status = error.response.status;
      let errorMsg = '网络请求失败';
      
      switch(status) {
        case 401:
          errorMsg = '未授权，请重新登录';
          removeToken();
          router.push('/oj/login');
          break;
        case 403:
          errorMsg = '拒绝访问';
          break;
        case 404:
          errorMsg = '请求地址不存在';
          break;
        case 500:
          errorMsg = '服务器内部错误';
          break;
        default:
          errorMsg = `请求失败 (${status})`;
      }
      
      ElMessage.error(errorMsg);
      return Promise.reject(new Error(errorMsg));
    } else if (error.request) {
      // 请求已发出但没有收到响应
      ElMessage.error('网络连接超时，请检查网络');
      return Promise.reject(new Error('网络连接超时'));
    } else {
      // 其他错误
      ElMessage.error('请求配置错误');
      return Promise.reject(new Error('请求配置错误'));
    }
  }
);

export default service

//http://localhost:5173/dev-api/sysUser/login

//同源策略

// 同源策略指的就是，浏览器出于安全考虑，实施的一种策略，即只允许来自同一源（即协议+域名+端口都相同）的请求访问资源。否则就会导致致跨域问题。

// 例如 http://xxxx.com -> https://xxxx.com 存在跨域 协议不同   http://xxxx.com -> http://xxxx.com

// 例如 127.x.x.x:8001 -> 127.x.x.x:8002 存在跨域 端口不同

// 例如 www.xxxx.com -> www.yyyy.com 存在跨域 域名不同

//前端（浏览器） ---》  代理服务器  ——》  后端