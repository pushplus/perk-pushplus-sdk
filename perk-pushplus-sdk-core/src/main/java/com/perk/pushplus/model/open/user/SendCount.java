package com.perk.pushplus.model.open.user;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 当日消息接口请求次数。
 */
@Data
@NoArgsConstructor
public class SendCount {
    private Integer wechatSendCount;
    private Integer cpSendCount;
    private Integer webhookSendCount;
    private Integer mailSendCount;
    private Integer smsSendCount;
    private Integer extensionCount;
    private Integer voiceSendCount;
    private Integer appSendCount;
    private Integer clawBotSendCount;
    private Integer qqBotSendCount;
    private Integer cmccSendCount;
}
