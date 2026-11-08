package shopapi.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.method.HandlerMethod;
import shopapi.annotation.Authorized;
import shopapi.service.AuthGrpcClient;

import io.grpc.Status;
import io.grpc.StatusRuntimeException;

@Component
public class AuthorizedInterceptor implements HandlerInterceptor {

    private final AuthGrpcClient authGrpcClient;

    public AuthorizedInterceptor(AuthGrpcClient authGrpcClient) {
        this.authGrpcClient = authGrpcClient;
    }

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler) {

        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        boolean authorized =
                handlerMethod.hasMethodAnnotation(Authorized.class)
                        || handlerMethod.getBeanType().isAnnotationPresent(Authorized.class);

        if (!authorized) {
            return true;
        }

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null
                || !authHeader.startsWith("Bearer ")
                || authHeader.substring(7).isBlank()) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return false;
        }

        String token = authHeader.substring(7);

        try {
            var tokenResponse = authGrpcClient.validateToken(token);

            if (!tokenResponse.getValid()) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return false;
            }

            request.setAttribute("userId", tokenResponse.getUserId());

            return true;
        } catch (StatusRuntimeException exception) {
            if (exception.getStatus().getCode() == Status.Code.UNAVAILABLE) {
                response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            } else {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            }

            return false;
        }
    }
}