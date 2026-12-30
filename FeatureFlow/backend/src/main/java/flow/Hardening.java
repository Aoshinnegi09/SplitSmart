package flow;

import java.io.IOException;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@Order(-110)
class Hardening extends OncePerRequestFilter {
    @Override protected void doFilterInternal(HttpServletRequest request,HttpServletResponse response,FilterChain chain)
            throws IOException,ServletException {
        response.setHeader("X-Request-ID",java.util.UUID.randomUUID().toString());
        response.setHeader("Content-Security-Policy","default-src 'none'; frame-ancestors 'none'");
        response.setHeader("Referrer-Policy","no-referrer");
        if(request.getRequestURI().startsWith("/api/")){
            long size=request.getContentLengthLong();
            if(size>262144){response.setStatus(413);return;}
            if(size<0&&request.getHeader("Transfer-Encoding")!=null){response.setStatus(411);return;}
            if(request.getContentType()!=null&&request.getContentType().toLowerCase(java.util.Locale.ROOT).startsWith("multipart/")){
                response.setStatus(415);return;
            }
        }
        chain.doFilter(request,response);
    }
}
