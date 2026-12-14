package com.perk.pushplus.model.open.setting;

import com.perk.pushplus.enums.Channel;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 功能设置。
 */
@Data
@NoArgsConstructor
public class UserSettings {
    /** 用户令牌的默认渠道，未设置时为 wechat。 */
    private Channel defaultChannel;
    private String defaultChannelTxt;
    private String defaultWebhook;
    /** 系统发送限制（只读）：0 无限制，1 禁止发送，2 限制微信，21 限制单发微信，22 限制群发微信。 */
    private Integer sendLimit;
    /** 0 接收全部，1 不接收消息。 */
    private Integer recevieLimit;
    /** 消息打开方式：0 H5，1 小程序。 */
    private Integer sendType;
    /** 0 禁用发送，1 启用。 */
    private Integer isSend;
    /** 0 隐藏 IP，1 显示。 */
    private Integer showIp;
    /** 微信渠道消息转发（按位）：0 关闭，1 浏览器插件，2 App，3 插件+App。 */
    private Integer extension;
}
