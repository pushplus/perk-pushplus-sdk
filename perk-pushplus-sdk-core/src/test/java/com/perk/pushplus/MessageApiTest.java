package com.perk.pushplus;

import com.perk.pushplus.config.PushPlusConfig;
import com.perk.pushplus.enums.Channel;
import com.perk.pushplus.enums.Template;
import com.perk.pushplus.exception.PushPlusException;
import com.perk.pushplus.model.send.BatchSendRequest;
import com.perk.pushplus.model.send.BatchSendResult;
import com.perk.pushplus.model.send.SendRequest;
import com.perk.pushplus.test.MockHttpRequester;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MessageApiTest {

    private PushPlusClient newClient(MockHttpRequester http) {
        return PushPlusClient.builder()
                .config(PushPlusConfig.builder().token("user_token").secretKey("sk").build())
                .httpRequester(http)
                .build();
    }

    @Test
    void send_should_inject_token_and_return_short_code() {
        MockHttpRequester http = new MockHttpRequester()
                .whenPath("/send", 200,
                        "{\"code\":200,\"msg\":\"请求成功\",\"data\":\"abc123\"}");

        PushPlusClient client = newClient(http);
        String shortCode = client.sendSimple("hi", "world");

        assertEquals("abc123", shortCode);
        var rec = http.getRecords().get(0);
        assertEquals("POST", rec.method());
        assertTrue(rec.url().endsWith("/send"));
        assertTrue(rec.body().contains("\"token\":\"user_token\""), "请求体应自动注入 token");
        assertTrue(rec.body().contains("\"content\":\"world\""));
    }

    @Test
    void send_should_throw_when_content_blank() {
        PushPlusClient client = newClient(new MockHttpRequester());
        assertThrows(PushPlusException.class,
                () -> client.send(SendRequest.builder().title("only title").build()));
    }

    @Test
    void send_should_propagate_business_failure() {
        MockHttpRequester http = new MockHttpRequester()
                .whenPath("/send", 200,
                        "{\"code\":903,\"msg\":\"内容不合法\"}");
        PushPlusClient client = newClient(http);
        PushPlusException ex = assertThrows(PushPlusException.class,
                () -> client.sendSimple("t", "c"));
        assertEquals(903, ex.getCode());
    }

    @Test
    void batch_send_builder_should_join_csv_in_order() {
        BatchSendRequest req = BatchSendRequest.builder()
                .title("multi")
                .content("hello")
                .channel(Channel.WECHAT).option("")
                .channel(Channel.WEBHOOK).option("bark")
                .channel(Channel.EXTENSION).option("")
                .template(Template.MARKDOWN)
                .build();

        assertEquals("wechat,webhook,extension", req.getChannel());
        assertEquals(",bark,", req.getOption());
    }

    @Test
    void send_form_template_should_serialize_push_id() {
        MockHttpRequester http = new MockHttpRequester()
                .whenPath("/send", 200,
                        "{\"code\":200,\"msg\":\"请求成功\",\"data\":\"form123\"}");

        PushPlusClient client = newClient(http);
        String shortCode = client.send(SendRequest.builder()
                .title("表单通知")
                .content("您有新的表单待填写")
                .template(Template.FORM)
                .pushId("ES6kgrgG")
                .build());

        assertEquals("form123", shortCode);
        var rec = http.getRecords().get(0);
        assertTrue(rec.body().contains("\"template\":\"form\""));
        assertTrue(rec.body().contains("\"pushId\":\"ES6kgrgG\""));
    }

    @Test
    void batch_send_form_template_should_serialize_push_id() {
        MockHttpRequester http = new MockHttpRequester()
                .whenPath("/batchSend", 200,
                        "{\"code\":200,\"msg\":\"执行成功\",\"data\":[" +
                                "{\"shortCode\":\"a\",\"message\":\"ok\",\"code\":200,\"channel\":\"wechat\"}]}");
        PushPlusClient client = newClient(http);

        client.batchSend(BatchSendRequest.builder()
                .content("表单摘要")
                .template(Template.FORM)
                .pushId("ES6kgrgG")
                .channel(Channel.WECHAT).option("")
                .build());

        var rec = http.getRecords().get(0);
        assertTrue(rec.body().contains("\"template\":\"form\""));
        assertTrue(rec.body().contains("\"pushId\":\"ES6kgrgG\""));
    }

    @Test
    void batch_send_should_parse_response_list() {
        MockHttpRequester http = new MockHttpRequester()
                .whenPath("/batchSend", 200,
                        "{\"code\":200,\"msg\":\"执行成功\",\"data\":[" +
                                "{\"shortCode\":\"a\",\"message\":\"ok\",\"code\":200,\"channel\":\"wechat\"}," +
                                "{\"shortCode\":\"b\",\"message\":\"ok\",\"code\":200,\"channel\":\"webhook\"}]}" );
        PushPlusClient client = newClient(http);

        List<BatchSendResult> list = client.batchSend(BatchSendRequest.builder()
                .content("c")
                .channel(Channel.WECHAT).option("")
                .channel(Channel.WEBHOOK).option("bark")
                .build());

        assertEquals(2, list.size());
        assertEquals(Channel.WECHAT, list.get(0).getChannel());
        assertEquals("wechat", list.get(0).getChannelCode());
        assertEquals("b", list.get(1).getShortCode());
    }

    @Test
    void batch_send_should_keep_channels_unknown_to_this_sdk() {
        // 命中消息规则时渠道由规则决定，可能是比当前 SDK 版本更新的渠道
        MockHttpRequester http = new MockHttpRequester()
                .whenPath("/batchSend", 200,
                        "{\"code\":200,\"msg\":\"执行成功\",\"data\":[" +
                                "{\"shortCode\":\"a\",\"message\":\"ok\",\"code\":200,\"channel\":\"wechat\"}," +
                                "{\"shortCode\":\"b\",\"message\":\"ok\",\"code\":200,\"channel\":\"newchannel\"}]}");
        PushPlusClient client = newClient(http);

        List<BatchSendResult> list = client.batchSend(BatchSendRequest.builder()
                .content("c")
                .channel(Channel.WECHAT).option("")
                .build());

        assertEquals(2, list.size());
        assertEquals(Channel.WECHAT, list.get(0).getChannel());
        assertNull(list.get(1).getChannel());
        assertEquals("newchannel", list.get(1).getChannelCode());
        assertEquals("b", list.get(1).getShortCode());
    }
}
