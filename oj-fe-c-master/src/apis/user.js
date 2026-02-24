import service from "@/utils/request";

// 传统验证码相关接口
export function sendCodeService(params = {}) {
  return service({
    url: "/friend/user/sendCode",  // 修改为正确的friend模块路径
    method: "post",
    data: params,
  });
}

export function codeLoginService(params = {}) {
  return service({
    url: "/friend/user/code/login",  // 修改为正确的friend模块路径
    method: "post",
    data: params,
  });
}

// 号码认证服务相关接口（新增）
export function getPhoneAuthTokenService(params = {}) {
  return service({
    url: "/friend/user/phone/auth/token",  // 修改为正确的friend模块路径
    method: "post",
    data: params,
  });
}

export function verifyPhoneAuthService(params = {}) {
  return service({
    url: "/friend/user/phone/auth/verify",  // 修改为正确的friend模块路径
    method: "post",
    data: params,
  });
}

// 其他用户相关接口
export function logoutService() {
  return service({
    url: "/friend/user/logout",  // 修改为正确的friend模块路径
    method: "delete",
  });
}

export function getUserInfoService() {
  return service({
    url: "/friend/user/info",  // 修改为正确的friend模块路径
    method: "get",
  });
}

export function getUserDetailService(userId) {
  return service({
    url: "/friend/user/detail",  // 修改为正确的friend模块路径
    method: "get",
    params: { userId },
  });
}

export function editUserService(params = {}) {
  return service({
    url: "/friend/user/edit",  // 修改为正确的friend模块路径
    method: "put",
    data: params,
  });
}

export function updateHeadImageService(params = {}) {
  return service({
    url: "/friend/user/head-image/update",  // 修改为正确的friend模块路径
    method: "put",
    data: params,
  });
}

export function userSubmitService(params = {}) {
  return service({
    url: "/friend/user/question/rabbit/submit",  // 修改为正确的friend模块路径
    method: "post",
    data: params,
  });
}
