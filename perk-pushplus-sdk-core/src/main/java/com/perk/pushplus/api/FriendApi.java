package com.perk.pushplus.api;

import com.fasterxml.jackson.core.type.TypeReference;
import com.perk.pushplus.access.AccessKeyManager;
import com.perk.pushplus.config.PushPlusConfig;
import com.perk.pushplus.http.HttpRequester;
import com.perk.pushplus.model.ApiResponse;
import com.perk.pushplus.model.PageQuery;
import com.perk.pushplus.model.PageResult;
import com.perk.pushplus.model.open.friend.FriendBlacklistItem;
import com.perk.pushplus.model.open.friend.FriendItem;
import com.perk.pushplus.model.open.friend.FriendQrCode;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 开放接口 - 好友功能（文档「十. 好友功能接口」）。
 */
public class FriendApi extends OpenAbstractApi {

    private static final TypeReference<ApiResponse<FriendQrCode>> QR =
            new TypeReference<>() {};
    private static final TypeReference<ApiResponse<PageResult<FriendItem>>> LIST =
            new TypeReference<>() {};
    private static final TypeReference<ApiResponse<PageResult<FriendBlacklistItem>>> BLACKLIST =
            new TypeReference<>() {};
    private static final TypeReference<ApiResponse<Object>> ANY =
            new TypeReference<>() {};

    public FriendApi(PushPlusConfig config, HttpRequester http, AccessKeyManager mgr) {
        super(config, http, mgr);
    }

    /** 1. 获取个人二维码。 */
    public FriendQrCode getQrCode(String appId, String content, Integer second, Integer scanCount) {
        Map<String, Object> p = new LinkedHashMap<>();
        if (appId != null) p.put("appId", appId);
        if (content != null) p.put("content", content);
        if (second != null) p.put("second", second);
        if (scanCount != null) p.put("scanCount", scanCount);
        return executeOpen("GET", appendQuery("/api/open/friend/getQrCode", p), null, QR);
    }

    /** 2. 获取好友列表。 */
    public PageResult<FriendItem> list(PageQuery query) {
        return executeOpen("POST", "/api/open/friend/list", query == null ? new PageQuery() : query, LIST);
    }

    /** 3. 删除好友。 */
    public void delete(long friendId) {
        delete(friendId, null);
    }

    /**
     * 3. 删除好友。
     *
     * @param appId 微信小程序 appId，可选；为空时不传
     */
    public void delete(long friendId, String appId) {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("friendId", friendId);
        params.put("appId", appId);
        executeOpen("GET", appendQuery("/api/open/friend/deleteFriend", params), null, ANY);
    }

    /** 4. 修改好友备注。 */
    public void editRemark(long id, String remark) {
        executeOpen("POST", "/api/open/friend/editRemark", Map.of("id", id, "remark", remark), ANY);
    }

    /**
     * 5. 将好友加入黑名单，拉黑该好友在所有微信服务号下的关系。
     *
     * <p>加入后将解除双方好友关系，对方无法再添加你。不能将自己加入黑名单，仅可将已有好友加入黑名单。</p>
     *
     * @param friendId 好友 id（好友列表中的 friendId 字段）
     * @see #addBlacklist(long, String)
     */
    public void addBlacklist(long friendId) {
        addBlacklist(friendId, null);
    }

    /**
     * 5. 将好友加入黑名单，只拉黑该好友在指定微信服务号下的关系。
     *
     * <p>加入后将解除双方在该服务号下的好友关系，对方无法再通过该服务号添加你，其他服务号下的好友关系不受影响。</p>
     *
     * @param friendId 好友 id（好友列表中的 friendId 字段）
     * @param appId    微信服务号 appId（好友列表同一条记录的 appId 字段，为空时传空字符串）；
     *                 传 {@code null} 时拉黑所有服务号下的关系
     */
    public void addBlacklist(long friendId, String appId) {
        Map<String, Object> p = params();
        p.put("friendId", friendId);
        p.put("appId", appId);
        executeOpen("POST", appendQuery("/api/open/friend/addBlacklist", p), null, ANY);
    }

    /** 6. 好友黑名单列表。按微信服务号区分，同一好友在多个服务号下被拉黑时会有多条记录。 */
    public PageResult<FriendBlacklistItem> blacklistList(PageQuery query) {
        return executeOpen("POST", "/api/open/friend/blacklistList",
                query == null ? new PageQuery() : query, BLACKLIST);
    }

    /**
     * 7. 解除好友黑名单。
     *
     * <p>只解除该记录对应微信服务号下的拉黑。解除后不会自动恢复好友关系，需重新扫码添加。</p>
     *
     * @param id 黑名单记录 ID（黑名单列表中的 id 字段）
     */
    public void removeBlacklist(long id) {
        executeOpen("POST", appendQuery("/api/open/friend/removeBlacklist", Map.of("id", id)), null, ANY);
    }
}
