package com.perk.pushplus.example;

import com.perk.pushplus.PushPlusClient;
import com.perk.pushplus.enums.Channel;
import com.perk.pushplus.enums.Template;
import com.perk.pushplus.model.open.token.MessageTokenAddRequest;
import com.perk.pushplus.model.send.BatchSendRequest;
import com.perk.pushplus.model.send.SendRequest;

/**
 * PushPlus SDK 快速开始示例。
 *
 * <p>运行前请将 token 与 secretKey 替换为你自己的值，并确保所在 IP 已加入 PushPlus 安全 IP 列表。</p>
 */
public class QuickStart {

    public static void main(String[] args) {
        String token = System.getenv().getOrDefault("PUSHPLUS_TOKEN", "7fc9215850074e999eb6418ee5e1db10");
        String secretKey = System.getenv().getOrDefault("PUSHPLUS_SECRET_KEY", "ogIU752IVNLuPwpHkOT2WCFN8a74");

        PushPlusClient client = PushPlusClient.builder()
                .token(token)
                .secretKey(secretKey)
                .logRequest(true)
                .build();

        MessageTokenAddRequest messageTokenAddRequest = new MessageTokenAddRequest();
        messageTokenAddRequest.setName("bug test");
        messageTokenAddRequest.setExpireTime("2036-11-13 00:00:00");
        String token1 = client.getMessageToken().add(messageTokenAddRequest);
        System.out.println("message token = " + token1);

        // 1) 简单发送
        String shortCode = client.sendSimple("SDK 测试", "Hello PushPlus");
        System.out.println("send shortCode = " + shortCode);

        // 2) 使用 Builder 发送 markdown 消息到群组
        String mdShortCode = client.send(SendRequest.builder()
                .title("部署完成")
                .content("# 项目 X 部署完成\n- 版本: v1.0.0\n- 环境: prod")
                .template(Template.MARKDOWN)
                .topic("ops") // 群组编码
                .build());
        System.out.println("markdown shortCode = " + mdShortCode);

        // 3) 多渠道发送
        var batch = client.batchSend(BatchSendRequest.builder()
                .title("多渠道告警")
                .content("CPU > 90%")
                .template(Template.HTML)
                .channel(Channel.WECHAT).option("")
                .channel(Channel.WEBHOOK).option("bark")
                .channel(Channel.EXTENSION).option("")
                .build());
        batch.forEach(r -> System.out.println(r.getChannelCode() + " -> " + r.getShortCode()));

        // 4) 查询消息发送结果
        var result = client.getOpenMessage().queryResult(shortCode);
        System.out.println("status = " + result.getStatusEnum() + ", msg = " + result.getErrorMessage());

        // 5) 调用开放接口
        System.out.println("个人资料: " + client.getUser().myInfo());
        System.out.println("当日发送计数: " + client.getUser().getSendCount());
    }
}
