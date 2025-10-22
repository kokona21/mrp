package com.sxg.mrp.helper;

import com.fasterxml.jackson.core.type.TypeReference;
import com.sxg.mrp.helper.enums.DateHeader;
import com.sxg.mrp.utils.HttpUtils;
import com.sxg.mrp.utils.JsonUtils;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.codec.digest.HmacAlgorithms;
import org.apache.commons.codec.digest.HmacUtils;

import java.io.IOException;
import java.io.Serial;
import java.io.Serializable;
import java.net.URISyntaxException;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * 网关帮助类
 * @param name   网关用户名
 * @param secret 网关密钥
 * @param apiKey 网关apiKey
 * @author: jisai
 * @date: 2025/5/21 14:17
 */
public record GatewayHelper(String name, String secret, String apiKey, String address) {

    /**
     * 获取网关授权信息
     * @param dateHeader 日期头部名称 由于某些框架或者浏览器不允许使用date作为自定义请求头字段名，所以需要传入一个dateHeaderName作为替代
     * @return 授权信息
     */
    public GateWayAuthVO getAuth(DateHeader dateHeader) {
        //获取时间
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("EEE, dd MMM yyyy HH:mm:ss 'GMT'", Locale.ENGLISH);
        String date = dateTimeFormatter.format(ZonedDateTime.now(ZoneId.of("GMT")));
        String signature = "%s: %s\napikey: %s".formatted(dateHeader.getName(), date, apiKey);
        //    HMAC-SHA256加密
        byte[] signatureBytes = new HmacUtils(HmacAlgorithms.HMAC_SHA_256, secret).hmac(signature);
        String encodeString = Base64.getEncoder().encodeToString(signatureBytes);
        String authorizedString = "hmac username=\"%s\", algorithm=\"hmac-sha256\", headers=\"%s apikey\", signature=\"%s\"".formatted(name, dateHeader.getName(), encodeString);
        return new GateWayAuthVO(authorizedString, dateHeader.getName(), date, apiKey);
    }

    public <T> T sendPostRequest(String uri, String requestBody, TypeReference<T> typeReference, Map<String, String> customHeder) throws IOException {
        String url = address + "/" + uri;
        GateWayAuthVO auth = this.getAuth(DateHeader.DATE);
        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", auth.getAuthorization());
        headers.put(auth.getDateHeaderName(), auth.getDate());
        headers.put("apikey", auth.getApikey());
        if (customHeder != null && !customHeder.isEmpty()) {
            headers.putAll(customHeder);
        }
        String result = HttpUtils.sendPost(url, requestBody, headers);
        return JsonUtils.readValue(result, typeReference);
    }

    public <T> T sendGetRequest(String uri, TypeReference<T> typeReference, Map<String, String> customHeder) throws IOException, URISyntaxException {
        String url = address + "/" + uri;
        GateWayAuthVO auth = this.getAuth(DateHeader.DATE);
        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", auth.getAuthorization());
        headers.put(auth.getDateHeaderName(), auth.getDate());
        headers.put("apikey", auth.getApikey());
        if (customHeder != null && !customHeder.isEmpty()) {
            headers.putAll(customHeder);
        }
        String result = HttpUtils.sendGet(url, headers);
        return JsonUtils.readValue(result, typeReference);
    }


    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GateWayAuthVO implements Serializable {

        @Serial
        private static final long serialVersionUID = 4432432567152743107L;

        /**
         * 授权
         */
        private String authorization;

        /**
         * 由于某些框架或者浏览器不允许使用date作为自定义请求头字段名，所以需要传入一个dateHeaderName作为替代
         */
        private String dateHeaderName;

        /**
         * 日期
         */
        private String date;

        /**
         * apiKey
         */
        private String apikey;
    }
}
