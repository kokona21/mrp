package com.sxg.mrp.utils;

import com.sxg.common.exception.CommonException;
import lombok.extern.slf4j.Slf4j;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.classic.methods.HttpUriRequest;
import org.apache.hc.client5.http.classic.methods.HttpUriRequestBase;
import org.apache.hc.client5.http.entity.UrlEncodedFormEntity;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.NameValuePair;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.apache.hc.core5.http.message.BasicNameValuePair;
import org.apache.hc.core5.net.URIBuilder;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author: jisai
 * @date: 2024/11/19 14:02
 */
@Slf4j
public final class HttpUtils {

    private static final CloseableHttpClient httpClient;

    static {
        //配置连接池
        PoolingHttpClientConnectionManager connectionManager = new PoolingHttpClientConnectionManager();
        //设置最大连接数
        connectionManager.setMaxTotal(100);
        //设置每个主机的最大连接数
        connectionManager.setDefaultMaxPerRoute(10);
        httpClient = HttpClients.custom().setConnectionManager(connectionManager).build();
    }

    public static String sendGet(String url, Map<String, String> headers) throws URISyntaxException, IOException {
        return sendGet(url, headers, null);
    }

    public static String sendGet(String url, Map<String, String> headers, Map<String, String> params) throws URISyntaxException, IOException {
        URIBuilder uriBuilder = new URIBuilder(url);
        if (params != null && !params.isEmpty()) {
            params.forEach(uriBuilder::addParameter);
        }
        HttpGet httpGet = new HttpGet(uriBuilder.build());
        setHeaders(httpGet, headers);
        return executeRequest(httpGet);
    }

    public static String sendPost(String url, String json, Map<String, String> headers) throws IOException {
        return sendPost(url, json, headers, ContentType.APPLICATION_JSON);
    }

    public static String sendPost(String url, String body, Map<String, String> headers, ContentType contentType) throws IOException {
        HttpPost httpPost = new HttpPost(url);
        setHeaders(httpPost, headers);
        if (body != null) {
            httpPost.setEntity(new StringEntity(body, contentType));
        }
        return executeRequest(httpPost);
    }

    public static String sendFormUrlEncodedPost(String url, Map<String, String> params, Map<String, String> headers) throws IOException {
        HttpPost httpPost = new HttpPost(url);
        setHeaders(httpPost, headers);
        if (params != null && !params.isEmpty()) {
            List<NameValuePair> nameValuePairList = new ArrayList<>(params.size());
            params.forEach((k, v) -> nameValuePairList.add(new BasicNameValuePair(k, v)));
            httpPost.setEntity(new UrlEncodedFormEntity(nameValuePairList, StandardCharsets.UTF_8));
            httpPost.setHeader("Content-Type", "application/x-www-form-urlencoded");
        }
        return executeRequest(httpPost);
    }

    private static void setHeaders(HttpUriRequestBase http, Map<String, String> headers) {
        if (headers != null) {
            headers.forEach(http::addHeader);
        }
    }

    private static String executeRequest(HttpUriRequest request) throws IOException {
        return httpClient.execute(request, response -> {
            int statusCode = response.getCode();
            String responseBody = EntityUtils.toString(response.getEntity());
            if (statusCode >= 200 && statusCode < 300) {
                return responseBody;
            }
            log.error("请求失败,状态码:{}. 响应内容:{}", statusCode, responseBody);
            throw new CommonException("请求失败, 状态码:" + statusCode);
        });
    }
}
