package com.perk.pushplus.model.open.friend;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class FriendItem {
    private Long id;
    private Long friendId;
    private String token;
    private String headImgUrl;
    private String nickName;
    private Integer emailStatus;
    private Integer havePhone;
    private Integer isFollow;
    private String remark;
    /** 好友关系所属的微信服务号 appId；同一好友扫了不同服务号的个人二维码会有多条记录。 */
    private String appId;
    /** 微信服务号名称。 */
    private String appName;
    private String createTime;
}
