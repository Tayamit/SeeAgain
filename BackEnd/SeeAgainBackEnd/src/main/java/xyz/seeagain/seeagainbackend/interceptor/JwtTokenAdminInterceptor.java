package xyz.seeagain.seeagainbackend.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;
import xyz.seeagain.seeagainbackend.common.constant.JwtClaimsConstant;
import xyz.seeagain.seeagainbackend.common.constant.MessageConstant;
import xyz.seeagain.seeagainbackend.common.context.BaseContext;
import xyz.seeagain.seeagainbackend.common.properties.JwtProperties;
import xyz.seeagain.seeagainbackend.common.result.Result;
import xyz.seeagain.seeagainbackend.common.utils.JwtUtil;

/**
 * 定义拦截器
 * @author : seeagain
 */
@Slf4j
@Component
public class JwtTokenAdminInterceptor implements HandlerInterceptor {

    @Autowired
    JwtProperties jwtProperties;

    @Override   // 在业务处理器处理请求之前被调用
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 1.获取请求的url
        String url = request.getRequestURL().toString();
        log.info("请求的url:{}",url);

        // 2.判断请求url中是否为登录url，登录url放行
        if (url.contains("login")) {
            log.info("登录请求，放行");
            return true;
        }

        // 3.从请求头中获取jwt令牌
        String jwt = request.getHeader(jwtProperties.getAdminTokenName());

        //4.判断jwt令牌是否为空
        if (jwt == null || jwt.equals("")) {
            log.info("请求头"+jwtProperties.getAdminTokenName()+"为空，非法访问");
            Result error = Result.error(MessageConstant.ADMIN_NOT_LOGIN);

            // 设置响应内容类型和字符编码
            response.setContentType("application/json;charset=UTF-8");

            //通过Jackson序列化为Json并返回给前端
            ObjectMapper objectMapper = new ObjectMapper();
            String json = objectMapper.writeValueAsString(error);
            response.getWriter().write(json);
            //拦截
            return false;
        }

        //5.jwt令牌不为空，解析令牌
        try {
            Claims claims = JwtUtil.parseJWT(jwtProperties.getAdminSecretKey(), jwt);
            Integer adminId = Integer.valueOf(claims.get(JwtClaimsConstant.ADMIN_ID).toString()); // 获取adminId
            log.info("当前登录的adminId为：{}",adminId);
            BaseContext.setCurrentId(adminId);          // 设置当前线程的adminId
            //6.放行
            log.info("令牌合法，放行");
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            log.info("令牌解析失败，非法访问");
            Result error = Result.error(MessageConstant.ADMIN_NOT_LOGIN);   // 返回错误信息
            //通过Jackson序列化为Json并返回给前端
            ObjectMapper objectMapper = new ObjectMapper();
            String json = objectMapper.writeValueAsString(error);
            response.getWriter().write(json);
            return false;
        }
    }

    @Override   // 在业务处理器处理请求执行完成后，生成视图之前执行
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) throws Exception {
        HandlerInterceptor.super.postHandle(request, response, handler, modelAndView);
    }

    @Override   // 在DispatcherServlet完全处理完请求后被调用
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        HandlerInterceptor.super.afterCompletion(request, response, handler, ex);
    }
}
