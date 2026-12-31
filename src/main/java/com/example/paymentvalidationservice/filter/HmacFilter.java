package com.example.paymentvalidationservice.filter;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.Collections;

import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StreamUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import com.example.paymentvalidationservice.dto.PaymentRequest;
import com.example.paymentvalidationservice.constant.ErrorCodeEnum;
import com.example.paymentvalidationservice.exception.ErrorResponse;
import com.example.paymentvalidationservice.service.interfaces.HmacSHA256;
import com.example.paymentvalidationservice.utils.JsonUtil;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@RequiredArgsConstructor
public class HmacFilter extends OncePerRequestFilter {

    private final HmacSHA256 hmacSHA256;
    private final ObjectMapper objectMapper;


    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        log.info(">> HmacFilter: Request URI: {}", request.getRequestURI());
        String hmacSignature = request.getHeader(ErrorCodeEnum.PAYMENT_SIGNATURE_HEADER);
        HttpServletRequest requestToContinue = request;
        boolean isVerified = true;

        if (HttpMethod.POST.matches(request.getMethod())) {
            if (hmacSignature == null) {
                writeErrorResponse(response, ErrorCodeEnum.MISSING_PAYMENT_SIGNATURE,
                        HttpServletResponse.SC_BAD_REQUEST);
                return;
            }

            CachedBodyRequest cachedRequest = new CachedBodyRequest(request);
            requestToContinue = cachedRequest;
               PaymentRequest paymentRequest = objectMapper.readValue(cachedRequest.getCachedBody(), PaymentRequest.class);

            try {
                String data = JsonUtil.compactJson(paymentRequest);
                log.info(">> HmacFilter: Data to be signed: {}", data);
                String generatedSignature = hmacSHA256.generateHmac(data, ErrorCodeEnum.HMAC_SECRET);
                log.info(">> HmacFilter: Generated signature: {}", generatedSignature);
                log.info(">> HmacFilter: Received signature: {}", hmacSignature);
                isVerified = hmacSHA256.isVerified(generatedSignature, hmacSignature);
            } catch (GeneralSecurityException ex) {
                throw new ServletException(ErrorCodeEnum.HMAC_VALIDATION_FAILED.getErrorMessage(), ex);
            }
        }

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                isVerified ? ErrorCodeEnum.VERIFIED_AUTHENTICATION : ErrorCodeEnum.UNVERIFIED_AUTHENTICATION,
                null,
                Collections.emptyList()
        );
        request.setAttribute("authentication", authentication);
        context.setAuthentication(authentication);

        SecurityContextHolder.setContext(context);

        if (isVerified) {
            log.info(">> HmacFilter: Signature verified, proceeding further");
            filterChain.doFilter(requestToContinue, response);
        } else {
            log.warn("HMAC signature verification failed");
            writeErrorResponse(response, ErrorCodeEnum.INVALID_PAYMENT_SIGNATURE,
                    HttpServletResponse.SC_UNAUTHORIZED);
        }

    }

    private void writeErrorResponse(HttpServletResponse response, ErrorCodeEnum error, int statusCode)
            throws IOException {
        response.setStatus(statusCode);
        response.setContentType(ErrorCodeEnum.APPLICATION_JSON);
        response.getWriter().write(objectMapper.writeValueAsString(new ErrorResponse(
                error.getErrorCode(),
                error.getErrorMessage(),
                statusCode)));
        response.getWriter().flush();
    }

    private static final class CachedBodyRequest extends HttpServletRequestWrapper {

        private final byte[] cachedBody;

        private CachedBodyRequest(HttpServletRequest request) throws IOException {
            super(request);
            cachedBody = StreamUtils.copyToByteArray(request.getInputStream());
        }

        private byte[] getCachedBody() {
            return cachedBody;
        }

        @Override
        public ServletInputStream getInputStream() {
            ByteArrayInputStream inputStream = new ByteArrayInputStream(cachedBody);
            return new ServletInputStream() {
                @Override
                public int read() {
                    return inputStream.read();
                }

                @Override
                public boolean isFinished() {
                    return inputStream.available() == 0;
                }

                @Override
                public boolean isReady() {
                    return true;
                }

                @Override
                public void setReadListener(ReadListener readListener) {
                    // Synchronous request processing does not require a listener.
                }
            };
        }

        @Override
        public java.io.BufferedReader getReader() throws IOException {
            return new java.io.BufferedReader(new java.io.InputStreamReader(getInputStream(),
                    getCharacterEncoding() == null ? java.nio.charset.StandardCharsets.UTF_8
                            : java.nio.charset.Charset.forName(getCharacterEncoding())));
        }
    }

}
