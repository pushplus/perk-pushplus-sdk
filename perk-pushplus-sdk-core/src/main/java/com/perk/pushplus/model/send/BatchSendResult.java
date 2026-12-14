package com.perk.pushplus.model.send;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.perk.pushplus.enums.Channel;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 批量发送的单条渠道结果。
 *
 * <p>命中消息规则时，结果按规则实际发出的渠道返回，数量和渠道可能与请求不同。</p>
 */
@Data
@NoArgsConstructor
public class BatchSendResult {

    /** 消息流水号；可用于查询发送结果。 */
    private String shortCode;

    /** 业务消息。 */
    private String message;

    /** 业务 code。 */
    private Integer code;

    /** 渠道编码原值；服务端新增、当前 SDK 还不认识的渠道也能拿到。 */
    @JsonProperty("channel")
    private String channelCode;

    /** 渠道；当前 SDK 不认识的渠道编码返回 null，原值见 {@link #getChannelCode()}。 */
    @JsonIgnore
    public Channel getChannel() {
        return Channel.find(channelCode);
    }

    @JsonIgnore
    public void setChannel(Channel channel) {
        this.channelCode = channel == null ? null : channel.getCode();
    }
}
