package com.perk.pushplus.model.open.channel;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 微信公众号渠道详情。
 */
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class MpDetail extends MpItem {
    /** 公众号二维码图片地址。 */
    private String qrcodeUrl;
    /** 公众号原始 id。 */
    private String userName;
    /** 是否绑定；1-已绑定。 */
    private Integer isBind;
    /** 关注文章链接。 */
    private String followUrl;
    private String createTime;
}
