// JWT工具函数，用于验证token的有效性
export const jwtUtils = {
  // 解析JWT token
  parseToken: (token) => {
    try {
      if (!token) return null;
      
      // 移除Bearer前缀（如果存在）
      const cleanToken = token.startsWith('Bearer ') ? token.substring(7) : token;
      
      // JWT token由三部分组成，用.分隔
      const parts = cleanToken.split('.');
      if (parts.length !== 3) {
        console.error('Invalid token format');
        return null;
      }
      
      // 解码payload部分（第二部分）
      const payload = parts[1];
      // 添加必要的填充字符
      const base64 = payload.replace(/-/g, '+').replace(/_/g, '/');
      const jsonPayload = decodeURIComponent(atob(base64).split('').map(c => 
        '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2)
      ).join(''));
      
      return JSON.parse(jsonPayload);
    } catch (error) {
      console.error('Error parsing token:', error);
      return null;
    }
  },
  
  // 检查token是否过期
  isTokenExpired: (token) => {
    try {
      const decoded = jwtUtils.parseToken(token);
      if (!decoded || !decoded.exp) {
        return true; // 如果没有过期时间字段，认为已过期
      }
      
      // 将过期时间从秒转换为毫秒并与当前时间比较
      const currentTime = Date.now() / 1000;
      return decoded.exp < currentTime;
    } catch (error) {
      console.error('Error checking token expiration:', error);
      return true;
    }
  },
  
  // 检查token是否即将过期（在5分钟内）
  isTokenExpiringSoon: (token) => {
    try {
      const decoded = jwtUtils.parseToken(token);
      if (!decoded || !decoded.exp) {
        return true;
      }
      
      const fiveMinutesLater = (Date.now() / 1000) + 5 * 60; // 5分钟后
      return decoded.exp < fiveMinutesLater;
    } catch (error) {
      console.error('Error checking token expiration:', error);
      return true;
    }
  }
};